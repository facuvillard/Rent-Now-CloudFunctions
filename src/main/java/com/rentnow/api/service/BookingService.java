package com.rentnow.api.service;

import com.rentnow.api.dto.BookingDtos.*;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.*;
import com.rentnow.api.repository.*;
import com.rentnow.api.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int DEFAULT_CANCELLATION_HOURS = 2;

    private final BookingRepository bookings;
    private final BookingStatusHistoryRepository history;
    private final SpaceRepository spaces;
    private final UserRepository users;
    private final ComplexClientRepository clients;
    private final NotificationRepository notifications;
    private final Access access;
    private final MailService mail;
    private final Clock clock;

    BookingService(BookingRepository bookings, BookingStatusHistoryRepository history, SpaceRepository spaces,
                   UserRepository users, ComplexClientRepository clients, NotificationRepository notifications,
                   Access access, MailService mail, Clock clock) {
        this.bookings = bookings;
        this.history = history;
        this.spaces = spaces;
        this.users = users;
        this.clients = clients;
        this.notifications = notifications;
        this.access = access;
        this.mail = mail;
        this.clock = clock;
    }

    private LocalDateTime now() { return LocalDateTime.now(clock); }

    @Transactional(readOnly = true)
    public List<Slot> availability(UUID complexId, String spaceType, LocalDate date, int durationMinutes) {
        requireDuration(durationMinutes);
        Complex complex = access.complex(complexId);
        List<Space> candidates = spaces.findByComplexIdAndEnabledTrueOrderByName(complexId).stream()
                .filter(s -> "Disponible".equals(s.status))
                .filter(s -> spaceType == null || spaceType.isBlank() || spaceType.equalsIgnoreCase("Todos") || spaceType.equalsIgnoreCase(s.spaceType))
                .toList();
        List<LocalDateTime> starts = Schedules.starts(complex, date, durationMinutes).stream().filter(t -> t.isAfter(now())).toList();
        if (!complex.enabled || candidates.isEmpty() || starts.isEmpty()) return List.of();
        List<Booking> taken = bookings.findOverlapping(candidates.stream().map(s -> s.id).toList(),
                starts.get(0), starts.get(starts.size() - 1).plusMinutes(durationMinutes));
        return starts.stream().map(start -> {
            LocalDateTime end = start.plusMinutes(durationMinutes);
            Set<UUID> busy = taken.stream().filter(b -> b.startTime.isBefore(end) && b.endTime.isAfter(start))
                    .map(b -> b.space.id).collect(Collectors.toSet());
            return new Slot(start, end, candidates.stream().map(s -> s.id).filter(id -> !busy.contains(id)).toList());
        }).toList();
    }

    private static void requireDuration(int minutes) {
        if (!Schedules.DURATIONS.contains(minutes)) throw ApiException.badRequest("La duración debe ser de 60, 90 o 120 minutos");
    }

    public Response create(Create request, AuthUser user) {
        Booking booking = build(request, request.startTime(), user);
        ensureFree(booking);
        save(booking, user);
        return response(booking, user);
    }

    /** Turno semanal hasta una fecha: se crean todos o ninguno. */
    public List<Response> createSeries(Series series, AuthUser user) {
        Create request = series.booking();
        LocalDate first = request.startTime().toLocalDate();
        if (series.until().isBefore(first) || series.until().isAfter(first.plusWeeks(52))) {
            throw ApiException.badRequest("La fecha de fin debe estar entre el primer turno y un año después");
        }
        UUID seriesId = UUID.randomUUID();
        List<Booking> planned = new ArrayList<>();
        Map<String, String> conflicts = new LinkedHashMap<>();
        for (LocalDateTime start = request.startTime(); !start.toLocalDate().isAfter(series.until()); start = start.plusWeeks(1)) {
            Booking b = build(request, start, user);
            if (user.isClient() || !access.manages(user, b.complex)) throw ApiException.forbidden();
            b.seriesId = seriesId;
            if (isTaken(b)) conflicts.put(start.toLocalDate().toString(), "El turno ya está reservado");
            planned.add(b);
        }
        if (!conflicts.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "Hay fechas ocupadas: " + String.join(", ", conflicts.keySet()), conflicts);
        }
        planned.forEach(b -> save(b, user));
        return planned.stream().map(b -> response(b, user)).toList();
    }

    private Booking build(Create request, LocalDateTime start, AuthUser user) {
        requireDuration(request.durationMinutes());
        Space space = spaces.findById(request.spaceId()).filter(s -> s.enabled && s.complex.isVisible())
                .orElseThrow(() -> ApiException.notFound("El espacio"));
        Complex complex = space.complex;
        if (request.complexId() != null && !request.complexId().equals(complex.id)) {
            throw ApiException.badRequest("El espacio no pertenece a ese complejo");
        }
        if (!"Disponible".equals(space.status)) throw ApiException.conflict("El espacio está en mantenimiento");
        boolean counter = !user.isClient();
        if (counter && !access.manages(user, complex)) throw ApiException.forbidden();
        if (!start.isAfter(now())) throw ApiException.badRequest("El turno debe ser futuro");

        Booking b = new Booking();
        b.bookingDate = Schedules.businessDate(complex, start, request.durationMinutes())
                .orElseThrow(() -> ApiException.badRequest("El turno está fuera del horario del complejo"));
        b.complex = complex;
        b.space = space;
        b.startTime = start;
        b.endTime = start.plusMinutes(request.durationMinutes());
        b.durationMinutes = request.durationMinutes();
        b.amount = Math.round(space.price * request.durationMinutes() / 60.0 * 100) / 100.0;
        b.appBooking = !counter;

        if (counter) {
            b.status = BookingStatus.CONFIRMADA;
            if (request.complexClientId() != null) {
                ComplexClient c = clients.findById(request.complexClientId()).filter(x -> x.complex.id.equals(complex.id))
                        .orElseThrow(() -> ApiException.notFound("El cliente"));
                b.clientName = (c.firstName + " " + Objects.toString(c.lastName, "")).trim();
                b.clientPhone = c.phone;
                b.clientEmail = c.email;
            } else {
                if (request.clientName() == null || request.clientName().isBlank()) {
                    throw ApiException.badRequest("Indicá el nombre del cliente");
                }
                b.clientName = request.clientName();
                b.clientPhone = request.clientPhone();
                b.clientEmail = request.clientEmail();
            }
        } else {
            // Con menos de una hora el proceso automático la cancelaría sin dar tiempo a confirmarla.
            BookingParameters p = complex.bookingParameters;
            int minHours = Math.max(1, p == null || p.minHoursBeforeBooking() == null ? 1 : p.minHoursBeforeBooking());
            if (start.isBefore(now().plusHours(minHours))) {
                throw ApiException.badRequest("Este complejo pide reservar con al menos " + minHours + " h de anticipación");
            }
            User client = users.findById(user.id()).orElseThrow();
            b.status = BookingStatus.CREADA;
            b.client = client;
            b.clientName = (Objects.toString(client.firstName, "") + " " + Objects.toString(client.lastName, "")).trim();
            b.clientPhone = client.phone;
            b.clientEmail = client.email;
        }
        return b;
    }

    private boolean isTaken(Booking b) { return !bookings.findOverlapping(List.of(b.space.id), b.startTime, b.endTime).isEmpty(); }

    private void ensureFree(Booking b) {
        if (isTaken(b)) throw ApiException.conflict("El turno ya está reservado");
    }

    private void save(Booking booking, AuthUser user) {
        // La restricción de exclusión cubre la carrera entre dos peticiones simultáneas.
        bookings.saveAndFlush(booking);
        record(booking, booking.status, "Reserva creada");
        if (booking.appBooking) {
            booking.complex.owners.forEach(owner -> notify(owner, booking, "NUEVA_RESERVA", "Nueva reserva recibida",
                    "Nueva reserva para " + booking.space.name + " el " + WHEN.format(booking.startTime)));
        }
    }

    private void record(Booking booking, BookingStatus status, String reason) {
        BookingStatusHistory h = new BookingStatusHistory();
        h.booking = booking;
        h.status = status;
        h.reason = reason;
        h.createdAt = now();
        history.save(h);
    }

    private void notify(User to, Booking b, String type, String title, String message) {
        Notification n = new Notification();
        n.user = to;
        n.complex = b.complex;
        n.booking = b;
        n.type = type;
        n.title = title;
        n.message = message;
        n.spaceName = b.space.name;
        n.startTime = b.startTime;
        n.endTime = b.endTime;
        notifications.save(n);
    }

    private Booking find(UUID id) { return bookings.findById(id).orElseThrow(() -> ApiException.notFound("La reserva")); }

    private Booking visible(UUID id, AuthUser user) {
        Booking b = find(id);
        boolean own = b.client != null && b.client.id.equals(user.id());
        if (!own && !access.manages(user, b.complex)) throw ApiException.forbidden();
        return b;
    }

    public Response updateStatus(UUID id, StatusUpdate update, AuthUser user) {
        Booking b = visible(id, user);
        if (!access.manages(user, b.complex)) {
            if (update.status() != BookingStatus.CANCELADA) throw ApiException.forbidden();
            if (now().isAfter(cancellableUntil(b))) throw ApiException.conflict("Ya pasó el plazo para cancelar esta reserva");
        }
        transition(b, update.status(), update.reason());
        return response(b, user);
    }

    private void transition(Booking b, BookingStatus next, String reason) {
        if (!b.status.canBecome(next)) throw ApiException.conflict("Una reserva " + b.status + " no puede pasar a " + next);
        b.status = next;
        record(b, next, reason);
        String message = switch (next) {
            case CONFIRMADA -> "Tu reserva en " + b.complex.name + " del " + WHEN.format(b.startTime) + " fue confirmada.";
            case CANCELADA -> "Tu reserva en " + b.complex.name + " del " + WHEN.format(b.startTime) + " fue cancelada."
                    + (reason == null || reason.isBlank() ? "" : " Motivo: " + reason);
            case FINALIZADA -> "Tu turno en " + b.complex.name + " finalizó. ¡Contanos cómo te fue!";
            default -> "Tu reserva en " + b.complex.name + " cambió a " + next;
        };
        if (b.client != null) notify(b.client, b, "RESERVA_" + next, "Reserva " + next.name().toLowerCase(Locale.ROOT), message);
        if (next == BookingStatus.CONFIRMADA || next == BookingStatus.CANCELADA) {
            mail.send(b.clientEmail, "Rent Now: reserva " + next.name().toLowerCase(Locale.ROOT), message);
        }
    }

    private LocalDateTime cancellableUntil(Booking b) {
        BookingParameters p = b.complex.bookingParameters;
        int hours = p == null || p.cancellationHours() == null ? DEFAULT_CANCELLATION_HOURS : p.cancellationHours();
        return b.startTime.minusHours(hours);
    }

    /** Lo ejecuta el planificador. */
    public void applyAutomaticTransitions() {
        LocalDateTime now = now();
        bookings.findByStatusAndStartTimeLessThanEqual(BookingStatus.CREADA, now.plusHours(1))
                .forEach(b -> transition(b, BookingStatus.CANCELADA, "La reserva no fue confirmada a tiempo."));
        bookings.findByStatusAndStartTimeLessThanEqual(BookingStatus.CONFIRMADA, now)
                .forEach(b -> transition(b, BookingStatus.EN_CURSO, "El turno comenzó."));
        bookings.findByStatusAndEndTimeLessThanEqual(BookingStatus.EN_CURSO, now)
                .forEach(b -> transition(b, BookingStatus.FINALIZADA, "El turno finalizó."));
    }

    public Response setPaid(UUID id, boolean paid, AuthUser user) {
        Booking b = find(id);
        access.managed(user, b.complex.id);
        b.paid = paid;
        return response(b, user);
    }

    @Transactional(readOnly = true)
    public Response get(UUID id, AuthUser user) { return response(visible(id, user), user); }

    @Transactional(readOnly = true)
    public List<Response> mine(AuthUser user) { return responses(bookings.findByClientIdOrderByStartTimeDesc(user.id())); }

    @Transactional(readOnly = true)
    public List<Response> ofComplex(UUID complexId, LocalDate from, LocalDate to, BookingStatus status, UUID spaceId, AuthUser user) {
        access.managed(user, complexId);
        LocalDate start = from != null ? from : LocalDate.now(clock).minusYears(1);
        LocalDate end = to != null ? to : LocalDate.now(clock).plusYears(1);
        return responses(bookings.findByComplexIdAndBookingDateBetweenOrderByStartTime(complexId, start, end).stream()
                .filter(b -> status == null || b.status == status)
                .filter(b -> spaceId == null || b.space.id.equals(spaceId))
                .toList());
    }

    private Response response(Booking b, AuthUser user) { return responses(List.of(b)).get(0); }

    private List<Response> responses(List<Booking> list) {
        if (list.isEmpty()) return List.of();
        Map<UUID, List<HistoryEntry>> entries = history.findByBookingIdInOrderByCreatedAt(list.stream().map(b -> b.id).toList())
                .stream().collect(Collectors.groupingBy(h -> h.booking.id,
                        Collectors.mapping(h -> new HistoryEntry(h.status, h.reason, h.createdAt), Collectors.toList())));
        return list.stream().map(b -> new Response(b.id, b.complex.id, b.complex.name, b.space.id, b.space.name,
                b.space.spaceType, b.client == null ? null : b.client.id, b.clientName, b.clientPhone, b.clientEmail,
                b.startTime, b.endTime, b.bookingDate, b.durationMinutes, b.amount, b.paid, b.status, b.reviewed,
                b.appBooking, b.seriesId, cancellableUntil(b), entries.getOrDefault(b.id, List.of()))).toList();
    }
}

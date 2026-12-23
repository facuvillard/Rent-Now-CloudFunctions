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
    private static final int CANCELLATION_HOURS = 2;

    private final BookingRepository bookings;
    private final SpaceRepository spaces;
    private final UserRepository users;
    private final Access access;
    private final MailService mail;
    private final Clock clock;

    BookingService(BookingRepository bookings, SpaceRepository spaces, UserRepository users, Access access,
                   MailService mail, Clock clock) {
        this.bookings = bookings;
        this.spaces = spaces;
        this.users = users;
        this.access = access;
        this.mail = mail;
        this.clock = clock;
    }

    private LocalDateTime now() { return LocalDateTime.now(clock); }

    /** Cada turno dura lo que define su cancha; las canchas con igual duración comparten turno. */
    @Transactional(readOnly = true)
    public List<Slot> availability(UUID complexId, String spaceType, LocalDate date) {
        Complex complex = access.complex(complexId);
        if (!complex.enabled) return List.of();
        Map<Integer, List<Space>> byDuration = spaces.findByComplexIdAndEnabledTrueOrderByName(complexId).stream()
                .filter(s -> "Disponible".equals(s.status))
                .filter(s -> spaceType == null || spaceType.isBlank() || spaceType.equalsIgnoreCase("Todos") || spaceType.equalsIgnoreCase(s.spaceType))
                .collect(Collectors.groupingBy(s -> s.turnMinutes, TreeMap::new, Collectors.toList()));
        List<Slot> slots = new ArrayList<>();
        byDuration.forEach((minutes, courts) -> {
            List<LocalDateTime> starts = Schedules.starts(complex, date, minutes).stream().filter(t -> t.isAfter(now())).toList();
            if (starts.isEmpty()) return;
            List<Booking> taken = bookings.findOverlapping(courts.stream().map(s -> s.id).toList(),
                    starts.get(0), starts.get(starts.size() - 1).plusMinutes(minutes));
            for (LocalDateTime start : starts) {
                LocalDateTime end = start.plusMinutes(minutes);
                Set<UUID> busy = taken.stream().filter(b -> b.startTime.isBefore(end) && b.endTime.isAfter(start))
                        .map(b -> b.space.id).collect(Collectors.toSet());
                slots.add(new Slot(start, end, courts.stream().map(s -> s.id).filter(id -> !busy.contains(id)).toList()));
            }
        });
        slots.sort(Comparator.comparing(Slot::startTime).thenComparing(Slot::endTime));
        return slots;
    }

    public Response create(Create request, AuthUser user) {
        Booking booking = build(request, request.startTime(), user);
        if (isTaken(booking)) throw ApiException.conflict("El turno ya está reservado");
        save(booking);
        if (booking.appBooking) {
            mail.send(booking.clientEmail, "Rent Now: reserva confirmada",
                    "Tu reserva en " + booking.complex.name + " del " + WHEN.format(booking.startTime) + " está confirmada.");
            mailOwners(booking, "Nueva reserva", booking.clientName + " reservó " + booking.space.name + " el "
                    + WHEN.format(booking.startTime) + ". Teléfono: " + Objects.toString(booking.clientPhone, "-"));
        }
        return response(booking);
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
        planned.forEach(this::save);
        return planned.stream().map(b -> response(b)).toList();
    }

    private Booking build(Create request, LocalDateTime start, AuthUser user) {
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
        b.bookingDate = Schedules.businessDate(complex, start, space.turnMinutes)
                .orElseThrow(() -> ApiException.badRequest("El turno está fuera del horario del complejo"));
        b.complex = complex;
        b.space = space;
        b.startTime = start;
        b.endTime = start.plusMinutes(space.turnMinutes);
        b.durationMinutes = space.turnMinutes;
        b.amount = Math.round(space.price * space.turnMinutes / 60.0 * 100) / 100.0;
        b.appBooking = !counter;
        b.status = BookingStatus.CONFIRMADA;

        if (counter) {
            if (request.clientName() == null || request.clientName().isBlank()) {
                throw ApiException.badRequest("Indicá el nombre del cliente");
            }
            b.clientName = request.clientName();
            b.clientPhone = request.clientPhone();
            b.clientEmail = request.clientEmail();
        } else {
            User client = users.findById(user.id()).orElseThrow();
            b.client = client;
            b.clientName = (Objects.toString(client.firstName, "") + " " + Objects.toString(client.lastName, "")).trim();
            b.clientPhone = client.phone;
            b.clientEmail = client.email;
        }
        return b;
    }

    private boolean isTaken(Booking b) { return !bookings.findOverlapping(List.of(b.space.id), b.startTime, b.endTime).isEmpty(); }

    // La restricción de exclusión cubre la carrera entre dos peticiones simultáneas.
    private void save(Booking booking) { bookings.saveAndFlush(booking); }

    private void mailOwners(Booking b, String subject, String body) {
        b.complex.owners.forEach(owner -> mail.send(owner.email, "Rent Now: " + subject.toLowerCase(Locale.ROOT) + " en " + b.complex.name, body));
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
        boolean manages = access.manages(user, b.complex);
        if (!manages) {
            if (update.status() != BookingStatus.CANCELADA) throw ApiException.forbidden();
            if (now().isAfter(cancellableUntil(b))) throw ApiException.conflict("Ya pasó el plazo para cancelar esta reserva");
        }
        if (!b.status.canBecome(update.status())) {
            throw ApiException.conflict("Una reserva " + b.status + " no puede pasar a " + update.status());
        }
        b.status = update.status();
        String reason = update.reason() == null || update.reason().isBlank() ? "" : " Motivo: " + update.reason();
        mail.send(b.clientEmail, "Rent Now: reserva cancelada",
                "Tu reserva en " + b.complex.name + " del " + WHEN.format(b.startTime) + " fue cancelada." + reason);
        if (!manages) {
            mailOwners(b, "Reserva cancelada", b.clientName + " canceló " + b.space.name + " del "
                    + WHEN.format(b.startTime) + "." + reason);
        }
        return response(b);
    }

    private LocalDateTime cancellableUntil(Booking b) { return b.startTime.minusHours(CANCELLATION_HOURS); }

    public Response setPaid(UUID id, boolean paid, AuthUser user) {
        Booking b = find(id);
        access.managed(user, b.complex.id);
        b.paid = paid;
        return response(b);
    }

    @Transactional(readOnly = true)
    public Response get(UUID id, AuthUser user) { return response(visible(id, user)); }

    @Transactional(readOnly = true)
    public List<Response> mine(AuthUser user) {
        return bookings.findByClientIdOrderByStartTimeDesc(user.id()).stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public List<Response> ofComplex(UUID complexId, LocalDate from, LocalDate to, BookingStatus status, UUID spaceId, AuthUser user) {
        access.managed(user, complexId);
        LocalDate start = from != null ? from : LocalDate.now(clock).minusYears(1);
        LocalDate end = to != null ? to : LocalDate.now(clock).plusYears(1);
        return bookings.findByComplexIdAndBookingDateBetweenOrderByStartTime(complexId, start, end).stream()
                .filter(b -> status == null || b.status == status)
                .filter(b -> spaceId == null || b.space.id.equals(spaceId))
                .map(this::response).toList();
    }

    private Response response(Booking b) {
        return new Response(b.id, b.complex.id, b.complex.name, b.space.id, b.space.name, b.space.spaceType,
                b.client == null ? null : b.client.id, b.clientName, b.clientPhone, b.clientEmail, b.startTime, b.endTime,
                b.bookingDate, b.durationMinutes, b.amount, b.paid, b.status, b.appBooking, b.seriesId, cancellableUntil(b));
    }
}

package com.rentnow.api.service;

import com.rentnow.api.config.AppProperties;
import com.rentnow.api.dto.VenueDtos.*;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.*;
import com.rentnow.api.repository.*;
import com.rentnow.api.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@Transactional
public class VenueService {
    private final ComplexRepository complexes;
    private final SpaceRepository spaces;
    private final ComplexClientRepository clients;
    private final UserRepository users;
    private final Access access;
    private final MailService mail;
    private final AppProperties props;
    private final Clock clock;

    VenueService(ComplexRepository complexes, SpaceRepository spaces, ComplexClientRepository clients, UserRepository users,
                 Access access, MailService mail, AppProperties props, Clock clock) {
        this.complexes = complexes;
        this.spaces = spaces;
        this.clients = clients;
        this.users = users;
        this.access = access;
        this.mail = mail;
        this.props = props;
        this.clock = clock;
    }

    private ComplexResponse response(Complex c) {
        List<String> types = spaces.findByComplexIdAndEnabledTrueOrderByName(c.id).stream().map(s -> s.spaceType).distinct().toList();
        return ComplexResponse.of(c, types);
    }

    public List<ComplexResponse> search(String province, String city, String spaceType) {
        return complexes.findByEnabledTrueAndDeletedAtIsNullOrderByName().stream()
                .filter(c -> matches(province, c.province) && matches(city, c.city))
                .map(this::response)
                .filter(c -> isAny(spaceType) || c.spaceTypes().stream().anyMatch(spaceType::equalsIgnoreCase))
                .toList();
    }

    private static boolean isAny(String value) { return value == null || value.isBlank() || value.equalsIgnoreCase("Todos"); }
    private static boolean matches(String wanted, String actual) { return isAny(wanted) || wanted.trim().equalsIgnoreCase(actual); }

    public List<ComplexResponse> nearby(double lat, double lng, double radiusMeters) {
        record Near(Complex complex, double meters) {}
        return complexes.findByEnabledTrueAndDeletedAtIsNullOrderByName().stream()
                .filter(c -> c.latitude != null && c.longitude != null)
                .map(c -> new Near(c, meters(lat, lng, c.latitude, c.longitude)))
                .filter(n -> n.meters() <= radiusMeters)
                .sorted(Comparator.comparingDouble(Near::meters))
                .map(n -> response(n.complex()))
                .toList();
    }

    private static double meters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1), dLng = Math.toRadians(lng2 - lng1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLng / 2), 2);
        return 6_371_000 * 2 * Math.asin(Math.sqrt(a));
    }

    public ComplexResponse get(UUID id, AuthUser user) {
        Complex c = access.complex(id);
        if (!c.enabled && !access.manages(user, c)) throw ApiException.notFound("El complejo");
        return response(c);
    }

    public List<ComplexResponse> mine(AuthUser user) { return complexes.findByOwner(user.id()).stream().map(this::response).toList(); }

    public List<ComplexResponse> all() { return complexes.findByDeletedAtIsNullOrderByName().stream().map(this::response).toList(); }

    public ComplexResponse create(ComplexInput input, AuthUser user) {
        if (input.name() == null || input.name().isBlank()) throw ApiException.badRequest("El nombre es obligatorio");
        Complex c = new Complex();
        apply(c, input);
        c.enabled = false; // lo publica un ADMIN con setEnabled
        c.owners.add(users.findById(user.id()).orElseThrow());
        return response(complexes.save(c));
    }

    public ComplexResponse update(UUID id, ComplexInput input, AuthUser user) {
        Complex c = access.managed(user, id);
        apply(c, input);
        return response(c);
    }

    private void apply(Complex c, ComplexInput in) {
        if (in.schedules() != null) in.schedules().values().forEach(this::validate);
        if (in.name() != null) c.name = in.name();
        if (in.phone() != null) c.phone = in.phone();
        if (in.email() != null) c.email = in.email();
        if (in.province() != null) c.province = in.province();
        if (in.city() != null) c.city = in.city();
        if (in.neighborhood() != null) c.neighborhood = in.neighborhood();
        if (in.street() != null) c.street = in.street();
        if (in.number() != null) c.number = in.number();
        if (in.latitude() != null) c.latitude = in.latitude();
        if (in.longitude() != null) c.longitude = in.longitude();
        if (in.instagram() != null) c.instagram = in.instagram();
        if (in.facebook() != null) c.facebook = in.facebook();
        if (in.twitter() != null) c.twitter = in.twitter();
        if (in.photos() != null) c.photos = in.photos();
        if (in.schedules() != null) c.schedules = in.schedules();
        if (in.bookingParameters() != null) c.bookingParameters = in.bookingParameters();
    }

    private void validate(DaySchedule day) {
        if (day == null || !day.open()) return;
        try {
            LocalTime.parse(day.from());
            LocalTime.parse(day.to());
        } catch (RuntimeException e) {
            throw ApiException.badRequest("Los horarios deben tener formato HH:mm");
        }
    }

    public ComplexResponse setEnabled(UUID id, boolean enabled) {
        Complex c = access.complex(id);
        c.enabled = enabled;
        return response(c);
    }

    /** Baja lógica: conserva reservas y valoraciones. */
    public void delete(UUID id, AuthUser user) {
        Complex c = access.managed(user, id);
        c.enabled = false;
        c.deletedAt = LocalDateTime.now(clock);
    }

    public void requestDeletion(UUID id, String reason, AuthUser user) {
        Complex c = access.managed(user, id);
        String from = users.findById(user.id()).orElseThrow().email;
        mail.send(props.contactTo(), from, "Solicitud de baja: " + c.name, "Complejo " + c.id + "\nPedido por " + from + "\n\n" + reason);
    }

    // Espacios

    private Space space(UUID id) {
        return spaces.findById(id).filter(s -> s.enabled && s.complex.deletedAt == null)
                .orElseThrow(() -> ApiException.notFound("El espacio"));
    }

    public List<SpaceResponse> spacesOf(UUID complexId, AuthUser user) {
        Complex c = access.complex(complexId);
        if (!c.enabled && !access.manages(user, c)) return List.of();
        return spaces.findByComplexIdAndEnabledTrueOrderByName(complexId).stream().map(SpaceResponse::of).toList();
    }

    public SpaceResponse getSpace(UUID id, AuthUser user) {
        Space s = space(id);
        if (!s.complex.enabled && !access.manages(user, s.complex)) throw ApiException.notFound("El espacio");
        return SpaceResponse.of(s);
    }

    public SpaceResponse createSpace(SpaceInput in, AuthUser user) {
        if (in.complexId() == null || in.name() == null || in.spaceType() == null || in.price() == null) {
            throw ApiException.badRequest("complexId, name, spaceType y price son obligatorios");
        }
        Space s = new Space();
        s.complex = access.managed(user, in.complexId());
        apply(s, in);
        return SpaceResponse.of(spaces.save(s));
    }

    public SpaceResponse updateSpace(UUID id, SpaceInput in, AuthUser user) {
        Space s = space(id);
        access.managed(user, s.complex.id);
        apply(s, in);
        return SpaceResponse.of(s);
    }

    private void apply(Space s, SpaceInput in) {
        if (in.name() != null) s.name = in.name();
        if (in.description() != null) s.description = in.description();
        if (in.spaceType() != null) s.spaceType = in.spaceType();
        if (in.price() != null) s.price = in.price();
        if (in.status() != null) s.status = in.status();
        if (in.capacity() != null) s.capacity = in.capacity();
        if (in.floorType() != null) s.floorType = in.floorType();
        if (in.infrastructure() != null) s.infrastructure = in.infrastructure();
        if (in.photos() != null) s.photos = in.photos();
    }

    public void deleteSpace(UUID id, AuthUser user) {
        Space s = space(id);
        access.managed(user, s.complex.id);
        s.enabled = false;
    }

    // Clientes del complejo

    public List<ClientResponse> clients(UUID complexId, String phone, AuthUser user) {
        access.managed(user, complexId);
        var found = phone == null || phone.isBlank()
                ? clients.findByComplexIdOrderByFirstName(complexId)
                : clients.findByComplexIdAndPhone(complexId, phone.trim()).stream().toList();
        return found.stream().map(ClientResponse::of).toList();
    }

    public ClientResponse addClient(UUID complexId, ClientInput in, AuthUser user) {
        Complex complex = access.managed(user, complexId);
        if (clients.findByComplexIdAndPhone(complexId, in.phone().trim()).isPresent()) {
            throw ApiException.conflict("Ya hay un cliente con ese teléfono");
        }
        ComplexClient c = new ComplexClient();
        c.complex = complex;
        c.firstName = in.firstName();
        c.lastName = in.lastName();
        c.phone = in.phone().trim();
        c.email = in.email();
        return ClientResponse.of(clients.save(c));
    }
}

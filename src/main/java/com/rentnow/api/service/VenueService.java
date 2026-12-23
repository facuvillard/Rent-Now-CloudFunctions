package com.rentnow.api.service;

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
    private final UserRepository users;
    private final Access access;
    private final Clock clock;

    VenueService(ComplexRepository complexes, SpaceRepository spaces, UserRepository users, Access access, Clock clock) {
        this.complexes = complexes;
        this.spaces = spaces;
        this.users = users;
        this.access = access;
        this.clock = clock;
    }

    private ComplexResponse response(Complex c) {
        List<String> types = spaces.findByComplexIdAndEnabledTrueOrderByName(c.id).stream().map(s -> s.spaceType).distinct().toList();
        return ComplexResponse.of(c, types);
    }

    public List<ComplexResponse> search(String city, String spaceType) {
        return complexes.findByEnabledTrueAndDeletedAtIsNullOrderByName().stream()
                .filter(c -> matches(city, c.city))
                .map(this::response)
                .filter(c -> isAny(spaceType) || c.spaceTypes().stream().anyMatch(spaceType::equalsIgnoreCase))
                .toList();
    }

    private static boolean isAny(String value) { return value == null || value.isBlank() || value.equalsIgnoreCase("Todos"); }
    private static boolean matches(String wanted, String actual) { return isAny(wanted) || wanted.trim().equalsIgnoreCase(actual); }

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
        if ((in.latitude() == null) != (in.longitude() == null)) {
            throw ApiException.badRequest("latitude y longitude van juntas");
        }
        if (in.name() != null) c.name = in.name();
        if (in.phone() != null) c.phone = in.phone();
        if (in.province() != null) c.province = in.province();
        if (in.city() != null) c.city = in.city();
        if (in.neighborhood() != null) c.neighborhood = in.neighborhood();
        if (in.street() != null) c.street = in.street();
        if (in.number() != null) c.number = in.number();
        if (in.photos() != null) c.photos = in.photos();
        if (in.schedules() != null) c.schedules = in.schedules();
        if (in.latitude() != null) {
            c.latitude = in.latitude();
            c.longitude = in.longitude();
        }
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

    /** Baja lógica: conserva las reservas. */
    public void delete(UUID id, AuthUser user) {
        Complex c = access.managed(user, id);
        c.enabled = false;
        c.deletedAt = LocalDateTime.now(clock);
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
        if (in.spaceType() != null) s.spaceType = in.spaceType();
        if (in.price() != null) s.price = in.price();
        if (in.turnMinutes() != null) {
            if (!Schedules.DURATIONS.contains(in.turnMinutes())) throw ApiException.badRequest("La duración debe ser de 60, 90 o 120 minutos");
            s.turnMinutes = in.turnMinutes();
        }
        if (in.status() != null) s.status = in.status();
        if (in.photos() != null) s.photos = in.photos();
    }

    public void deleteSpace(UUID id, AuthUser user) {
        Space s = space(id);
        access.managed(user, s.complex.id);
        s.enabled = false;
    }

}

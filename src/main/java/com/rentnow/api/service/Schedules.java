package com.rentnow.api.service;

import com.rentnow.api.model.Complex;
import com.rentnow.api.model.DaySchedule;
import java.time.*;
import java.util.*;

/** Cálculo de turnos sobre fecha y hora completas, para soportar cierres después de medianoche. */
public final class Schedules {
    public static final Set<Integer> DURATIONS = Set.of(60, 90, 120);

    /** Inicios posibles del día comercial, cada una hora desde la apertura. Vacío si está cerrado. */
    public static List<LocalDateTime> starts(Complex complex, LocalDate date, int durationMinutes) {
        DaySchedule day = complex.schedules == null ? null : complex.schedules.get(date.getDayOfWeek());
        if (day == null || !day.open() || day.from() == null || day.to() == null) return List.of();
        LocalDateTime open = date.atTime(LocalTime.parse(day.from()));
        LocalDateTime close = date.atTime(LocalTime.parse(day.to()));
        if (!close.isAfter(open)) close = close.plusDays(1);
        List<LocalDateTime> starts = new ArrayList<>();
        for (LocalDateTime t = open; !t.plusMinutes(durationMinutes).isAfter(close); t = t.plusHours(1)) starts.add(t);
        return starts;
    }

    /** Día comercial al que pertenece un inicio, o vacío si no es un turno válido. */
    public static Optional<LocalDate> businessDate(Complex complex, LocalDateTime start, int durationMinutes) {
        return java.util.stream.Stream.of(start.toLocalDate(), start.toLocalDate().minusDays(1))
                .filter(d -> starts(complex, d, durationMinutes).contains(start)).findFirst();
    }
}

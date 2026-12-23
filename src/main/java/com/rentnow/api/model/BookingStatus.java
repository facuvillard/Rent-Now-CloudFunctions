package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

public enum BookingStatus {
    CREADA, CONFIRMADA, EN_CURSO, FINALIZADA, CANCELADA, SIN_CONCURRENCIA;

    public boolean canBecome(BookingStatus next) {
        return switch (this) {
            case CREADA -> next == CONFIRMADA || next == CANCELADA;
            case CONFIRMADA -> next == EN_CURSO || next == CANCELADA || next == SIN_CONCURRENCIA;
            case EN_CURSO -> next == FINALIZADA || next == SIN_CONCURRENCIA;
            default -> false;
        };
    }
}

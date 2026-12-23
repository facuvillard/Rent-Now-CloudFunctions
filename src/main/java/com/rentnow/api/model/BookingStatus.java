package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

public enum BookingStatus {
    CONFIRMADA, CANCELADA;

    public boolean canBecome(BookingStatus next) { return this == CONFIRMADA && next == CANCELADA; }
}

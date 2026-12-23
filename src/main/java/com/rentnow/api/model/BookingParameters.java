package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

public record BookingParameters(Integer depositPercent, Integer minHoursBeforeBooking, Integer cancellationHours) {}

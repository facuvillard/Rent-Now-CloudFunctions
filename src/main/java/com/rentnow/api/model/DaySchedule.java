package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

public record DaySchedule(boolean open, String from, String to) {}

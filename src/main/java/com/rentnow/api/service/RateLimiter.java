package com.rentnow.api.service;

import com.rentnow.api.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Límite en memoria: 5 envíos cada 10 minutos por clave (una sola instancia). */
@Component
public class RateLimiter {
    private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();
    private final Clock clock;

    RateLimiter(Clock clock) { this.clock = clock; }

    public void check(String key) {
        Instant now = clock.instant();
        boolean[] allowed = {false};
        hits.compute(key, (k, q) -> {
            Deque<Instant> queue = q == null ? new ArrayDeque<>() : q;
            while (!queue.isEmpty() && queue.peekFirst().isBefore(now.minusSeconds(600))) queue.pollFirst();
            if (queue.size() < 5) {
                queue.add(now);
                allowed[0] = true;
            }
            return queue;
        });
        if (!allowed[0]) throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados envíos. Probá de nuevo en unos minutos.");
    }
}

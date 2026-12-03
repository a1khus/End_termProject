package com.team.solar.lead;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Honeypot check + in-memory sliding-window rate limit per client IP (resets on restart). */
@Component
public class SpamGuard {
    private final int maxSubmissions;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public SpamGuard(@Value("${app.spam.max-submissions:5}") int maxSubmissions,
                     @Value("${app.spam.window-minutes:10}") int windowMinutes) {
        this.maxSubmissions = maxSubmissions;
        this.windowMillis = windowMinutes * 60_000L;
    }

    public boolean isHoneypotTripped(String honeypotValue) {
        return honeypotValue != null && !honeypotValue.isBlank();
    }

    public boolean allow(String clientKey) {
        long now = System.currentTimeMillis();
        if (hits.size() > 10_000) hits.clear(); // crude memory bound
        Deque<Long> q = hits.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > windowMillis) q.pollFirst();
            if (q.size() >= maxSubmissions) return false;
            q.addLast(now);
            return true;
        }
    }
}

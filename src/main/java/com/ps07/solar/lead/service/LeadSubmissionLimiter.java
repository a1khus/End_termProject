package com.ps07.solar.lead.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class LeadSubmissionLimiter {

    private static final int PER_ADDRESS_LIMIT = 20;
    private static final int GLOBAL_LIMIT = 2_000;

    private final Map<String, Integer> requestsByAddress = new HashMap<>();
    private long currentMinute = -1;
    private int total;

    public synchronized boolean allow(String remoteAddress) {
        long minute = Instant.now().getEpochSecond() / 60;
        if (minute != currentMinute) {
            currentMinute = minute;
            requestsByAddress.clear();
            total = 0;
        }

        int requests = requestsByAddress.getOrDefault(remoteAddress, 0);
        if (requests >= PER_ADDRESS_LIMIT || total >= GLOBAL_LIMIT) {
            return false;
        }
        requestsByAddress.put(remoteAddress, requests + 1);
        total++;
        return true;
    }
}

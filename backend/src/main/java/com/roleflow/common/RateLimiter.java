package com.roleflow.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/** Allows a fixed number of requests per client per minute. ConcurrentHashMap makes it safe for many threads. */
public class RateLimiter {

    private record Window(long minute, int count) {
    }

    private static final int CLEANUP_SIZE = 10_000;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int limitPerMinute;
    private final LongSupplier clockMillis;

    public RateLimiter(int limitPerMinute, LongSupplier clockMillis) {
        this.limitPerMinute = limitPerMinute;
        this.clockMillis = clockMillis;
    }

    public boolean allow(String client) {
        long minute = clockMillis.getAsLong() / 60_000;
        if (windows.size() > CLEANUP_SIZE) {
            windows.values().removeIf(w -> w.minute() != minute);
        }
        // merge() is atomic for one key, so two requests at once cannot both take the last place
        Window now = windows.merge(client, new Window(minute, 1), (old, first) ->
                old.minute() == minute ? new Window(minute, old.count() + 1) : first);
        return now.count() <= limitPerMinute;
    }
}

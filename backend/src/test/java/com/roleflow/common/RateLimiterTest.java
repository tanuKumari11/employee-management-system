package com.roleflow.common;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class RateLimiterTest {

    private final AtomicLong clock = new AtomicLong();
    private final RateLimiter limiter = new RateLimiter(2, clock::get);

    @Test
    void blocksAfterTheLimitAndResetsNextMinute() {
        assertTrue(limiter.allow("a"));
        assertTrue(limiter.allow("a"));
        assertFalse(limiter.allow("a"));
        assertTrue(limiter.allow("b"), "other clients are not affected");
        clock.set(60_000);
        assertTrue(limiter.allow("a"));
    }

    @Test
    void neverAllowsExtraRequestsFromManyThreads() {
        AtomicInteger allowed = new AtomicInteger();
        IntStream.range(0, 1_000).parallel().forEach(i -> {
            if (limiter.allow("a")) {
                allowed.incrementAndGet();
            }
        });
        assertEquals(2, allowed.get());
    }
}

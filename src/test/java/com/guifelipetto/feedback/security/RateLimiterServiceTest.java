package com.guifelipetto.feedback.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterServiceTest {

    @Test
    void allowsRequestsUpToLimitAndBlocksExcessWithinWindow() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T12:00:00Z"));
        RateLimiterService limiter = new RateLimiterService(2, 60, clock);

        assertThat(limiter.tryConsume("10.0.0.1")).isTrue();
        assertThat(limiter.tryConsume("10.0.0.1")).isTrue();
        assertThat(limiter.tryConsume("10.0.0.1")).isFalse();
        assertThat(limiter.tryConsume("10.0.0.2")).isTrue();
    }

    @Test
    void allowsRequestsAgainAfterWindowExpires() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T12:00:00Z"));
        RateLimiterService limiter = new RateLimiterService(1, 30, clock);

        assertThat(limiter.tryConsume("10.0.0.1")).isTrue();
        assertThat(limiter.tryConsume("10.0.0.1")).isFalse();

        clock.advance(Duration.ofSeconds(31));

        assertThat(limiter.tryConsume("10.0.0.1")).isTrue();
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant initial) {
            this.current = initial;
        }

        void advance(Duration duration) {
            this.current = this.current.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}

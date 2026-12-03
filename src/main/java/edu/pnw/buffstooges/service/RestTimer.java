package edu.pnw.buffstooges.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Clock-independent countdown state for the workout rest timer. */
public final class RestTimer {
    public static final int DEFAULT_DURATION_SECONDS = 90;

    private Instant deadline;

    public void start(Instant now, int durationSeconds) {
        Objects.requireNonNull(now, "now");
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Rest duration must be a whole number greater than zero.");
        }
        deadline = now.plusSeconds(durationSeconds);
    }

    public void startDefault(Instant now) {
        start(now, DEFAULT_DURATION_SECONDS);
    }

    /** Returns true exactly once when the countdown reaches or passes zero. */
    public boolean poll(Instant now) {
        Objects.requireNonNull(now, "now");
        if (deadline == null || now.isBefore(deadline)) return false;
        deadline = null;
        return true;
    }

    public long remainingSeconds(Instant now) {
        Objects.requireNonNull(now, "now");
        if (deadline == null) return 0;
        Duration remaining = Duration.between(now, deadline);
        if (remaining.isNegative() || remaining.isZero()) return 0;
        return remaining.getSeconds() + (remaining.getNano() == 0 ? 0 : 1);
    }

    public boolean isRunning() {
        return deadline != null;
    }

    public void reset() {
        deadline = null;
    }
}

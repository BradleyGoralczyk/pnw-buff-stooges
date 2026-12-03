package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Reminder cadence anchored to a workout's start time, independent of JavaFX and wall-clock access. */
public final class HydrationReminderSchedule {
    public static final int DEFAULT_INTERVAL_MINUTES = Profile.DEFAULT_HYDRATION_REMINDER_INTERVAL_MINUTES;

    private UUID sessionId;
    private long intervalSeconds;
    private Instant nextReminderAt;

    public void start(UUID sessionId, Instant sessionStart, int intervalMinutes, Instant now) {
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(sessionStart, "sessionStart");
        Objects.requireNonNull(now, "now");
        if (intervalMinutes <= 0) {
            throw new IllegalArgumentException("Hydration reminder interval must be greater than zero.");
        }

        this.sessionId = sessionId;
        this.intervalSeconds = intervalMinutes * 60L;
        this.nextReminderAt = sessionStart.plusSeconds(intervalSeconds);
        while (!nextReminderAt.isAfter(now)) nextReminderAt = nextReminderAt.plusSeconds(intervalSeconds);
    }

    /** Returns one reminder for a due poll and advances past missed intervals without bursting. */
    public boolean poll(UUID activeSessionId, Instant now) {
        Objects.requireNonNull(now, "now");
        if (sessionId == null || !sessionId.equals(activeSessionId)
                || nextReminderAt == null || now.isBefore(nextReminderAt)) {
            return false;
        }
        do {
            nextReminderAt = nextReminderAt.plusSeconds(intervalSeconds);
        } while (!nextReminderAt.isAfter(now));
        return true;
    }

    public void stop() {
        sessionId = null;
        intervalSeconds = 0;
        nextReminderAt = null;
    }
}

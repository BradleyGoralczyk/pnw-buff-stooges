package edu.pnw.buffstooges.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HydrationReminderScheduleTest {
    private static final Instant START = Instant.parse("2026-12-02T12:00:00Z");
    private static final UUID SESSION = UUID.fromString("5eac66a3-783f-42fc-bb48-daa8447d3cb4");

    @Test
    void configuredIntervalStartsFromWorkoutStartAndRepeatsOnCadence() {
        HydrationReminderSchedule schedule = new HydrationReminderSchedule();
        schedule.start(SESSION, START, 3, START);

        assertFalse(schedule.poll(SESSION, START.plusSeconds(179)));
        assertTrue(schedule.poll(SESSION, START.plusSeconds(180)));
        assertFalse(schedule.poll(SESSION, START.plusSeconds(180)));
        assertFalse(schedule.poll(SESSION, START.plusSeconds(359)));
        assertTrue(schedule.poll(SESSION, START.plusSeconds(360)));
    }

    @Test
    void latePollDoesNotEmitBurstAndSchedulesNextFutureInterval() {
        HydrationReminderSchedule schedule = new HydrationReminderSchedule();
        schedule.start(SESSION, START, 2, START.plusSeconds(7 * 60L));

        assertFalse(schedule.poll(SESSION, START.plusSeconds(7 * 60L + 59)));
        assertTrue(schedule.poll(SESSION, START.plusSeconds(9 * 60L)));
        assertFalse(schedule.poll(SESSION, START.plusSeconds(9 * 60L)));
        assertTrue(schedule.poll(SESSION, START.plusSeconds(10 * 60L)));
    }

    @Test
    void onlyTheScheduledActiveSessionCanReceiveReminders() {
        HydrationReminderSchedule schedule = new HydrationReminderSchedule();
        UUID otherSession = UUID.randomUUID();
        schedule.start(SESSION, START, 1, START);

        assertFalse(schedule.poll(otherSession, START.plusSeconds(60)));
        assertFalse(schedule.poll(null, START.plusSeconds(60)));
        assertTrue(schedule.poll(SESSION, START.plusSeconds(60)));

        schedule.stop();
        assertFalse(schedule.poll(SESSION, START.plusSeconds(120)));
    }

    @Test
    void twentyMinutesIsTheDefaultAndNonpositiveIntervalsAreRejected() {
        assertEquals(20, HydrationReminderSchedule.DEFAULT_INTERVAL_MINUTES);
        HydrationReminderSchedule schedule = new HydrationReminderSchedule();
        assertThrows(IllegalArgumentException.class, () -> schedule.start(SESSION, START, 0, START));
        assertThrows(IllegalArgumentException.class, () -> schedule.start(SESSION, START, -1, START));
    }
}

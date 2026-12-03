package edu.pnw.buffstooges.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestTimerTest {
    private static final Instant START = Instant.parse("2026-12-02T12:00:00Z");

    @Test
    void defaultDurationExpiresAtNinetySecondsAndOnlyOnce() {
        RestTimer timer = new RestTimer();

        timer.startDefault(START);

        assertEquals(90, timer.remainingSeconds(START));
        assertEquals(1, timer.remainingSeconds(START.plusSeconds(89)));
        assertFalse(timer.poll(START.plusSeconds(89)));
        assertTrue(timer.poll(START.plusSeconds(90)));
        assertFalse(timer.isRunning());
        assertFalse(timer.poll(START.plusSeconds(91)));
    }

    @Test
    void adjustedDurationUsesItsOwnDeadlineAndResetCancelsIt() {
        RestTimer timer = new RestTimer();
        timer.start(START, 12);

        assertEquals(12, timer.remainingSeconds(START));
        assertFalse(timer.poll(START.plusSeconds(11)));
        assertTrue(timer.poll(START.plusSeconds(12)));

        timer.start(START, 12);
        timer.reset();
        assertFalse(timer.isRunning());
        assertFalse(timer.poll(START.plusSeconds(12)));
    }

    @Test
    void rejectsNonpositiveDurations() {
        RestTimer timer = new RestTimer();
        assertThrows(IllegalArgumentException.class, () -> timer.start(START, 0));
        assertThrows(IllegalArgumentException.class, () -> timer.start(START, -1));
    }
}

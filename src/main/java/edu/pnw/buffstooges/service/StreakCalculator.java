package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Calculates consecutive Monday-Sunday workout weeks for a profile. */
public class StreakCalculator {
    public int calculate(Profile profile, LocalDate today) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(today, "today");

        Set<LocalDate> workoutDates = new HashSet<>();
        for (WorkoutSession session : profile.getWorkoutSessions()) {
            if (session.getDate() == null) continue;
            try {
                workoutDates.add(LocalDate.parse(session.getDate()));
            } catch (RuntimeException ignored) {
                // Ignore malformed legacy/session dates; valid records remain countable.
            }
        }
        if (workoutDates.isEmpty()) return 0;

        int streak = 0;
        LocalDate weekStart = today.with(java.time.DayOfWeek.MONDAY);
        while (hasWorkoutInWeek(workoutDates, weekStart)) {
            streak++;
            weekStart = weekStart.minusWeeks(1);
        }
        return streak;
    }

    private static boolean hasWorkoutInWeek(Set<LocalDate> workoutDates, LocalDate weekStart) {
        for (int day = 0; day < 7; day++) {
            if (workoutDates.contains(weekStart.plusDays(day))) return true;
        }
        return false;
    }
}

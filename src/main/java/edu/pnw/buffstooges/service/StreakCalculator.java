package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;

import java.time.LocalDate;
import java.util.Objects;
import java.util.TreeSet;

/** Calculates consecutive workout days, allowing one rest day between workouts. */
public class StreakCalculator {
    public int calculate(Profile profile, LocalDate today) {
        return calculateState(profile, today).days();
    }

    public StreakState calculateState(Profile profile, LocalDate today) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(today, "today");

        TreeSet<LocalDate> dates = new TreeSet<>();
        for (WorkoutSession session : profile.getWorkoutSessions()) {
            if (session.getDate() == null) continue;
            try {
                LocalDate date = LocalDate.parse(session.getDate());
                if (!date.isAfter(today)) dates.add(date);
            } catch (RuntimeException ignored) {
                // Ignore malformed legacy/session dates; valid records remain countable.
            }
        }
        if (dates.isEmpty()) return new StreakState(0, false);

        LocalDate mostRecent = dates.last();
        if (mostRecent.isBefore(today.minusDays(1))) return new StreakState(0, true);

        int streakDays = 1;
        LocalDate previous = mostRecent;
        for (LocalDate date : dates.descendingSet()) {
            if (date.equals(mostRecent)) continue;
            if (java.time.temporal.ChronoUnit.DAYS.between(date, previous) > 2) break;
            streakDays++;
            previous = date;
        }
        return new StreakState(streakDays, false);
    }

    public record StreakState(int days, boolean lost) { }
}

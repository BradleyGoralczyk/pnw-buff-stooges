package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Recommends a daily protein range from body weight and recent workout frequency. */
public final class ProteinRangeCalculator {
    private ProteinRangeCalculator() {
    }

    public static Result calculate(double weightKilograms, int weeklyTrainingSessions) {
        if (!Double.isFinite(weightKilograms) || weightKilograms <= 0) {
            throw new IllegalArgumentException("Weight must be a positive finite number.");
        }
        if (weeklyTrainingSessions < 0) {
            throw new IllegalArgumentException("Weekly training sessions must be zero or greater.");
        }

        double lowerFactor;
        double upperFactor;
        String activityBand;
        if (weeklyTrainingSessions <= 3) {
            lowerFactor = 1.2;
            upperFactor = 1.4;
            activityBand = "0-3 workouts/week";
        } else if (weeklyTrainingSessions <= 5) {
            lowerFactor = 1.4;
            upperFactor = 1.6;
            activityBand = "4-5 workouts/week";
        } else {
            lowerFactor = 1.6;
            upperFactor = 1.7;
            activityBand = "6+ workouts/week";
        }

        int lowerGrams = (int) Math.round(weightKilograms * lowerFactor);
        int upperGrams = (int) Math.round(weightKilograms * upperFactor);
        return new Result(lowerGrams, upperGrams, activityBand);
    }

    public static Result calculateImperial(double weightPounds, int weeklyTrainingSessions) {
        if (!Double.isFinite(weightPounds) || weightPounds <= 0) {
            throw new IllegalArgumentException("Weight must be a positive finite number.");
        }
        return calculate(weightPounds / 2.2046226218, weeklyTrainingSessions);
    }

    public static Result calculateForProfile(Profile profile, LocalDate date) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(date, "date");

        Set<LocalDate> workoutDays = new HashSet<>();
        LocalDate start = date.minusDays(6);
        for (WorkoutSession session : profile.getWorkoutSessions()) {
            if (session.getDate() == null) continue;
            try {
                LocalDate workoutDate = LocalDate.parse(session.getDate());
                if (!workoutDate.isBefore(start) && !workoutDate.isAfter(date)) {
                    workoutDays.add(workoutDate);
                }
            } catch (RuntimeException ignored) {
                // Malformed legacy session dates do not contribute to protein guidance.
            }
        }
        return calculate(profile.getWeightKilograms(), workoutDays.size());
    }

    public static WarningState classifyIntake(BigDecimal intake, Result recommendation) {
        Objects.requireNonNull(intake, "intake");
        Objects.requireNonNull(recommendation, "recommendation");
        if (intake.compareTo(BigDecimal.valueOf(recommendation.lowerGrams())) < 0) {
            return WarningState.BELOW;
        }
        if (intake.compareTo(BigDecimal.valueOf(recommendation.upperGrams())) > 0) {
            return WarningState.ABOVE;
        }
        return WarningState.WITHIN;
    }

    public static String warningMessage(WarningState warning, Result recommendation) {
        Objects.requireNonNull(warning, "warning");
        Objects.requireNonNull(recommendation, "recommendation");
        return switch (warning) {
            case BELOW -> String.format(Locale.ROOT,
                    "Protein warning: today's intake is below the recommended %d-%d g/day.",
                    recommendation.lowerGrams(), recommendation.upperGrams());
            case ABOVE -> String.format(Locale.ROOT,
                    "Protein warning: today's intake is above the recommended %d-%d g/day.",
                    recommendation.lowerGrams(), recommendation.upperGrams());
            case WITHIN -> "";
        };
    }

    public enum WarningState {
        ABOVE,
        BELOW,
        WITHIN
    }

    public record Result(int lowerGrams, int upperGrams, String activityBand) {
        public String formatted() {
            return String.format(Locale.ROOT,
                    "Recommended protein: %d-%d g/day (%s)",
                    lowerGrams, upperGrams, activityBand);
        }
    }
}

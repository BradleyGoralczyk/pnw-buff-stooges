package edu.pnw.buffstooges.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Aggregated dashboard values for one profile and date. */
public record DashboardSnapshot(
        LocalDate date,
        BigDecimal carbohydrates,
        BigDecimal protein,
        BigDecimal fat,
        BigDecimal calories,
        BigDecimal lowerCalorieTarget,
        BigDecimal upperCalorieTarget,
        CalorieTargetService.WarningState calorieWarning,
        int workoutStreak,
        boolean streakLost,
        boolean newUser,
        ProteinRangeCalculator.Result proteinRange,
        ProteinRangeCalculator.WarningState proteinWarning) {
}

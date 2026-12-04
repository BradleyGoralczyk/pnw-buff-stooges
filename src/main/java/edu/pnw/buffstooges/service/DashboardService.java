package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.Profile;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** JavaFX-independent dashboard aggregation for today's foods and workout streak. */
public class DashboardService {
    private final CalorieTargetService calorieTargetService;
    private final StreakCalculator streakCalculator;
    private final Clock clock;

    public DashboardService(CalorieTargetService calorieTargetService) {
        this(calorieTargetService, Clock.systemDefaultZone());
    }

    public DashboardService(CalorieTargetService calorieTargetService, Clock clock) {
        this.calorieTargetService = Objects.requireNonNull(calorieTargetService, "calorieTargetService");
        this.streakCalculator = new StreakCalculator();
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public DashboardSnapshot getDashboard(Profile profile) {
        return getDashboard(profile, LocalDate.now(clock));
    }

    public DashboardSnapshot getDashboard(Profile profile, LocalDate date) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(date, "date");

        BigDecimal carbohydrates = BigDecimal.ZERO;
        BigDecimal protein = BigDecimal.ZERO;
        BigDecimal fat = BigDecimal.ZERO;
        BigDecimal calories = BigDecimal.ZERO;
        for (FoodEntry entry : profile.getFoodEntries()) {
            if (entry.date().equals(date)) {
                carbohydrates = carbohydrates.add(entry.carbohydrates());
                protein = protein.add(entry.protein());
                fat = fat.add(entry.fat());
                calories = calories.add(entry.calories());
            }
        }

        BigDecimal lowerTarget = profile.getLowerCalorieTarget();
        BigDecimal upperTarget = profile.getUpperCalorieTarget();
        CalorieTargetService.WarningState warning =
                calorieTargetService.classify(lowerTarget, upperTarget, calories);
        StreakCalculator.StreakState streak = streakCalculator.calculateState(profile, date);
        boolean newUser = profile.getWorkoutSessions().isEmpty();
        ProteinRangeCalculator.Result proteinRange =
                ProteinRangeCalculator.calculateForProfile(profile, date);
        ProteinRangeCalculator.WarningState proteinWarning =
                ProteinRangeCalculator.classifyIntake(protein, proteinRange);
        return new DashboardSnapshot(date, carbohydrates, protein, fat, calories,
                lowerTarget, upperTarget,
                warning, streak.days(), streak.lost(), newUser, proteinRange, proteinWarning);
    }
}

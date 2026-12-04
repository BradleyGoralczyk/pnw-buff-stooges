package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DashboardServiceTest {
    @TempDir Path directory;
    private ProfileStore store;
    private CalorieTargetService calorieTargetService;
    private DashboardService dashboardService;
    private Profile profile;

    @BeforeEach
    void setUp() throws IOException {
        store = new ProfileStore(directory);
        calorieTargetService = new CalorieTargetService(store);
        dashboardService = new DashboardService(calorieTargetService,
                Clock.fixed(Instant.parse("2026-12-02T12:00:00Z"), ZoneOffset.UTC));
        profile = new Profile(UUID.randomUUID(), "Avery", Profile.Sex.FEMALE, 170, 65,
                Profile.UnitPreference.METRIC);
        store.save(profile);
    }

    @Test
    void aggregatesTodayMacrosCaloriesWarningAndNewUserState() {
        LocalDate today = LocalDate.of(2026, 12, 2);
        profile.getFoodEntries().add(new FoodEntry(UUID.randomUUID(), today, "Breakfast",
                new BigDecimal("600"), new BigDecimal("80"), new BigDecimal("40"), new BigDecimal("20")));
        profile.getFoodEntries().add(new FoodEntry(UUID.randomUUID(), today, "Lunch",
                new BigDecimal("900"), new BigDecimal("120"), new BigDecimal("60"), new BigDecimal("30")));
        profile.getFoodEntries().add(new FoodEntry(UUID.randomUUID(), today.minusDays(1), "Yesterday",
                new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("500")));
        profile.setLowerCalorieTarget(new BigDecimal("2000"));
        profile.setUpperCalorieTarget(new BigDecimal("2400"));

        DashboardSnapshot snapshot = dashboardService.getDashboard(profile);

        assertEquals(today, snapshot.date());
        assertEquals(new BigDecimal("200"), snapshot.carbohydrates());
        assertEquals(new BigDecimal("100"), snapshot.protein());
        assertEquals(new BigDecimal("50"), snapshot.fat());
        assertEquals(new BigDecimal("1500"), snapshot.calories());
        assertEquals(new BigDecimal("2000"), snapshot.lowerCalorieTarget());
        assertEquals(new BigDecimal("2400"), snapshot.upperCalorieTarget());
        assertEquals(CalorieTargetService.WarningState.UNDER, snapshot.calorieWarning());
        assertEquals(0, snapshot.workoutStreak());
        assertTrue(snapshot.newUser());
        assertEquals(78, snapshot.proteinRange().lowerGrams());
        assertEquals(91, snapshot.proteinRange().upperGrams());
        assertEquals(ProteinRangeCalculator.WarningState.ABOVE, snapshot.proteinWarning());
    }

    @Test
    void dashboardShowsActiveCalorieWarningAndDailyStreak() {
        LocalDate today = LocalDate.of(2026, 12, 2);
        profile.setLowerCalorieTarget(new BigDecimal("1800"));
        profile.setUpperCalorieTarget(new BigDecimal("2200"));
        profile.getFoodEntries().add(new FoodEntry(UUID.randomUUID(), today, "Dinner",
                new BigDecimal("2641"), new BigDecimal("10"), new BigDecimal("20"), new BigDecimal("30")));
        profile.getWorkoutSessions().add(session(today));
        profile.getWorkoutSessions().add(session(today.minusDays(2)));
        profile.getWorkoutSessions().add(session(today.minusDays(4)));
        profile.getWorkoutSessions().add(session(today.minusDays(8)));

        DashboardSnapshot snapshot = dashboardService.getDashboard(profile);

        assertEquals(CalorieTargetService.WarningState.OVER, snapshot.calorieWarning());
        assertEquals(ProteinRangeCalculator.WarningState.BELOW, snapshot.proteinWarning());
        assertEquals(3, snapshot.workoutStreak());
        assertFalse(snapshot.streakLost());
        assertFalse(snapshot.newUser());
    }

    @Test
    void streakAllowsSingleRestDayAndResetsAfterTwoDaysOff() {
        LocalDate today = LocalDate.of(2026, 12, 2);
        assertEquals(0, new StreakCalculator().calculate(profile, today));

        profile.getWorkoutSessions().add(session(today));
        profile.getWorkoutSessions().add(session(today.minusDays(2)));
        profile.getWorkoutSessions().add(session(today.minusDays(4)));

        StreakCalculator calculator = new StreakCalculator();
        assertEquals(3, calculator.calculate(profile, today));

        profile.getWorkoutSessions().clear();
        profile.getWorkoutSessions().add(session(today.minusDays(2)));
        assertEquals(0, calculator.calculate(profile, today));
        assertTrue(calculator.calculateState(profile, today).lost());
    }

    private static WorkoutSession session(LocalDate date) {
        WorkoutSession session = new WorkoutSession(UUID.randomUUID(),
                WorkoutSession.SessionType.MIXED, date.toString(), "2026-12-02T12:00:00Z");
        session.setEndTime("2026-12-02T13:00:00Z");
        return session;
    }
}

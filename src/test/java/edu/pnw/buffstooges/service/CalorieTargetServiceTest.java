package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CalorieTargetServiceTest {
    @TempDir Path directory;
    private ProfileStore store;
    private CalorieTargetService service;
    private Profile profile;

    @BeforeEach
    void setUp() throws IOException {
        store = new ProfileStore(directory);
        service = new CalorieTargetService(store);
        profile = new Profile(UUID.randomUUID(), "Avery", Profile.Sex.FEMALE, 170, 65,
                Profile.UnitPreference.METRIC);
        store.save(profile);
    }

    @Test
    void warnsOnlyStrictlyOutsideTwentyPercentAndZeroTargetIsUnset() {
        BigDecimal target = new BigDecimal("2000");
        assertEquals(CalorieTargetService.WarningState.WITHIN,
                service.classify(BigDecimal.ZERO, new BigDecimal("5000")));
        assertEquals(CalorieTargetService.WarningState.WITHIN, service.classify(target, new BigDecimal("1600")));
        assertEquals(CalorieTargetService.WarningState.WITHIN, service.classify(target, new BigDecimal("2400")));
        assertEquals(CalorieTargetService.WarningState.UNDER, service.classify(target, new BigDecimal("1599.99")));
        assertEquals(CalorieTargetService.WarningState.OVER, service.classify(target, new BigDecimal("2400.01")));
        assertEquals("Calorie warning: today's total is below 80% of your daily target.",
                service.warningMessage(target, new BigDecimal("1599.99")));
        assertEquals("Calorie warning: today's total is above 120% of your daily target.",
                service.warningMessage(target, new BigDecimal("2400.01")));
        assertEquals("", service.warningMessage(BigDecimal.ZERO, new BigDecimal("5000")));
    }

    @Test
    void persistsTargetAndFoodServiceChangesContinueToPersistIt() throws IOException {
        service.setTarget(profile, new BigDecimal("2000"));
        FoodEntryService foods = new FoodEntryService(store);
        foods.addEntry(profile, LocalDate.of(2026, 12, 1), "Meal", new BigDecimal("2401"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

        Profile reloaded = store.loadAll().getFirst();
        assertEquals(new BigDecimal("2000"), reloaded.getDailyCalorieTarget());
        assertEquals(new BigDecimal("2401"), service.totalForDate(reloaded, LocalDate.of(2026, 12, 1)));
        assertEquals(CalorieTargetService.WarningState.OVER,
                service.classify(reloaded.getDailyCalorieTarget(),
                        service.totalForDate(reloaded, LocalDate.of(2026, 12, 1))));
        assertEquals(BigDecimal.ZERO, service.totalForDate(reloaded, LocalDate.of(2026, 12, 2)));
    }

    @Test
    void rejectsNegativeTarget() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.setTarget(profile, new BigDecimal("-1")));
        assertTrue(error.getMessage().contains("Calorie target"));
    }
}

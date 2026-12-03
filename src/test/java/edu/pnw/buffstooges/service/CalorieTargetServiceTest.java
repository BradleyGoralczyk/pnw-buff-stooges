package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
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
    void warnsOnlyStrictlyOutsideEachEnabledBoundary() {
        BigDecimal lower = new BigDecimal("1800");
        BigDecimal upper = new BigDecimal("2200");
        assertEquals(CalorieTargetService.WarningState.WITHIN,
                service.classify(lower, upper, new BigDecimal("1440")));
        assertEquals(CalorieTargetService.WarningState.WITHIN,
                service.classify(lower, upper, new BigDecimal("2640")));
        assertEquals(CalorieTargetService.WarningState.UNDER,
                service.classify(lower, upper, new BigDecimal("1439.99")));
        assertEquals(CalorieTargetService.WarningState.OVER,
                service.classify(lower, upper, new BigDecimal("2640.01")));
    }

    @Test
    void disabledBoundSuppressesOnlyItsOwnWarning() {
        BigDecimal lower = new BigDecimal("1800");
        BigDecimal upper = new BigDecimal("2200");

        assertEquals(CalorieTargetService.WarningState.WITHIN,
                service.classify(BigDecimal.ZERO, upper, BigDecimal.ZERO));
        assertEquals(CalorieTargetService.WarningState.OVER,
                service.classify(BigDecimal.ZERO, upper, new BigDecimal("2640.01")));
        assertEquals(CalorieTargetService.WarningState.UNDER,
                service.classify(lower, BigDecimal.ZERO, new BigDecimal("1439.99")));
        assertEquals(CalorieTargetService.WarningState.WITHIN,
                service.classify(lower, BigDecimal.ZERO, new BigDecimal("5000")));
        assertEquals(CalorieTargetService.WarningState.WITHIN,
                service.classify(BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("5000")));
    }

    @Test
    void persistsBothTargetsAndFoodChangesContinueToPersistThem() throws IOException {
        BigDecimal lower = new BigDecimal("1800");
        BigDecimal upper = new BigDecimal("2200");
        service.setTargets(profile, lower, upper);
        FoodEntryService foods = new FoodEntryService(store);
        foods.addEntry(profile, LocalDate.of(2026, 12, 1), "Meal", new BigDecimal("2641"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

        Profile reloaded = store.loadAll().getFirst();
        assertEquals(lower, reloaded.getLowerCalorieTarget());
        assertEquals(upper, reloaded.getUpperCalorieTarget());
        String json = Files.readString(directory.resolve(profile.getId() + ".json"));
        assertTrue(json.contains("\"lowerCalorieTarget\""));
        assertTrue(json.contains("\"upperCalorieTarget\""));
        assertFalse(json.contains("\"dailyCalorieTarget\""));
        assertEquals(new BigDecimal("2641"), service.totalForDate(reloaded, LocalDate.of(2026, 12, 1)));
        assertEquals(CalorieTargetService.WarningState.OVER,
                service.classify(reloaded.getLowerCalorieTarget(), reloaded.getUpperCalorieTarget(),
                        service.totalForDate(reloaded, LocalDate.of(2026, 12, 1))));
        assertEquals(BigDecimal.ZERO, service.totalForDate(reloaded, LocalDate.of(2026, 12, 2)));
    }

    @Test
    void rejectsNegativeBoundsWithFieldSpecificMessages() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.setTargets(profile, new BigDecimal("-1"), new BigDecimal("2200")));
        assertEquals("Lower calorie target cannot be negative and is required.", error.getMessage());

        error = assertThrows(IllegalArgumentException.class,
                () -> service.setTargets(profile, new BigDecimal("1800"), new BigDecimal("-1")));
        assertEquals("Upper calorie target cannot be negative and is required.", error.getMessage());
    }

    @Test
    void rejectsAnInvertedEnabledRange() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.setTargets(profile, new BigDecimal("2400"), new BigDecimal("2200")));
        assertEquals("Lower calorie target must not exceed the upper target.", error.getMessage());
    }
}

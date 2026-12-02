package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FoodEntryServiceTest {
    @TempDir
    Path temporaryDirectory;

    private ProfileStore store;
    private FoodEntryService service;
    private Profile profile;

    @BeforeEach
    void setUp() throws IOException {
        store = new ProfileStore(temporaryDirectory);
        service = new FoodEntryService(store);
        profile = new Profile(UUID.randomUUID(), "Avery", Profile.Sex.FEMALE, 170, 65,
                Profile.UnitPreference.METRIC);
        store.save(profile);
    }

    @Test
    void createsMultipleEntriesForSameDayAndPersistsExactValues() throws IOException {
        LocalDate date = LocalDate.of(2026, 12, 1);
        FoodEntry first = service.addEntry(profile, date, "  Oats  ", decimal("325.25"), decimal("54.10"),
                decimal("12.00"), decimal("6.5"));
        FoodEntry second = service.addEntry(profile, date, "Eggs", decimal("144"), decimal("0"),
                decimal("12.6"), decimal("9.5"));

        Profile reloaded = store.loadAll().getFirst();
        assertEquals(2, reloaded.getFoodEntries().size());
        FoodEntry reloadedFirst = reloaded.getFoodEntries().get(0);
        assertEquals(first.id(), reloadedFirst.id());
        assertEquals(first.date(), reloadedFirst.date());
        assertEquals(first.name(), reloadedFirst.name());
        assertEquals(0, first.calories().compareTo(reloadedFirst.calories()));
        assertEquals(0, first.carbohydrates().compareTo(reloadedFirst.carbohydrates()));
        assertEquals(0, first.protein().compareTo(reloadedFirst.protein()));
        assertEquals(0, first.fat().compareTo(reloadedFirst.fat()));
        assertEquals("Oats", first.name());
        assertEquals("325.25", first.calories().toPlainString());
        assertEquals("54.10", first.carbohydrates().toPlainString());
    }

    @Test
    void editsAndDeletesOnlyTheSelectedEntry() throws IOException {
        FoodEntry first = service.addEntry(profile, LocalDate.of(2026, 12, 1), "Lunch", decimal("500"),
                decimal("60"), decimal("30"), decimal("10"));
        FoodEntry second = service.addEntry(profile, LocalDate.of(2026, 12, 1), "Snack", decimal("100"),
                decimal("12"), decimal("3"), decimal("2"));

        FoodEntry updated = service.updateEntry(profile, first.id(), LocalDate.of(2026, 11, 30), "Dinner",
                decimal("650.5"), decimal("70"), decimal("40"), decimal("15"));
        service.deleteEntry(profile, second.id());

        assertEquals(List.of(updated), store.loadAll().getFirst().getFoodEntries());
        assertEquals(first.id(), updated.id());
        assertEquals(LocalDate.of(2026, 11, 30), updated.date());
    }

    @Test
    void acceptsZeroValuesAndSortsEntriesChronologically() throws IOException {
        FoodEntry later = service.addEntry(profile, LocalDate.of(2026, 12, 2), "Later", decimal("0"),
                decimal("0"), decimal("0"), decimal("0"));
        FoodEntry earlier = service.addEntry(profile, LocalDate.of(2026, 11, 30), "Earlier", decimal("0"),
                decimal("0"), decimal("0"), decimal("0"));

        assertEquals(List.of(earlier, later), service.listEntries(profile));
    }

    @ParameterizedTest
    @MethodSource("negativeNutrients")
    void rejectsNegativeNutrientsWithFieldNamedError(String field, BigDecimal calories, BigDecimal carbs,
                                                      BigDecimal protein, BigDecimal fat) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.addEntry(profile, LocalDate.now(), "Food", calories, carbs, protein, fat));
        org.junit.jupiter.api.Assertions.assertTrue(error.getMessage().contains(field));
        assertEquals(0, profile.getFoodEntries().size());
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> negativeNutrients() {
        BigDecimal zero = decimal("0");
        BigDecimal negative = decimal("-0.1");
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of("Calories", negative, zero, zero, zero),
                org.junit.jupiter.params.provider.Arguments.of("Carbohydrates", zero, negative, zero, zero),
                org.junit.jupiter.params.provider.Arguments.of("Protein", zero, zero, negative, zero),
                org.junit.jupiter.params.provider.Arguments.of("Fat", zero, zero, zero, negative));
    }

    private static BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }
}

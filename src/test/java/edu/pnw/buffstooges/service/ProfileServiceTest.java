package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.NotificationPreference;
import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileServiceTest {
    @TempDir
    Path temporaryDirectory;

    private ProfileService service;
    private ProfileStore store;

    @BeforeEach
    void setUp() {
        store = new ProfileStore(temporaryDirectory);
        service = new ProfileService(store);
    }

    @Test
    void createPersistsCanonicalMetricMeasurementsEvenWithImperialPreference() throws IOException {
        Profile created = service.createProfile("  Jordan  ", Profile.Sex.FEMALE, 177.8, 81.6466,
                Profile.UnitPreference.IMPERIAL);

        Profile loaded = service.selectProfile(created.getId()).orElseThrow();
        assertEquals("Jordan", loaded.getName());
        assertEquals(Profile.Sex.FEMALE, loaded.getSex());
        assertEquals(177.8, loaded.getHeightCentimeters());
        assertEquals(81.6466, loaded.getWeightKilograms());
        assertEquals(Profile.UnitPreference.IMPERIAL, loaded.getPreferredUnits());
        assertEquals(Profile.CURRENT_STORAGE_VERSION, loaded.getDataVersion());
        assertEquals(70, ProfileService.convertHeight(loaded.getHeightCentimeters(),
                Profile.UnitPreference.METRIC, loaded.getPreferredUnits()), 0.1);
        assertTrue(Files.exists(temporaryDirectory.resolve(created.getId() + ".json")));
    }

    @Test
    void profileDefaultsAndPersistsHydrationSettingsAcrossEdits() throws IOException {
        Profile created = service.createProfile("Morgan", Profile.Sex.FEMALE, 165, 60,
                Profile.UnitPreference.METRIC);
        assertEquals(NotificationPreference.DESKTOP, created.getNotificationPreference());
        assertEquals(20, created.getHydrationReminderIntervalMinutes());

        created.setNotificationPreference(NotificationPreference.IN_APP);
        created.setHydrationReminderIntervalMinutes(3);
        store.save(created);
        Profile edited = service.updateProfile(created.getId(), "Morgan Lee", Profile.Sex.FEMALE,
                165, 60, Profile.UnitPreference.METRIC);
        Profile reloaded = service.selectProfile(created.getId()).orElseThrow();

        assertEquals(NotificationPreference.IN_APP, edited.getNotificationPreference());
        assertEquals(3, edited.getHydrationReminderIntervalMinutes());
        assertEquals(NotificationPreference.IN_APP, reloaded.getNotificationPreference());
        assertEquals(3, reloaded.getHydrationReminderIntervalMinutes());
        assertEquals(Profile.CURRENT_STORAGE_VERSION, reloaded.getDataVersion());
    }

    @Test
    void calorieTargetRangePersistsAndSurvivesProfileEdits() throws IOException {
        BigDecimal lower = new BigDecimal("1800");
        BigDecimal upper = new BigDecimal("2200");
        Profile created = service.createProfile("Taylor", Profile.Sex.FEMALE, 165, 60,
                Profile.UnitPreference.METRIC, lower, upper);

        Profile edited = service.updateProfile(created.getId(), "Taylor Lee", Profile.Sex.FEMALE,
                165, 60, Profile.UnitPreference.METRIC, lower, upper);
        Profile reloaded = service.selectProfile(created.getId()).orElseThrow();

        assertEquals(lower, edited.getLowerCalorieTarget());
        assertEquals(upper, edited.getUpperCalorieTarget());
        assertEquals(lower, reloaded.getLowerCalorieTarget());
        assertEquals(upper, reloaded.getUpperCalorieTarget());
        assertEquals(Profile.CURRENT_STORAGE_VERSION, reloaded.getDataVersion());
    }

    @Test
    void profileRejectsNonpositiveHydrationIntervals() {
        Profile profile = new Profile(UUID.randomUUID(), "Casey", Profile.Sex.MALE,
                180, 80, Profile.UnitPreference.METRIC);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> profile.setHydrationReminderIntervalMinutes(0));
        assertTrue(error.getMessage().contains("Hydration reminder interval"));
        assertThrows(IllegalArgumentException.class,
                () -> profile.setHydrationReminderIntervalMinutes(-1));
    }

    @Test
    void profilesCanBeListedAndSelectedIndependently() throws IOException {
        Profile first = service.createProfile("Alex", Profile.Sex.MALE, 70, 180,
                Profile.UnitPreference.IMPERIAL);
        Profile second = service.createProfile("Sam", Profile.Sex.FEMALE, 170, 65,
                Profile.UnitPreference.METRIC);

        assertEquals(2, service.listProfiles().size());
        assertEquals(first.getId(), service.selectProfile(first.getId()).orElseThrow().getId());
        assertEquals("Sam", service.selectProfile(second.getId()).orElseThrow().getName());
        assertTrue(service.selectProfile(UUID.randomUUID()).isEmpty());
    }

    @Test
    void editChangesFieldsAndPreservesProfileOwnedData() throws IOException {
        Profile created = service.createProfile("Taylor", Profile.Sex.FEMALE, 160, 58,
                Profile.UnitPreference.METRIC);
        created.setWorkoutSessions(List.of(new WorkoutSession()));
        FoodEntry breakfast = new FoodEntry(UUID.randomUUID(), LocalDate.parse("2026-12-01"), "breakfast",
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        created.setFoodEntries(List.of(breakfast));
        store.save(created);

        Profile updated = service.updateProfile(created.getId(), "Taylor R.", Profile.Sex.FEMALE, 161, 59,
                Profile.UnitPreference.METRIC);
        Profile reloaded = service.selectProfile(created.getId()).orElseThrow();

        assertEquals("Taylor R.", reloaded.getName());
        assertEquals(161, reloaded.getHeightCentimeters());
        assertEquals(59, reloaded.getWeightKilograms());
        assertEquals(1, reloaded.getWorkoutSessions().size());
        assertEquals(List.of(breakfast), reloaded.getFoodEntries());
        assertEquals(created.getId(), updated.getId());
    }

    @Test
    void deletingAProfileDeletesOnlyItsOwnedFileAndData() throws IOException {
        Profile toDelete = service.createProfile("Morgan", Profile.Sex.MALE, 72, 190,
                Profile.UnitPreference.IMPERIAL);
        Profile toKeep = service.createProfile("Casey", Profile.Sex.FEMALE, 168, 64,
                Profile.UnitPreference.METRIC);
        toDelete.setWorkoutSessions(List.of(new WorkoutSession()));
        toDelete.setFoodEntries(List.of(new FoodEntry(UUID.randomUUID(), LocalDate.now(), "private food",
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)));
        store.save(toDelete);

        service.deleteProfile(toDelete.getId());

        assertFalse(Files.exists(temporaryDirectory.resolve(toDelete.getId() + ".json")));
        assertTrue(Files.exists(temporaryDirectory.resolve(toKeep.getId() + ".json")));
        assertTrue(service.selectProfile(toDelete.getId()).isEmpty());
        assertEquals(List.of(toKeep.getId()), service.listProfiles().stream().map(Profile::getId).toList());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidHeightAndWeightWithoutPersisting(double invalidValue) throws IOException {
        IllegalArgumentException heightError = assertThrows(IllegalArgumentException.class,
                () -> service.createProfile("Ari", Profile.Sex.MALE, invalidValue, 80,
                        Profile.UnitPreference.METRIC));
        assertTrue(heightError.getMessage().contains("Height"));

        IllegalArgumentException weightError = assertThrows(IllegalArgumentException.class,
                () -> service.createProfile("Ari", Profile.Sex.MALE, 180, invalidValue,
                        Profile.UnitPreference.METRIC));
        assertTrue(weightError.getMessage().contains("Weight"));
        assertTrue(service.listProfiles().isEmpty());
    }

    @Test
    void rejectsMissingNameSexAndUnitPreference() {
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> service.createProfile("  ", Profile.Sex.MALE, 180, 80,
                        Profile.UnitPreference.METRIC)).getMessage().contains("Name"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> service.createProfile("Ari", null, 180, 80,
                        Profile.UnitPreference.METRIC)).getMessage().contains("sex"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> service.createProfile("Ari", Profile.Sex.MALE, 180, 80, null))
                .getMessage().contains("units"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"not a number", "0", "-2", "NaN", "Infinity"})
    void parserRejectsInvalidHeightAndWeightTextWithFieldNames(String text) {
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> ProfileService.parsePositiveMeasurement(text, "Height"))
                .getMessage().contains("Height"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> ProfileService.parsePositiveMeasurement(text, "Weight"))
                .getMessage().contains("Weight"));
    }

    @Test
    void convertingPreferredUnitsPreservesHeightAndWeight() {
        assertEquals(70.9, ProfileService.convertHeight(180, Profile.UnitPreference.METRIC,
                Profile.UnitPreference.IMPERIAL), 0.1);
        assertEquals(180.3, ProfileService.convertHeight(71, Profile.UnitPreference.IMPERIAL,
                Profile.UnitPreference.METRIC), 0.1);
        assertEquals(154.3, ProfileService.convertWeight(70, Profile.UnitPreference.METRIC,
                Profile.UnitPreference.IMPERIAL), 0.1);
        assertEquals(70.0, ProfileService.convertWeight(154.3, Profile.UnitPreference.IMPERIAL,
                Profile.UnitPreference.METRIC), 0.1);
    }

    @Test
    void changingOnlyPreferredUnitsKeepsExactStoredMetricMeasurements() throws IOException {
        double storedHeightCentimeters = 180.12345;
        double storedWeightKilograms = 72.54321;
        double displayedHeightInches = ProfileService.convertHeight(storedHeightCentimeters,
                Profile.UnitPreference.METRIC, Profile.UnitPreference.IMPERIAL);
        double displayedWeightPounds = ProfileService.convertWeight(storedWeightKilograms,
                Profile.UnitPreference.METRIC, Profile.UnitPreference.IMPERIAL);

        assertEquals(storedHeightCentimeters, ProfileService.resolveEditedHeightCentimeters(
                storedHeightCentimeters, displayedHeightInches, Profile.UnitPreference.IMPERIAL, false));
        assertEquals(storedWeightKilograms, ProfileService.resolveEditedWeightKilograms(
                storedWeightKilograms, displayedWeightPounds, Profile.UnitPreference.IMPERIAL, false));
        assertEquals(182.88, ProfileService.resolveEditedHeightCentimeters(storedHeightCentimeters,
                72, Profile.UnitPreference.IMPERIAL, true), 0.0001);
        assertEquals(68.0389, ProfileService.resolveEditedWeightKilograms(storedWeightKilograms,
                150, Profile.UnitPreference.IMPERIAL, true), 0.0001);

        Profile profile = service.createProfile("Riley", Profile.Sex.FEMALE, storedHeightCentimeters,
                storedWeightKilograms, Profile.UnitPreference.METRIC);
        double heightToSave = ProfileService.resolveEditedHeightCentimeters(storedHeightCentimeters,
                displayedHeightInches, Profile.UnitPreference.IMPERIAL, false);
        double weightToSave = ProfileService.resolveEditedWeightKilograms(storedWeightKilograms,
                displayedWeightPounds, Profile.UnitPreference.IMPERIAL, false);
        service.updateProfile(profile.getId(), profile.getName(), profile.getSex(), heightToSave, weightToSave,
                Profile.UnitPreference.IMPERIAL);

        Profile reloaded = service.selectProfile(profile.getId()).orElseThrow();
        assertEquals(storedHeightCentimeters, reloaded.getHeightCentimeters());
        assertEquals(storedWeightKilograms, reloaded.getWeightKilograms());
        assertEquals(Profile.UnitPreference.IMPERIAL, reloaded.getPreferredUnits());
    }

    @Test
    void exportAndImportCreatesSeparateProfileWithOwnedData() throws IOException {
        Profile created = service.createProfile("Jordan", Profile.Sex.MALE, 180, 82,
                Profile.UnitPreference.METRIC);
        Exercise custom = new Exercise("Custom Lunge", "Dumbbells", "Test steps",
                List.of(Exercise.MuscleGroup.UPPER_LEGS));
        created.setCustomExercises(List.of(custom));
        created.setFoodEntries(List.of(new FoodEntry(UUID.randomUUID(), LocalDate.parse("2026-12-03"),
                "Lunch", new BigDecimal("600"), new BigDecimal("70"), new BigDecimal("40"),
                new BigDecimal("20"))));
        store.save(created);

        Path exportDirectory = Files.createDirectory(temporaryDirectory.resolve("exports"));
        Path exportFile = exportDirectory.resolve("jordan.json");
        service.exportProfile(created.getId(), exportFile);

        Profile imported = service.importProfile(exportFile);
        Profile reloadedOriginal = service.selectProfile(created.getId()).orElseThrow();
        Profile reloadedImport = service.selectProfile(imported.getId()).orElseThrow();

        assertNotEquals(created.getId(), imported.getId());
        assertEquals(2, service.listProfiles().size());
        assertEquals("Jordan", reloadedImport.getName());
        assertEquals(1, reloadedImport.getCustomExercises().size());
        assertEquals("Custom Lunge", reloadedImport.getCustomExercises().get(0).getName());
        assertEquals(reloadedOriginal.getCustomExercises().get(0).getEquipment(),
                reloadedImport.getCustomExercises().get(0).getEquipment());
        assertEquals(reloadedOriginal.getFoodEntries(), reloadedImport.getFoodEntries());
        assertEquals(Profile.CURRENT_STORAGE_VERSION, reloadedImport.getDataVersion());
    }

    @Test
    void editPreservesProfileOwnedCustomExercises() throws IOException {
        Profile created = service.createProfile("Jamie", Profile.Sex.FEMALE, 165, 60,
                Profile.UnitPreference.METRIC);
        Exercise custom = new Exercise("Custom Press", "Bands", "Test steps",
                List.of(Exercise.MuscleGroup.CHEST));
        created.setCustomExercises(List.of(custom));
        store.save(created);

        service.updateProfile(created.getId(), "Jamie Lee", Profile.Sex.FEMALE, 165, 60,
                Profile.UnitPreference.METRIC);

        List<Exercise> retained = service.selectProfile(created.getId()).orElseThrow().getCustomExercises();
        assertEquals(1, retained.size());
        assertEquals("Custom Press", retained.get(0).getName());
        assertEquals("Bands", retained.get(0).getEquipment());
    }

    @Test
    void importRejectsUnsupportedProfileVersion() throws IOException {
        Path unsupported = temporaryDirectory.resolve("unsupported.json");
        Files.writeString(unsupported, """
                {
                  "dataVersion": 6,
                  "id": "%s",
                  "name": "Legacy",
                  "sex": "MALE",
                  "height": 180.0,
                  "weight": 80.0,
                  "preferredUnits": "METRIC",
                  "workoutSessions": [],
                  "foodEntries": [],
                  "workoutPlans": [],
                  "customExercises": []
                }
                """.formatted(UUID.randomUUID()));

        IOException error = assertThrows(IOException.class, () -> service.importProfile(unsupported));
        assertTrue(error.getMessage().contains("unsupported"));
        assertTrue(service.listProfiles().isEmpty());
        assertTrue(Files.exists(unsupported));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "2", "3", "4", "5", ""})
    void skipsUnsupportedProfileFormatBeforeBindingUnknownFields(String version) throws IOException {
        Profile supported = service.createProfile("Current", Profile.Sex.MALE, 180, 80,
                Profile.UnitPreference.METRIC);
        UUID legacyId = UUID.randomUUID();
        Path legacyFile = temporaryDirectory.resolve(legacyId + ".json");
        String versionProperty = version.isBlank() ? "" : ",\n  \"dataVersion\": " + version;
        Files.writeString(legacyFile, """
                {
                  "id": "%s",
                  "name": "Legacy",
                  "sex": "MALE",
                  "height": 70.0,
                  "weight": 180.0,
                  "preferredUnits": "IMPERIAL",
                  "workoutSessions": [],
                  "foodEntries": [],
                  "workoutPlans": []%s
                }
                """.formatted(legacyId, versionProperty));
        String originalJson = Files.readString(legacyFile);

        assertEquals(List.of(supported.getId()), service.listProfiles().stream().map(Profile::getId).toList());
        assertTrue(service.selectProfile(legacyId).isEmpty());
        assertEquals(originalJson, Files.readString(legacyFile));
    }

    @Test
    void skipsUnknownFutureProfileVersionWithoutChangingItsFile() throws IOException {
        UUID futureId = UUID.randomUUID();
        Path futureFile = temporaryDirectory.resolve(futureId + ".json");
        Files.writeString(futureFile, """
                {
                  "dataVersion": 99999999,
                  "id": "%s",
                  "name": "Future",
                  "sex": "MALE",
                  "height": 180.0,
                  "weight": 80.0,
                  "preferredUnits": "METRIC",
                  "workoutSessions": [],
                  "foodEntries": [],
                  "workoutPlans": []
                }
                """.formatted(futureId));
        String originalJson = Files.readString(futureFile);

        assertTrue(service.listProfiles().isEmpty());
        assertTrue(service.selectProfile(futureId).isEmpty());
        assertEquals(originalJson, Files.readString(futureFile));
    }
}

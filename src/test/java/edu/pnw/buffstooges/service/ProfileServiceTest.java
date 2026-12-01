package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void createPersistsAllProfileFieldsAndTrimsName() throws IOException {
        Profile created = service.createProfile("  Jordan  ", Profile.Sex.FEMALE, 165.5, 62.0,
                Profile.UnitPreference.METRIC);

        Profile loaded = service.selectProfile(created.getId()).orElseThrow();
        assertEquals("Jordan", loaded.getName());
        assertEquals(Profile.Sex.FEMALE, loaded.getSex());
        assertEquals(165.5, loaded.getHeight());
        assertEquals(62.0, loaded.getWeight());
        assertEquals(Profile.UnitPreference.METRIC, loaded.getPreferredUnits());
        assertTrue(Files.exists(temporaryDirectory.resolve(created.getId() + ".json")));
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
        created.setWorkoutSessions(List.of("workout-entry"));
        created.setFoodEntries(List.of(Map.of("name", "breakfast")));
        store.save(created);

        Profile updated = service.updateProfile(created.getId(), "Taylor R.", Profile.Sex.FEMALE, 161, 59,
                Profile.UnitPreference.METRIC);
        Profile reloaded = service.selectProfile(created.getId()).orElseThrow();

        assertEquals("Taylor R.", reloaded.getName());
        assertEquals(161, reloaded.getHeight());
        assertEquals(59, reloaded.getWeight());
        assertEquals(List.of("workout-entry"), reloaded.getWorkoutSessions());
        assertEquals(List.of(Map.of("name", "breakfast")), reloaded.getFoodEntries());
        assertEquals(created.getId(), updated.getId());
    }

    @Test
    void deletingAProfileDeletesOnlyItsOwnedFileAndData() throws IOException {
        Profile toDelete = service.createProfile("Morgan", Profile.Sex.MALE, 72, 190,
                Profile.UnitPreference.IMPERIAL);
        Profile toKeep = service.createProfile("Casey", Profile.Sex.FEMALE, 168, 64,
                Profile.UnitPreference.METRIC);
        toDelete.setWorkoutSessions(List.of("private-workout"));
        toDelete.setFoodEntries(List.of("private-food-entry"));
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
}

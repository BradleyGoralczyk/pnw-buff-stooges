package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.MeasurementConverter;
import edu.pnw.buffstooges.storage.ProfileStore;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Profile rules and lifecycle operations, independent of the JavaFX interface. */
public class ProfileService {
    private final ProfileStore store;

    public ProfileService(ProfileStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public List<Profile> listProfiles() throws IOException {
        return store.loadAll();
    }

    public Optional<Profile> selectProfile(UUID id) throws IOException {
        Objects.requireNonNull(id, "id");
        return store.loadAll().stream().filter(profile -> profile.getId().equals(id)).findFirst();
    }

    /** Measurements must be supplied canonically in centimeters and kilograms. */
    public Profile createProfile(String name, Profile.Sex sex,
                                 double heightCentimeters, double weightKilograms,
                                 Profile.UnitPreference preferredUnits) throws IOException {
        return createProfile(name, sex, heightCentimeters, weightKilograms, preferredUnits,
                BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public Profile createProfile(String name, Profile.Sex sex,
                                 double heightCentimeters, double weightKilograms,
                                 Profile.UnitPreference preferredUnits,
                                 BigDecimal lowerCalorieTarget,
                                 BigDecimal upperCalorieTarget) throws IOException {
        validate(name, sex, heightCentimeters, weightKilograms, preferredUnits);
        CalorieTargetService.validateTargets(lowerCalorieTarget, upperCalorieTarget);
        Profile profile = new Profile(UUID.randomUUID(), name.trim(), sex, heightCentimeters,
                weightKilograms, preferredUnits);
        profile.setLowerCalorieTarget(lowerCalorieTarget);
        profile.setUpperCalorieTarget(upperCalorieTarget);
        store.save(profile);
        return profile;
    }

    public Profile updateProfile(UUID id, String name, Profile.Sex sex,
                                 double heightCentimeters, double weightKilograms,
                                Profile.UnitPreference preferredUnits) throws IOException {
        Profile existing = selectProfile(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
        return updateProfile(id, name, sex, heightCentimeters, weightKilograms, preferredUnits,
                existing.getLowerCalorieTarget(), existing.getUpperCalorieTarget());
    }

    public Profile updateProfile(UUID id, String name, Profile.Sex sex,
                                 double heightCentimeters, double weightKilograms,
                                 Profile.UnitPreference preferredUnits,
                                 BigDecimal lowerCalorieTarget,
                                 BigDecimal upperCalorieTarget) throws IOException {
        validate(name, sex, heightCentimeters, weightKilograms, preferredUnits);
        CalorieTargetService.validateTargets(lowerCalorieTarget, upperCalorieTarget);
        Profile existing = selectProfile(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
        Profile updated = new Profile(id, name.trim(), sex, heightCentimeters, weightKilograms, preferredUnits);
        updated.setWorkoutSessions(existing.getWorkoutSessions());
        updated.setFoodEntries(existing.getFoodEntries());
        updated.setWorkoutPlans(existing.getWorkoutPlans());
        updated.setCustomExercises(existing.getCustomExercises());
        updated.setLowerCalorieTarget(lowerCalorieTarget);
        updated.setUpperCalorieTarget(upperCalorieTarget);
        updated.setNotificationPreference(existing.getNotificationPreference());
        updated.setHydrationReminderIntervalMinutes(existing.getHydrationReminderIntervalMinutes());
        store.save(updated);
        return updated;
    }

    public void deleteProfile(UUID id) throws IOException {
        Profile profile = selectProfile(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
        store.delete(profile);
    }

    public void exportProfile(UUID id, Path destination) throws IOException {
        Profile profile = selectProfile(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
        store.exportProfile(profile, destination);
    }

    public Profile importProfile(Path source) throws IOException {
        return store.importProfile(source);
    }

    public static double convertHeight(double value, Profile.UnitPreference from,
                                       Profile.UnitPreference to) {
        return MeasurementConverter.convertHeight(value, from, to);
    }

    public static double convertWeight(double value, Profile.UnitPreference from,
                                       Profile.UnitPreference to) {
        return MeasurementConverter.convertWeight(value, from, to);
    }

    public static double parsePositiveMeasurement(String text, String fieldName) {
        try {
            double value = Double.parseDouble(text.trim());
            if (!Double.isFinite(value) || value <= 0) throw new NumberFormatException();
            return value;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(fieldName + " must be a number greater than zero.");
        }
    }

    public static double resolveEditedHeightCentimeters(double storedCentimeters,
                                                        double displayedValue,
                                                        Profile.UnitPreference displayUnits,
                                                        boolean changedByUser) {
        return changedByUser
                ? convertHeight(displayedValue, displayUnits, Profile.UnitPreference.METRIC)
                : storedCentimeters;
    }

    public static double resolveEditedWeightKilograms(double storedKilograms,
                                                      double displayedValue,
                                                      Profile.UnitPreference displayUnits,
                                                      boolean changedByUser) {
        return changedByUser
                ? convertWeight(displayedValue, displayUnits, Profile.UnitPreference.METRIC)
                : storedKilograms;
    }

    private static void validate(String name, Profile.Sex sex, double heightCentimeters, double weightKilograms,
                                 Profile.UnitPreference preferredUnits) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required.");
        if (sex == null) throw new IllegalArgumentException("Choose a sex.");
        if (preferredUnits == null) throw new IllegalArgumentException("Choose preferred units.");
        if (!Double.isFinite(heightCentimeters) || heightCentimeters <= 0) {
            throw new IllegalArgumentException("Height must be a number greater than zero.");
        }
        if (!Double.isFinite(weightKilograms) || weightKilograms <= 0) {
            throw new IllegalArgumentException("Weight must be a number greater than zero.");
        }
    }

}

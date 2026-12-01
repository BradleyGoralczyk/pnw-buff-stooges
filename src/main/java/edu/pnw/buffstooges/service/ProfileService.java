package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Profile rules and lifecycle operations, independent of the JavaFX interface. */
public class ProfileService {
    private static final double INCHES_PER_CENTIMETER = 1 / 2.54;
    private static final double POUNDS_PER_KILOGRAM = 2.2046226218;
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

    public Profile createProfile(String name, Profile.Sex sex, double height, double weight,
                                 Profile.UnitPreference preferredUnits) throws IOException {
        validate(name, sex, height, weight, preferredUnits);
        Profile profile = new Profile(UUID.randomUUID(), name.trim(), sex, height, weight, preferredUnits);
        store.save(profile);
        return profile;
    }

    public Profile updateProfile(UUID id, String name, Profile.Sex sex, double height, double weight,
                                Profile.UnitPreference preferredUnits) throws IOException {
        validate(name, sex, height, weight, preferredUnits);
        Profile existing = selectProfile(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
        Profile updated = new Profile(id, name.trim(), sex, height, weight, preferredUnits);
        updated.setWorkoutSessions(existing.getWorkoutSessions());
        updated.setFoodEntries(existing.getFoodEntries());
        store.save(updated);
        return updated;
    }

    public void deleteProfile(UUID id) throws IOException {
        Profile profile = selectProfile(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
        store.delete(profile);
    }

    public static double convertHeight(double value, Profile.UnitPreference from,
                                       Profile.UnitPreference to) {
        requireConversionInputs(value, from, to);
        if (from == to) return value;
        return from == Profile.UnitPreference.METRIC
                ? value * INCHES_PER_CENTIMETER
                : value / INCHES_PER_CENTIMETER;
    }

    public static double convertWeight(double value, Profile.UnitPreference from,
                                       Profile.UnitPreference to) {
        requireConversionInputs(value, from, to);
        if (from == to) return value;
        return from == Profile.UnitPreference.METRIC
                ? value * POUNDS_PER_KILOGRAM
                : value / POUNDS_PER_KILOGRAM;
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

    private static void validate(String name, Profile.Sex sex, double height, double weight,
                                 Profile.UnitPreference preferredUnits) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required.");
        if (sex == null) throw new IllegalArgumentException("Choose a sex.");
        if (preferredUnits == null) throw new IllegalArgumentException("Choose preferred units.");
        if (!Double.isFinite(height) || height <= 0) {
            throw new IllegalArgumentException("Height must be a number greater than zero.");
        }
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Weight must be a number greater than zero.");
        }
    }

    private static void requireConversionInputs(double value, Profile.UnitPreference from,
                                                Profile.UnitPreference to) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Measurement must be finite.");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }
}

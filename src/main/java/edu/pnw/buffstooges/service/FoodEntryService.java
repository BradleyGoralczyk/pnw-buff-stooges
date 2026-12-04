package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Food-entry validation and profile-owned persistence, independent of JavaFX. */
public class FoodEntryService {
    private final ProfileStore store;

    public FoodEntryService(ProfileStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public List<FoodEntry> listEntries(Profile profile) {
        Objects.requireNonNull(profile, "profile");
        return profile.getFoodEntries().stream()
                .sorted(Comparator.comparing(FoodEntry::date).thenComparing(FoodEntry::name,
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /** Returns the entries for one selected history date, ordered by name. */
    public List<FoodEntry> listEntries(Profile profile, LocalDate date) {
        Objects.requireNonNull(date, "date");
        return listEntries(profile).stream().filter(entry -> entry.date().equals(date)).toList();
    }

    public FoodEntry addEntry(Profile profile, LocalDate date, String name, BigDecimal calories,
                              BigDecimal carbohydrates, BigDecimal protein, BigDecimal fat) throws IOException {
        validate(date, name, calories, carbohydrates, protein, fat);
        FoodEntry entry = new FoodEntry(UUID.randomUUID(), date, name.trim(), calories,
                carbohydrates, protein, fat);
        profile.getFoodEntries().add(entry);
        try {
            store.save(profile);
            return entry;
        } catch (IOException exception) {
            profile.getFoodEntries().remove(entry);
            throw exception;
        }
    }

    public FoodEntry updateEntry(Profile profile, UUID id, LocalDate date, String name, BigDecimal calories,
                                 BigDecimal carbohydrates, BigDecimal protein, BigDecimal fat) throws IOException {
        validate(date, name, calories, carbohydrates, protein, fat);
        int index = indexOf(profile, id);
        FoodEntry previous = profile.getFoodEntries().get(index);
        FoodEntry replacement = new FoodEntry(previous.id(), date, name.trim(), calories,
                carbohydrates, protein, fat);
        profile.getFoodEntries().set(index, replacement);
        try {
            store.save(profile);
            return replacement;
        } catch (IOException exception) {
            profile.getFoodEntries().set(index, previous);
            throw exception;
        }
    }

    public void deleteEntry(Profile profile, UUID id) throws IOException {
        int index = indexOf(profile, id);
        FoodEntry removed = profile.getFoodEntries().remove(index);
        try {
            store.save(profile);
        } catch (IOException exception) {
            profile.getFoodEntries().add(index, removed);
            throw exception;
        }
    }

    private static int indexOf(Profile profile, UUID id) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(id, "id");
        for (int index = 0; index < profile.getFoodEntries().size(); index++) {
            if (profile.getFoodEntries().get(index).id().equals(id)) return index;
        }
        throw new IllegalArgumentException("Food entry was not found.");
    }

    private static void validate(LocalDate date, String name, BigDecimal calories, BigDecimal carbohydrates,
                                 BigDecimal protein, BigDecimal fat) {
        if (date == null) throw new IllegalArgumentException("Date is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Food name is required.");
        requireNonnegative(calories, "Calories");
        requireNonnegative(carbohydrates, "Carbohydrates");
        requireNonnegative(protein, "Protein");
        requireNonnegative(fat, "Fat");
    }

    private static void requireNonnegative(BigDecimal value, String field) {
        if (value == null) throw new IllegalArgumentException(field + " is required.");
        if (value.signum() < 0) throw new IllegalArgumentException(field + " cannot be negative.");
    }
}

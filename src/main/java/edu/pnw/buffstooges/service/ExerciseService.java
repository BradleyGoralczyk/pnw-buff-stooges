package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.Exercise.MuscleGroup;
import edu.pnw.buffstooges.model.Exercise.Type;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.GlobalExerciseStore;
import edu.pnw.buffstooges.storage.ProfileStore;
import java.io.IOException;
import java.util.ArrayList;

import java.util.List;
import java.util.Locale;

/** FR2 exercise lookup rules, independent of JavaFX. */
public class ExerciseService {
    private final ExerciseLibrary library;
    private final GlobalExerciseStore globalStore;
    private final ProfileStore profileStore;

    public ExerciseService() {
        this(new ExerciseLibrary(), new GlobalExerciseStore(), new ProfileStore());
    }

    public ExerciseService(ExerciseLibrary library) {
        this(library, new GlobalExerciseStore(), new ProfileStore());
    }

    public ExerciseService(ExerciseLibrary library, GlobalExerciseStore globalStore, ProfileStore profileStore) {
        this.library = library;
        this.globalStore = globalStore;
        this.profileStore = profileStore;
    }

    public List<Exercise> getAllExercises() {
        return library.getAllExercises();
    }

    public List<Exercise> getAllExercises(Profile profile) throws IOException {
        List<Exercise> result = new ArrayList<>(library.getAllExercises());
        result.addAll(globalStore.load());
        if (profile != null) result.addAll(profile.getCustomExercises());
        return List.copyOf(result);
    }

    public Exercise createCustomExercise(Profile profile, String name, String equipment, String description,
                                         List<MuscleGroup> groups, Type type, boolean shared) throws IOException {
        if (profile == null) throw new IllegalArgumentException("An active profile is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Exercise name is required.");
        if (equipment == null || equipment.isBlank()) throw new IllegalArgumentException("Equipment is required; enter None if no equipment is needed.");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Instructions are required.");
        if (type == null) throw new IllegalArgumentException("Exercise type is required.");
        List<MuscleGroup> selectedGroups = groups == null ? List.of() : List.copyOf(groups);
        if (type == Type.STRENGTH && selectedGroups.isEmpty())
            throw new IllegalArgumentException("Select at least one muscle group for a strength exercise.");
        if (type == Type.CARDIO) selectedGroups = List.of();
        String normalized = name.trim();
        List<Exercise> visibleExercises = new ArrayList<>(getAllExercises(profile));
        if (shared) {
            for (Profile otherProfile : profileStore.loadAll()) {
                if (!otherProfile.getId().equals(profile.getId()))
                    visibleExercises.addAll(otherProfile.getCustomExercises());
            }
        }
        boolean duplicate = visibleExercises.stream().anyMatch(exercise ->
                exercise.getName().equalsIgnoreCase(normalized));
        if (duplicate) throw new IllegalArgumentException("Exercise names must be unique across the library.");
        Exercise exercise = new Exercise(normalized, equipment.trim(), description.trim(), selectedGroups, type);
        if (shared) globalStore.add(exercise);
        else {
            profile.getCustomExercises().add(exercise);
            profileStore.save(profile);
        }
        return exercise;
    }

    public List<Exercise> searchByType(Type type) {
        if (type == null) return getAllExercises();
        return library.getAllExercises().stream().filter(exercise -> exercise.getType() == type).toList();
    }

    public List<Exercise> searchByGroup(MuscleGroup group) {
        if (group == null) {
            return List.of();
        }
        return library.getAllExercises().stream()
                .filter(exercise -> exercise.getType() == Type.STRENGTH)
                .filter(exercise -> exercise.getMuscleGroups().contains(group))
                .toList();
    }

    public List<Exercise> searchByGroup(String groupName) {
        if (groupName == null || groupName.trim().isEmpty()) {
            return library.getAllExercises();
        }

        String normalized = groupName.trim().toLowerCase(Locale.ROOT)
                .replace('_', ' ')
                .replace('-', ' ');
        for (MuscleGroup group : MuscleGroup.values()) {
            if (group.name().toLowerCase(Locale.ROOT).replace('_', ' ').equals(normalized)
                    || group.toString().toLowerCase(Locale.ROOT).equals(normalized)) {
                return searchByGroup(group);
            }
        }
        return List.of();
    }
}

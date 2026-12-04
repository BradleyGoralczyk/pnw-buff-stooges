package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.Exercise.MuscleGroup;
import edu.pnw.buffstooges.model.Exercise.Type;

import java.util.List;
import java.util.Locale;

/** FR2 exercise lookup rules, independent of JavaFX. */
public class ExerciseService {
    private final ExerciseLibrary library;

    public ExerciseService() {
        this(new ExerciseLibrary());
    }

    public ExerciseService(ExerciseLibrary library) {
        this.library = library;
    }

    public List<Exercise> getAllExercises() {
        return library.getAllExercises();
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

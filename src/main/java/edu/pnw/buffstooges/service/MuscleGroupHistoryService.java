package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise.MuscleGroup;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** FR11 muscle-group history rules, independent of JavaFX. */
public class MuscleGroupHistoryService {
    private final ExerciseLibrary exerciseLibrary;

    public MuscleGroupHistoryService() {
        this(new ExerciseLibrary());
    }

    public MuscleGroupHistoryService(ExerciseLibrary exerciseLibrary) {
        this.exerciseLibrary = exerciseLibrary;
    }

    public List<MuscleGroupSnapshot> query(Profile profile, SortOrder sortOrder,
                                           BodyCategory bodyCategory, DateFilter dateFilter,
                                           LocalDate comparisonDate) {
        if (profile == null) {
            return List.of();
        }

        List<MuscleGroupSnapshot> snapshots = new ArrayList<>();
        for (MuscleGroup group : MuscleGroup.values()) {
            if (bodyCategory != null && !bodyCategory.contains(group)) {
                continue;
            }
            LocalDate lastExercised = findLastExercised(profile, group);
            if (matchesDate(lastExercised, dateFilter, comparisonDate)) {
                snapshots.add(new MuscleGroupSnapshot(group, lastExercised));
            }
        }

        Comparator<MuscleGroupSnapshot> comparator = Comparator
                .comparing(MuscleGroupSnapshot::lastExercised,
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(snapshot -> snapshot.group().toString());
        if (sortOrder == SortOrder.REVERSE) {
            comparator = comparator.reversed();
        }
        snapshots.sort(comparator);
        return List.copyOf(snapshots);
    }

    private LocalDate findLastExercised(Profile profile, MuscleGroup group) {
        LocalDate latest = null;
        for (WorkoutSession session : profile.getWorkoutSessions()) {
            if (session.getDate() == null || session.getLiftingSets().isEmpty()) {
                continue;
            }

            boolean sessionTrainsGroup = session.getLiftingSets().stream()
                    .map(set -> set.getExerciseName())
                    .filter(name -> name != null)
                    .anyMatch(name -> java.util.stream.Stream.concat(
                                    exerciseLibrary.getAllExercises().stream(),
                                    profile.getCustomExercises().stream())
                            .filter(exercise -> exercise.getName().equalsIgnoreCase(name.trim()))
                            .anyMatch(exercise -> exercise.getMuscleGroups().contains(group)));
            if (!sessionTrainsGroup) {
                continue;
            }

            try {
                LocalDate sessionDate = LocalDate.parse(session.getDate());
                if (latest == null || sessionDate.isAfter(latest)) {
                    latest = sessionDate;
                }
            } catch (RuntimeException ignored) {
                // Invalid persisted dates do not displace a valid last-exercised date.
            }
        }
        return latest;
    }

    private static boolean matchesDate(LocalDate lastExercised, DateFilter dateFilter,
                                       LocalDate comparisonDate) {
        if (dateFilter == null || dateFilter == DateFilter.ANY) {
            return true;
        }
        if (dateFilter == DateFilter.NEVER) {
            return lastExercised == null;
        }
        if (comparisonDate == null) {
            return false;
        }
        if (lastExercised == null) {
            return false;
        }
        return dateFilter == DateFilter.ON_OR_AFTER
                ? !lastExercised.isBefore(comparisonDate)
                : !lastExercised.isAfter(comparisonDate);
    }

    public enum SortOrder {
        FORWARD,
        REVERSE
    }

    public enum DateFilter {
        ANY,
        ON_OR_AFTER,
        ON_OR_BEFORE,
        NEVER
    }

    public enum BodyCategory {
        UPPER_BODY("Upper body"),
        LOWER_BODY("Lower body"),
        CORE("Core");

        private final String label;

        BodyCategory(String label) {
            this.label = label;
        }

        public boolean contains(MuscleGroup group) {
            return switch (this) {
                case UPPER_BODY -> group == MuscleGroup.ARMS
                        || group == MuscleGroup.CHEST
                        || group == MuscleGroup.SHOULDERS
                        || group == MuscleGroup.BACK;
                case LOWER_BODY -> group == MuscleGroup.GLUTES
                        || group == MuscleGroup.UPPER_LEGS
                        || group == MuscleGroup.LOWER_LEGS;
                case CORE -> group == MuscleGroup.CORE;
            };
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public record MuscleGroupSnapshot(MuscleGroup group, LocalDate lastExercised) {
    }
}

package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutPlan;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.model.WorkoutSession.SessionType;
import edu.pnw.buffstooges.storage.ProfileStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** JavaFX-independent workout-plan rules and profile persistence. */
public class WorkoutPlanService {
    private final ProfileStore store;
    private final ExerciseService exerciseService;

    public WorkoutPlanService(ProfileStore store) {
        this(store, new ExerciseService());
    }

    public WorkoutPlanService(ProfileStore store, ExerciseService exerciseService) {
        this.store = Objects.requireNonNull(store, "store");
        this.exerciseService = Objects.requireNonNull(exerciseService, "exerciseService");
    }

    public List<WorkoutPlan> listPlans(UUID profileId) throws IOException {
        return List.copyOf(loadProfile(profileId).getWorkoutPlans());
    }

    public List<WorkoutPlan> listPlans(UUID profileId, SessionType type) throws IOException {
        if (type == null) {
            return listPlans(profileId);
        }
        return loadProfile(profileId).getWorkoutPlans().stream()
                .filter(plan -> derivePlanType(plan) == type)
                .toList();
    }

    public SessionType derivePlanType(WorkoutPlan plan) {
        Objects.requireNonNull(plan, "plan");
        boolean lifting = false;
        boolean cardio = false;
        for (String exerciseName : plan.getExerciseNames()) {
            var exercise = exerciseService.getAllExercises().stream()
                    .filter(candidate -> candidate.getName().equalsIgnoreCase(exerciseName))
                    .findFirst()
                    .orElse(null);
            if (exercise == null) {
                continue;
            }
            if (exercise.getType() == edu.pnw.buffstooges.model.Exercise.Type.CARDIO) {
                cardio = true;
            } else {
                lifting = true;
            }
        }
        if (lifting && cardio) {
            return SessionType.MIXED;
        }
        if (cardio) {
            return SessionType.CARDIO;
        }
        return SessionType.LIFTING;
    }

    public List<String> getExerciseNamesFromSession(WorkoutSession session) {
        Objects.requireNonNull(session, "session");
        Map<String, String> exerciseNames = new LinkedHashMap<>();
        session.getLiftingSets().stream()
                .map(set -> set.getExerciseName())
                .filter(Objects::nonNull)
                .forEach(name -> exerciseNames.putIfAbsent(name.toLowerCase(Locale.ROOT), name));
        session.getCardioEntries().stream()
                .map(entry -> entry.getActivityName())
                .filter(Objects::nonNull)
                .forEach(name -> exerciseNames.putIfAbsent(name.toLowerCase(Locale.ROOT), name));
        return List.copyOf(exerciseNames.values());
    }

    public WorkoutPlan createPlan(UUID profileId, String name, List<String> exerciseNames) throws IOException {
        Profile profile = loadProfile(profileId);
        validateName(profile, name, null);
        List<String> validatedExercises = validateExercises(profile, exerciseNames);
        WorkoutPlan plan = new WorkoutPlan(UUID.randomUUID(), name.trim(), validatedExercises);
        profile.getWorkoutPlans().add(plan);
        store.save(profile);
        return plan;
    }

    public WorkoutPlan renamePlan(UUID profileId, UUID planId, String name) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutPlan plan = findPlan(profile, planId);
        validateName(profile, name, planId);
        plan.setName(name.trim());
        store.save(profile);
        return plan;
    }

    public WorkoutPlan updatePlan(UUID profileId, UUID planId, String name,
                                  List<String> exerciseNames) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutPlan plan = findPlan(profile, planId);
        validateName(profile, name, planId);
        List<String> validatedExercises = validateExercises(profile, exerciseNames);
        plan.setName(name.trim());
        plan.setExerciseNames(validatedExercises);
        store.save(profile);
        return plan;
    }

    public WorkoutPlan clonePlan(UUID profileId, UUID planId, String name) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutPlan source = findPlan(profile, planId);
        validateName(profile, name, null);
        WorkoutPlan clone = new WorkoutPlan(UUID.randomUUID(), name.trim(),
                new ArrayList<>(source.getExerciseNames()));
        profile.getWorkoutPlans().add(clone);
        store.save(profile);
        return clone;
    }

    public WorkoutPlan getPlan(UUID profileId, UUID planId) throws IOException {
        return findPlan(loadProfile(profileId), planId);
    }

    public void deletePlan(UUID profileId, UUID planId) throws IOException {
        Profile profile = loadProfile(profileId);
        if (!profile.getWorkoutPlans().removeIf(plan -> plan.getId().equals(planId))) {
            throw new IllegalArgumentException("Workout plan no longer exists.");
        }
        store.save(profile);
    }

    public WorkoutPlan addExercise(UUID profileId, UUID planId, String exerciseName) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutPlan plan = findPlan(profile, planId);
        String validated = validateExercises(profile, List.of(exerciseName)).getFirst();
        plan.getExerciseNames().add(validated);
        store.save(profile);
        return plan;
    }

    private Profile loadProfile(UUID profileId) throws IOException {
        Objects.requireNonNull(profileId, "profileId");
        return store.loadAll().stream()
                .filter(profile -> profile.getId().equals(profileId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
    }

    private static WorkoutPlan findPlan(Profile profile, UUID planId) {
        Objects.requireNonNull(planId, "planId");
        return profile.getWorkoutPlans().stream()
                .filter(plan -> plan.getId().equals(planId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Workout plan no longer exists."));
    }

    private void validateName(Profile profile, String name, UUID excludedPlanId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plan name is required.");
        }
        boolean duplicate = profile.getWorkoutPlans().stream()
                .filter(plan -> excludedPlanId == null || !plan.getId().equals(excludedPlanId))
                .anyMatch(plan -> plan.getName().equalsIgnoreCase(name.trim()));
        if (duplicate) {
            throw new IllegalArgumentException("Plan name must be unique.");
        }
    }

    private List<String> validateExercises(Profile profile, List<String> exerciseNames) throws IOException {
        if (exerciseNames == null || exerciseNames.isEmpty()) {
            throw new IllegalArgumentException("At least one exercise is required.");
        }
        List<String> validated = new ArrayList<>();
        for (String name : exerciseNames) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Exercise reference is required.");
            }
            validated.add(exerciseService.getAllExercises(profile).stream()
                    .filter(exercise -> exercise.getName().equalsIgnoreCase(name.trim()))
                    .findFirst()
                    .map(exercise -> exercise.getName())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown exercise reference: " + name.trim())));
        }
        return validated;
    }
}

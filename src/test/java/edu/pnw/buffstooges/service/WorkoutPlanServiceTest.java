package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutPlan;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkoutPlanServiceTest {
    @TempDir
    Path temporaryDirectory;

    private ProfileService profileService;
    private WorkoutPlanService planService;
    private Profile profile;

    @BeforeEach
    void setUp() throws IOException {
        ProfileStore store = new ProfileStore(temporaryDirectory);
        profileService = new ProfileService(store);
        planService = new WorkoutPlanService(store);
        profile = profileService.createProfile("Jamie", Profile.Sex.MALE, 180, 80,
                Profile.UnitPreference.METRIC);
    }

    @Test
    void createsRenamesRetrievesAndDeletesNamedPlan() throws IOException {
        WorkoutPlan plan = planService.createPlan(profile.getId(), "Push Day",
                List.of("Barbell Bench Press", "Biceps Curl", "Triceps Pushdown"));

        assertEquals("Push Day", plan.getName());
        assertEquals(List.of("Barbell Bench Press", "Biceps Curl", "Triceps Pushdown"),
                plan.getExerciseNames());
        assertEquals(List.of(plan.getId()), planService.listPlans(profile.getId()).stream()
                .map(WorkoutPlan::getId).toList());

        WorkoutPlan renamed = planService.renamePlan(profile.getId(), plan.getId(), "Chest and Arms");
        assertEquals("Chest and Arms", renamed.getName());
        assertEquals("Chest and Arms",
                planService.getPlan(profile.getId(), plan.getId()).getName());

        planService.deletePlan(profile.getId(), plan.getId());
        assertTrue(planService.listPlans(profile.getId()).isEmpty());
    }

    @Test
    void createsOneExercisePlanForExerciseLibraryFlow() throws IOException {
        WorkoutPlan plan = planService.createPlan(profile.getId(), "Bench Only",
                List.of("Barbell Bench Press"));

        assertEquals("Bench Only", plan.getName());
        assertEquals(List.of("Barbell Bench Press"), plan.getExerciseNames());
        assertEquals(List.of("Barbell Bench Press"),
                planService.getPlan(profile.getId(), plan.getId()).getExerciseNames());
    }

    @Test
    void preservesExerciseOrderAcrossReload() throws IOException {
        WorkoutPlan plan = planService.createPlan(profile.getId(), "Leg Day",
                List.of("Romanian Deadlift", "Barbell Squat", "Leg Curl"));

        WorkoutPlan reloaded = planService.getPlan(profile.getId(), plan.getId());
        assertEquals(List.of("Romanian Deadlift", "Barbell Squat", "Leg Curl"),
                reloaded.getExerciseNames());
    }

    @Test
    void rejectsInvalidNamesEmptyListsAndUnknownExerciseReferences() throws IOException {
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.createPlan(profile.getId(), " ", List.of("Barbell Squat")))
                .getMessage().contains("Plan name"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.createPlan(profile.getId(), "Leg Day", List.of()))
                .getMessage().contains("exercise"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.createPlan(profile.getId(), "Leg Day",
                        List.of("Not a library exercise")))
                .getMessage().contains("Unknown exercise reference"));

        WorkoutPlan plan = planService.createPlan(profile.getId(), "Leg Day",
                List.of("Barbell Squat"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.createPlan(profile.getId(), "leg day",
                        List.of("Romanian Deadlift")))
                .getMessage().contains("unique"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.renamePlan(profile.getId(), plan.getId(), " "))
                .getMessage().contains("Plan name"));
    }

    @Test
    void rejectsMissingPlanReferences() throws IOException {
        java.util.UUID missing = java.util.UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> planService.getPlan(profile.getId(), missing));
        assertThrows(IllegalArgumentException.class,
                () -> planService.renamePlan(profile.getId(), missing, "New Name"));
        assertThrows(IllegalArgumentException.class,
                () -> planService.deletePlan(profile.getId(), missing));
    }

    @Test
    void editsAndClonesPlansWithoutSharingMutableExerciseLists() throws IOException {
        WorkoutPlan source = planService.createPlan(profile.getId(), "Upper Body",
                List.of("Barbell Bench Press", "Biceps Curl"));

        WorkoutPlan edited = planService.updatePlan(profile.getId(), source.getId(), "Push Day",
                List.of("Triceps Pushdown", "Barbell Bench Press"));
        assertEquals("Push Day", edited.getName());
        assertEquals(List.of("Triceps Pushdown", "Barbell Bench Press"), edited.getExerciseNames());

        WorkoutPlan clone = planService.clonePlan(profile.getId(), source.getId(), "Push Day Copy");
        assertEquals(List.of("Triceps Pushdown", "Barbell Bench Press"), clone.getExerciseNames());

        planService.updatePlan(profile.getId(), clone.getId(), "Modified Copy",
                List.of("Lateral Raise"));
        WorkoutPlan reloadedClone = planService.getPlan(profile.getId(), clone.getId());
        WorkoutPlan reloadedSource = planService.getPlan(profile.getId(), source.getId());
        assertEquals(List.of("Lateral Raise"), reloadedClone.getExerciseNames());
        assertEquals(List.of("Triceps Pushdown", "Barbell Bench Press"),
                reloadedSource.getExerciseNames());
    }

    @Test
    void rejectsInvalidEditedPlansAndDuplicateCloneNames() throws IOException {
        WorkoutPlan plan = planService.createPlan(profile.getId(), "Leg Day",
                List.of("Barbell Squat"));

        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.updatePlan(profile.getId(), plan.getId(), " ",
                        List.of("Barbell Squat"))).getMessage().contains("Plan name"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.updatePlan(profile.getId(), plan.getId(), "Leg Day",
                        List.of())).getMessage().contains("exercise"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> planService.clonePlan(profile.getId(), plan.getId(), "leg day"))
                .getMessage().contains("unique"));

        java.util.UUID missing = java.util.UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> planService.updatePlan(profile.getId(), missing, "Missing",
                        List.of("Barbell Squat")));
        assertThrows(IllegalArgumentException.class,
                () -> planService.clonePlan(profile.getId(), missing, "Missing"));
    }
}

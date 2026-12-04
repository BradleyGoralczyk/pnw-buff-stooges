package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.CardioEntry;
import edu.pnw.buffstooges.model.LiftingSet;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutPlan;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.model.WorkoutSession.SessionType;
import edu.pnw.buffstooges.storage.ProfileStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkoutServiceTest {
    @TempDir
    Path temporaryDirectory;

    private ProfileService profileService;
    private WorkoutService workoutService;
    private Profile profile;

    @BeforeEach
    void setUp() throws IOException {
        ProfileStore store = new ProfileStore(temporaryDirectory);
        profileService = new ProfileService(store);
        workoutService = new WorkoutService(store,
                Clock.fixed(Instant.parse("2026-12-01T14:30:00Z"), ZoneOffset.UTC));
        profile = profileService.createProfile("Jamie", Profile.Sex.MALE, 180, 80,
                Profile.UnitPreference.METRIC);
    }

    @Test
    void startsAndFinishesSessionWithTypeDateAndTimes() throws IOException {
        WorkoutSession session = workoutService.startSession(profile.getId(), SessionType.MIXED);

        assertEquals(SessionType.MIXED, session.getType());
        assertEquals("2026-12-01", session.getDate());
        assertEquals("2026-12-01T14:30:00Z", session.getStartTime());
        assertTrue(session.isActive());

        WorkoutSession finished = workoutService.finishSession(profile.getId(), session.getId());
        assertFalse(finished.isActive());
        assertEquals("2026-12-01T14:30:00Z", finished.getEndTime());
        assertEquals(1, workoutService.listSessions(profile.getId()).size());
    }

    @Test
    void liftingSetCrudPersistsMetricWeightAndReps() throws IOException {
        WorkoutSession session = workoutService.startSession(profile.getId(), SessionType.LIFTING);
        LiftingSet set = workoutService.addLiftingSet(profile.getId(), session.getId(),
                "Bench Press", 82.5, 8);

        assertEquals(82.5, set.getWeightKilograms());
        WorkoutSession reloaded = workoutService.listSessions(profile.getId()).getFirst();
        assertEquals(List.of(set.getId()), reloaded.getLiftingSets().stream().map(LiftingSet::getId).toList());

        workoutService.updateLiftingSet(profile.getId(), session.getId(), set.getId(),
                "Incline Bench Press", 85, 6);
        workoutService.deleteLiftingSet(profile.getId(), session.getId(), set.getId());

        assertTrue(workoutService.listSessions(profile.getId()).getFirst().getLiftingSets().isEmpty());
    }

    @Test
    void showsNextPlannedExerciseAndAdvancesAfterEachExerciseIsLogged() throws IOException {
        WorkoutPlanService planService = new WorkoutPlanService(
                new ProfileStore(temporaryDirectory));
        WorkoutPlan plan = planService.createPlan(profile.getId(), "Push Day",
                List.of("Barbell Bench Press", "Lateral Raise", "Triceps Pushdown"));

        WorkoutSession session = workoutService.startSession(profile.getId(),
                SessionType.LIFTING, plan.getId());
        assertEquals("Barbell Bench Press", session.getNextPlannedExerciseName());

        workoutService.addLiftingSet(profile.getId(), session.getId(),
                "Barbell Bench Press", 80, 8);
        session = workoutService.listSessions(profile.getId()).getFirst();
        assertEquals("Lateral Raise", session.getNextPlannedExerciseName());

        workoutService.addLiftingSet(profile.getId(), session.getId(),
                "Lateral Raise", 12, 10);
        session = workoutService.listSessions(profile.getId()).getFirst();
        assertEquals("Triceps Pushdown", session.getNextPlannedExerciseName());

        workoutService.addLiftingSet(profile.getId(), session.getId(),
                "Triceps Pushdown", 30, 12);
        session = workoutService.listSessions(profile.getId()).getFirst();
        assertNull(session.getNextPlannedExerciseName());
    }

    @Test
    void cardioPlanExercisesCanBeAddedAndAdvanceNextExerciseGuidance() throws IOException {
        WorkoutPlanService planService = new WorkoutPlanService(new ProfileStore(temporaryDirectory));
        WorkoutPlan plan = planService.createPlan(profile.getId(), "Cardio and Strength",
                List.of("Cycling", "Barbell Bench Press"));

        WorkoutSession session = workoutService.startSession(profile.getId(), SessionType.MIXED, plan.getId());
        assertEquals("Cycling", session.getNextPlannedExerciseName());

        workoutService.addCardioEntry(profile.getId(), session.getId(), "Cycling", 900);
        session = workoutService.listSessions(profile.getId()).getFirst();
        assertEquals("Barbell Bench Press", session.getNextPlannedExerciseName());

        workoutService.addLiftingSet(profile.getId(), session.getId(), "Barbell Bench Press", 60, 8);
        session = workoutService.listSessions(profile.getId()).getFirst();
        assertNull(session.getNextPlannedExerciseName());
    }

    @Test
    void cardioCrudPersistsDurationInSeconds() throws IOException {
        WorkoutSession session = workoutService.startSession(profile.getId(), SessionType.CARDIO);
        CardioEntry entry = workoutService.addCardioEntry(profile.getId(), session.getId(),
                "Treadmill", 1800);

        assertEquals(1800, entry.getDurationSeconds());
        workoutService.updateCardioEntry(profile.getId(), session.getId(), entry.getId(),
                "Running", 2400);
        CardioEntry updated = workoutService.listSessions(profile.getId()).getFirst().getCardioEntries().getFirst();
        assertEquals("Running", updated.getActivityName());
        assertEquals(2400, updated.getDurationSeconds());

        workoutService.deleteCardioEntry(profile.getId(), session.getId(), entry.getId());
        assertTrue(workoutService.listSessions(profile.getId()).getFirst().getCardioEntries().isEmpty());
    }

    @Test
    void allowsBothActivityKindsAndDerivesSessionTypeFromContents() throws IOException {
        WorkoutSession lifting = workoutService.startSession(profile.getId(), SessionType.LIFTING);
        workoutService.addLiftingSet(profile.getId(), lifting.getId(), "Bench Press", 80, 8);
        assertEquals(SessionType.LIFTING,
                workoutService.listSessions(profile.getId()).getFirst().getType());
        workoutService.addCardioEntry(profile.getId(), lifting.getId(), "Bike", 600);
        assertEquals(SessionType.MIXED,
                workoutService.listSessions(profile.getId()).getFirst().getType());

        workoutService.finishSession(profile.getId(), lifting.getId());
        WorkoutSession cardio = workoutService.startSession(profile.getId(), SessionType.CARDIO);
        workoutService.addCardioEntry(profile.getId(), cardio.getId(), "Bike", 600);
        workoutService.addLiftingSet(profile.getId(), cardio.getId(), "Squat", 100, 5);
        assertEquals(SessionType.MIXED,
                workoutService.listSessions(profile.getId()).getFirst().getType());

        workoutService.finishSession(profile.getId(), cardio.getId());
        WorkoutSession mixed = workoutService.startSession(profile.getId(), SessionType.MIXED);
        workoutService.addLiftingSet(profile.getId(), mixed.getId(), "Deadlift", 120, 5);
        workoutService.addCardioEntry(profile.getId(), mixed.getId(), "Rowing", 900);
    }

    @Test
    void rejectsInvalidLiftingAndCardioValuesWithFieldNames() throws IOException {
        WorkoutSession session = workoutService.startSession(profile.getId(), SessionType.MIXED);

        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> workoutService.addLiftingSet(profile.getId(), session.getId(),
                        "Squat", 0, 5)).getMessage().contains("Weight"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> workoutService.addLiftingSet(profile.getId(), session.getId(),
                        "Squat", 80, 0)).getMessage().contains("Reps"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> workoutService.addCardioEntry(profile.getId(), session.getId(),
                        "Bike", 0)).getMessage().contains("Cardio duration"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> workoutService.addCardioEntry(profile.getId(), session.getId(),
                        " ", 600)).getMessage().contains("Cardio activity"));
    }

    @Test
    void preventsTwoActiveSessionsAndEditingFinishedSessions() throws IOException {
        WorkoutSession session = workoutService.startSession(profile.getId(), SessionType.LIFTING);
        assertThrows(IllegalArgumentException.class,
                () -> workoutService.startSession(profile.getId(), SessionType.CARDIO));

        workoutService.finishSession(profile.getId(), session.getId());
        assertThrows(IllegalArgumentException.class,
                () -> workoutService.addLiftingSet(profile.getId(), session.getId(),
                        "Squat", 100, 5));
        assertThrows(IllegalArgumentException.class,
                () -> workoutService.finishSession(profile.getId(), session.getId()));
    }

    @Test
    void textParsersRejectInvalidNumbersAndNames() {
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> WorkoutService.parsePositiveWeight("0")).getMessage().contains("Weight"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> WorkoutService.parsePositiveWeight("NaN")).getMessage().contains("Weight"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> WorkoutService.parsePositiveDurationMinutes("-1"))
                .getMessage().contains("Cardio duration"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> WorkoutService.parsePositiveInteger("1.5", "Reps"))
                .getMessage().contains("Reps"));
    }
}

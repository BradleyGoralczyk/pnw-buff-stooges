package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise.MuscleGroup;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.model.LiftingSet;
import edu.pnw.buffstooges.model.WorkoutSession.SessionType;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService.BodyCategory;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService.DateFilter;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService.SortOrder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MuscleGroupHistoryServiceTest {
    private final MuscleGroupHistoryService service = new MuscleGroupHistoryService();

    @Test
    void derivesLatestDateFromMatchingLoggedLiftingExercise() {
        Profile profile = profileWithSessions();
        profile.getWorkoutSessions().get(0).getLiftingSets().add(
                new LiftingSet(UUID.randomUUID(), "Barbell Bench Press", 60, 8));
        profile.getWorkoutSessions().get(1).getLiftingSets().add(
                new LiftingSet(UUID.randomUUID(), "Push-Up", 0, 10));

        MuscleGroupHistoryService.MuscleGroupSnapshot chest = find(
                service.query(profile, SortOrder.FORWARD, BodyCategory.UPPER_BODY,
                        DateFilter.ANY, null),
                MuscleGroup.CHEST);

        assertEquals(java.time.LocalDate.parse("2026-12-02"), chest.lastExercised());
    }

    @Test
    void categoryAndDateFiltersNarrowMuscleGroups() {
        Profile profile = profileWithSessions();
        profile.getWorkoutSessions().get(0).getLiftingSets().add(
                new LiftingSet(UUID.randomUUID(), "Barbell Squat", 100, 5));
        profile.getWorkoutSessions().get(1).getLiftingSets().add(
                new LiftingSet(UUID.randomUUID(), "Push-Up", 0, 10));

        List<MuscleGroupHistoryService.MuscleGroupSnapshot> result =
                service.query(profile, SortOrder.FORWARD, BodyCategory.LOWER_BODY,
                        DateFilter.ON_OR_AFTER, java.time.LocalDate.parse("2026-12-01"));

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(snapshot ->
                snapshot.group() == MuscleGroup.GLUTES
                        && java.time.LocalDate.parse("2026-12-01").equals(snapshot.lastExercised())));
        assertTrue(result.stream().anyMatch(snapshot ->
                snapshot.group() == MuscleGroup.UPPER_LEGS
                        && java.time.LocalDate.parse("2026-12-01").equals(snapshot.lastExercised())));
    }

    @Test
    void neverFilterReturnsUnexercisedGroups() {
        Profile profile = profileWithSessions();

        List<MuscleGroupHistoryService.MuscleGroupSnapshot> result =
                service.query(profile, SortOrder.FORWARD, null,
                        DateFilter.NEVER, null);

        assertEquals(MuscleGroup.values().length, result.size());
        assertEquals(MuscleGroup.values().length,
                result.stream().filter(snapshot -> snapshot.lastExercised() == null).count());
    }

    @Test
    void forwardAndReverseSortingUseMuscleGroupLabels() {
        Profile profile = profileWithSessions();
        List<MuscleGroupHistoryService.MuscleGroupSnapshot> forward =
                service.query(profile, SortOrder.FORWARD, null, DateFilter.ANY, null);
        List<MuscleGroupHistoryService.MuscleGroupSnapshot> reverse =
                service.query(profile, SortOrder.REVERSE, null, DateFilter.ANY, null);

        assertEquals(forward.get(0).group(), MuscleGroup.ARMS);
        assertEquals(reverse.get(0).group(), MuscleGroup.UPPER_LEGS);
    }

    @Test
    void invalidSessionDatesAndUnknownExercisesAreIgnored() {
        Profile profile = profileWithSessions();
        profile.getWorkoutSessions().get(0).setDate("not-a-date");
        profile.getWorkoutSessions().get(0).getLiftingSets().add(
                new LiftingSet(UUID.randomUUID(), "Unknown Exercise", 50, 5));

        MuscleGroupHistoryService.MuscleGroupSnapshot snapshot =
                find(service.query(profile, SortOrder.FORWARD, BodyCategory.UPPER_BODY,
                        DateFilter.ANY, null), MuscleGroup.CHEST);
        assertNull(snapshot.lastExercised());
    }

    @Test
    void broadBodyCategoriesContainTheExpectedMuscleGroups() {
        assertTrue(BodyCategory.UPPER_BODY.contains(MuscleGroup.ARMS));
        assertTrue(BodyCategory.UPPER_BODY.contains(MuscleGroup.CHEST));
        assertTrue(BodyCategory.UPPER_BODY.contains(MuscleGroup.SHOULDERS));
        assertTrue(BodyCategory.UPPER_BODY.contains(MuscleGroup.BACK));
        assertTrue(BodyCategory.LOWER_BODY.contains(MuscleGroup.GLUTES));
        assertTrue(BodyCategory.LOWER_BODY.contains(MuscleGroup.UPPER_LEGS));
        assertTrue(BodyCategory.LOWER_BODY.contains(MuscleGroup.LOWER_LEGS));
        assertTrue(BodyCategory.CORE.contains(MuscleGroup.CORE));
    }

    private static Profile profileWithSessions() {
        Profile profile = new Profile(UUID.randomUUID(), "Test", Profile.Sex.MALE, 180, 80,
                Profile.UnitPreference.METRIC);
        profile.setWorkoutSessions(new ArrayList<>(List.of(
                new WorkoutSession(UUID.randomUUID(), SessionType.LIFTING, "2026-12-01", "2026-12-01T10:00:00Z"),
                new WorkoutSession(UUID.randomUUID(), SessionType.LIFTING, "2026-12-02", "2026-12-02T10:00:00Z")
        )));
        return profile;
    }

    private static MuscleGroupHistoryService.MuscleGroupSnapshot find(
            List<MuscleGroupHistoryService.MuscleGroupSnapshot> snapshots, MuscleGroup group) {
        return snapshots.stream().filter(snapshot -> snapshot.group() == group).findFirst().orElseThrow();
    }
}

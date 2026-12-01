package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.Exercise.MuscleGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExerciseServiceTest {
    private ExerciseService service;

    @BeforeEach
    void setUp() {
        service = new ExerciseService();
    }

    @ParameterizedTest
    @EnumSource(MuscleGroup.class)
    void everySupportedGroupReturnsEveryMatchingExercise(MuscleGroup group) {
        List<Exercise> results = service.searchByGroup(group);
        List<Exercise> fixtureMatches = service.getAllExercises().stream()
                .filter(exercise -> exercise.getMuscleGroups().contains(group))
                .toList();

        assertEquals(fixtureMatches, results);
        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(exercise -> exercise.getMuscleGroups().contains(group)));
    }

    @Test
    void chestSearchMatchesUserFacingNameAndOnlyChestExercises() {
        List<Exercise> results = service.searchByGroup("  Chest  ");
        Set<String> resultNames = new HashSet<>();
        for (Exercise exercise : results) {
            resultNames.add(exercise.getName());
            assertTrue(exercise.getMuscleGroups().contains(MuscleGroup.CHEST));
        }

        Set<String> fixtureNames = new HashSet<>();
        for (Exercise exercise : service.getAllExercises()) {
            if (exercise.getMuscleGroups().contains(MuscleGroup.CHEST)) {
                fixtureNames.add(exercise.getName());
            }
        }
        assertEquals(fixtureNames, resultNames);
    }

    @Test
    void emptySearchReturnsAllAndUnknownSearchReturnsNone() {
        assertEquals(service.getAllExercises(), service.searchByGroup(""));
        assertEquals(service.getAllExercises(), service.searchByGroup("   "));
        assertTrue(service.searchByGroup("hamstrings").isEmpty());
        assertTrue(service.searchByGroup((MuscleGroup) null).isEmpty());
    }

    @Test
    void everyExerciseHasRequiredFr2DataAndSupportedMuscleGroups() {
        Set<MuscleGroup> supported = Set.of(MuscleGroup.values());
        assertFalse(service.getAllExercises().isEmpty());

        for (Exercise exercise : service.getAllExercises()) {
            assertFalse(exercise.getName().isBlank());
            assertFalse(exercise.getEquipment().isBlank());
            assertFalse(exercise.getDescription().isBlank());
            assertFalse(exercise.getMuscleGroups().isEmpty());
            assertTrue(supported.containsAll(exercise.getMuscleGroups()));
        }
    }
}

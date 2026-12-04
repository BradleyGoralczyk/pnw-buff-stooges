package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProteinRangeCalculatorTest {
    @Test
    void calculatesEachWeeklyTrainingVolumeBandAtBoundaries() {
        assertRange(70, 0, 84, 98);
        assertRange(70, 3, 84, 98);
        assertRange(70, 4, 98, 112);
        assertRange(70, 5, 98, 112);
        assertRange(70, 6, 112, 119);
        assertRange(70, 12, 112, 119);
    }

    @Test
    void metricAndImperialWeightsProduceTheSameRange() {
        var metric = ProteinRangeCalculator.calculate(70, 4);
        var imperial = ProteinRangeCalculator.calculateImperial(154.323, 4);

        assertEquals(metric.lowerGrams(), imperial.lowerGrams());
        assertEquals(metric.upperGrams(), imperial.upperGrams());
    }

    @Test
    void countsDistinctWorkoutDaysOnlyInsideTrailingSevenDays() {
        Profile profile = new Profile(UUID.randomUUID(), "Avery", Profile.Sex.FEMALE,
                170, 70, Profile.UnitPreference.METRIC);
        LocalDate today = LocalDate.of(2026, 12, 2);
        profile.getWorkoutSessions().add(session(today));
        profile.getWorkoutSessions().add(session(today));
        profile.getWorkoutSessions().add(session(today.minusDays(2)));
        profile.getWorkoutSessions().add(session(today.minusDays(6)));
        profile.getWorkoutSessions().add(session(today.minusDays(7)));
        profile.getWorkoutSessions().add(session(today.minusDays(20)));

        var range = ProteinRangeCalculator.calculateForProfile(profile, today);

        assertEquals(84, range.lowerGrams());
        assertEquals(98, range.upperGrams());
    }

    @Test
    void rejectsInvalidWeightAndSessionCount() {
        assertThrows(IllegalArgumentException.class,
                () -> ProteinRangeCalculator.calculate(0, 3));
        assertThrows(IllegalArgumentException.class,
                () -> ProteinRangeCalculator.calculate(Double.NaN, 3));
        assertThrows(IllegalArgumentException.class,
                () -> ProteinRangeCalculator.calculate(70, -1));
    }

    @Test
    void classifiesProteinIntakeStrictlyOutsideRecommendedRange() {
        var range = ProteinRangeCalculator.calculate(65, 0);
        assertEquals(78, range.lowerGrams());
        assertEquals(91, range.upperGrams());

        assertEquals(ProteinRangeCalculator.WarningState.BELOW,
                ProteinRangeCalculator.classifyIntake(new BigDecimal("77.99"), range));
        assertEquals(ProteinRangeCalculator.WarningState.WITHIN,
                ProteinRangeCalculator.classifyIntake(new BigDecimal("78"), range));
        assertEquals(ProteinRangeCalculator.WarningState.WITHIN,
                ProteinRangeCalculator.classifyIntake(new BigDecimal("91"), range));
        assertEquals(ProteinRangeCalculator.WarningState.ABOVE,
                ProteinRangeCalculator.classifyIntake(new BigDecimal("91.01"), range));
    }

    private static void assertRange(double weight, int sessions, int lower, int upper) {
        var range = ProteinRangeCalculator.calculate(weight, sessions);
        assertEquals(lower, range.lowerGrams());
        assertEquals(upper, range.upperGrams());
    }

    private static WorkoutSession session(LocalDate date) {
        return new WorkoutSession(UUID.randomUUID(), WorkoutSession.SessionType.MIXED,
                date.toString(), "2026-12-02T12:00:00Z");
    }
}

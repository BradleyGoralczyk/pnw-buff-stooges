package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.LiftingSet;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkoutCalendarServiceTest {
    private final WorkoutCalendarService service = new WorkoutCalendarService();

    @Test
    void buildsMondayToSundayGridAcrossTwelveMonthsAndIncludesToday() {
        Profile profile = profile();
        LocalDate today = LocalDate.of(2026, 1, 2);
        WorkoutSession todaySession = session(today, 1);
        profile.setWorkoutSessions(List.of(todaySession));

        WorkoutCalendarService.CalendarData data = service.build(profile, today);

        assertEquals(LocalDate.of(2025, 1, 3), data.start());
        assertEquals(today, data.end());
        assertEquals(13, data.months().size()); // A rolling year may span partial months at both ends.
        assertEquals(YearMonth.of(2025, 1), data.months().get(0).month());
        assertEquals(java.time.DayOfWeek.MONDAY, data.days().get(0).date().getDayOfWeek());
        WorkoutCalendarService.Day day = data.days().stream()
                .filter(value -> value.date().equals(today)).findFirst().orElseThrow();
        assertEquals(1, day.intensity());
        assertEquals(16, day.activityScore());
        assertEquals(0, data.days().stream().filter(value -> value.date().equals(today.minusDays(1)))
                .findFirst().orElseThrow().intensity());
    }

    @Test
    void combinesDurationAndLoggedExerciseVolumeIntoDarkerLevels() {
        Profile profile = profile();
        LocalDate today = LocalDate.of(2026, 6, 15);
        WorkoutSession session = session(today, 4);
        session.setStartTime("2026-06-15T10:00:00Z");
        session.setEndTime("2026-06-15T11:10:00Z");
        profile.setWorkoutSessions(List.of(session));

        WorkoutCalendarService.Day day = service.build(profile, today).days().stream()
                .filter(value -> value.date().equals(today)).findFirst().orElseThrow();

        assertEquals(134, day.activityScore());
        assertEquals(4, day.intensity());
        assertEquals(70, day.durationMinutes());
        assertEquals(4, day.exerciseCount());
        assertEquals(1, day.sessionCount());
    }

    @Test
    void excludesSessionsOutsideTrailingYearAndIgnoresMalformedDates() {
        Profile profile = profile();
        LocalDate today = LocalDate.of(2026, 3, 1);
        WorkoutSession old = session(today.minusYears(1), 1);
        WorkoutSession invalid = session(today, 1);
        invalid.setDate("not-a-date");
        profile.setWorkoutSessions(List.of(old, invalid));

        WorkoutCalendarService.CalendarData data = service.build(profile, today);

        assertEquals(0, data.days().stream().filter(value -> value.intensity() > 0).count());
    }

    @Test
    void buildsOnlyAnRequestedMonthAndSummarizesHistoricWorkoutStreaks() {
        Profile profile = profile();
        LocalDate januaryFirst = LocalDate.of(2025, 1, 1);
        WorkoutSession januaryFirstSession = session(januaryFirst, 1);
        WorkoutSession januarySecondSession = session(januaryFirst.plusDays(1), 2);
        WorkoutSession januaryFourthSession = session(januaryFirst.plusDays(3), 1);
        WorkoutSession outsideMonth = session(januaryFirst.plusMonths(2), 1);
        profile.setWorkoutSessions(List.of(januaryFirstSession, januarySecondSession,
                januaryFourthSession, outsideMonth));

        LocalDate end = LocalDate.of(2025, 1, 31);
        WorkoutCalendarService.CalendarData data = service.buildRange(profile, januaryFirst, end);
        WorkoutCalendarService.RangeSummary summary = service.summarizeRange(profile, januaryFirst, end);

        assertEquals(januaryFirst, data.start());
        assertEquals(end, data.end());
        assertEquals(3, data.days().stream().filter(value -> value.inRange() && value.sessionCount() > 0).count());
        assertEquals(3, summary.workoutDays());
        assertEquals(3, summary.longestStreak());
    }

    @Test
    void validatesRequestedCalendarRange() {
        Profile profile = profile();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.buildRange(profile, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1)));
    }

    private Profile profile() {
        return new Profile(UUID.randomUUID(), "Calendar test", Profile.Sex.MALE,
                170, 70, Profile.UnitPreference.METRIC);
    }

    private WorkoutSession session(LocalDate date, int setCount) {
        WorkoutSession session = new WorkoutSession(UUID.randomUUID(), WorkoutSession.SessionType.LIFTING,
                date.toString(), "2026-06-15T10:00:00Z");
        session.setLiftingSets(java.util.stream.IntStream.range(0, setCount)
                .mapToObj(index -> new LiftingSet(UUID.randomUUID(), "Exercise " + index, 20, 10)).toList());
        return session;
    }
}

package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds daily workout activity for a trailing twelve-month calendar. */
public class WorkoutCalendarService {
    public static final int MONTHS = 12;
    private static final int MINUTES_PER_EXERCISE = 15;

    public CalendarData build(Profile profile, LocalDate today) {
        LocalDate start = today.minusMonths(MONTHS).plusDays(1);
        return buildRange(profile, start, today);
    }

    /** Builds only the requested inclusive calendar range. */
    public CalendarData buildRange(Profile profile, LocalDate start, LocalDate end) {
        if (profile == null) throw new IllegalArgumentException("Profile is required.");
        if (start == null || end == null) throw new IllegalArgumentException("Calendar range dates are required.");
        if (start.isAfter(end)) throw new IllegalArgumentException("Calendar start must not be after its end.");

        Map<LocalDate, DailyActivity> activity = new HashMap<>();
        for (WorkoutSession session : profile.getWorkoutSessions()) {
            LocalDate date = parseDate(session.getDate());
            if (date == null || date.isBefore(start) || date.isAfter(end)) continue;
            activity.computeIfAbsent(date, ignored -> new DailyActivity()).add(session);
        }

        LocalDate gridStart = start.with(java.time.temporal.TemporalAdjusters.previousOrSame(
                java.time.DayOfWeek.MONDAY));
        LocalDate gridEnd = end.with(java.time.temporal.TemporalAdjusters.nextOrSame(
                java.time.DayOfWeek.SUNDAY));
        List<Day> days = new ArrayList<>();
        for (LocalDate date = gridStart; !date.isAfter(gridEnd); date = date.plusDays(1)) {
            DailyActivity daily = activity.getOrDefault(date, new DailyActivity());
            int score = daily.score();
            days.add(new Day(date, score, intensity(score), !date.isBefore(start) && !date.isAfter(end),
                    daily.durationMinutes, daily.exercises.size(), daily.durationKnown, daily.sessionCount));
        }
        List<Month> months = new ArrayList<>();
        YearMonth month = YearMonth.from(start);
        YearMonth lastMonth = YearMonth.from(end);
        while (!month.isAfter(lastMonth)) {
            LocalDate firstDay = month.atDay(1);
            int weekIndex = (int) Duration.between(gridStart.atStartOfDay(), firstDay.atStartOfDay()).toDays() / 7;
            months.add(new Month(month, weekIndex));
            month = month.plusMonths(1);
        }
        return new CalendarData(start, end, List.copyOf(days), List.copyOf(months));
    }

    public RangeSummary summarizeRange(Profile profile, LocalDate start, LocalDate end) {
        if (profile == null) throw new IllegalArgumentException("Profile is required.");
        if (start == null || end == null) throw new IllegalArgumentException("Calendar range dates are required.");
        if (start.isAfter(end)) throw new IllegalArgumentException("Calendar start must not be after its end.");
        Set<LocalDate> workoutDates = new HashSet<>();
        for (WorkoutSession session : profile.getWorkoutSessions()) {
            LocalDate date = parseDate(session.getDate());
            if (date != null && !date.isBefore(start) && !date.isAfter(end)) {
                workoutDates.add(date);
            }
        }

        int longest = 0;
        int current = 0;
        LocalDate previous = null;
        for (LocalDate date : workoutDates.stream().sorted().toList()) {
            if (previous == null) {
                current = 1;
            } else {
                long gap = java.time.temporal.ChronoUnit.DAYS.between(previous, date);
                current = gap <= 2 ? current + 1 : 1;
            }
            longest = Math.max(longest, current);
            previous = date;
        }
        return new RangeSummary(workoutDates.size(), longest);
    }

    private static final class DailyActivity {
        private final Set<String> exercises = new HashSet<>();
        private int durationMinutes;
        private int entryCount;
        private int sessionCount;
        private boolean durationKnown;

        private void add(WorkoutSession session) {
            sessionCount++;
            if (session.getLiftingSets() != null) {
                session.getLiftingSets().stream().map(set -> set.getExerciseName()).filter(WorkoutCalendarService::hasText)
                        .map(String::trim).forEach(exercises::add);
                entryCount += session.getLiftingSets().size();
            }
            if (session.getCardioEntries() != null) {
                session.getCardioEntries().stream().map(entry -> entry.getActivityName())
                        .filter(WorkoutCalendarService::hasText).map(String::trim).forEach(exercises::add);
                entryCount += session.getCardioEntries().size();
            }
            try {
                if (session.getStartTime() != null && session.getEndTime() != null) {
                    long elapsed = Duration.between(Instant.parse(session.getStartTime()),
                            Instant.parse(session.getEndTime())).toMinutes();
                    durationMinutes += (int) Math.max(0, Math.min(Integer.MAX_VALUE - durationMinutes, elapsed));
                    durationKnown = true;
                }
            } catch (DateTimeParseException ignored) {
                // Missing or malformed timestamps do not hide the logged activity summary.
            }
        }

        private int score() {
            return sessionCount == 0 ? 0 : Math.max(1, durationMinutes + exercises.size() * MINUTES_PER_EXERCISE + entryCount);
        }
    }

    private static boolean hasText(String value) { return value != null && !value.isBlank(); }

    private int intensity(int score) {
        if (score == 0) return 0;
        if (score < 30) return 1;
        if (score < 60) return 2;
        if (score < 90) return 3;
        return 4;
    }

    private LocalDate parseDate(String value) {
        try { return LocalDate.parse(value); }
        catch (DateTimeParseException | NullPointerException ignored) { return null; }
    }

    public record Day(LocalDate date, int activityScore, int intensity, boolean inRange,
                      int durationMinutes, int exerciseCount, boolean durationKnown, int sessionCount) {}
    public record Month(YearMonth month, int weekIndex) {}
    public record CalendarData(LocalDate start, LocalDate end, List<Day> days, List<Month> months) {}
    public record RangeSummary(int workoutDays, int longestStreak) {}
}

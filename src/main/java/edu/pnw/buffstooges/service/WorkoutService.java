package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.CardioEntry;
import edu.pnw.buffstooges.model.LiftingSet;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.model.WorkoutSession.SessionType;
import edu.pnw.buffstooges.storage.ProfileStore;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** JavaFX-independent workout-session rules and profile persistence. */
public class WorkoutService {
    private final ProfileStore store;
    private final Clock clock;

    public WorkoutService(ProfileStore store) {
        this(store, Clock.systemDefaultZone());
    }

    public WorkoutService(ProfileStore store, Clock clock) {
        this.store = Objects.requireNonNull(store, "store");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<WorkoutSession> listSessions(UUID profileId) throws IOException {
        return List.copyOf(loadProfile(profileId).getWorkoutSessions());
    }

    public WorkoutSession startSession(UUID profileId, SessionType type) throws IOException {
        return startSession(profileId, type, null);
    }

    public WorkoutSession startSession(UUID profileId, UUID planId) throws IOException {
        if (planId == null) {
            return startSession(profileId, SessionType.MIXED);
        }
        return startSession(profileId, SessionType.MIXED, planId);
    }

    public WorkoutSession startSession(UUID profileId, SessionType type, UUID planId) throws IOException {
        Objects.requireNonNull(type, "type");
        Profile profile = loadProfile(profileId);
        if (profile.getWorkoutSessions().stream().anyMatch(WorkoutSession::isActive)) {
            throw new IllegalArgumentException("Finish the active workout before starting another.");
        }
        Instant now = clock.instant();
        ZoneId zone = clock.getZone();
        String date = DateTimeFormatter.ISO_LOCAL_DATE.format(now.atZone(zone).toLocalDate());
        String start = DateTimeFormatter.ISO_INSTANT.format(now);
        WorkoutSession session = new WorkoutSession(UUID.randomUUID(), type, date, start);
        if (planId != null) {
            var plan = profile.getWorkoutPlans().stream().filter(candidate -> candidate.getId().equals(planId))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Workout plan no longer exists."));
            session.setPlanName(plan.getName());
            session.setPlannedExerciseNames(plan.getExerciseNames());
            WorkoutPlanService planService = new WorkoutPlanService(store);
            session.setType(planService.derivePlanType(plan));
        }
        profile.getWorkoutSessions().add(session);
        store.save(profile);
        return session;
    }

    public WorkoutSession finishSession(UUID profileId, UUID sessionId) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        if (!session.isActive()) throw new IllegalArgumentException("Workout is already finished.");
        session.setType(session.deriveTypeFromContents());
        session.setEndTime(DateTimeFormatter.ISO_INSTANT.format(clock.instant()));
        store.save(profile);
        return session;
    }

    /** Cancels an empty active workout without adding it to workout history. */
    public void cancelEmptySession(UUID profileId, UUID sessionId) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        if (!session.isActive()) throw new IllegalArgumentException("Workout is already finished.");
        if (!session.getLiftingSets().isEmpty() || !session.getCardioEntries().isEmpty()) {
            throw new IllegalArgumentException("A workout with recorded activity cannot be canceled.");
        }
        profile.getWorkoutSessions().remove(session);
        store.save(profile);
    }

    public LiftingSet addLiftingSet(UUID profileId, UUID sessionId, String exerciseName,
                                    double weightKilograms, int reps) throws IOException {
        validateName(exerciseName, "Exercise");
        validateWeight(weightKilograms);
        validatePositiveInteger(reps, "Reps");
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        ensureActive(session);
        LiftingSet set = new LiftingSet(UUID.randomUUID(), exerciseName.trim(), weightKilograms, reps);
        session.getLiftingSets().add(set);
        session.setType(session.deriveTypeFromContents());
        store.save(profile);
        return set;
    }

    public LiftingSet updateLiftingSet(UUID profileId, UUID sessionId, UUID setId,
                                       String exerciseName, double weightKilograms, int reps) throws IOException {
        validateName(exerciseName, "Exercise");
        validateWeight(weightKilograms);
        validatePositiveInteger(reps, "Reps");
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        ensureActive(session);
        LiftingSet set = findLiftingSet(session, setId);
        set.setExerciseName(exerciseName.trim());
        set.setWeightKilograms(weightKilograms);
        set.setReps(reps);
        session.setType(session.deriveTypeFromContents());
        store.save(profile);
        return set;
    }

    public void deleteLiftingSet(UUID profileId, UUID sessionId, UUID setId) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        ensureActive(session);
        if (!session.getLiftingSets().removeIf(set -> set.getId().equals(setId))) {
            throw new IllegalArgumentException("Lifting set no longer exists.");
        }
        session.setType(session.deriveTypeFromContents());
        store.save(profile);
    }

    public CardioEntry addCardioEntry(UUID profileId, UUID sessionId, String activityName,
                                      int durationSeconds) throws IOException {
        validateName(activityName, "Cardio activity");
        validatePositiveInteger(durationSeconds, "Cardio duration");
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        ensureActive(session);
        CardioEntry entry = new CardioEntry(UUID.randomUUID(), activityName.trim(), durationSeconds);
        session.getCardioEntries().add(entry);
        session.setType(session.deriveTypeFromContents());
        store.save(profile);
        return entry;
    }

    public CardioEntry updateCardioEntry(UUID profileId, UUID sessionId, UUID entryId,
                                         String activityName, int durationSeconds) throws IOException {
        validateName(activityName, "Cardio activity");
        validatePositiveInteger(durationSeconds, "Cardio duration");
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        ensureActive(session);
        CardioEntry entry = findCardioEntry(session, entryId);
        entry.setActivityName(activityName.trim());
        entry.setDurationSeconds(durationSeconds);
        session.setType(session.deriveTypeFromContents());
        store.save(profile);
        return entry;
    }

    public void deleteCardioEntry(UUID profileId, UUID sessionId, UUID entryId) throws IOException {
        Profile profile = loadProfile(profileId);
        WorkoutSession session = findSession(profile, sessionId);
        ensureActive(session);
        if (!session.getCardioEntries().removeIf(entry -> entry.getId().equals(entryId))) {
            throw new IllegalArgumentException("Cardio entry no longer exists.");
        }
        session.setType(session.deriveTypeFromContents());
        store.save(profile);
    }

    public static int parsePositiveInteger(String text, String fieldName) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value <= 0) throw new NumberFormatException();
            return value;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(fieldName + " must be a whole number greater than zero.");
        }
    }

    public static double parsePositiveWeight(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            if (!Double.isFinite(value) || value <= 0) throw new NumberFormatException();
            return value;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Weight must be a number greater than zero.");
        }
    }

    public static double parsePositiveDurationMinutes(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            if (!Double.isFinite(value) || value <= 0) throw new NumberFormatException();
            return value;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Cardio duration must be a number greater than zero.");
        }
    }

    private Profile loadProfile(UUID profileId) throws IOException {
        Objects.requireNonNull(profileId, "profileId");
        return store.loadAll().stream().filter(profile -> profile.getId().equals(profileId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
    }

    private static WorkoutSession findSession(Profile profile, UUID sessionId) {
        Objects.requireNonNull(sessionId, "sessionId");
        return profile.getWorkoutSessions().stream().filter(session -> session.getId().equals(sessionId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Workout session no longer exists."));
    }

    private static LiftingSet findLiftingSet(WorkoutSession session, UUID setId) {
        return session.getLiftingSets().stream().filter(set -> set.getId().equals(setId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Lifting set no longer exists."));
    }

    private static CardioEntry findCardioEntry(WorkoutSession session, UUID entryId) {
        return session.getCardioEntries().stream().filter(entry -> entry.getId().equals(entryId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cardio entry no longer exists."));
    }

    private static void ensureActive(WorkoutSession session) {
        if (!session.isActive()) throw new IllegalArgumentException("A finished workout cannot be edited.");
    }

    private static void validateName(String value, String fieldName) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(fieldName + " is required.");
    }

    private static void validateWeight(double weightKilograms) {
        if (!Double.isFinite(weightKilograms) || weightKilograms <= 0) {
            throw new IllegalArgumentException("Weight must be a number greater than zero.");
        }
    }

    private static void validatePositiveInteger(int value, String fieldName) {
        if (value <= 0) throw new IllegalArgumentException(fieldName + " must be greater than zero.");
    }
}

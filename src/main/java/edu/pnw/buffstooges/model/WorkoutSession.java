package edu.pnw.buffstooges.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** A workout session owned by a profile. */
public class WorkoutSession {
    private UUID id;
    private SessionType type;
    private String date;
    private String startTime;
    private String endTime;
    private String planName;
    private List<String> plannedExerciseNames = new ArrayList<>();
    private List<LiftingSet> liftingSets = new ArrayList<>();
    private List<CardioEntry> cardioEntries = new ArrayList<>();

    public WorkoutSession() {}

    public WorkoutSession(UUID id, SessionType type, String date, String startTime) {
        this.id = id;
        this.type = type;
        this.date = date;
        this.startTime = startTime;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public SessionType getType() { return type; }
    public void setType(SessionType type) { this.type = type; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public List<String> getPlannedExerciseNames() { return plannedExerciseNames; }
    public void setPlannedExerciseNames(List<String> names) {
        this.plannedExerciseNames = names == null ? new ArrayList<>() : new ArrayList<>(names);
    }
    public List<LiftingSet> getLiftingSets() { return liftingSets; }
    public void setLiftingSets(List<LiftingSet> liftingSets) { this.liftingSets = liftingSets; }
    public List<CardioEntry> getCardioEntries() { return cardioEntries; }
    public void setCardioEntries(List<CardioEntry> cardioEntries) { this.cardioEntries = cardioEntries; }
    @JsonIgnore
    public boolean isActive() { return endTime == null; }

    @JsonIgnore
    public SessionType deriveTypeFromContents() {
        boolean hasLifting = !liftingSets.isEmpty();
        boolean hasCardio = !cardioEntries.isEmpty();
        if (hasLifting && hasCardio) {
            return SessionType.MIXED;
        }
        if (hasLifting) {
            return SessionType.LIFTING;
        }
        if (hasCardio) {
            return SessionType.CARDIO;
        }
        return SessionType.MIXED;
    }

    @JsonIgnore
    public String getNextPlannedExerciseName() {
        if (plannedExerciseNames.isEmpty()) {
            return null;
        }
        Map<String, Long> loggedCounts = new HashMap<>();
        liftingSets.stream().map(LiftingSet::getExerciseName).filter(name -> name != null)
                .forEach(name -> loggedCounts.merge(name.toLowerCase(Locale.ROOT), 1L, Long::sum));
        cardioEntries.stream().map(CardioEntry::getActivityName).filter(name -> name != null)
                .forEach(name -> loggedCounts.merge(name.toLowerCase(Locale.ROOT), 1L, Long::sum));
        Map<String, Long> plannedOccurrences = new HashMap<>();
        for (String plannedName : plannedExerciseNames) {
            if (plannedName == null) return null;
            String key = plannedName.toLowerCase(Locale.ROOT);
            long occurrence = plannedOccurrences.merge(key, 1L, Long::sum);
            if (loggedCounts.getOrDefault(key, 0L) < occurrence) {
                return plannedName;
            }
        }
        return null;
    }

    public enum SessionType {
        LIFTING, CARDIO, MIXED
    }
}

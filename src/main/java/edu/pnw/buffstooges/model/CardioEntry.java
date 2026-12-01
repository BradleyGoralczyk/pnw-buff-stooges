package edu.pnw.buffstooges.model;

import java.util.UUID;

/** A cardio entry stored with duration in seconds. */
public class CardioEntry {
    private UUID id;
    private String activityName;
    private int durationSeconds;

    public CardioEntry() {}

    public CardioEntry(UUID id, String activityName, int durationSeconds) {
        this.id = id;
        this.activityName = activityName;
        this.durationSeconds = durationSeconds;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
}

package edu.pnw.buffstooges.model;

/** Per-profile channel for workout alerts. */
public enum NotificationPreference {
    DESKTOP("Desktop notification"), IN_APP("In-app notification");

    private final String label;

    NotificationPreference(String label) { this.label = label; }

    @Override public String toString() { return label; }
}

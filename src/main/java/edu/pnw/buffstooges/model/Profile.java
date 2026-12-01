package edu.pnw.buffstooges.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A locally stored user and the data owned by that user. */
public class Profile {
    private UUID id;
    private String name;
    private Sex sex;
    private double height;
    private double weight;
    private UnitPreference preferredUnits;
    private List<Object> workoutSessions = new ArrayList<>();
    private List<Object> foodEntries = new ArrayList<>();

    public Profile() {
    }

    public Profile(UUID id, String name, Sex sex, double height, double weight,
                   UnitPreference preferredUnits) {
        this.id = id;
        this.name = name;
        this.sex = sex;
        this.height = height;
        this.weight = weight;
        this.preferredUnits = preferredUnits;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Sex getSex() { return sex; }
    public void setSex(Sex sex) { this.sex = sex; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public UnitPreference getPreferredUnits() { return preferredUnits; }
    public void setPreferredUnits(UnitPreference preferredUnits) { this.preferredUnits = preferredUnits; }
    public List<Object> getWorkoutSessions() { return workoutSessions; }
    public void setWorkoutSessions(List<Object> workoutSessions) { this.workoutSessions = workoutSessions; }
    public List<Object> getFoodEntries() { return foodEntries; }
    public void setFoodEntries(List<Object> foodEntries) { this.foodEntries = foodEntries; }

    public enum Sex {
        MALE("Male"), FEMALE("Female");
        private final String label;
        Sex(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum UnitPreference {
        IMPERIAL("Imperial"), METRIC("Metric");
        private final String label;
        UnitPreference(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }
}

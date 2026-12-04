package edu.pnw.buffstooges.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import edu.pnw.buffstooges.model.Exercise;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A locally stored user and the data owned by that user. */
public class Profile {
    public static final int CURRENT_STORAGE_VERSION = 7;
    public static final int DEFAULT_HYDRATION_REMINDER_INTERVAL_MINUTES = 20;

    // Missing dataVersion is invalid; automatic migration is deferred until the model stabilizes.
    private int dataVersion;
    private UUID id;
    private String name;
    private Sex sex;
    private double heightCentimeters;
    private double weightKilograms;
    private UnitPreference preferredUnits;
    private List<WorkoutSession> workoutSessions = new ArrayList<>();
    private List<FoodEntry> foodEntries = new ArrayList<>();
    private List<WorkoutPlan> workoutPlans = new ArrayList<>();
    private List<Exercise> customExercises = new ArrayList<>();
    private BigDecimal lowerCalorieTarget = BigDecimal.ZERO;
    private BigDecimal upperCalorieTarget = BigDecimal.ZERO;
    private NotificationPreference notificationPreference = NotificationPreference.DESKTOP;
    private int hydrationReminderIntervalMinutes = DEFAULT_HYDRATION_REMINDER_INTERVAL_MINUTES;

    public Profile() {
    }

    public Profile(UUID id, String name, Sex sex, double heightCentimeters, double weightKilograms,
                   UnitPreference preferredUnits) {
        this.dataVersion = CURRENT_STORAGE_VERSION;
        this.id = id;
        this.name = name;
        this.sex = sex;
        this.heightCentimeters = heightCentimeters;
        this.weightKilograms = weightKilograms;
        this.preferredUnits = preferredUnits;
    }

    public int getDataVersion() { return dataVersion; }
    public void setDataVersion(int dataVersion) { this.dataVersion = dataVersion; }
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Sex getSex() { return sex; }
    public void setSex(Sex sex) { this.sex = sex; }
    /** Returns canonical stored height in centimeters, regardless of preferred units. */
    @JsonProperty("height")
    public double getHeightCentimeters() { return heightCentimeters; }
    @JsonProperty("height")
    public void setHeightCentimeters(double heightCentimeters) { this.heightCentimeters = heightCentimeters; }
    /** Returns canonical stored weight in kilograms, regardless of preferred units. */
    @JsonProperty("weight")
    public double getWeightKilograms() { return weightKilograms; }
    @JsonProperty("weight")
    public void setWeightKilograms(double weightKilograms) { this.weightKilograms = weightKilograms; }
    public UnitPreference getPreferredUnits() { return preferredUnits; }
    public void setPreferredUnits(UnitPreference preferredUnits) { this.preferredUnits = preferredUnits; }
    public List<WorkoutSession> getWorkoutSessions() { return workoutSessions; }
    public void setWorkoutSessions(List<WorkoutSession> workoutSessions) { this.workoutSessions = workoutSessions; }
    public List<FoodEntry> getFoodEntries() { return foodEntries; }
    public void setFoodEntries(List<FoodEntry> foodEntries) { this.foodEntries = foodEntries; }
    public List<WorkoutPlan> getWorkoutPlans() { return workoutPlans; }
    public void setWorkoutPlans(List<WorkoutPlan> workoutPlans) {
        this.workoutPlans = workoutPlans == null ? new ArrayList<>() : workoutPlans;
    }
    public List<Exercise> getCustomExercises() { return customExercises; }
    public void setCustomExercises(List<Exercise> customExercises) {
        this.customExercises = customExercises == null ? new ArrayList<>() : customExercises;
    }
    public BigDecimal getLowerCalorieTarget() { return lowerCalorieTarget; }
    public void setLowerCalorieTarget(BigDecimal lowerCalorieTarget) {
        this.lowerCalorieTarget = lowerCalorieTarget == null ? BigDecimal.ZERO : lowerCalorieTarget;
    }
    public BigDecimal getUpperCalorieTarget() { return upperCalorieTarget; }
    public void setUpperCalorieTarget(BigDecimal upperCalorieTarget) {
        this.upperCalorieTarget = upperCalorieTarget == null ? BigDecimal.ZERO : upperCalorieTarget;
    }
    public NotificationPreference getNotificationPreference() { return notificationPreference; }
    public void setNotificationPreference(NotificationPreference notificationPreference) {
        this.notificationPreference = notificationPreference == null
                ? NotificationPreference.DESKTOP : notificationPreference;
    }
    public int getHydrationReminderIntervalMinutes() { return hydrationReminderIntervalMinutes; }
    public void setHydrationReminderIntervalMinutes(int minutes) {
        if (minutes <= 0) throw new IllegalArgumentException("Hydration reminder interval must be greater than zero.");
        this.hydrationReminderIntervalMinutes = minutes;
    }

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

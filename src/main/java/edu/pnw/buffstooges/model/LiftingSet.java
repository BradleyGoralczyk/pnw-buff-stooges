package edu.pnw.buffstooges.model;

import java.util.UUID;

/** A lifting set stored with weight in kilograms. */
public class LiftingSet {
    private UUID id;
    private String exerciseName;
    private double weightKilograms;
    private int reps;

    public LiftingSet() {}

    public LiftingSet(UUID id, String exerciseName, double weightKilograms, int reps) {
        this.id = id;
        this.exerciseName = exerciseName;
        this.weightKilograms = weightKilograms;
        this.reps = reps;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }
    public double getWeightKilograms() { return weightKilograms; }
    public void setWeightKilograms(double weightKilograms) { this.weightKilograms = weightKilograms; }
    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }
}

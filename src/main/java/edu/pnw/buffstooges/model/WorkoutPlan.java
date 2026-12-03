package edu.pnw.buffstooges.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A reusable, named list of exercises in a chosen order. */
public class WorkoutPlan {
    private UUID id;
    private String name;
    private List<String> exerciseNames = new ArrayList<>();

    public WorkoutPlan() {
    }

    public WorkoutPlan(UUID id, String name, List<String> exerciseNames) {
        this.id = id;
        this.name = name;
        this.exerciseNames = new ArrayList<>(exerciseNames);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getExerciseNames() {
        return exerciseNames;
    }

    public void setExerciseNames(List<String> exerciseNames) {
        this.exerciseNames = new ArrayList<>(exerciseNames);
    }

    @Override
    public String toString() {
        return name == null ? "Workout plan" : name;
    }
}

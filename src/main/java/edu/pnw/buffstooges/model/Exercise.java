package edu.pnw.buffstooges.model;

import java.util.List;

/** A built-in exercise and the muscle groups it trains. */
public class Exercise {
    private final String name;
    private final String equipment;
    private final String description;
    private final List<MuscleGroup> muscleGroups;

    public Exercise(String name, String equipment, String description, List<MuscleGroup> muscleGroups) {
        this.name = name;
        this.equipment = equipment;
        this.description = description;
        this.muscleGroups = List.copyOf(muscleGroups);
    }

    public String getName() {
        return name;
    }

    public String getEquipment() {
        return equipment;
    }

    public String getDescription() {
        return description;
    }

    public List<MuscleGroup> getMuscleGroups() {
        return muscleGroups;
    }

    public enum MuscleGroup {
        ARMS("Arms"),
        CHEST("Chest"),
        CORE("Core"),
        GLUTES("Glutes"),
        UPPER_LEGS("Upper Legs"),
        LOWER_LEGS("Lower Legs"),
        SHOULDERS("Shoulders"),
        BACK("Back");

        private final String label;

        MuscleGroup(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}

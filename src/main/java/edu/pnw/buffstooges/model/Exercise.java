package edu.pnw.buffstooges.model;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A built-in exercise and the muscle groups it trains. */
public class Exercise {
    public enum Type { STRENGTH, CARDIO }

    private String name;
    private String equipment;
    private String description;
    private List<MuscleGroup> muscleGroups = List.of();
    private Type type = Type.STRENGTH;

    public Exercise(String name, String equipment, String description, List<MuscleGroup> muscleGroups) {
        this(name, equipment, description, muscleGroups, Type.STRENGTH);
    }

    @JsonCreator
    public Exercise(@JsonProperty("name") String name, @JsonProperty("equipment") String equipment,
                    @JsonProperty("description") String description,
                    @JsonProperty("muscleGroups") List<MuscleGroup> muscleGroups,
                    @JsonProperty("type") Type type) {
        this.name = name;
        this.equipment = equipment;
        this.description = description;
        this.muscleGroups = List.copyOf(muscleGroups);
        this.type = type == null ? Type.STRENGTH : type;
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

    public Type getType() { return type; }
    public void setName(String name) { this.name = name; }
    public void setEquipment(String equipment) { this.equipment = equipment; }
    public void setDescription(String description) { this.description = description; }
    public void setMuscleGroups(List<MuscleGroup> muscleGroups) {
        this.muscleGroups = muscleGroups == null ? List.of() : List.copyOf(muscleGroups);
    }
    public void setType(Type type) { this.type = type == null ? Type.STRENGTH : type; }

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

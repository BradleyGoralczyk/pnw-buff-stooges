package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.Exercise.MuscleGroup;

import java.util.List;

/** Fixed, offline exercise catalog used by FR2. */
public class ExerciseLibrary {
    private final List<Exercise> exercises = List.of(
            exercise("Barbell Bench Press", "Barbell and bench",
                    "Lower the bar with control to the chest, then press it overhead.",
                    MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
            exercise("Push-Up", "None",
                    "Keep a straight body line and lower and press through the hands.",
                    MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.CORE),
            exercise("Incline Dumbbell Press", "Dumbbells and incline bench",
                    "Press a dumbbell in each hand from a set incline position.",
                    MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
            exercise("Pull-Up", "Pull-up bar",
                    "Pull the body upward until the chin clears the bar.",
                    MuscleGroup.BACK, MuscleGroup.ARMS),
            exercise("Lat Pulldown", "Cable machine",
                    "Pull the bar toward the upper chest with the torso steady.",
                    MuscleGroup.BACK, MuscleGroup.ARMS),
            exercise("Seated Cable Row", "Cable machine",
                    "Row the handle toward the torso while keeping the spine neutral.",
                    MuscleGroup.BACK, MuscleGroup.ARMS),
            exercise("Reverse Fly", "Dumbbells",
                    "Raise the arms outward with a slight elbow bend to work the rear shoulders.",
                    MuscleGroup.SHOULDERS, MuscleGroup.BACK),
            exercise("Face Pull", "Cable machine and rope",
                    "Pull the rope toward the face while spreading the handles.",
                    MuscleGroup.SHOULDERS, MuscleGroup.BACK),
            exercise("Overhead Press", "Barbell or dumbbells",
                    "Press the weight from shoulder height to a straight-arm position.",
                    MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
            exercise("Lateral Raise", "Dumbbells",
                    "Raise the weights outward to shoulder height with control.",
                    MuscleGroup.SHOULDERS),
            exercise("Biceps Curl", "Dumbbells",
                    "Curl the weights toward the shoulders without swinging the torso.",
                    MuscleGroup.ARMS),
            exercise("Triceps Pushdown", "Cable machine",
                    "Extend the elbows to press the handle downward.",
                    MuscleGroup.ARMS),
            exercise("Plank", "None",
                    "Hold a rigid straight line from the shoulders through the heels.",
                    MuscleGroup.CORE),
            exercise("Crunch", "Exercise mat",
                    "Lift the upper torso while keeping the lower back in contact with the mat.",
                    MuscleGroup.CORE),
            exercise("Hanging Knee Raise", "Pull-up bar",
                    "Raise bent knees toward the torso with a controlled swing.",
                    MuscleGroup.CORE),
            exercise("Barbell Squat", "Barbell and rack",
                    "Squat with the torso stable and stand by extending the hips and knees.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Front Squat", "Barbell and rack",
                    "Hold the bar across the front shoulders and squat with an upright torso.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES, MuscleGroup.CORE),
            exercise("Walking Lunge", "Dumbbells or body weight",
                    "Step forward and lower until both knees are bent, then continue forward.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Hip Thrust", "Barbell and bench",
                    "Drive the hips upward with the upper back supported by a bench.",
                    MuscleGroup.GLUTES, MuscleGroup.UPPER_LEGS),
            exercise("Romanian Deadlift", "Barbell or dumbbells",
                    "Hinge at the hips with a neutral spine while lowering the weights.",
                    MuscleGroup.GLUTES, MuscleGroup.UPPER_LEGS),
            exercise("Leg Curl", "Leg-curl machine",
                    "Curl the legs against the machine pads and return with control.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Leg Press", "Leg-press machine",
                    "Press the platform away while keeping the lower back supported.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Standing Calf Raise", "Calf-raise machine or step",
                    "Rise onto the toes, pause, and lower the heels.",
                    MuscleGroup.LOWER_LEGS),
            exercise("Seated Calf Raise", "Seated calf-raise machine",
                    "Raise the forefoot against the padded resistance and lower slowly.",
                    MuscleGroup.LOWER_LEGS)
    );

    public List<Exercise> getAllExercises() {
        return exercises;
    }

    private static Exercise exercise(String name, String equipment, String description,
                                     MuscleGroup... muscleGroups) {
        return new Exercise(name, equipment, description, List.of(muscleGroups));
    }
}

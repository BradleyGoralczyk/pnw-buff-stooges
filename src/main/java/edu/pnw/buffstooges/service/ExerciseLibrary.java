package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.Exercise.MuscleGroup;

import java.util.List;

/** Fixed, offline exercise catalog used by FR2. */
public class ExerciseLibrary {
    private final List<Exercise> exercises = List.of(
            exercise("Barbell Bench Press", "Barbell and bench",
                    "Lie flat on the bench with feet planted and grip the bar slightly wider than shoulder width. "
                            + "Unrack it above the chest, lower the bar with elbows at a controlled angle, touch the lower chest lightly, "
                            + "then press the bar upward to the starting position.",
                    MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
            exercise("Push-Up", "None",
                    "Start in a straight-arm plank with hands slightly wider than shoulder width. "
                            + "Bend the elbows to lower the chest toward the floor while keeping the body straight, "
                            + "then push through the palms to return to the start.",
                    MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.CORE),
            exercise("Incline Dumbbell Press", "Dumbbells and incline bench",
                    "Set the bench to a moderate incline and hold one dumbbell in each hand beside the upper chest "
                            + "with palms facing forward. Press both weights upward until the arms are extended, pause, "
                            + "and lower them under control to the starting position.",
                    MuscleGroup.CHEST, MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
            exercise("Pull-Up", "Pull-up bar",
                    "Hang from the bar with an overhand grip and begin with the shoulders down from the ears. "
                            + "Pull the elbows toward the floor and drive the chest toward the bar until the chin clears it, "
                            + "then lower yourself slowly to a full hang.",
                    MuscleGroup.BACK, MuscleGroup.ARMS),
            exercise("Lat Pulldown", "Cable machine",
                    "Secure the thighs under the pad and grip the bar wider than shoulder width. "
                            + "Draw the shoulder blades down, pull the bar toward the upper chest while keeping the torso still, "
                            + "pause, and return the bar to the start with control.",
                    MuscleGroup.BACK, MuscleGroup.ARMS),
            exercise("Seated Cable Row", "Cable machine",
                    "Sit upright with knees slightly bent and reach forward to take the handle. "
                            + "Pull the handle toward the lower ribs while squeezing the shoulder blades together, "
                            + "then extend the arms forward and let the shoulder blades move forward without rounding the torso.",
                    MuscleGroup.BACK, MuscleGroup.ARMS),
            exercise("Reverse Fly", "Dumbbells",
                    "Lean forward while holding a dumbbell in each hand with a slight bend in the elbows. "
                            + "Raise the weights out to the sides until the upper arms are level with the torso, "
                            + "pause, and lower them under control.",
                    MuscleGroup.SHOULDERS, MuscleGroup.BACK),
            exercise("Face Pull", "Cable machine and rope",
                    "Set the cable at face height and hold the rope with palms facing inward. "
                            + "Step back into a stable stance, pull the rope toward the forehead, and spread the ends as the elbows move outward "
                            + "until the hands finish beside the ears. Return slowly to the start.",
                    MuscleGroup.SHOULDERS, MuscleGroup.BACK),
            exercise("Overhead Press", "Barbell or dumbbells",
                    "Stand with the weight at shoulder height and brace the torso. "
                            + "Press straight overhead until the arms are extended and the head has moved through safely, "
                            + "then lower the weight back to shoulder height with control.",
                    MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
            exercise("Lateral Raise", "Dumbbells",
                    "Stand with a dumbbell in each hand and a soft bend in the elbows. "
                            + "Raise the weights out to the sides to about shoulder height, leading with the elbows, "
                            + "pause briefly, and lower them under control.",
                    MuscleGroup.SHOULDERS),
            exercise("Biceps Curl", "Dumbbells",
                    "Stand with dumbbells at the sides and palms facing forward. "
                            + "Keep the upper arms still and curl the weights toward the shoulders, "
                            + "squeeze at the top, then lower them until the arms are straight.",
                    MuscleGroup.ARMS),
            exercise("Triceps Pushdown", "Cable machine",
                    "Stand facing the cable with elbows pinned near the ribs and hold the handle. "
                            + "Extend the elbows to press the handle down until the arms are straight, "
                            + "pause with the triceps tight, and let the handle return without moving the upper arms.",
                    MuscleGroup.ARMS),
            exercise("Plank", "None",
                    "Place the forearms on the floor under the shoulders and extend the legs behind you. "
                            + "Brace the abdomen and squeeze the glutes to keep the body in a straight line, "
                            + "and hold while breathing steadily.",
                    MuscleGroup.CORE),
            exercise("Crunch", "Exercise mat",
                    "Lie on the back with knees bent and feet planted. "
                            + "Brace the abdomen, curl the ribs toward the pelvis and lift the shoulder blades from the mat, "
                            + "pause briefly, then lower the upper back with control.",
                    MuscleGroup.CORE),
            exercise("Hanging Knee Raise", "Pull-up bar",
                    "Hang from the bar with the shoulders down and the legs relaxed. "
                            + "Brace the abdomen and curl the knees toward the chest, "
                            + "pause briefly, then lower the legs slowly without swinging.",
                    MuscleGroup.CORE),
            exercise("Barbell Squat", "Barbell and rack",
                    "Set the bar across the upper back and take a shoulder-width stance. "
                            + "Brace the abdomen, bend the hips and knees to descend with the torso controlled, "
                            + "reach a comfortable squat depth, then drive through the whole foot to stand.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Front Squat", "Barbell and rack",
                    "Rest the bar on the front shoulders with elbows lifted and take a stable stance. "
                            + "Keep the torso upright and descend by bending the hips and knees, "
                            + "pause at a comfortable depth, then drive through the floor to stand.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES, MuscleGroup.CORE),
            exercise("Walking Lunge", "Dumbbells or body weight",
                    "Stand tall and step forward far enough to lower both knees comfortably. "
                            + "Keep the front foot planted and lower the back knee toward the floor, "
                            + "then push through the front foot and step the back leg forward into the next lunge.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Hip Thrust", "Barbell and bench",
                    "Set the upper back against a bench and place the feet flat about shoulder width apart. "
                            + "Brace the abdomen, drive through the heels, and lift the hips until the torso and thighs form a straight line, "
                            + "squeeze the glutes, then lower under control.",
                    MuscleGroup.GLUTES, MuscleGroup.UPPER_LEGS),
            exercise("Romanian Deadlift", "Barbell or dumbbells",
                    "Stand holding the weight in front of the thighs with soft knees and a neutral spine. "
                            + "Push the hips backward as the weight travels close to the legs, "
                            + "stop after a comfortable hamstring stretch, then squeeze the glutes and stand upright.",
                    MuscleGroup.GLUTES, MuscleGroup.UPPER_LEGS),
            exercise("Leg Curl", "Leg-curl machine",
                    "Lie or sit in the leg-curl machine according to its design and align the knees with the pivot. "
                            + "Secure the pad above the heels, curl the legs against the resistance as far as comfortable, "
                            + "pause, and straighten the legs slowly.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Leg Press", "Leg-press machine",
                    "Sit in the leg-press machine with feet shoulder width apart and the lower back flat against the pad. "
                            + "Release the safety and bend the knees to lower the platform, "
                            + "stop before the hips lift or the back rounds, then press the platform away.",
                    MuscleGroup.UPPER_LEGS, MuscleGroup.GLUTES),
            exercise("Standing Calf Raise", "Calf-raise machine or step",
                    "Stand on the balls of the feet with the knees straight and a stable base. "
                            + "Raise the heels as high as possible, pause at the top, "
                            + "then lower the heels below platform level if available.",
                    MuscleGroup.LOWER_LEGS),
            exercise("Seated Calf Raise", "Seated calf-raise machine",
                    "Sit in the machine with the balls of the feet on the platform and the pads over the thighs. "
                            + "Release the safety, extend the ankles to raise the heels, "
                            + "pause at the top, then lower the heels slowly against the resistance.",
                    MuscleGroup.LOWER_LEGS),
            cardio("Walking", "None", "Walk at a comfortable or brisk pace, maintaining a steady rhythm."),
            cardio("Running", "Running shoes", "Run at a pace suited to the session, keeping a relaxed posture and steady breathing."),
            cardio("Cycling", "Bicycle or stationary bike", "Pedal at a controlled cadence and adjust resistance or terrain to your effort."),
            cardio("Swimming", "Pool", "Swim using a comfortable stroke and consistent breathing rhythm."),
            cardio("Rowing", "Rowing machine", "Drive with the legs, hinge through the hips, then pull the handle toward the torso; return in reverse order."),
            cardio("Elliptical", "Elliptical machine", "Move the pedals smoothly while maintaining an upright posture and controlled pace."),
            cardio("Jump Rope", "Jump rope", "Turn the rope from the wrists and make small, controlled hops with a steady cadence.")
    );

    public List<Exercise> getAllExercises() {
        return exercises;
    }

    private static Exercise exercise(String name, String equipment, String description,
                                     MuscleGroup... muscleGroups) {
        return new Exercise(name, equipment, description, List.of(muscleGroups));
    }

    private static Exercise cardio(String name, String equipment, String description) {
        return new Exercise(name, equipment, description, List.of(), Exercise.Type.CARDIO);
    }
}

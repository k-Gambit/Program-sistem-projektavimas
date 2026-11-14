
package lt.fitplan;

import java.util.ArrayList;
import java.util.List;

public class ExerciseCatalog {

    private final List<Exercise> exercises = new ArrayList<>();

    public ExerciseCatalog() {

        // Upper body
        exercises.add(new Exercise("U01", "Dumbbell Bench Press", "HP", "J"));
        exercises.add(new Exercise("U02", "Incline Push-Up", "HP", "I"));

        exercises.add(new Exercise("U03", "One-Arm Dumbbell Row", "HR", "J"));
        exercises.add(new Exercise("U04", "Resistance Band Row", "HR", "I"));

        exercises.add(new Exercise("U05", "Dumbbell Shoulder Press", "VP", "J"));
        exercises.add(new Exercise("U06", "Resistance Band Shoulder Press", "VP", "I"));

        exercises.add(new Exercise("U07", "Lat Pulldown", "VR", "J"));
        exercises.add(new Exercise("U08", "Resistance Band Lat Pulldown", "VR", "I"));

        exercises.add(new Exercise("U09", "Overhead Dumbbell Triceps Extension", "TR", "J"));
        exercises.add(new Exercise("U10", "Resistance Band Triceps Pushdown", "TR", "I"));

        exercises.add(new Exercise("U11", "Dumbbell Biceps Curl", "BI", "J"));
        exercises.add(new Exercise("U12", "Resistance Band Biceps Curl", "BI", "I"));

        // Lower body
        exercises.add(new Exercise("L01", "Goblet Squat", "SQ", "J"));
        exercises.add(new Exercise("L02", "Bodyweight Squat", "SQ", "I"));

        exercises.add(new Exercise("L03", "Dumbbell Romanian Deadlift", "HI", "J"));
        exercises.add(new Exercise("L04", "Bodyweight Good Morning", "HI", "I"));

        exercises.add(new Exercise("L05", "Dumbbell Reverse Lunge", "UN", "J"));
        exercises.add(new Exercise("L06", "Bodyweight Reverse Lunge", "UN", "I"));

        exercises.add(new Exercise("L07", "Dumbbell Glute Bridge", "GL", "J"));
        exercises.add(new Exercise("L08", "Glute Bridge", "GL", "I"));

        exercises.add(new Exercise("L09", "Dumbbell Standing Calf Raise", "CA", "J"));
        exercises.add(new Exercise("L10", "Bodyweight Standing Calf Raise", "CA", "I"));

        exercises.add(new Exercise("L11", "Weighted Crunch", "CO", "J"));
        exercises.add(new Exercise("L12", "Reverse Crunch", "CO", "I"));
    }

    public List<Exercise> getExercises() {
        return List.copyOf(exercises);
    }

    public Exercise findExercise(String group, String variant) {
        for (Exercise exercise : exercises) {
            if (exercise.getGroup().equals(group)
                    && exercise.getVariant().equals(variant)) {
                return exercise;
            }
        }
        return null;
    }
}

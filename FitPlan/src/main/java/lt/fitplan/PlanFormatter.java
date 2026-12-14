package lt.fitplan;

public final class PlanFormatter {
    private PlanFormatter() {}

    public static String formatPlan(WorkoutPlan plan) {

        StringBuilder result = new StringBuilder();

        for (Workout workout : plan.workouts()) {

            result.append("Diena: ")
                    .append(workout.day())
                    .append(" | Tipas: ")
                    .append(workout.type())
                    .append("\n");

            for (Exercise exercise : workout.exercises()) {

                result.append("  ")
                        .append(exercise.getId())
                        .append(" - ")
                        .append(exercise.getName())
                        .append(" | ")
                        .append(workout.sets())
                        .append(" serijos x ")
                        .append(workout.repetitions())
                        .append("\n");
            }

            result.append("\n");
        }

        return result.toString();
    }
}

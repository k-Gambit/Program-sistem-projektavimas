
package lt.fitplan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public class PlanGenerator {

    private final ExerciseCatalog catalog;
    private final WorkoutTemplates templates;

    public PlanGenerator(ExerciseCatalog catalog,
                         WorkoutTemplates templates) {
        this.catalog = catalog;
        this.templates = templates;
    }

    // Ankstesnis generavimas islieka tinkamas esamiems testams.
    public WorkoutPlan generate(PlanRequest request) {
        return generate(request, new ClientSettings(true));
    }

    // III etapas: tas pats generatorius su konkretaus kliento nustatymais.
    public WorkoutPlan generate(PlanRequest request, ClientSettings clientSettings) {
        if (clientSettings == null) {
            throw new IllegalArgumentException("Truksta kliento nustatymu");
        }
        if (request == null
                || request.days() == null
                || request.days().isEmpty()
                || request.days().size() > 5
                || new HashSet<>(request.days()).size()
                != request.days().size()
                || request.days().stream()
                .anyMatch(d -> d == null || d < 1 || d > 7)) {
            throw new IllegalArgumentException(
                    "Pasirinkite 1–5 skirtingas savaitės dienas"
            );
        }

        if (request.duration() < 20 || request.duration() > 60) {
            throw new IllegalArgumentException(
                    "Trukmė turi būti 20–60 min."
            );
        }

        int sets;

        if ("PRADEDANTYSIS".equals(request.level())) {
            sets = 2;
        } else if ("VIDUTINIS".equals(request.level())) {
            sets = 3;
        } else {
            throw new IllegalArgumentException(
                    "Nežinomas pasirengimo lygis"
            );
        }

        String repetitions = switch (request.goal()) {
            case "JEGA" -> "5–8";
            case "ISTVERME" -> "12–15";
            case "BENDRA" -> "8–12";
            default -> throw new IllegalArgumentException(
                    "Nežinomas treniruočių tikslas"
            );
        };

        List<Integer> days = request.days().stream()
                .sorted(Comparator.naturalOrder())
                .toList();

        List<String> weeklyTypes =
                templates.getWeeklyTemplate(days.size());

        List<Workout> workouts = new ArrayList<>();

        for (int i = 0; i < days.size(); i++) {
            String type = weeklyTypes.get(i);

            List<String> groups =
                    templates.getExerciseGroups(type, request.duration());

            List<Exercise> selected = new ArrayList<>();

            for (String group : groups) {
                String variant = templates.getVariant(
                        request.goal(), group, clientSettings
                );

                Exercise exercise = catalog.findExercise(group, variant);

                if (exercise == null) {
                    throw new IllegalStateException(
                            "Trūksta pratimo grupei " + group
                    );
                }

                selected.add(exercise);
            }

            workouts.add(new Workout(
                    days.get(i),
                    type,
                    List.copyOf(selected),
                    sets,
                    repetitions
            ));
        }

        return new WorkoutPlan(List.copyOf(workouts));
    }
}

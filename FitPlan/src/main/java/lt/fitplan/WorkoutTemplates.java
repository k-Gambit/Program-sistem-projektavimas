
package lt.fitplan;

import java.util.List;
import java.util.Map;

public class WorkoutTemplates {

    // Savaitės treniruočių tipai pagal dienų skaičių
    private static final Map<Integer, List<String>> WEEKLY_TEMPLATES = Map.of(
            1, List.of("FULL_A"),
            2, List.of("FULL_A", "FULL_B"),
            3, List.of("UPPER_A", "LOWER_A", "FULL_B"),
            4, List.of("UPPER_A", "LOWER_A", "UPPER_B", "LOWER_B"),
            5, List.of("UPPER_A", "LOWER_A", "FULL_B", "UPPER_B", "LOWER_B")
    );

    // Judesių grupės kiekvienam treniruotės tipui
    private static final Map<String, List<String>> EXERCISE_GROUPS = Map.of(
            "UPPER_A", List.of("HP", "HR", "VP", "VR", "TR", "BI"),
            "UPPER_B", List.of("HP", "HR", "TR", "BI", "VP", "VR"),
            "LOWER_A", List.of("SQ", "HI", "UN", "CA", "GL", "CO"),
            "LOWER_B", List.of("SQ", "HI", "GL", "CO", "UN", "CA"),
            "FULL_A", List.of("HP", "HR", "SQ", "HI", "VP", "UN"),
            "FULL_B", List.of("VP", "VR", "UN", "GL", "HR", "SQ")
    );

    public List<String> getWeeklyTemplate(int daysCount) {
        List<String> template = WEEKLY_TEMPLATES.get(daysCount);

        if (template == null) {
            throw new IllegalArgumentException(
                    "Pasirinkite 1–5 skirtingas savaitės dienas"
            );
        }

        return template;
    }

    public List<String> getExerciseGroups(String workoutType, int duration) {
        List<String> groups = EXERCISE_GROUPS.get(workoutType);

        if (groups == null) {
            throw new IllegalArgumentException(
                    "Nežinomas treniruotės tipas"
            );
        }

        if (duration < 20 || duration > 60) {
            throw new IllegalArgumentException(
                    "Trukmė turi būti 20–60 min."
            );
        }

        int count = duration <= 30 ? 4 : 6;

        return groups.subList(0, count);
    }

    // Pasirenka J arba I variantą pagal naudotojo tikslą
    public String getVariant(String goal, String group) {
        switch (goal) {
            case "JEGA":
                return "J";

            case "ISTVERME":
                return "I";

            case "BENDRA":
                if (List.of("HP", "HR", "SQ", "HI", "VP").contains(group)) {
                    return "J";
                }
                return "I";

            default:
                throw new IllegalArgumentException(
                        "Nežinomas treniruočių tikslas"
                );
        }
    }

    // III etapas: pasirinktas klientas gali tureti savo BENDRA + VP taisykle.
    public String getVariant(String goal, String group, ClientSettings clientSettings) {
        if ("BENDRA".equals(goal) && "VP".equals(group)) {
            return clientSettings.bendraVpJ() ? "J" : "I";
        }
        return getVariant(goal, group);
    }

}

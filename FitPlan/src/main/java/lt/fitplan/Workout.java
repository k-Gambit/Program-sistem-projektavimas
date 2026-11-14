
package lt.fitplan;

import java.util.List;

public record Workout(
        int day,
        String type,
        List<Exercise> exercises,
        int sets,
        String repetitions
) {
}

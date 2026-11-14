
package lt.fitplan;

import java.util.List;

public record PlanRequest(
        String goal,
        String level,
        List<Integer> days,
        int duration
) {
}

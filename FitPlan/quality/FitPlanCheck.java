import lt.fitplan.*;
import java.util.*;
public class FitPlanCheck {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    private static List<String> ids(WorkoutPlan plan) {
        return plan.workouts().stream().flatMap(w -> w.exercises().stream()).map(Exercise::getId).toList();
    }
    public static void main(String[] args) {
        var g = new PlanGenerator(new ExerciseCatalog(), new WorkoutTemplates());
        var s = new ClientSettingsStore();
        var r = new PlanRequest("BENDRA", "PRADEDANTYSIS", List.of(1,3,5), 60);
        var a = ids(g.generate(r,s.get("A")));
        var b = ids(g.generate(r,s.get("B")));
        check(a.get(2).equals("U05") && b.get(2).equals("U06"));
        s.setBendraVpJ("A", false);
        check(ids(g.generate(r,s.get("A"))).equals(b));
        check(ids(g.generate(r,s.get("B"))).equals(b));
        for (String goal : List.of("JEGA","ISTVERME")) {
            var req = new PlanRequest(goal, "VIDUTINIS", List.of(1,3,5), 60);
            check(ids(g.generate(req,new ClientSettings(true))).equals(ids(g.generate(req,new ClientSettings(false)))));
        }
        check(PlanFormatter.formatPlan(g.generate(r,new ClientSettings(true))).contains("U05"));
        System.out.println("PASS: core A/B, change A only, JEGA/ISTVERME unchanged, formatter");
    }
}

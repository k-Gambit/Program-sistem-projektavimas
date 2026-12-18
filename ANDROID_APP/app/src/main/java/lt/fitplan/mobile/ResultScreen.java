package lt.fitplan.mobile;

import android.view.View;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

/** Ką tik sugeneruoto plano rodinys. */
final class ResultScreen extends Screen {
    ResultScreen(MainActivity host) {
        super(host);
    }

    void show(JSONObject response) {
        LinearLayout content = open(Page.RESULT, "Treniruočių planas",
                "Planas išsaugotas · ID " + response.optInt("id"));

        JSONObject plan = response.optJSONObject("plan");
        JSONArray workouts = plan == null ? null : plan.optJSONArray("workouts");
        if (workouts == null) {
            host.showError("Nepavyko parodyti plano. Išsaugotą planą rasite skiltyje „Mano planai“.");
        } else {
            for (int i = 0; i < workouts.length(); i++) {
                JSONObject workout = workouts.optJSONObject(i);
                if (workout != null) addWorkout(content, workout);
            }
        }

        ui.add(content, ui.button("Peržiūrėti mano planus", true, host::showPlans), 20);
        ui.add(content, ui.button("Kurti kitą planą", false, host::showGenerate), 10);
    }

    private void addWorkout(LinearLayout content, JSONObject workout) {
        LinearLayout card = ui.card(content, 15);
        ui.add(card, ui.text(dayName(workout.optInt("day")), 21, Ui.DARK, true), 0);
        ui.add(card, ui.text(typeName(workout.optString("type")), 14, Ui.MUTED, false), 4);

        JSONArray exercises = workout.optJSONArray("exercises");
        if (exercises == null) return;

        String volume = workout.optInt("sets") + " ser. × " + workout.optString("repetitions");
        for (int i = 0; i < exercises.length(); i++) {
            JSONObject exercise = exercises.optJSONObject(i);
            if (exercise == null) continue;
            addDivider(card);
            ui.add(card, ui.text(exercise.optString("name"), 16, Ui.DARK, true), 10);
            ui.add(card, ui.text(exercise.optString("id") + " · " + volume, 13, Ui.MUTED, false), 3);
        }
    }

    private void addDivider(LinearLayout card) {
        View line = new View(host);
        line.setBackgroundColor(Ui.LINE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, ui.dp(1));
        params.topMargin = ui.dp(12);
        card.addView(line, params);
    }

    private String dayName(int day) {
        return day >= 1 && day <= PlanParameters.DAY_NAMES.length
                ? PlanParameters.DAY_NAMES[day - 1] : "Diena " + day;
    }

    private String typeName(String type) {
        if (type.startsWith("UPPER")) return "Viršutinė kūno dalis";
        if (type.startsWith("LOWER")) return "Apatinė kūno dalis";
        if (type.startsWith("FULL")) return "Viso kūno treniruotė";
        return type;
    }
}

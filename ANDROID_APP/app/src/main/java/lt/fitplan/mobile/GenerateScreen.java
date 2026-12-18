package lt.fitplan.mobile;

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;

import org.json.JSONArray;
import org.json.JSONObject;

/** Plano parametrų forma. */
final class GenerateScreen extends Screen {
    private static final String[] DURATION_LABELS = {"20 min.", "30 min.", "45 min.", "60 min."};
    private static final int DEFAULT_DURATION_INDEX = 3;
    private static final int DAYS_PER_ROW = 4;

    GenerateScreen(MainActivity host) {
        super(host);
    }

    void show() {
        LinearLayout content = open(Page.GENERATE, "Naujas planas", "Pasirinkite treniruočių parametrus.");
        LinearLayout card = ui.card(content, 22);

        Spinner goal = spinner(card, "Treniruočių tikslas", PlanParameters.GOAL_LABELS, 0);
        Spinner level = spinner(card, "Pasirengimo lygis", PlanParameters.LEVEL_LABELS, 16);
        CheckBox[] weekdays = weekdayPicker(card);
        Spinner duration = spinner(card, "Treniruotės trukmė", DURATION_LABELS, 12);
        duration.setSelection(DEFAULT_DURATION_INDEX);

        ui.add(content, ui.button("Generuoti ir išsaugoti", true,
                () -> generate(goal, level, weekdays, duration)), 20);
    }

    private void generate(Spinner goal, Spinner level, CheckBox[] weekdays, Spinner duration) {
        if (host.isBusy()) return;

        JSONArray days = selectedDays(weekdays);
        if (days.length() < 1 || days.length() > 5) {
            host.showError("Pasirinkite 1–5 skirtingas savaitės dienas.");
            return;
        }

        int goalIndex = goal.getSelectedItemPosition();
        int levelIndex = level.getSelectedItemPosition();
        int minutes = PlanParameters.DURATIONS[duration.getSelectedItemPosition()];

        JSONObject request;
        try {
            request = new JSONObject()
                    .put("goal", PlanParameters.GOAL_CODES[goalIndex])
                    .put("level", PlanParameters.LEVEL_CODES[levelIndex])
                    .put("days", days)
                    .put("duration", minutes);
        } catch (Exception e) {
            host.showError("Nepavyko paruošti plano duomenų.");
            return;
        }

        PlanParameters parameters = PlanParameters.fromInput(goalIndex, levelIndex, days, minutes);
        host.hideKeyboard();
        run(() -> session().api.generate(request), response -> {
            int id = response.optInt("id");
            if (id > 0) PlanParameters.save(host, session().planKey(id), parameters);
            host.showResult(response);
        });
    }

    private JSONArray selectedDays(CheckBox[] weekdays) {
        JSONArray selected = new JSONArray();
        for (int i = 0; i < weekdays.length; i++) {
            if (weekdays[i].isChecked()) selected.put(i + 1);
        }
        return selected;
    }

    private CheckBox[] weekdayPicker(LinearLayout card) {
        ui.add(card, ui.text("Savaitės dienos", 14, Ui.DARK, true), 18);
        ui.add(card, ui.text("Pasirinkite 1–5 dienas", 13, Ui.MUTED, false), 4);

        int count = PlanParameters.DAY_SHORT.length;
        CheckBox[] boxes = new CheckBox[count];
        for (int first = 0; first < count; first += DAYS_PER_ROW) {
            LinearLayout row = ui.row();
            int last = Math.min(first + DAYS_PER_ROW, count);
            for (int i = first; i < last; i++) {
                boxes[i] = weekdayBox(i);
                row.addView(boxes[i], new LinearLayout.LayoutParams(0, -2, 1));
            }
            // tuščia vieta, kad paskutinės eilės langeliai būtų tokio pat pločio
            for (int i = last - first; i < DAYS_PER_ROW; i++) {
                row.addView(new View(host), new LinearLayout.LayoutParams(0, 1, 1));
            }
            ui.add(card, row, 0);
        }
        return boxes;
    }

    private CheckBox weekdayBox(int index) {
        CheckBox box = new CheckBox(host);
        box.setText(PlanParameters.DAY_SHORT[index]);
        box.setTextColor(Ui.DARK);
        box.setButtonTintList(ColorStateList.valueOf(Ui.GREEN));
        box.setContentDescription(PlanParameters.DAY_NAMES[index]);
        box.setMinHeight(ui.dp(48));
        box.setPadding(0, 0, 0, 0);
        return box;
    }

    private Spinner spinner(LinearLayout parent, String label, String[] choices, int top) {
        ui.add(parent, ui.text(label, 14, Ui.DARK, true), top);
        Spinner spinner = new Spinner(host, Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(host,
                android.R.layout.simple_spinner_item, choices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setContentDescription(label);
        spinner.setPadding(ui.dp(10), ui.dp(4), ui.dp(10), ui.dp(4));
        spinner.setMinimumHeight(ui.dp(50));
        ui.add(parent, spinner, 4);
        return spinner;
    }
}

package lt.fitplan.mobile;

import android.app.AlertDialog;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONObject;

/** Vieno plano peržiūra ir teksto redagavimas. */
final class DetailScreen extends Screen {
    private static final int MAX_TEXT_LENGTH = 20000;

    DetailScreen(MainActivity host) {
        super(host);
    }

    void show(JSONObject plan) {
        int id = plan.optInt("id");
        String text = plan.optString("planText");
        String summary = PlanParameters.describeFor(host, session().planKey(id), text);

        LinearLayout content = open(Page.DETAIL, "Planas #" + id, summary);
        LinearLayout card = ui.card(content, 18);
        ui.add(card, ui.text(text, 15, Ui.DARK, false), 0);

        ui.add(content, ui.button("Redaguoti plano tekstą", false, () -> edit(id, text)), 14);
        ui.add(content, ui.button("Grįžti į planus", false, host::showPlans), 10);
    }

    private void edit(int id, String previous) {
        if (host.isBusy()) return;

        EditText field = ui.input("Plano tekstas", false);
        field.setSingleLine(false);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setMinLines(4);
        field.setMaxLines(8);
        field.setGravity(Gravity.TOP | Gravity.START);
        field.setText(previous);

        LinearLayout box = ui.column();
        box.setPadding(ui.dp(20), 0, ui.dp(20), 0);
        ui.add(box, field, 12);

        AlertDialog dialog = new AlertDialog.Builder(host)
                .setTitle("Redaguoti planą")
                .setView(box)
                .setNegativeButton("Atšaukti", null)
                .setPositiveButton("Išsaugoti", null)
                .create();
        // Savas paspaudimo klausytojas, kad dialogas neužsidarytų su klaida.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> save(dialog, field, id)));
        dialog.show();
    }

    private void save(AlertDialog dialog, EditText field, int id) {
        String text = field.getText().toString();
        if (text.trim().isEmpty() || text.length() > MAX_TEXT_LENGTH) {
            field.setError("Įveskite 1–" + MAX_TEXT_LENGTH + " simbolių");
            return;
        }
        dialog.dismiss();
        host.hideKeyboard();
        run(() -> session().api.updatePlan(id, text), host::showDetail);
    }
}

package lt.fitplan.mobile;

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import org.json.JSONObject;

/** Organizacijos nustatymas (VP pratimo variantas). Keisti gali tik administratorius. */
final class SettingsScreen extends Screen {
    private static final String OPTION_J = "J · Dumbbell Shoulder Press (U05)";
    private static final String OPTION_I = "I · Resistance Band Shoulder Press (U06)";

    SettingsScreen(MainActivity host) {
        super(host);
    }

    void show() {
        if (host.isBusy()) return;
        Session session = session();
        LinearLayout content = open(Page.SETTINGS, "Nustatymai", "Organizacija " + session.clientId
                + " · " + (session.admin ? "Administratorius" : "Vartotojas"));
        ui.add(content, ui.button("Atnaujinti", false, host::showSettings), 14);
        run(session.api::settings, settings -> render(content, settings));
    }

    private void render(LinearLayout content, JSONObject settings) {
        boolean useJ = settings.optBoolean("bendraVpJ");
        LinearLayout card = ui.card(content, 16);
        ui.add(card, ui.text("Vertikalus spaudimas (VP)", 20, Ui.DARK, true), 0);
        ui.add(card, ui.text("Bendros fizinės formos treniruočių pratimo variantas.", 14, Ui.MUTED, false), 8);

        if (session().admin) renderEditable(card, useJ);
        else renderReadOnly(card, useJ);
    }

    private void renderReadOnly(LinearLayout card, boolean useJ) {
        ui.add(card, ui.text(useJ ? OPTION_J : OPTION_I, 16, Ui.GREEN, true), 18);
        ui.add(card, ui.text("Nustatymą gali keisti tik administratorius.", 14, Ui.MUTED, false), 12);
    }

    private void renderEditable(LinearLayout card, boolean useJ) {
        RadioButton optionJ = radio(OPTION_J);
        RadioButton optionI = radio(OPTION_I);
        RadioGroup group = new RadioGroup(host);
        group.setOrientation(RadioGroup.VERTICAL);
        group.addView(optionJ);
        group.addView(optionI);
        group.check(useJ ? optionJ.getId() : optionI.getId());
        ui.add(card, group, 14);

        ui.add(card, ui.button("Išsaugoti nustatymą", true, () -> {
            if (host.isBusy()) return;
            boolean selectedJ = group.getCheckedRadioButtonId() == optionJ.getId();
            run(() -> session().api.saveSettings(selectedJ), saved -> {
                group.check(saved.optBoolean("bendraVpJ") ? optionJ.getId() : optionI.getId());
                Toast.makeText(host, "Nustatymas išsaugotas", Toast.LENGTH_SHORT).show();
            });
        }), 18);
    }

    private RadioButton radio(String label) {
        RadioButton button = new RadioButton(host);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTextColor(Ui.DARK);
        button.setTextSize(15);
        button.setButtonTintList(ColorStateList.valueOf(Ui.GREEN));
        button.setMinHeight(ui.dp(56));
        return button;
    }
}

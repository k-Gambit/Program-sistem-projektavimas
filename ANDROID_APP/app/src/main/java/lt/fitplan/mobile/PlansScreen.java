package lt.fitplan.mobile;

import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

/** Išsaugotų planų sąrašas (naujausi viršuje). */
final class PlansScreen extends Screen {
    PlansScreen(MainActivity host) {
        super(host);
    }

    void show() {
        if (host.isBusy()) return;
        LinearLayout content = open(Page.PLANS, "Mano planai",
                "Organizacijos " + session().clientId + " išsaugotos treniruotės.");
        ui.add(content, ui.button("Atnaujinti", false, host::showPlans), 14);
        run(session().api::plans, plans -> render(content, plans));
    }

    private void render(LinearLayout content, JSONArray plans) {
        if (plans.length() == 0) {
            renderEmpty(content);
            return;
        }
        for (int i = plans.length() - 1; i >= 0; i--) {
            JSONObject plan = plans.optJSONObject(i);
            if (plan != null) renderPlanCard(content, plan);
        }
    }

    private void renderEmpty(LinearLayout content) {
        LinearLayout card = ui.card(content, 14);
        ui.add(card, ui.text("Planų dar nėra", 19, Ui.DARK, true), 0);
        ui.add(card, ui.text("Sukurkite pirmą treniruočių planą.", 14, Ui.MUTED, false), 8);
        ui.add(card, ui.button("Kurti planą", true, host::showGenerate), 16);
    }

    private void renderPlanCard(LinearLayout content, JSONObject plan) {
        int id = plan.optInt("id");
        String summary = PlanParameters.describeFor(host, session().planKey(id), plan.optString("planText"));

        LinearLayout card = ui.card(content, 12);
        ui.add(card, ui.text("Planas #" + id, 19, Ui.DARK, true), 0);
        ui.add(card, ui.text(summary, 14, Ui.MUTED, false), 6);
        ui.add(card, ui.button("Atidaryti planą", false, () -> {
            if (!host.isBusy()) run(() -> session().api.plan(id), host::showDetail);
        }), 14);
    }
}

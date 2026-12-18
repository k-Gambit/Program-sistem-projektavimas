package lt.fitplan.mobile;

import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONObject;

final class LoginScreen extends Screen {
    LoginScreen(MainActivity host) {
        super(host);
    }

    void show() {
        LinearLayout content = open(Page.LOGIN, "Sveiki atvykę",
                "Prisijunkite ir susikurkite savaitės treniruočių planą.");
        LinearLayout card = ui.card(content, 28);

        ui.add(card, ui.text("Vartotojo vardas", 14, Ui.DARK, true), 0);
        EditText user = ui.input("Vartotojo vardas", false);
        ui.add(card, user, 8);

        ui.add(card, ui.text("Slaptažodis", 14, Ui.DARK, true), 18);
        EditText password = ui.input("Slaptažodis", true);
        ui.add(card, password, 8);

        ui.add(card, ui.button("Prisijungti", true, () -> login(user, password)), 24);
        ui.add(content, ui.text("Prisijungimas prie vietinio FitPlan serverio", 13, Ui.MUTED, false), 20);
    }

    private void login(EditText user, EditText password) {
        if (host.isBusy()) return;
        String name = user.getText().toString().trim();
        String pass = password.getText().toString();
        if (name.isEmpty() || pass.isEmpty()) {
            host.showError("Įveskite vartotojo vardą ir slaptažodį.");
            return;
        }
        host.hideKeyboard();

        ApiClient candidate = new ApiClient(name, pass);
        run(candidate::me, (JSONObject account) -> {
            password.setText("");
            host.startSession(new Session(candidate, account, name));
        });
    }
}

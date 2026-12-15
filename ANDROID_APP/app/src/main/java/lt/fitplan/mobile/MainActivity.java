package lt.fitplan.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class MainActivity extends Activity {
    private static final String[] GOALS = {"BENDRA", "JEGA", "ISTVERME"};
    private static final String[] LEVELS = {"PRADEDANTYSIS", "VIDUTINIS"};
    private static final int[] DURATIONS = {20, 30, 45, 60};
    private static final String[] DAYS = {"Pr", "An", "Tr", "Kt", "Pn", "Št", "Sk"};
    private static final String[] DAY_NAMES = {"Pirmadienis", "Antradienis", "Trečiadienis",
            "Ketvirtadienis", "Penktadienis", "Šeštadienis", "Sekmadienis"};

    private enum Page { LOGIN, GENERATE, RESULT, PLANS, DETAIL, SETTINGS }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private ApiClient api;
    private String username;
    private String clientId;
    private boolean admin;
    private boolean busy;
    private Page page = Page.LOGIN;
    private Ui ui;
    private LinearLayout content;
    private TextView error;
    private ProgressBar progress;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        ui = new Ui(this);
        showLogin();
    }

    // Vienodas karkasas visiems ekranams: antraštė, turinys, navigacija.
    private void screen(Page next, String title, String subtitle) {
        page = next;
        LinearLayout root = ui.column();
        root.setBackgroundColor(Ui.BG);
        root.setPadding(0, ui.dp(8), 0, 0);
        setContentView(root);

        LinearLayout header = ui.row();
        header.setPadding(ui.dp(22), ui.dp(6), ui.dp(22), ui.dp(12));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_fitplan);
        logo.setContentDescription("FitPlan");
        logo.setBackground(ui.background(Ui.GREEN, 12, 0));
        logo.setClipToOutline(true);
        header.addView(logo, new LinearLayout.LayoutParams(ui.dp(42), ui.dp(42)));
        LinearLayout identity = ui.column();
        LinearLayout.LayoutParams identityParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        identityParams.leftMargin = ui.dp(12);
        header.addView(identity, identityParams);
        identity.addView(ui.text("FitPlan", 21, Ui.DARK, true));
        if (api != null) {
            identity.addView(ui.text(username + " · Klientas " + clientId, 12, Ui.MUTED, false));
            Button logout = ui.button("Atsijungti", false, this::logout);
            logout.setTextSize(13);
            header.addView(logout);
        }
        root.addView(header);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(ColorStateList.valueOf(Ui.GREEN));
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        root.addView(progress, new LinearLayout.LayoutParams(-1, ui.dp(4)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        content = ui.column();
        content.setPadding(ui.dp(22), ui.dp(14), ui.dp(22), ui.dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        ui.add(content, ui.text(title, 30, Ui.DARK, true), 0);
        if (!subtitle.isEmpty()) ui.add(content, ui.text(subtitle, 15, Ui.MUTED, false), 6);
        error = ui.text("", 15, Ui.ERROR, true);
        error.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        error.setBackground(ui.background(0xFFFFEBEB, 12, 0));
        ui.add(content, error, 12);
        error.setVisibility(View.GONE);
        if (api != null) navigation(root, next);
    }

    private void navigation(LinearLayout root, Page current) {
        View divider = new View(this);
        divider.setBackgroundColor(Ui.LINE);
        root.addView(divider, new LinearLayout.LayoutParams(-1, ui.dp(1)));
        LinearLayout nav = ui.row();
        nav.setBackgroundColor(Ui.WHITE);
        nav.setPadding(ui.dp(10), ui.dp(9), ui.dp(10), ui.dp(9));
        navItem(nav, "Kurti planą", current == Page.GENERATE || current == Page.RESULT, this::showGenerate);
        navItem(nav, "Mano planai", current == Page.PLANS || current == Page.DETAIL, this::showPlans);
        navItem(nav, "Nustatymai", current == Page.SETTINGS, this::showSettings);
        root.addView(nav);
    }

    private void navItem(LinearLayout nav, String label, boolean active, Runnable action) {
        Button button = ui.button(label, active, () -> {
            if (!busy) action.run();
        });
        button.setTextSize(13);
        button.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), ui.dp(8));
        if (!active) button.setBackground(ui.background(Ui.WHITE, 12, 0));
        button.setSelected(active);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(ui.dp(3), 0, ui.dp(3), 0);
        nav.addView(button, lp);
    }

    private void showLogin() {
        screen(Page.LOGIN, "Sveiki atvykę", "Prisijunkite ir susikurkite savaitės treniruočių planą.");
        LinearLayout card = ui.card(content, 28);
        ui.add(card, ui.text("Vartotojo vardas", 14, Ui.DARK, true), 0);
        EditText user = ui.input("Vartotojo vardas", false);
        ui.add(card, user, 8);
        ui.add(card, ui.text("Slaptažodis", 14, Ui.DARK, true), 18);
        EditText password = ui.input("Slaptažodis", true);
        ui.add(card, password, 8);

        ui.add(card, ui.button("Prisijungti", true, () -> {
            if (busy) return;
            String name = user.getText().toString().trim();
            String pass = password.getText().toString();
            if (name.isEmpty() || pass.isEmpty()) {
                showError("Įveskite vartotojo vardą ir slaptažodį.");
                return;
            }
            hideKeyboard();
            ApiClient candidate = new ApiClient(name, pass);
            run(candidate::me, account -> {
                api = candidate;
                username = account.optString("username", name);
                clientId = account.optString("clientId");
                admin = "ADMIN".equals(account.optString("role"));
                password.setText("");
                showGenerate();
            });
        }), 24);
        ui.add(content, ui.text("Prisijungimas prie vietinio FitPlan serverio", 13, Ui.MUTED, false), 20);
    }

    private void showGenerate() {
        screen(Page.GENERATE, "Naujas planas", "Pasirinkite treniruočių parametrus.");
        LinearLayout card = ui.card(content, 22);
        Spinner goal = spinner(card, "Treniruočių tikslas",
                new String[]{"Bendra fizinė forma", "Jėga", "Ištvermė"}, 0);
        Spinner level = spinner(card, "Pasirengimo lygis",
                new String[]{"Pradedantysis", "Vidutinis"}, 16);

        ui.add(card, ui.text("Savaitės dienos", 14, Ui.DARK, true), 18);
        ui.add(card, ui.text("Pasirinkite 1–5 dienas", 13, Ui.MUTED, false), 4);
        CheckBox[] weekdays = new CheckBox[DAYS.length];
        for (int first = 0; first < DAYS.length; first += 4) {
            LinearLayout row = ui.row();
            for (int i = first; i < Math.min(first + 4, DAYS.length); i++) {
                CheckBox box = new CheckBox(this);
                box.setText(DAYS[i]);
                box.setTextColor(Ui.DARK);
                box.setButtonTintList(ColorStateList.valueOf(Ui.GREEN));
                box.setContentDescription(DAY_NAMES[i]);
                box.setMinHeight(ui.dp(48));
                box.setPadding(0, 0, 0, 0);
                weekdays[i] = box;
                row.addView(box, new LinearLayout.LayoutParams(0, -2, 1));
            }
            if (first == 4) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
            ui.add(card, row, 0);
        }
        Spinner duration = spinner(card, "Treniruotės trukmė",
                new String[]{"20 min.", "30 min.", "45 min.", "60 min."}, 12);
        duration.setSelection(3);
        ui.add(content, ui.button("Generuoti ir išsaugoti", true, () -> {
            if (busy) return;
            JSONArray selected = new JSONArray();
            for (int i = 0; i < weekdays.length; i++) {
                if (weekdays[i].isChecked()) selected.put(i + 1);
            }
            if (selected.length() < 1 || selected.length() > 5) {
                showError("Pasirinkite 1–5 skirtingas savaitės dienas.");
                return;
            }
            try {
                JSONObject input = new JSONObject()
                        .put("goal", GOALS[goal.getSelectedItemPosition()])
                        .put("level", LEVELS[level.getSelectedItemPosition()])
                        .put("days", selected)
                        .put("duration", DURATIONS[duration.getSelectedItemPosition()]);
                String summary = generationSummary(goal.getSelectedItem().toString(),
                        level.getSelectedItem().toString(), selected,
                        DURATIONS[duration.getSelectedItemPosition()]);
                hideKeyboard();
                run(() -> api.generate(input), response -> {
                    int id = response.optInt("id");
                    if (id > 0) {
                        getSharedPreferences("plan_parameters", MODE_PRIVATE).edit()
                                .putString(planKey(id), summary).apply();
                    }
                    showResult(response);
                });
            } catch (Exception e) {
                showError("Nepavyko paruošti plano duomenų.");
            }
        }), 20);
    }

    private Spinner spinner(LinearLayout parent, String label, String[] choices, int top) {
        ui.add(parent, ui.text(label, 14, Ui.DARK, true), top);
        Spinner spinner = new Spinner(this, Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, choices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setContentDescription(label);
        spinner.setPadding(ui.dp(10), ui.dp(4), ui.dp(10), ui.dp(4));
        spinner.setMinimumHeight(ui.dp(50));
        ui.add(parent, spinner, 4);
        return spinner;
    }

    private void showResult(JSONObject response) {
        screen(Page.RESULT, "Treniruočių planas", "Planas išsaugotas · ID " + response.optInt("id"));
        JSONObject plan = response.optJSONObject("plan");
        JSONArray workouts = plan == null ? null : plan.optJSONArray("workouts");
        if (workouts == null) {
            showError("Nepavyko parodyti plano. Išsaugotą planą rasite skiltyje „Mano planai“.");
        } else {
            for (int i = 0; i < workouts.length(); i++) {
                JSONObject workout = workouts.optJSONObject(i);
                if (workout == null) continue;
                LinearLayout card = ui.card(content, 15);
                int day = workout.optInt("day");
                String dayName = day >= 1 && day <= 7 ? DAY_NAMES[day - 1] : "Diena " + day;
                ui.add(card, ui.text(dayName, 21, Ui.DARK, true), 0);
                ui.add(card, ui.text(typeName(workout.optString("type")), 14, Ui.MUTED, false), 4);
                JSONArray exercises = workout.optJSONArray("exercises");
                if (exercises == null) continue;
                for (int j = 0; j < exercises.length(); j++) {
                    JSONObject exercise = exercises.optJSONObject(j);
                    if (exercise == null) continue;
                    View line = new View(this);
                    line.setBackgroundColor(Ui.LINE);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, ui.dp(1));
                    lp.topMargin = ui.dp(12);
                    card.addView(line, lp);
                    ui.add(card, ui.text(exercise.optString("name"), 16, Ui.DARK, true), 10);
                    ui.add(card, ui.text(exercise.optString("id") + " · " +
                            workout.optInt("sets") + " ser. × " + workout.optString("repetitions"),
                            13, Ui.MUTED, false), 3);
                }
            }
        }
        ui.add(content, ui.button("Peržiūrėti mano planus", true, this::showPlans), 20);
        ui.add(content, ui.button("Kurti kitą planą", false, this::showGenerate), 10);
    }

    private String typeName(String type) {
        if (type.startsWith("UPPER")) return "Viršutinė kūno dalis";
        if (type.startsWith("LOWER")) return "Apatinė kūno dalis";
        if (type.startsWith("FULL")) return "Viso kūno treniruotė";
        return type;
    }

    private String generationSummary(String goal, String level, JSONArray days, int duration) {
        StringBuilder selectedDays = new StringBuilder();
        for (int i = 0; i < days.length(); i++) {
            int day = days.optInt(i);
            if (day < 1 || day > DAYS.length) continue;
            if (selectedDays.length() > 0) selectedDays.append(", ");
            selectedDays.append(DAYS[day - 1]);
        }
        return goal + " · " + level + "\n" + selectedDays + " · " + duration + " min.";
    }

    private String planKey(int id) {
        return ApiClient.BASE_URL + ":" + clientId + ":" + id;
    }

    private String planSummary(int id, String text) {
        String saved = getSharedPreferences("plan_parameters", MODE_PRIVATE)
                .getString(planKey(id), null);
        if (saved != null) return saved;

        // Senesnių ir kitų klientų programomis sukurtų planų įvestis
        // serveryje neišsaugota. Rodome tik tekste esančias savaitės dienas.
        StringBuilder knownDays = new StringBuilder();
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(?m)^Diena: ([1-7]) \\|").matcher(text);
        while (matcher.find()) {
            int day = Integer.parseInt(matcher.group(1));
            if (knownDays.length() > 0) knownDays.append(", ");
            knownDays.append(DAYS[day - 1]);
        }
        if (knownDays.length() == 0) return "Generavimo parametrai neišsaugoti.";
        return "Dienos: " + knownDays + "\nGeneravimo parametrai neišsaugoti.";
    }

    private void showPlans() {
        if (busy) return;
        screen(Page.PLANS, "Mano planai", "Organizacijos " + clientId + " išsaugotos treniruotės.");
        ui.add(content, ui.button("Atnaujinti", false, this::showPlans), 14);
        run(api::plans, plans -> {
            if (plans.length() == 0) {
                LinearLayout empty = ui.card(content, 14);
                ui.add(empty, ui.text("Planų dar nėra", 19, Ui.DARK, true), 0);
                ui.add(empty, ui.text("Sukurkite pirmą treniruočių planą.", 14, Ui.MUTED, false), 8);
                ui.add(empty, ui.button("Kurti planą", true, this::showGenerate), 16);
                return;
            }
            for (int i = plans.length() - 1; i >= 0; i--) {
                JSONObject plan = plans.optJSONObject(i);
                if (plan == null) continue;
                int id = plan.optInt("id");
                String text = plan.optString("planText");
                String preview = planSummary(id, text);
                LinearLayout card = ui.card(content, 12);
                ui.add(card, ui.text("Planas #" + id, 19, Ui.DARK, true), 0);
                TextView subtitle = ui.text(preview, 14, Ui.MUTED, false);
                ui.add(card, subtitle, 6);
                ui.add(card, ui.button("Atidaryti planą", false, () -> {
                    if (!busy) run(() -> api.plan(id), this::showDetail);
                }), 14);
            }
        });
    }

    private void showDetail(JSONObject plan) {
        int id = plan.optInt("id");
        String text = plan.optString("planText");
        screen(Page.DETAIL, "Planas #" + id, planSummary(id, text));
        LinearLayout card = ui.card(content, 18);
        ui.add(card, ui.text(text, 15, Ui.DARK, false), 0);
        ui.add(content, ui.button("Redaguoti plano tekstą", false, () -> editPlan(id, text)), 14);
        ui.add(content, ui.button("Grįžti į planus", false, this::showPlans), 10);
    }

    private void editPlan(int id, String previous) {
        if (busy) return;
        EditText edit = ui.input("Plano tekstas", false);
        edit.setSingleLine(false);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        edit.setMinLines(4);
        edit.setMaxLines(8);
        edit.setGravity(Gravity.TOP | Gravity.START);
        edit.setText(previous);
        LinearLayout box = ui.column();
        box.setPadding(ui.dp(20), 0, ui.dp(20), 0);
        ui.add(box, edit, 12);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Redaguoti planą")
                .setView(box).setNegativeButton("Atšaukti", null)
                .setPositiveButton("Išsaugoti", null).create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String text = edit.getText().toString();
                    if (text.trim().isEmpty() || text.length() > 20000) {
                        edit.setError("Įveskite 1–20000 simbolių");
                        return;
                    }
                    dialog.dismiss();
                    hideKeyboard();
                    run(() -> api.updatePlan(id, text), this::showDetail);
                }));
        dialog.show();
    }

    private void showSettings() {
        if (busy) return;
        screen(Page.SETTINGS, "Nustatymai", "Organizacija " + clientId + " · " +
                (admin ? "Administratorius" : "Vartotojas"));
        ui.add(content, ui.button("Atnaujinti", false, this::showSettings), 14);
        run(api::settings, this::renderSettings);
    }

    private void renderSettings(JSONObject settings) {
        boolean current = settings.optBoolean("bendraVpJ");
        LinearLayout card = ui.card(content, 16);
        ui.add(card, ui.text("Vertikalus spaudimas (VP)", 20, Ui.DARK, true), 0);
        ui.add(card, ui.text("Bendros fizinės formos treniruočių pratimo variantas.", 14, Ui.MUTED, false), 8);
        if (!admin) {
            ui.add(card, ui.text(current ? "J · Dumbbell Shoulder Press (U05)"
                    : "I · Resistance Band Shoulder Press (U06)", 16, Ui.GREEN, true), 18);
            ui.add(card, ui.text("Nustatymą gali keisti tik administratorius.", 14, Ui.MUTED, false), 12);
            return;
        }

        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.VERTICAL);
        RadioButton j = radio("J · Dumbbell Shoulder Press (U05)");
        RadioButton i = radio("I · Resistance Band Shoulder Press (U06)");
        group.addView(j);
        group.addView(i);
        group.check(current ? j.getId() : i.getId());
        ui.add(card, group, 14);
        ui.add(card, ui.button("Išsaugoti nustatymą", true, () -> {
            if (busy) return;
            boolean selected = group.getCheckedRadioButtonId() == j.getId();
            run(() -> api.saveSettings(selected), saved -> {
                group.check(saved.optBoolean("bendraVpJ") ? j.getId() : i.getId());
                Toast.makeText(this, "Nustatymas išsaugotas", Toast.LENGTH_SHORT).show();
            });
        }), 18);
    }

    private RadioButton radio(String label) {
        RadioButton button = new RadioButton(this);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTextColor(Ui.DARK);
        button.setTextSize(15);
        button.setButtonTintList(ColorStateList.valueOf(Ui.GREEN));
        button.setMinHeight(ui.dp(56));
        return button;
    }

    private void logout() {
        if (busy) return;
        api = null;
        username = null;
        clientId = null;
        admin = false;
        showLogin();
    }

    private <T> void run(Callable<T> action, Consumer<T> success) {
        if (busy) return;
        busy = true;
        error.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            try {
                T value = action.call();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    busy = false;
                    progress.setVisibility(View.GONE);
                    success.accept(value);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    busy = false;
                    progress.setVisibility(View.GONE);
                    String message = exception instanceof ApiClient.ApiException
                            ? exception.getMessage() : "Nepavyko apdoroti serverio atsakymo.";
                    showError(message);
                });
            }
        });
    }

    private void showError(String message) {
        error.setText(message);
        error.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused != null) {
            InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(focused.getWindowToken(), 0);
            focused.clearFocus();
        }
    }

    @Override
    public void onBackPressed() {
        if (busy) return;
        if (page == Page.DETAIL) showPlans();
        else if (page != Page.LOGIN && page != Page.GENERATE) showGenerate();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}

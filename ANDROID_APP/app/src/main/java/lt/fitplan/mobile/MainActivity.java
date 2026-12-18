package lt.fitplan.mobile;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Programėlės karkasas: ekranų rėmas (antraštė + navigacija), foninės užklausos ir klaidų rodymas.
 * Pačių ekranų turinys yra atskirose klasėse (LoginScreen, GenerateScreen, ...).
 */
public class MainActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Ui ui;
    private Session session;
    private Page page = Page.LOGIN;
    private boolean busy;

    // Dabartinio ekrano vaizdai (perkuriami kiekvieną kartą atidarius ekraną)
    private TextView error;
    private ProgressBar progress;

    private LoginScreen loginScreen;
    private GenerateScreen generateScreen;
    private ResultScreen resultScreen;
    private PlansScreen plansScreen;
    private DetailScreen detailScreen;
    private SettingsScreen settingsScreen;

    // ---------- gyvavimo ciklas ----------

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        ui = new Ui(this);
        loginScreen = new LoginScreen(this);
        generateScreen = new GenerateScreen(this);
        resultScreen = new ResultScreen(this);
        plansScreen = new PlansScreen(this);
        detailScreen = new DetailScreen(this);
        settingsScreen = new SettingsScreen(this);
        showLogin();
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

    // ---------- navigacija (naudoja ekranai) ----------

    void showLogin() { loginScreen.show(); }
    void showGenerate() { generateScreen.show(); }
    void showResult(JSONObject response) { resultScreen.show(response); }
    void showPlans() { plansScreen.show(); }
    void showDetail(JSONObject plan) { detailScreen.show(plan); }
    void showSettings() { settingsScreen.show(); }

    void startSession(Session newSession) {
        session = newSession;
        showGenerate();
    }

    private void logout() {
        if (busy) return;
        session = null;
        showLogin();
    }

    // ---------- paslaugos ekranams ----------

    Ui ui() { return ui; }
    Session session() { return session; }
    boolean isBusy() { return busy; }

    /** Parodo pranešimą ekrane ir trumpu iššokančiu langeliu. */
    void showError(String message) {
        error.setText(message);
        error.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused == null) return;
        InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        focused.clearFocus();
    }

    /**
     * Vykdo tinklo užklausą foninėje gijoje, o rezultatą grąžina UI gijoje.
     * Kol užklausa vykdoma, kiti veiksmai blokuojami (busy).
     */
    <T> void run(Callable<T> action, Consumer<T> onSuccess) {
        if (busy) return;
        setBusy(true);
        executor.execute(() -> {
            try {
                T value = action.call();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setBusy(false);
                    onSuccess.accept(value);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    setBusy(false);
                    showError(errorMessage(exception));
                });
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        if (value) error.setVisibility(View.GONE);
    }

    private String errorMessage(Exception exception) {
        return exception instanceof ApiClient.ApiException
                ? exception.getMessage() : "Nepavyko apdoroti serverio atsakymo.";
    }

    // ---------- ekrano rėmas ----------

    /**
     * Sukuria ekrano rėmą (antraštė, progresas, turinys, apatinė navigacija)
     * ir grąžina turinio konteinerį, į kurį ekranas deda savo elementus.
     */
    LinearLayout open(Page next, String title, String subtitle) {
        page = next;
        LinearLayout root = ui.column();
        root.setBackgroundColor(Ui.BG);
        root.setPadding(0, ui.dp(8), 0, 0);
        setContentView(root);

        root.addView(buildHeader());
        progress = buildProgressBar();
        root.addView(progress, new LinearLayout.LayoutParams(-1, ui.dp(4)));

        LinearLayout content = buildContent(root);
        ui.add(content, ui.text(title, 30, Ui.DARK, true), 0);
        if (!subtitle.isEmpty()) ui.add(content, ui.text(subtitle, 15, Ui.MUTED, false), 6);
        error = buildErrorView();
        ui.add(content, error, 12);

        if (session != null) root.addView(buildNavigation(next));
        return content;
    }

    private LinearLayout buildHeader() {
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

        if (session != null) {
            identity.addView(ui.text(session.username + " · Klientas " + session.clientId,
                    12, Ui.MUTED, false));
            Button logout = ui.button("Atsijungti", false, this::logout);
            logout.setTextSize(13);
            header.addView(logout);
        }
        return header;
    }

    private ProgressBar buildProgressBar() {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(true);
        bar.setIndeterminateTintList(ColorStateList.valueOf(Ui.GREEN));
        bar.setVisibility(busy ? View.VISIBLE : View.GONE);
        return bar;
    }

    private LinearLayout buildContent(LinearLayout root) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        LinearLayout content = ui.column();
        content.setPadding(ui.dp(22), ui.dp(14), ui.dp(22), ui.dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return content;
    }

    private TextView buildErrorView() {
        TextView view = ui.text("", 15, Ui.ERROR, true);
        view.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        view.setBackground(ui.background(0xFFFFEBEB, 12, 0));
        view.setVisibility(View.GONE);
        return view;
    }

    private View buildNavigation(Page current) {
        LinearLayout column = ui.column();
        View divider = new View(this);
        divider.setBackgroundColor(Ui.LINE);
        column.addView(divider, new LinearLayout.LayoutParams(-1, ui.dp(1)));

        LinearLayout nav = ui.row();
        nav.setBackgroundColor(Ui.WHITE);
        nav.setPadding(ui.dp(10), ui.dp(9), ui.dp(10), ui.dp(9));
        navItem(nav, "Kurti planą", current == Page.GENERATE || current == Page.RESULT, this::showGenerate);
        navItem(nav, "Mano planai", current == Page.PLANS || current == Page.DETAIL, this::showPlans);
        navItem(nav, "Nustatymai", current == Page.SETTINGS, this::showSettings);
        column.addView(nav);
        return column;
    }

    private void navItem(LinearLayout nav, String label, boolean active, Runnable action) {
        Button button = ui.button(label, active, () -> {
            if (!busy) action.run();
        });
        button.setTextSize(13);
        button.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), ui.dp(8));
        if (!active) button.setBackground(ui.background(Ui.WHITE, 12, 0));
        button.setSelected(active);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        params.setMargins(ui.dp(3), 0, ui.dp(3), 0);
        nav.addView(button, params);
    }
}

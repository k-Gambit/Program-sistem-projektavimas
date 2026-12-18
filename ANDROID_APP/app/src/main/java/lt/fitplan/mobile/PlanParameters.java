package lt.fitplan.mobile;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Plano generavimo parametrai (tikslas, lygis, dienos, trukmė).
 *
 * Serveris saugo tik plano tekstą, todėl parametrai gaunami dviem būdais:
 *  1. tiksliai iš vietinės atminties (jei planas sukurtas šioje programėlėje);
 *  2. atkuriami iš plano teksto (veikia ir po duomenų išvalymo, ir planams iš Postman).
 */
final class PlanParameters {
    static final String[] GOAL_CODES = {"BENDRA", "JEGA", "ISTVERME"};
    static final String[] GOAL_LABELS = {"Bendra fizinė forma", "Jėga", "Ištvermė"};
    static final String[] LEVEL_CODES = {"PRADEDANTYSIS", "VIDUTINIS"};
    static final String[] LEVEL_LABELS = {"Pradedantysis", "Vidutinis"};
    static final int[] DURATIONS = {20, 30, 45, 60};
    static final String[] DAY_SHORT = {"Pr", "An", "Tr", "Kt", "Pn", "Št", "Sk"};
    static final String[] DAY_NAMES = {"Pirmadienis", "Antradienis", "Trečiadienis",
            "Ketvirtadienis", "Penktadienis", "Šeštadienis", "Sekmadienis"};

    private static final String PREFS = "plan_parameters";
    private static final Pattern DAY_LINE = Pattern.compile("(?m)^Diena: ([1-7]) \\|");
    private static final Pattern SERIES_LINE = Pattern.compile("(\\d+) serijos x (\\S+)");

    private final String goalLabel;     // null, jei nežinomas
    private final String levelLabel;    // null, jei nežinomas
    private final List<Integer> days;
    private final String durationLabel; // null, jei nežinoma
    private final boolean exact;

    private PlanParameters(String goalLabel, String levelLabel, List<Integer> days,
                           String durationLabel, boolean exact) {
        this.goalLabel = goalLabel;
        this.levelLabel = levelLabel;
        this.days = days;
        this.durationLabel = durationLabel;
        this.exact = exact;
    }

    /** Parametrai iš ką tik išsiųstos formos. */
    static PlanParameters fromInput(int goalIndex, int levelIndex, JSONArray days, int duration) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < days.length(); i++) list.add(days.optInt(i));
        return new PlanParameters(GOAL_LABELS[goalIndex], LEVEL_LABELS[levelIndex],
                list, duration + " min.", true);
    }

    /** Atkuria parametrus iš plano teksto, kai vietinių duomenų nėra. */
    static PlanParameters fromText(String text) {
        List<Integer> days = new ArrayList<>();
        Matcher dayMatcher = DAY_LINE.matcher(text);
        while (dayMatcher.find()) days.add(Integer.parseInt(dayMatcher.group(1)));

        String level = null;
        String goal = null;
        Matcher series = SERIES_LINE.matcher(text);
        if (series.find()) {
            level = series.group(1).equals("2") ? LEVEL_LABELS[0]
                  : series.group(1).equals("3") ? LEVEL_LABELS[1] : null;
            goal = goalFromRepetitions(series.group(2));
        }
        return new PlanParameters(goal, level, days, durationRange(text, days.size()), false);
    }

    private static String goalFromRepetitions(String repetitions) {
        switch (repetitions) {
            case "8–12": return GOAL_LABELS[0];
            case "5–8": return GOAL_LABELS[1];
            case "12–15": return GOAL_LABELS[2];
            default: return null;
        }
    }

    // Serveris pratimų skaičių renka pagal trukmę: ≤30 min. – 4, daugiau – 6.
    private static String durationRange(String text, int dayCount) {
        if (dayCount == 0) return null;
        int exercises = 0;
        for (String line : text.split("\n")) {
            if (line.startsWith("  ") && line.contains(" serijos x ")) exercises++;
        }
        if (exercises == 0 || exercises % dayCount != 0) return null;
        int perDay = exercises / dayCount;
        if (perDay == 4) return "20–30 min.";
        if (perDay == 6) return "45–60 min.";
        return null;
    }

    /** Daugiaeilis aprašas kortelei. */
    String describe() {
        StringBuilder out = new StringBuilder();
        if (goalLabel != null && levelLabel != null) out.append(goalLabel).append(" · ").append(levelLabel);
        else if (goalLabel != null) out.append(goalLabel);
        else if (levelLabel != null) out.append(levelLabel);

        String daysLine = daysLabel();
        if (!daysLine.isEmpty()) {
            if (out.length() > 0) out.append('\n');
            out.append(daysLine);
            if (durationLabel != null) out.append(" · ").append(durationLabel);
        } else if (durationLabel != null) {
            if (out.length() > 0) out.append('\n');
            out.append(durationLabel);
        }
        if (out.length() == 0) return "Generavimo parametrų nustatyti nepavyko.";
        if (!exact && durationLabel != null) out.append(" (trukmė apytikslė)");
        return out.toString();
    }

    private String daysLabel() {
        StringBuilder out = new StringBuilder();
        for (int day : days) {
            if (day < 1 || day > DAY_SHORT.length) continue;
            if (out.length() > 0) out.append(", ");
            out.append(DAY_SHORT[day - 1]);
        }
        return out.toString();
    }

    // ---- vietinė atmintis ----

    static void save(Context context, String key, PlanParameters parameters) {
        prefs(context).edit().putString(key, parameters.describe()).apply();
    }

    /** Išsaugotas tikslus aprašas arba atkurtas iš teksto. */
    static String describeFor(Context context, String key, String planText) {
        String saved = prefs(context).getString(key, null);
        return saved != null ? saved : fromText(planText).describe();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}

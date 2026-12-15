package lt.fitplan.mobile;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int GREEN = Color.rgb(33, 105, 78);
    static final int DARK = Color.rgb(22, 52, 40);
    static final int MUTED = Color.rgb(78, 101, 88);
    static final int BG = Color.rgb(241, 245, 241);
    static final int WHITE = Color.WHITE;
    static final int LINE = Color.rgb(216, 229, 219);
    static final int PALE = Color.rgb(225, 238, 229);
    static final int ERROR = Color.rgb(143, 35, 44);
    private final Context context;

    Ui(Context context) {
        this.context = context;
    }

    int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    LinearLayout column() {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    LinearLayout row() {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    GradientDrawable background(int color, int radius, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (stroke != 0) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setLineSpacing(dp(2), 1f);
        if (bold) text.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return text;
    }

    void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        parent.addView(child, params);
    }

    LinearLayout card(LinearLayout parent, int top) {
        LinearLayout card = column();
        card.setBackground(background(WHITE, 18, LINE));
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        add(parent, card, top);
        return card;
    }

    Button button(String label, boolean primary, Runnable click) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextSize(15);
        button.setTextColor(primary ? WHITE : GREEN);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(48));
        button.setMinimumHeight(dp(48));
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(12), dp(10), dp(12), dp(10));
        button.setStateListAnimator(null);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0x22446644),
                background(primary ? GREEN : PALE, 13, 0), null));
        button.setOnClickListener(v -> click.run());
        return button;
    }

    EditText input(String hint, boolean password) {
        EditText edit = new EditText(context);
        edit.setTextSize(16);
        edit.setTextColor(DARK);
        edit.setHintTextColor(MUTED);
        edit.setHint(hint);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT |
                (password ? InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS));
        edit.setPadding(dp(14), dp(12), dp(14), dp(12));
        edit.setMinHeight(dp(52));
        edit.setBackground(background(WHITE, 12, LINE));
        edit.setSaveEnabled(false);
        return edit;
    }
}

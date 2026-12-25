package com.rixus.spamblocker;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Lightweight native Android UI kit (zero external dependencies) with Dark/Light/System
 * palettes, high-contrast switches, interactive chips, and wrap flow layout.
 */
public class UiKit {

    public static int COLOR_BG = Color.parseColor("#0F172A");
    public static int COLOR_SURFACE = Color.parseColor("#111C33");
    public static int COLOR_CARD = Color.parseColor("#1E293B");
    public static int COLOR_INPUT = Color.parseColor("#0F172A");
    public static int COLOR_BORDER = Color.parseColor("#334155");
    public static int COLOR_TEXT = Color.parseColor("#F8FAFC");
    public static int COLOR_MUTED = Color.parseColor("#94A3B8");
    public static int COLOR_HINT = Color.parseColor("#64748B");
    public static int COLOR_CHIP_TEXT = Color.parseColor("#CBD5E1");
    public static int COLOR_BTN_SECONDARY = Color.parseColor("#334155");
    public static int COLOR_BTN_SECONDARY_TEXT = Color.WHITE;
    public static int COLOR_ACCENT = Color.parseColor("#2563EB");
    public static int COLOR_ACCENT_SOFT = Color.parseColor("#1E3A8A");
    public static int COLOR_GREEN = Color.parseColor("#16A34A");
    public static int COLOR_GREEN_SOFT = Color.parseColor("#14532D");
    public static int COLOR_GREEN_TEXT = Color.parseColor("#86EFAC");
    public static int COLOR_RED = Color.parseColor("#DC2626");
    public static int COLOR_RED_SOFT = Color.parseColor("#450A0A");
    public static int COLOR_RED_TEXT = Color.parseColor("#FCA5A5");
    public static int COLOR_AMBER_TEXT = Color.parseColor("#FBBF24");
    public static int COLOR_COUNTER_ACCENT = Color.parseColor("#60A5FA");

    public static boolean isDarkTheme = true;

    public static void applyTheme(Context ctx, String themeMode) {
        boolean dark;
        if (SpamPrefs.THEME_LIGHT.equals(themeMode)) {
            dark = false;
        } else if (SpamPrefs.THEME_DARK.equals(themeMode)) {
            dark = true;
        } else {
            int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            dark = (uiMode == Configuration.UI_MODE_NIGHT_YES);
        }
        isDarkTheme = dark;
        if (dark) {
            COLOR_BG = Color.parseColor("#0F172A");
            COLOR_SURFACE = Color.parseColor("#111C33");
            COLOR_CARD = Color.parseColor("#1E293B");
            COLOR_INPUT = Color.parseColor("#0F172A");
            COLOR_BORDER = Color.parseColor("#334155");
            COLOR_TEXT = Color.parseColor("#F8FAFC");
            COLOR_MUTED = Color.parseColor("#94A3B8");
            COLOR_HINT = Color.parseColor("#64748B");
            COLOR_CHIP_TEXT = Color.parseColor("#CBD5E1");
            COLOR_BTN_SECONDARY = Color.parseColor("#334155");
            COLOR_BTN_SECONDARY_TEXT = Color.WHITE;
            COLOR_ACCENT = Color.parseColor("#2563EB");
            COLOR_ACCENT_SOFT = Color.parseColor("#1E3A8A");
            COLOR_GREEN = Color.parseColor("#16A34A");
            COLOR_GREEN_SOFT = Color.parseColor("#14532D");
            COLOR_GREEN_TEXT = Color.parseColor("#86EFAC");
            COLOR_RED = Color.parseColor("#DC2626");
            COLOR_RED_SOFT = Color.parseColor("#450A0A");
            COLOR_RED_TEXT = Color.parseColor("#FCA5A5");
            COLOR_AMBER_TEXT = Color.parseColor("#FBBF24");
            COLOR_COUNTER_ACCENT = Color.parseColor("#60A5FA");
        } else {
            COLOR_BG = Color.parseColor("#F1F5F9");
            COLOR_SURFACE = Color.parseColor("#FFFFFF");
            COLOR_CARD = Color.parseColor("#FFFFFF");
            COLOR_INPUT = Color.parseColor("#F8FAFC");
            COLOR_BORDER = Color.parseColor("#CBD5E1");
            COLOR_TEXT = Color.parseColor("#0F172A");
            COLOR_MUTED = Color.parseColor("#475569");
            COLOR_HINT = Color.parseColor("#94A3B8");
            COLOR_CHIP_TEXT = Color.parseColor("#334155");
            COLOR_BTN_SECONDARY = Color.parseColor("#E2E8F0");
            COLOR_BTN_SECONDARY_TEXT = Color.parseColor("#0F172A");
            COLOR_ACCENT = Color.parseColor("#2563EB");
            COLOR_ACCENT_SOFT = Color.parseColor("#DBEAFE");
            COLOR_GREEN = Color.parseColor("#16A34A");
            COLOR_GREEN_SOFT = Color.parseColor("#DCFCE7");
            COLOR_GREEN_TEXT = Color.parseColor("#166534");
            COLOR_RED = Color.parseColor("#DC2626");
            COLOR_RED_SOFT = Color.parseColor("#FEE2E2");
            COLOR_RED_TEXT = Color.parseColor("#991B1B");
            COLOR_AMBER_TEXT = Color.parseColor("#B45309");
            COLOR_COUNTER_ACCENT = Color.parseColor("#2563EB");
        }
    }

    public interface ToggleListener {
        void onChanged(boolean checked);
    }

    public static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable roundedBg(Context ctx, int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setStroke(dp(ctx, 1), strokeColor);
        gd.setCornerRadius(dp(ctx, radiusDp));
        return gd;
    }

    public static LinearLayout createCard(Context ctx) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 16));
        card.setBackground(roundedBg(ctx, COLOR_CARD, COLOR_BORDER, 14));
        return card;
    }

    public static TextView createSectionTitle(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, 0, 0, dp(ctx, 8));
        return tv;
    }

    public static TextView createLabel(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    public static TextView createBodyText(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(COLOR_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        return tv;
    }

    public static EditText createInput(Context ctx, String hint) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(COLOR_HINT);
        et.setTextColor(COLOR_TEXT);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        et.setBackground(roundedBg(ctx, COLOR_INPUT, COLOR_BORDER, 10));
        et.setSingleLine(true);
        return et;
    }

    public static Button createButton(Context ctx, String text, int bgColor) {
        return createButton(ctx, text, bgColor, Color.WHITE);
    }

    public static Button createButton(Context ctx, String text, int bgColor, int textColor) {
        Button btn = new Button(ctx);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setBackground(roundedBg(ctx, bgColor, bgColor, 10));
        btn.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
        return btn;
    }

    public static Button createSecondaryButton(Context ctx, String text) {
        Button btn = createButton(ctx, text, COLOR_BTN_SECONDARY, COLOR_BTN_SECONDARY_TEXT);
        btn.setBackground(roundedBg(ctx, COLOR_BTN_SECONDARY, COLOR_BORDER, 10));
        return btn;
    }

    public static Button createSmallButton(Context ctx, String text, int bgColor) {
        Button btn = new Button(ctx);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setBackground(roundedBg(ctx, bgColor, bgColor, 8));
        btn.setMinimumHeight(0);
        btn.setMinHeight(0);
        btn.setMinimumWidth(0);
        btn.setMinWidth(0);
        btn.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
        return btn;
    }

    public static TextView createSelectableChip(Context ctx, String label, boolean selected, View.OnClickListener onClick) {
        TextView chip = new TextView(ctx);
        chip.setText(selected ? ("✓ " + label) : label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        int selectedText = isDarkTheme ? Color.WHITE : Color.parseColor("#1D4ED8");
        chip.setTextColor(selected ? selectedText : COLOR_CHIP_TEXT);
        chip.setPadding(dp(ctx, 12), dp(ctx, 7), dp(ctx, 12), dp(ctx, 7));
        chip.setBackground(roundedBg(
                ctx,
                selected ? COLOR_ACCENT_SOFT : COLOR_INPUT,
                selected ? COLOR_ACCENT : COLOR_BORDER,
                20
        ));
        chip.setOnClickListener(onClick);
        return chip;
    }

    public static TextView createRemovableChip(Context ctx, String label, int bg, int border, int textColor, View.OnClickListener onRemove) {
        TextView chip = new TextView(ctx);
        chip.setText(label + "  ×");
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextColor(textColor);
        chip.setPadding(dp(ctx, 12), dp(ctx, 7), dp(ctx, 12), dp(ctx, 7));
        chip.setBackground(roundedBg(ctx, bg, border, 20));
        chip.setOnClickListener(onRemove);
        return chip;
    }

    public static Switch addSwitchRow(Context ctx, LinearLayout parent, String title, String desc,
                                      boolean initial, ToggleListener listener) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(ctx, 6), 0, dp(ctx, 6));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(COLOR_TEXT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView d = new TextView(ctx);
        d.setText(desc);
        d.setTextColor(COLOR_MUTED);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textCol.addView(d);

        row.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = createStyledSwitch(ctx, initial, listener);
        row.addView(sw);

        parent.addView(row);
        return sw;
    }

    public static Switch createStyledSwitch(Context ctx, boolean initial, ToggleListener listener) {
        Switch sw = new Switch(ctx);
        sw.setTextOn("");
        sw.setTextOff("");
        sw.setShowText(false);
        sw.setSwitchMinWidth(dp(ctx, 50));

        GradientDrawable thumbOn = new GradientDrawable();
        thumbOn.setShape(GradientDrawable.OVAL);
        thumbOn.setSize(dp(ctx, 22), dp(ctx, 22));
        thumbOn.setColor(Color.WHITE);
        thumbOn.setStroke(dp(ctx, 2), COLOR_ACCENT);

        GradientDrawable thumbOff = new GradientDrawable();
        thumbOff.setShape(GradientDrawable.OVAL);
        thumbOff.setSize(dp(ctx, 22), dp(ctx, 22));
        thumbOff.setColor(isDarkTheme ? Color.parseColor("#E2E8F0") : Color.WHITE);
        thumbOff.setStroke(dp(ctx, 2), Color.parseColor("#64748B"));

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, thumbOn);
        thumb.addState(new int[]{}, thumbOff);

        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setCornerRadius(dp(ctx, 14));
        trackOn.setSize(dp(ctx, 50), dp(ctx, 26));
        trackOn.setColor(COLOR_ACCENT);
        trackOn.setStroke(dp(ctx, 1), Color.parseColor("#60A5FA"));

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setCornerRadius(dp(ctx, 14));
        trackOff.setSize(dp(ctx, 50), dp(ctx, 26));
        trackOff.setColor(isDarkTheme ? Color.parseColor("#475569") : Color.parseColor("#CBD5E1"));
        trackOff.setStroke(dp(ctx, 1), Color.parseColor("#94A3B8"));

        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, trackOn);
        track.addState(new int[]{}, trackOff);

        sw.setThumbDrawable(thumb);
        sw.setTrackDrawable(track);
        sw.setThumbTintList(null);
        sw.setTrackTintList(null);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onChanged(isChecked));
        return sw;
    }

    public static void addDivider(Context ctx, LinearLayout parent) {
        View v = new View(ctx);
        v.setBackgroundColor(COLOR_BORDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        lp.topMargin = dp(ctx, 6);
        lp.bottomMargin = dp(ctx, 6);
        parent.addView(v, lp);
    }

    public static LinearLayout.LayoutParams marginTop(Context ctx, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(ctx, topDp);
        return lp;
    }

    public static LinearLayout.LayoutParams marginBottom(Context ctx, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, bottomDp);
        return lp;
    }

    /**
     * Simple horizontal flow layout that wraps chips cleanly onto multiple lines.
     */
    public static class ChipFlowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        public ChipFlowLayout(Context context) {
            super(context);
            this.hGap = dp(context, 8);
            this.vGap = dp(context, 8);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxWidth = MeasureSpec.getSize(widthMeasureSpec);
            int widthMode = MeasureSpec.getMode(widthMeasureSpec);
            int availWidth = (widthMode == MeasureSpec.UNSPECIFIED) ? Integer.MAX_VALUE : (maxWidth - getPaddingLeft() - getPaddingRight());

            int x = 0;
            int y = 0;
            int rowHeight = 0;
            int childCount = getChildCount();

            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                measureChild(child,
                        MeasureSpec.makeMeasureSpec(availWidth, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (x > 0 && x + cw > availWidth) {
                    x = 0;
                    y += rowHeight + vGap;
                    rowHeight = 0;
                }
                x += cw + hGap;
                if (ch > rowHeight) rowHeight = ch;
            }
            int totalHeight = y + rowHeight + getPaddingTop() + getPaddingBottom();
            setMeasuredDimension(resolveSize(maxWidth, widthMeasureSpec), resolveSize(totalHeight, heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int availWidth = (r - l) - getPaddingLeft() - getPaddingRight();
            int x = getPaddingLeft();
            int y = getPaddingTop();
            int rowHeight = 0;
            int childCount = getChildCount();

            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (x > getPaddingLeft() && (x - getPaddingLeft()) + cw > availWidth) {
                    x = getPaddingLeft();
                    y += rowHeight + vGap;
                    rowHeight = 0;
                }
                child.layout(x, y, x + cw, y + ch);
                x += cw + hGap;
                if (ch > rowHeight) rowHeight = ch;
            }
        }
    }
}

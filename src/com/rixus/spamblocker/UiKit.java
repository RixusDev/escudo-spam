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
import android.widget.Toast;

import java.util.List;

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
     * Compact 7-day vertical bar chart built with pure native Views.
     */
    public static LinearLayout createWeeklyBarChart(Context ctx, List<SpamPrefs.DayCount> days) {
        LinearLayout chart = new LinearLayout(ctx);
        chart.setOrientation(LinearLayout.HORIZONTAL);
        chart.setGravity(Gravity.BOTTOM);
        chart.setPadding(dp(ctx, 8), dp(ctx, 10), dp(ctx, 8), dp(ctx, 8));
        chart.setBackground(roundedBg(ctx, COLOR_INPUT, COLOR_BORDER, 10));

        int max = 1;
        for (SpamPrefs.DayCount d : days) {
            if (d.count > max) max = d.count;
        }

        int maxBarPx = dp(ctx, 56);
        int minBarPx = dp(ctx, 5);
        int lastIdx = days.size() - 1;

        for (int i = 0; i < days.size(); i++) {
            SpamPrefs.DayCount d = days.get(i);
            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            TextView valText = new TextView(ctx);
            valText.setText(String.valueOf(d.count));
            valText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            valText.setTextColor(d.count > 0 ? COLOR_TEXT : COLOR_MUTED);
            valText.setTypeface(d.count > 0 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            valText.setGravity(Gravity.CENTER);
            col.addView(valText);

            int barH = d.count == 0 ? minBarPx : Math.max(dp(ctx, 10), (d.count * maxBarPx) / max);
            View bar = new View(ctx);
            int barColor = d.count == 0
                    ? COLOR_BORDER
                    : (i == lastIdx ? COLOR_ACCENT : Color.parseColor("#38BDF8"));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(barColor);
            bg.setCornerRadius(dp(ctx, 5));
            bar.setBackground(bg);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(ctx, 18), barH);
            barLp.topMargin = dp(ctx, 4);
            barLp.bottomMargin = dp(ctx, 5);
            col.addView(bar, barLp);

            TextView dayText = new TextView(ctx);
            dayText.setText(d.label);
            dayText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            dayText.setTextColor(i == lastIdx ? COLOR_TEXT : COLOR_MUTED);
            dayText.setTypeface(i == lastIdx ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            dayText.setGravity(Gravity.CENTER);
            col.addView(dayText);

            final String dLabel = d.label;
            final int dCount = d.count;
            col.setOnClickListener(v -> Toast.makeText(
                    ctx, ctx.getString(R.string.chart_day_toast, dLabel, dCount), Toast.LENGTH_SHORT).show());

            chart.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return chart;
    }

    /**
     * Horizontal percentage bars for top block reasons.
     */
    public static LinearLayout createReasonBars(Context ctx, List<SpamPrefs.ReasonStat> stats, String emptyText) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        if (stats == null || stats.isEmpty()) {
            wrap.addView(createBodyText(ctx, emptyText));
            return wrap;
        }
        int total = 0;
        for (SpamPrefs.ReasonStat s : stats) total += s.count;
        if (total <= 0) total = 1;

        int[] palette = {
                COLOR_ACCENT,
                Color.parseColor("#38BDF8"),
                Color.parseColor("#F59E0B"),
                COLOR_RED
        };

        for (int i = 0; i < stats.size(); i++) {
            SpamPrefs.ReasonStat s = stats.get(i);
            int pct = Math.max(1, (s.count * 100) / total);

            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(LinearLayout.HORIZONTAL);
            TextView lbl = new TextView(ctx);
            lbl.setText(s.reason);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            lbl.setTextColor(COLOR_TEXT);
            header.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView meta = new TextView(ctx);
            meta.setText(s.count + " (" + pct + "%)");
            meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            meta.setTextColor(COLOR_MUTED);
            meta.setTypeface(Typeface.DEFAULT_BOLD);
            header.addView(meta);
            wrap.addView(header, marginTop(ctx, i == 0 ? 0 : 8));

            LinearLayout track = new LinearLayout(ctx);
            track.setOrientation(LinearLayout.HORIZONTAL);
            GradientDrawable trackBg = new GradientDrawable();
            trackBg.setColor(COLOR_INPUT);
            trackBg.setCornerRadius(dp(ctx, 4));
            track.setBackground(trackBg);

            View fill = new View(ctx);
            GradientDrawable fillBg = new GradientDrawable();
            fillBg.setColor(palette[i % palette.length]);
            fillBg.setCornerRadius(dp(ctx, 4));
            fill.setBackground(fillBg);
            track.addView(fill, new LinearLayout.LayoutParams(0, dp(ctx, 7), pct));

            int rem = Math.max(0, 100 - pct);
            if (rem > 0) {
                track.addView(new View(ctx), new LinearLayout.LayoutParams(0, dp(ctx, 7), rem));
            }
            wrap.addView(track, marginTop(ctx, 4));
        }
        return wrap;
    }

    /**
     * Visual 24-hour timeline bar highlighting the active work-hours exception window.
     */
    public static LinearLayout createScheduleTimeline(Context ctx, String startStr, String endStr) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);

        int startMin = SpamRulesEngine.parseMinutesOfDay(startStr);
        int endMin = SpamRulesEngine.parseMinutesOfDay(endStr);
        if (startMin < 0 || endMin < 0 || startMin == endMin) {
            return wrap;
        }

        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_INPUT);
        bg.setCornerRadius(dp(ctx, 4));
        bg.setStroke(dp(ctx, 1), COLOR_BORDER);
        bar.setBackground(bg);

        int total = 24 * 60;
        if (startMin < endMin) {
            addTimelineSegment(ctx, bar, startMin, Color.TRANSPARENT);
            addTimelineSegment(ctx, bar, endMin - startMin, COLOR_ACCENT);
            addTimelineSegment(ctx, bar, total - endMin, Color.TRANSPARENT);
        } else {
            addTimelineSegment(ctx, bar, endMin, COLOR_ACCENT);
            addTimelineSegment(ctx, bar, startMin - endMin, Color.TRANSPARENT);
            addTimelineSegment(ctx, bar, total - startMin, COLOR_ACCENT);
        }
        wrap.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 10)));

        LinearLayout labels = new LinearLayout(ctx);
        labels.setOrientation(LinearLayout.HORIZONTAL);
        String[] ticks = {"00h", "06h", "12h", "18h", "24h"};
        for (int i = 0; i < ticks.length; i++) {
            TextView tv = new TextView(ctx);
            tv.setText(ticks[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            tv.setTextColor(COLOR_MUTED);
            tv.setGravity(i == 0 ? Gravity.START : (i == ticks.length - 1 ? Gravity.END : Gravity.CENTER));
            labels.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        wrap.addView(labels, marginTop(ctx, 3));
        return wrap;
    }

    private static void addTimelineSegment(Context ctx, LinearLayout bar, int weight, int color) {
        if (weight <= 0) return;
        View seg = new View(ctx);
        if (color != Color.TRANSPARENT) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(color);
            gd.setCornerRadius(dp(ctx, 3));
            seg.setBackground(gd);
        }
        bar.addView(seg, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight));
    }

    public static LinearLayout createStatusPill(Context ctx) {
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(ctx, 10), dp(ctx, 5), dp(ctx, 10), dp(ctx, 5));

        View dot = new View(ctx);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ctx, 8), dp(ctx, 8));
        dotLp.rightMargin = dp(ctx, 6);
        pill.addView(dot, dotLp);

        TextView label = new TextView(ctx);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        pill.addView(label);
        return pill;
    }

    public static void updateStatusPill(Context ctx, LinearLayout pill, String text,
                                        int dotColor, int bgColor, int borderColor, int textColor) {
        if (pill == null || pill.getChildCount() < 2) return;
        pill.setBackground(roundedBg(ctx, bgColor, borderColor, 16));
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(dotColor);
        pill.getChildAt(0).setBackground(dotBg);
        TextView lbl = (TextView) pill.getChildAt(1);
        lbl.setText(text);
        lbl.setTextColor(textColor);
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

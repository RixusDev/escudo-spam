package com.rixus.spamblocker;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int REQ_ROLE_CALL_SCREENING = 1001;
    private static final int REQ_EXPORT_JSON = 1002;
    private static final int REQ_IMPORT_JSON = 1003;

    private static final int TAB_SHIELD = 0;
    private static final int TAB_RULES = 1;
    private static final int TAB_LISTS = 2;
    private static final int TAB_CONFIG = 3;

    private static final String STATE_ACTIVE_TAB = "state_active_tab";

    private static final String URL_GITHUB = "https://github.com/RixusDev/escudo-spam";
    private static final String URL_OBTAINIUM = "https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam";

    private static final String[][] RECOMMENDED_PREFIXES = {
            {"0303", "0303 (BR)"},
            {"0300", "0300"},
            {"4004", "4004"},
            {"4003", "4003"},
            {"3003", "3003"},
            {"0800", "0800"},
            {"1800", "1800 (US)"},
            {"44", "+44 (UK)"},
            {"900", "900 (ES)"},
            {"800", "800 (MX)"}
    };

    private static final String[][] RECOMMENDED_DDDS = {
            {"11", "11 (SP)"},
            {"21", "21 (RJ)"},
            {"31", "31 (MG)"},
            {"41", "41 (PR)"},
            {"51", "51 (RS)"},
            {"61", "61 (DF)"},
            {"71", "71 (BA)"},
            {"81", "81 (PE)"},
            {"415", "415 (US)"},
            {"800", "800 (US)"}
    };

    private SpamPrefs prefs;

    private int activeTab = TAB_SHIELD;
    private boolean showingFullHistory = false;

    private ScrollView contentScroll;
    private LinearLayout[] tabButtons = new LinearLayout[4];
    private ImageView[] tabIcons = new ImageView[4];
    private TextView[] tabLabelsViews = new TextView[4];
    private LinearLayout headerStatusPill;

    // Update banner views
    private LinearLayout updateBannerCard;
    private TextView updateBannerTitle;
    private UpdateChecker.UpdateResult latestUpdateResult;

    // Shield tab views
    private LinearLayout shieldView;
    private TextView roleStatusText;
    private Button roleButton;
    private LinearLayout pauseActionContainer;
    private TextView todayCountText;
    private TextView weekCountText;
    private TextView totalCountText;
    private LinearLayout weeklyChartContainer;
    private LinearLayout reasonBarsContainer;
    private TextView lastScreenedText;
    private LinearLayout historyPreviewContainer;
    private Button viewAllHistoryButton;

    // Rules tab views
    private LinearLayout rulesView;
    private UiKit.ChipFlowLayout recPrefixesFlow;
    private TextView activePrefixesLabel;
    private UiKit.ChipFlowLayout activePrefixesFlow;
    private EditText customPrefixInput;
    private UiKit.ChipFlowLayout recDddsFlow;
    private UiKit.ChipFlowLayout activeDddsFlow;
    private EditText customDddInput;

    // Lists + Simulator views
    private LinearLayout listsView;
    private EditText listsSearchInput;
    private TextView blacklistTitleView;
    private EditText blacklistInput;
    private UiKit.ChipFlowLayout blacklistFlow;
    private TextView whitelistTitleView;
    private EditText whitelistInput;
    private UiKit.ChipFlowLayout whitelistFlow;
    private TextView blockedListTitleView;
    private LinearLayout listsBlockedContainer;
    private EditText testInput;
    private TextView testResultText;
    private TextView testNormalizedText;

    // Config tab views
    private LinearLayout configView;
    private EditText scheduleStartInput;
    private EditText scheduleEndInput;
    private UiKit.ChipFlowLayout scheduleDaysFlow;
    private LinearLayout scheduleTimelineContainer;
    private UiKit.ChipFlowLayout themeFlow;
    private UiKit.ChipFlowLayout langFlow;

    // Full history overlay view
    private LinearLayout fullHistoryView;
    private EditText historySearchInput;
    private LinearLayout fullHistoryContainer;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(SpamPrefs.wrapLocaleContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new SpamPrefs(this);
        UiKit.applyTheme(this, prefs.getThemeMode());

        if (savedInstanceState != null) {
            activeTab = savedInstanceState.getInt(STATE_ACTIVE_TAB, TAB_SHIELD);
        }

        if (getWindow() != null) {
            getWindow().setStatusBarColor(UiKit.COLOR_SURFACE);
            getWindow().setNavigationBarColor(UiKit.COLOR_SURFACE);
        }

        LinearLayout outerRoot = new LinearLayout(this);
        outerRoot.setOrientation(LinearLayout.VERTICAL);
        outerRoot.setBackgroundColor(UiKit.COLOR_BG);

        // Top Header (Title + Subtitle on left, Status Pill on right)
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(UiKit.COLOR_SURFACE);
        header.setPadding(UiKit.dp(this, 18), UiKit.dp(this, 14), UiKit.dp(this, 18), UiKit.dp(this, 12));

        LinearLayout headerLeft = new LinearLayout(this);
        headerLeft.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText(getString(R.string.app_name));
        title.setTextColor(UiKit.COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        headerLeft.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(getString(R.string.app_subtitle));
        subtitle.setTextColor(UiKit.COLOR_MUTED);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerLeft.addView(subtitle);

        header.addView(headerLeft, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        headerStatusPill = UiKit.createStatusPill(this);
        header.addView(headerStatusPill);

        outerRoot.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View topSep = new View(this);
        topSep.setBackgroundColor(UiKit.COLOR_BORDER);
        outerRoot.addView(topSep, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(this, 1)));

        // Middle scrollable content
        contentScroll = new ScrollView(this);
        contentScroll.setFillViewport(true);
        contentScroll.setBackgroundColor(UiKit.COLOR_BG);

        LinearLayout contentContainer = new LinearLayout(this);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 14), UiKit.dp(this, 16), UiKit.dp(this, 24));
        contentScroll.addView(contentContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        outerRoot.addView(contentScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Build all views
        shieldView = buildShieldTab();
        rulesView = buildRulesTab();
        listsView = buildListsTab();
        configView = buildConfigTab();
        fullHistoryView = buildFullHistoryView();

        contentContainer.addView(shieldView);
        contentContainer.addView(rulesView);
        contentContainer.addView(listsView);
        contentContainer.addView(configView);
        contentContainer.addView(fullHistoryView);

        // Bottom separator + Navigation Bar
        View botSep = new View(this);
        botSep.setBackgroundColor(UiKit.COLOR_BORDER);
        outerRoot.addView(botSep, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(this, 1)));

        LinearLayout bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setBackgroundColor(UiKit.COLOR_SURFACE);
        bottomNav.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 8), UiKit.dp(this, 8), UiKit.dp(this, 10));

        String[] tabLabels = {
                getString(R.string.tab_shield),
                getString(R.string.tab_rules),
                getString(R.string.tab_lists),
                getString(R.string.tab_config)
        };
        int[] tabIconRes = {
                R.drawable.ic_tab_shield,
                R.drawable.ic_tab_rules,
                R.drawable.ic_tab_lists,
                R.drawable.ic_tab_config
        };
        for (int i = 0; i < 4; i++) {
            final int tabIdx = i;
            LinearLayout tab = new LinearLayout(this);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(UiKit.dp(this, 4), UiKit.dp(this, 7), UiKit.dp(this, 4), UiKit.dp(this, 7));

            ImageView icon = new ImageView(this);
            icon.setImageResource(tabIconRes[i]);
            tab.addView(icon, new LinearLayout.LayoutParams(UiKit.dp(this, 20), UiKit.dp(this, 20)));

            TextView lbl = new TextView(this);
            lbl.setText(tabLabels[i]);
            lbl.setGravity(Gravity.CENTER);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lblLp.topMargin = UiKit.dp(this, 3);
            tab.addView(lbl, lblLp);

            tab.setOnClickListener(v -> {
                showingFullHistory = false;
                selectTab(tabIdx);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = UiKit.dp(this, 3);
            lp.rightMargin = UiKit.dp(this, 3);
            bottomNav.addView(tab, lp);
            tabButtons[i] = tab;
            tabIcons[i] = icon;
            tabLabelsViews[i] = lbl;
        }
        outerRoot.addView(bottomNav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Edge-to-edge inset handling
        outerRoot.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            header.setPadding(UiKit.dp(this, 18), top + UiKit.dp(this, 12), UiKit.dp(this, 18), UiKit.dp(this, 12));
            bottomNav.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 6), UiKit.dp(this, 8), bottom + UiKit.dp(this, 8));
            return insets;
        });

        setContentView(outerRoot);
        selectTab(activeTab);

        // Clean any leftover update APK from previous updates
        UpdateChecker.cleanupStaleUpdateApk(this);

        // Post-update welcome toast if versionCode increased
        checkPostUpdateNotice();

        // Optional background GitHub update check (24h + ETag)
        UpdateChecker.checkAsync(this, getAppVersionName(), false, result -> handleUpdateResult(result, false));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_ACTIVE_TAB, activeTab);
    }

    @Override
    protected void onResume() {
        super.onResume();
        prefs.pruneRecentCallers();
        refreshAll();
    }

    @Override
    public void onBackPressed() {
        if (showingFullHistory) {
            showingFullHistory = false;
            selectTab(TAB_SHIELD);
            return;
        }
        super.onBackPressed();
    }

    private void selectTab(int tabIdx) {
        activeTab = tabIdx;
        shieldView.setVisibility(!showingFullHistory && tabIdx == TAB_SHIELD ? View.VISIBLE : View.GONE);
        rulesView.setVisibility(!showingFullHistory && tabIdx == TAB_RULES ? View.VISIBLE : View.GONE);
        listsView.setVisibility(!showingFullHistory && tabIdx == TAB_LISTS ? View.VISIBLE : View.GONE);
        configView.setVisibility(!showingFullHistory && tabIdx == TAB_CONFIG ? View.VISIBLE : View.GONE);
        fullHistoryView.setVisibility(showingFullHistory ? View.VISIBLE : View.GONE);

        int selectedText = UiKit.isDarkTheme ? Color.WHITE : Color.parseColor("#1D4ED8");
        for (int i = 0; i < 4; i++) {
            boolean selected = !showingFullHistory && i == tabIdx;
            int fg = selected ? selectedText : UiKit.COLOR_MUTED;
            tabIcons[i].setColorFilter(fg);
            tabLabelsViews[i].setTextColor(fg);
            tabLabelsViews[i].setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tabButtons[i].setBackground(selected
                    ? UiKit.roundedBg(this, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, 10)
                    : null);
        }
        contentScroll.scrollTo(0, 0);
        refreshAll();
    }

    private void refreshAll() {
        refreshStatus();
        refreshPauseSection();
        refreshStats();
        refreshHistoryPreview();
        refreshPrefixChips();
        refreshDddChips();
        refreshListChips();
        refreshScheduleControls();
        refreshAppearanceChips();
        if (showingFullHistory) {
            refreshFullHistory();
        }
    }

    // ==================== TAB 0: SHIELD (MAIN) ====================

    private LinearLayout buildShieldTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // GitHub Update Banner (hidden unless a newer release exists & is not ignored)
        updateBannerCard = new LinearLayout(this);
        updateBannerCard.setOrientation(LinearLayout.VERTICAL);
        updateBannerCard.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 12));
        updateBannerCard.setBackground(UiKit.roundedBg(this, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, 14));
        updateBannerCard.setVisibility(View.GONE);

        updateBannerTitle = new TextView(this);
        updateBannerTitle.setTextColor(UiKit.isDarkTheme ? Color.WHITE : Color.parseColor("#1E3A8A"));
        updateBannerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        updateBannerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        updateBannerCard.addView(updateBannerTitle);

        TextView updDesc = UiKit.createBodyText(this, getString(R.string.update_banner_desc));
        updDesc.setPadding(0, UiKit.dp(this, 3), 0, UiKit.dp(this, 8));
        updateBannerCard.addView(updDesc);

        LinearLayout updBtnRow = new LinearLayout(this);
        updBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button updGoBtn = UiKit.createSmallButton(this, getString(R.string.btn_update_download), UiKit.COLOR_ACCENT);
        updGoBtn.setOnClickListener(v -> startInAppUpdate());
        LinearLayout.LayoutParams u1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        u1.rightMargin = UiKit.dp(this, 6);
        updBtnRow.addView(updGoBtn, u1);

        Button updNotesBtn = UiKit.createSmallButton(this, getString(R.string.btn_update_notes), UiKit.COLOR_BTN_SECONDARY);
        updNotesBtn.setTextColor(UiKit.COLOR_BTN_SECONDARY_TEXT);
        updNotesBtn.setOnClickListener(v -> {
            if (latestUpdateResult != null) {
                new AlertDialog.Builder(this)
                        .setTitle(getString(R.string.update_banner_title, latestUpdateResult.latestTag))
                        .setMessage(latestUpdateResult.releaseNotes.isEmpty()
                                ? getString(R.string.update_banner_desc)
                                : latestUpdateResult.releaseNotes)
                        .setPositiveButton(getString(R.string.btn_update_download), (d, w) -> startInAppUpdate())
                        .setNeutralButton(getString(R.string.btn_update_browser), (d, w) -> openUrl(latestUpdateResult.downloadUrl))
                        .setNegativeButton(getString(R.string.cfg_cancel), null)
                        .show();
            }
        });
        LinearLayout.LayoutParams u2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        u2.rightMargin = UiKit.dp(this, 6);
        updBtnRow.addView(updNotesBtn, u2);

        Button updIgnoreBtn = UiKit.createSmallButton(this, getString(R.string.btn_update_ignore), UiKit.COLOR_BORDER);
        updIgnoreBtn.setOnClickListener(v -> {
            if (latestUpdateResult != null) {
                prefs.setIgnoredUpdateTag(latestUpdateResult.latestTag);
            }
            updateBannerCard.setVisibility(View.GONE);
        });
        updBtnRow.addView(updIgnoreBtn);

        updateBannerCard.addView(updBtnRow);
        col.addView(updateBannerCard, UiKit.marginBottom(this, 14));

        LinearLayout statusCard = UiKit.createCard(this);
        statusCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_status)));

        UiKit.addSwitchRow(this, statusCard, getString(R.string.rule_master_title),
                getString(R.string.rule_master_desc), prefs.isEnabled(),
                checked -> {
                    prefs.setEnabled(checked);
                    if (!checked) prefs.clearPause();
                    refreshStatus();
                    refreshPauseSection();
                });

        UiKit.addDivider(this, statusCard);

        // Temporary Pause section (30 min / 1h / Resume)
        pauseActionContainer = new LinearLayout(this);
        pauseActionContainer.setOrientation(LinearLayout.VERTICAL);
        statusCard.addView(pauseActionContainer, UiKit.marginBottom(this, 8));

        UiKit.addDivider(this, statusCard);

        roleStatusText = UiKit.createBodyText(this, "");
        statusCard.addView(roleStatusText);

        roleButton = UiKit.createButton(this, getString(R.string.role_button_inactive), UiKit.COLOR_ACCENT);
        roleButton.setOnClickListener(v -> requestCallScreeningRole());
        statusCard.addView(roleButton, UiKit.marginTop(this, 8));

        TextView privacyText = UiKit.createBodyText(this, getString(R.string.privacy_note));
        privacyText.setPadding(0, UiKit.dp(this, 10), 0, 0);
        statusCard.addView(privacyText);

        boolean isSamsung = Build.MANUFACTURER != null
                && Build.MANUFACTURER.toLowerCase(Locale.US).contains("samsung");
        TextView oemHint = UiKit.createBodyText(this, getString(
                isSamsung ? R.string.oem_hint_samsung : R.string.oem_hint_generic));
        oemHint.setPadding(0, UiKit.dp(this, 6), 0, 0);
        statusCard.addView(oemHint);

        Button batteryBtn = UiKit.createSecondaryButton(this, getString(R.string.btn_battery_settings));
        batteryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", getPackageName(), null));
            startActivity(intent);
        });
        statusCard.addView(batteryBtn, UiKit.marginTop(this, 8));

        col.addView(statusCard, UiKit.marginBottom(this, 14));

        // Protection Summary Card (Today / 7 days / Total)
        LinearLayout statsCard = UiKit.createCard(this);
        statsCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_stats)));

        LinearLayout countersRow = new LinearLayout(this);
        countersRow.setOrientation(LinearLayout.HORIZONTAL);

        todayCountText = addStatBox(countersRow, getString(R.string.stats_today), UiKit.COLOR_COUNTER_ACCENT, true);
        weekCountText = addStatBox(countersRow, getString(R.string.stats_week), UiKit.COLOR_TEXT, true);
        totalCountText = addStatBox(countersRow, getString(R.string.stats_total), UiKit.COLOR_TEXT, false);

        statsCard.addView(countersRow);

        statsCard.addView(UiKit.createLabel(this, getString(R.string.chart_7days_title)), UiKit.marginTop(this, 12));
        weeklyChartContainer = new LinearLayout(this);
        weeklyChartContainer.setOrientation(LinearLayout.VERTICAL);
        statsCard.addView(weeklyChartContainer, UiKit.marginTop(this, 6));

        statsCard.addView(UiKit.createLabel(this, getString(R.string.chart_reasons_title)), UiKit.marginTop(this, 12));
        reasonBarsContainer = new LinearLayout(this);
        reasonBarsContainer.setOrientation(LinearLayout.VERTICAL);
        statsCard.addView(reasonBarsContainer, UiKit.marginTop(this, 6));

        lastScreenedText = UiKit.createBodyText(this, "");
        lastScreenedText.setPadding(0, UiKit.dp(this, 10), 0, 0);
        statsCard.addView(lastScreenedText);

        col.addView(statsCard, UiKit.marginBottom(this, 14));

        // Compact Recent History Card
        LinearLayout historyCard = UiKit.createCard(this);
        historyCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_history)));

        historyPreviewContainer = new LinearLayout(this);
        historyPreviewContainer.setOrientation(LinearLayout.VERTICAL);
        historyCard.addView(historyPreviewContainer);

        viewAllHistoryButton = UiKit.createSecondaryButton(this, getString(R.string.btn_view_all_history, 0));
        viewAllHistoryButton.setOnClickListener(v -> {
            showingFullHistory = true;
            selectTab(activeTab);
        });
        historyCard.addView(viewAllHistoryButton, UiKit.marginTop(this, 10));

        col.addView(historyCard);
        return col;
    }

    private TextView addStatBox(LinearLayout parent, String label, int numColor, boolean rightMargin) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 10), UiKit.dp(this, 8), UiKit.dp(this, 10));
        box.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 10));

        TextView num = new TextView(this);
        num.setText("0");
        num.setGravity(Gravity.CENTER);
        num.setTextColor(numColor);
        num.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        num.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(num);

        TextView lbl = UiKit.createBodyText(this, label);
        lbl.setGravity(Gravity.CENTER);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        box.addView(lbl);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (rightMargin) lp.rightMargin = UiKit.dp(this, 8);
        parent.addView(box, lp);
        return num;
    }

    // ==================== TAB 1: RULES ====================

    private LinearLayout buildRulesTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // Interactive Spam Prefixes Card
        LinearLayout prefixCard = UiKit.createCard(this);
        UiKit.addSwitchRow(this, prefixCard, getString(R.string.rule_prefixes_title),
                getString(R.string.rule_prefixes_desc), prefs.isBlockPrefixesEnabled(),
                checked -> prefs.setBlockPrefixesEnabled(checked));

        prefixCard.addView(UiKit.createLabel(this, getString(R.string.rule_prefixes_recommended)),
                UiKit.marginTop(this, 8));
        recPrefixesFlow = new UiKit.ChipFlowLayout(this);
        prefixCard.addView(recPrefixesFlow, UiKit.marginTop(this, 6));

        activePrefixesLabel = UiKit.createLabel(this, getString(R.string.rule_prefixes_active));
        prefixCard.addView(activePrefixesLabel, UiKit.marginTop(this, 12));
        activePrefixesFlow = new UiKit.ChipFlowLayout(this);
        prefixCard.addView(activePrefixesFlow, UiKit.marginTop(this, 6));

        LinearLayout addPrefixRow = new LinearLayout(this);
        addPrefixRow.setOrientation(LinearLayout.HORIZONTAL);
        addPrefixRow.setGravity(Gravity.CENTER_VERTICAL);

        customPrefixInput = UiKit.createInput(this, getString(R.string.rule_wildcard_hint));
        customPrefixInput.setInputType(InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams inpLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inpLp.rightMargin = UiKit.dp(this, 8);
        addPrefixRow.addView(customPrefixInput, inpLp);

        Button addPrefixBtn = UiKit.createSmallButton(this, getString(R.string.btn_add), UiKit.COLOR_ACCENT);
        addPrefixBtn.setOnClickListener(v -> {
            String val = SpamPrefs.patternSanitize(customPrefixInput.getText().toString());
            if (val.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_invalid_pattern), Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.addPrefix(val);
            customPrefixInput.setText("");
            refreshPrefixChips();
            Toast.makeText(this, getString(R.string.toast_added, val), Toast.LENGTH_SHORT).show();
        });
        addPrefixRow.addView(addPrefixBtn);
        prefixCard.addView(addPrefixRow, UiKit.marginTop(this, 12));

        col.addView(prefixCard, UiKit.marginBottom(this, 14));

        // Interactive Area Codes / DDDs Card
        LinearLayout dddCard = UiKit.createCard(this);
        dddCard.addView(UiKit.createSectionTitle(this, getString(R.string.rule_ddds_title)));
        dddCard.addView(UiKit.createBodyText(this, getString(R.string.rule_ddds_desc)));

        dddCard.addView(UiKit.createLabel(this, getString(R.string.rule_ddds_recommended)),
                UiKit.marginTop(this, 10));
        recDddsFlow = new UiKit.ChipFlowLayout(this);
        dddCard.addView(recDddsFlow, UiKit.marginTop(this, 6));

        dddCard.addView(UiKit.createLabel(this, getString(R.string.rule_ddds_active)),
                UiKit.marginTop(this, 12));
        activeDddsFlow = new UiKit.ChipFlowLayout(this);
        dddCard.addView(activeDddsFlow, UiKit.marginTop(this, 6));

        LinearLayout addDddRow = new LinearLayout(this);
        addDddRow.setOrientation(LinearLayout.HORIZONTAL);
        addDddRow.setGravity(Gravity.CENTER_VERTICAL);

        customDddInput = UiKit.createInput(this, getString(R.string.rule_ddds_hint));
        customDddInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams dddLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dddLp.rightMargin = UiKit.dp(this, 8);
        addDddRow.addView(customDddInput, dddLp);

        Button addDddBtn = UiKit.createSmallButton(this, getString(R.string.btn_add), UiKit.COLOR_ACCENT);
        addDddBtn.setOnClickListener(v -> {
            String val = SpamPrefs.digitsOnly(customDddInput.getText().toString());
            if (val.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_invalid_number), Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.addBlockedDdd(val);
            customDddInput.setText("");
            refreshDddChips();
            Toast.makeText(this, getString(R.string.toast_added, val), Toast.LENGTH_SHORT).show();
        });
        addDddRow.addView(addDddBtn);
        dddCard.addView(addDddRow, UiKit.marginTop(this, 12));

        col.addView(dddCard, UiKit.marginBottom(this, 14));

        // Notification / Call Log Preferences Card
        LinearLayout notifCard = UiKit.createCard(this);
        UiKit.addSwitchRow(this, notifCard, getString(R.string.rule_silent_title),
                getString(R.string.rule_silent_desc), prefs.isSkipNotification(),
                checked -> prefs.setSkipNotification(checked));

        UiKit.addDivider(this, notifCard);

        UiKit.addSwitchRow(this, notifCard, getString(R.string.rule_skip_log_title),
                getString(R.string.rule_skip_log_desc), prefs.isSkipCallLog(),
                checked -> prefs.setSkipCallLog(checked));

        UiKit.addDivider(this, notifCard);

        UiKit.addSwitchRow(this, notifCard, getString(R.string.rule_silence_only_title),
                getString(R.string.rule_silence_only_desc), prefs.isSilenceOnly(),
                checked -> prefs.setSilenceOnly(checked));

        col.addView(notifCard, UiKit.marginBottom(this, 14));

        // Rule Simulator Card
        LinearLayout testCard = UiKit.createCard(this);
        testCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_tester)));
        testCard.addView(UiKit.createBodyText(this, getString(R.string.tester_desc)));

        testInput = UiKit.createInput(this, getString(R.string.tester_hint));
        testInput.setInputType(InputType.TYPE_CLASS_PHONE);
        testCard.addView(testInput, UiKit.marginTop(this, 10));

        Button testButton = UiKit.createButton(this, getString(R.string.btn_test_now), UiKit.COLOR_ACCENT);
        testButton.setOnClickListener(v -> runSimulation(testInput.getText().toString().trim()));
        testCard.addView(testButton, UiKit.marginTop(this, 8));

        testResultText = new TextView(this);
        testResultText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        testResultText.setTypeface(Typeface.DEFAULT_BOLD);
        testResultText.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 12));
        testResultText.setVisibility(View.GONE);
        testCard.addView(testResultText, UiKit.marginTop(this, 12));

        testNormalizedText = UiKit.createBodyText(this, "");
        testNormalizedText.setVisibility(View.GONE);
        testCard.addView(testNormalizedText, UiKit.marginTop(this, 6));

        testCard.addView(UiKit.createLabel(this, getString(R.string.tester_quick_label)),
                UiKit.marginTop(this, 14));

        UiKit.ChipFlowLayout quickFlow = new UiKit.ChipFlowLayout(this);
        String[][] samples = {
                {"03031234567", "03031234567"},
                {"", getString(R.string.tester_quick_private)},
                {"+5511987654321", "+55 11 98765-4321"},
                {"+14155551234", "+1 415 555-1234"}
        };
        for (String[] s : samples) {
            quickFlow.addView(UiKit.createSelectableChip(this, s[1], false, v -> {
                testInput.setText(s[0]);
                runSimulation(s[0]);
            }));
        }
        testCard.addView(quickFlow, UiKit.marginTop(this, 8));

        col.addView(testCard, UiKit.marginBottom(this, 14));

        // Backup (Export / Import Rules) Card
        LinearLayout backupCard = UiKit.createCard(this);
        backupCard.addView(UiKit.createSectionTitle(this, getString(R.string.cfg_section_data)));

        Button rulesExportBtn = UiKit.createButton(this, getString(R.string.cfg_btn_export), UiKit.COLOR_ACCENT);
        rulesExportBtn.setOnClickListener(v -> launchExportRules());
        backupCard.addView(rulesExportBtn);

        Button rulesImportBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_import));
        rulesImportBtn.setOnClickListener(v -> launchImportRules());
        backupCard.addView(rulesImportBtn, UiKit.marginTop(this, 8));

        col.addView(backupCard);
        return col;
    }

    // ==================== TAB 2: LISTS ====================

    private LinearLayout buildListsTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // Quick Search across Lists & Blocked Numbers
        listsSearchInput = UiKit.createInput(this, getString(R.string.search_hint));
        listsSearchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        listsSearchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                refreshListChips();
            }
        });
        col.addView(listsSearchInput, UiKit.marginBottom(this, 12));

        // Blacklist Card
        LinearLayout blackCard = UiKit.createCard(this);
        blacklistTitleView = UiKit.createSectionTitle(this, getString(R.string.blacklist_title));
        blackCard.addView(blacklistTitleView);

        LinearLayout addBlRow = new LinearLayout(this);
        addBlRow.setOrientation(LinearLayout.HORIZONTAL);
        addBlRow.setGravity(Gravity.CENTER_VERTICAL);

        blacklistInput = UiKit.createInput(this, getString(R.string.rule_wildcard_hint));
        blacklistInput.setInputType(InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams blLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blLp.rightMargin = UiKit.dp(this, 8);
        addBlRow.addView(blacklistInput, blLp);

        Button addBlBtn = UiKit.createSmallButton(this, getString(R.string.btn_add), UiKit.COLOR_RED);
        addBlBtn.setOnClickListener(v -> {
            String val = SpamPrefs.patternSanitize(blacklistInput.getText().toString());
            if (val.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_invalid_pattern), Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.addToBlacklist(val);
            blacklistInput.setText("");
            refreshListChips();
            Toast.makeText(this, getString(R.string.toast_added, val), Toast.LENGTH_SHORT).show();
        });
        addBlRow.addView(addBlBtn);
        blackCard.addView(addBlRow);

        blacklistFlow = new UiKit.ChipFlowLayout(this);
        blackCard.addView(blacklistFlow, UiKit.marginTop(this, 12));

        col.addView(blackCard, UiKit.marginBottom(this, 14));

        // Whitelist Card
        LinearLayout whiteCard = UiKit.createCard(this);
        whitelistTitleView = UiKit.createSectionTitle(this, getString(R.string.whitelist_title));
        whiteCard.addView(whitelistTitleView);

        LinearLayout addWlRow = new LinearLayout(this);
        addWlRow.setOrientation(LinearLayout.HORIZONTAL);
        addWlRow.setGravity(Gravity.CENTER_VERTICAL);

        whitelistInput = UiKit.createInput(this, getString(R.string.whitelist_hint));
        whitelistInput.setInputType(InputType.TYPE_CLASS_PHONE);
        LinearLayout.LayoutParams wlLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wlLp.rightMargin = UiKit.dp(this, 8);
        addWlRow.addView(whitelistInput, wlLp);

        Button addWlBtn = UiKit.createSmallButton(this, getString(R.string.btn_add), UiKit.COLOR_GREEN);
        addWlBtn.setOnClickListener(v -> {
            String val = SpamPrefs.digitsOnly(whitelistInput.getText().toString());
            if (val.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_invalid_number), Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.addToWhitelist(val);
            whitelistInput.setText("");
            refreshListChips();
            Toast.makeText(this, getString(R.string.toast_added, val), Toast.LENGTH_SHORT).show();
        });
        addWlRow.addView(addWlBtn);
        whiteCard.addView(addWlRow);

        whitelistFlow = new UiKit.ChipFlowLayout(this);
        whiteCard.addView(whitelistFlow, UiKit.marginTop(this, 12));

        col.addView(whiteCard, UiKit.marginBottom(this, 14));

        // Blocked Numbers History Card
        LinearLayout blockedCard = UiKit.createCard(this);
        LinearLayout blockedHeader = new LinearLayout(this);
        blockedHeader.setOrientation(LinearLayout.HORIZONTAL);
        blockedHeader.setGravity(Gravity.CENTER_VERTICAL);

        blockedListTitleView = UiKit.createSectionTitle(this, getString(R.string.blocked_list_title));
        blockedListTitleView.setPadding(0, 0, 0, 0);
        blockedHeader.addView(blockedListTitleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button clearBlockedBtn = UiKit.createSmallButton(this, getString(R.string.btn_clear), UiKit.COLOR_RED);
        clearBlockedBtn.setOnClickListener(v -> {
            prefs.clearBlockedHistory();
            prefs.clearRecentCallers();
            refreshHistoryPreview();
            refreshListChips();
            Toast.makeText(this, getString(R.string.toast_history_cleared), Toast.LENGTH_SHORT).show();
        });
        blockedHeader.addView(clearBlockedBtn);
        blockedCard.addView(blockedHeader, UiKit.marginBottom(this, 10));

        listsBlockedContainer = new LinearLayout(this);
        listsBlockedContainer.setOrientation(LinearLayout.VERTICAL);
        blockedCard.addView(listsBlockedContainer);

        col.addView(blockedCard);
        return col;
    }

    private void launchExportRules() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "escudo-spam-backup.json");
        startActivityForResult(intent, REQ_EXPORT_JSON);
    }

    private void launchImportRules() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQ_IMPORT_JSON);
    }

    private void runSimulation(String num) {
        int pres = num.isEmpty()
                ? TelecomManager.PRESENTATION_RESTRICTED
                : TelecomManager.PRESENTATION_ALLOWED;
        SpamEvaluator.Result res = SpamEvaluator.evaluate(this, num, pres);
        testResultText.setVisibility(View.VISIBLE);
        if (res.shouldBlock) {
            testResultText.setText(getString(R.string.result_blocked, res.reason));
            testResultText.setBackground(UiKit.roundedBg(this, UiKit.COLOR_RED_SOFT, UiKit.COLOR_RED, 10));
            testResultText.setTextColor(UiKit.COLOR_RED_TEXT);
        } else {
            testResultText.setText(getString(R.string.result_allowed, res.reason));
            testResultText.setBackground(UiKit.roundedBg(this, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN, 10));
            testResultText.setTextColor(UiKit.COLOR_GREEN_TEXT);
        }
        String norm = SpamRulesEngine.normalizeForDisplay(num);
        if (!norm.isEmpty()) {
            testNormalizedText.setText(getString(R.string.tester_normalized, norm));
            testNormalizedText.setVisibility(View.VISIBLE);
        } else {
            testNormalizedText.setVisibility(View.GONE);
        }
    }

    // ==================== TAB 3: CONFIG (SETTINGS) ====================

    private LinearLayout buildConfigTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // 1. Behavior Card
        LinearLayout behaviorCard = UiKit.createCard(this);
        behaviorCard.addView(UiKit.createSectionTitle(this, getString(R.string.cfg_section_behavior)));

        UiKit.addSwitchRow(this, behaviorCard, getString(R.string.rule_non_contacts_title),
                getString(R.string.rule_non_contacts_desc), prefs.isBlockNonContacts(),
                checked -> prefs.setBlockNonContacts(checked));

        UiKit.addDivider(this, behaviorCard);

        UiKit.addSwitchRow(this, behaviorCard, getString(R.string.rule_repeat_caller_title),
                getString(R.string.rule_repeat_caller_desc), prefs.isAllowRepeatCaller(),
                checked -> {
                    prefs.setAllowRepeatCaller(checked);
                    if (!checked) {
                        prefs.clearRecentCallers();
                    }
                });

        UiKit.addDivider(this, behaviorCard);

        UiKit.addSwitchRow(this, behaviorCard, getString(R.string.rule_private_title),
                getString(R.string.rule_private_desc), prefs.isBlockPrivate(),
                checked -> prefs.setBlockPrivate(checked));

        UiKit.addDivider(this, behaviorCard);

        UiKit.addSwitchRow(this, behaviorCard, getString(R.string.rule_schedule_title),
                getString(R.string.rule_schedule_desc), prefs.isScheduleEnabled(),
                checked -> prefs.setScheduleEnabled(checked));

        LinearLayout schedRow = new LinearLayout(this);
        schedRow.setOrientation(LinearLayout.HORIZONTAL);
        schedRow.setGravity(Gravity.CENTER_VERTICAL);

        scheduleStartInput = UiKit.createInput(this, getString(R.string.rule_schedule_start));
        scheduleStartInput.setText(prefs.getScheduleStart());
        LinearLayout.LayoutParams s1Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        s1Lp.rightMargin = UiKit.dp(this, 6);
        schedRow.addView(scheduleStartInput, s1Lp);

        scheduleEndInput = UiKit.createInput(this, getString(R.string.rule_schedule_end));
        scheduleEndInput.setText(prefs.getScheduleEnd());
        LinearLayout.LayoutParams s2Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        s2Lp.rightMargin = UiKit.dp(this, 6);
        schedRow.addView(scheduleEndInput, s2Lp);

        Button saveSchedBtn = UiKit.createSmallButton(this, getString(R.string.btn_save_schedule), UiKit.COLOR_ACCENT);
        saveSchedBtn.setOnClickListener(v -> {
            String start = scheduleStartInput.getText().toString().trim();
            String end = scheduleEndInput.getText().toString().trim();
            if (SpamRulesEngine.parseMinutesOfDay(start) < 0 || SpamRulesEngine.parseMinutesOfDay(end) < 0) {
                Toast.makeText(this, getString(R.string.toast_schedule_invalid), Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.setScheduleWindow(start, end);
            refreshScheduleControls();
            Toast.makeText(this, getString(R.string.toast_schedule_saved, start, end), Toast.LENGTH_SHORT).show();
        });
        schedRow.addView(saveSchedBtn);
        behaviorCard.addView(schedRow, UiKit.marginTop(this, 8));

        behaviorCard.addView(UiKit.createLabel(this, getString(R.string.rule_schedule_days_label)),
                UiKit.marginTop(this, 10));
        scheduleDaysFlow = new UiKit.ChipFlowLayout(this);
        behaviorCard.addView(scheduleDaysFlow, UiKit.marginTop(this, 6));

        scheduleTimelineContainer = new LinearLayout(this);
        scheduleTimelineContainer.setOrientation(LinearLayout.VERTICAL);
        behaviorCard.addView(scheduleTimelineContainer, UiKit.marginTop(this, 10));

        col.addView(behaviorCard, UiKit.marginBottom(this, 14));

        // 2. Data & Cleanup Card
        LinearLayout dataCard = UiKit.createCard(this);
        dataCard.addView(UiKit.createSectionTitle(this, getString(R.string.cfg_section_data)));

        Button exportBtn = UiKit.createButton(this, getString(R.string.cfg_btn_export), UiKit.COLOR_ACCENT);
        exportBtn.setOnClickListener(v -> launchExportRules());
        dataCard.addView(exportBtn);

        Button importBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_import));
        importBtn.setOnClickListener(v -> launchImportRules());
        dataCard.addView(importBtn, UiKit.marginTop(this, 8));

        UiKit.addDivider(this, dataCard);

        Button clearTempBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_clear_temp));
        clearTempBtn.setOnClickListener(v -> {
            prefs.clearTempFiles(this);
            Toast.makeText(this, getString(R.string.toast_temp_cleared), Toast.LENGTH_SHORT).show();
        });
        dataCard.addView(clearTempBtn, UiKit.marginTop(this, 4));

        Button clearCacheBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_clear_cache));
        clearCacheBtn.setOnClickListener(v -> {
            prefs.clearCacheData(this);
            Toast.makeText(this, getString(R.string.toast_cache_cleared), Toast.LENGTH_SHORT).show();
        });
        dataCard.addView(clearCacheBtn, UiKit.marginTop(this, 8));

        Button clearBothBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_clear_both));
        clearBothBtn.setOnClickListener(v -> {
            prefs.clearTempFiles(this);
            prefs.clearCacheData(this);
            Toast.makeText(this, getString(R.string.toast_both_cleared), Toast.LENGTH_SHORT).show();
        });
        dataCard.addView(clearBothBtn, UiKit.marginTop(this, 8));

        UiKit.addDivider(this, dataCard);

        Button clearHistBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_clear_history));
        clearHistBtn.setOnClickListener(v -> {
            prefs.clearBlockedHistory();
            prefs.clearRecentCallers();
            refreshHistoryPreview();
            refreshListChips();
            Toast.makeText(this, getString(R.string.toast_history_cleared), Toast.LENGTH_SHORT).show();
        });
        dataCard.addView(clearHistBtn, UiKit.marginTop(this, 4));

        Button resetBtn = UiKit.createButton(this, getString(R.string.cfg_btn_reset_all), UiKit.COLOR_RED);
        resetBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(getString(R.string.cfg_reset_title))
                .setMessage(getString(R.string.cfg_reset_message))
                .setPositiveButton(getString(R.string.cfg_reset_confirm), (d, w) -> {
                    prefs.resetAllToDefaults(this);
                    Toast.makeText(this, getString(R.string.toast_reset_done), Toast.LENGTH_SHORT).show();
                    recreate();
                })
                .setNegativeButton(getString(R.string.cfg_cancel), null)
                .show());
        dataCard.addView(resetBtn, UiKit.marginTop(this, 8));

        Button uninstallBtn = UiKit.createButton(this, getString(R.string.cfg_btn_uninstall_wipe), Color.parseColor("#991B1B"));
        uninstallBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(getString(R.string.cfg_uninstall_title))
                .setMessage(getString(R.string.cfg_uninstall_message))
                .setPositiveButton(getString(R.string.cfg_uninstall_confirm), (d, w) -> {
                    prefs.wipeAllLocalData(this);
                    Toast.makeText(this, getString(R.string.toast_uninstall_ready), Toast.LENGTH_LONG).show();
                    try {
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        intent.setData(Uri.fromParts("package", getPackageName(), null));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } catch (Exception ignored) {
                    }
                    finishAffinity();
                })
                .setNegativeButton(getString(R.string.cfg_cancel), null)
                .show());
        dataCard.addView(uninstallBtn, UiKit.marginTop(this, 8));

        col.addView(dataCard, UiKit.marginBottom(this, 14));

        // 3. Appearance & Language Card
        LinearLayout appearCard = UiKit.createCard(this);
        appearCard.addView(UiKit.createSectionTitle(this, getString(R.string.cfg_section_appearance)));

        appearCard.addView(UiKit.createLabel(this, getString(R.string.cfg_theme_label)));
        themeFlow = new UiKit.ChipFlowLayout(this);
        appearCard.addView(themeFlow, UiKit.marginTop(this, 6));

        appearCard.addView(UiKit.createLabel(this, getString(R.string.cfg_lang_label)), UiKit.marginTop(this, 12));
        langFlow = new UiKit.ChipFlowLayout(this);
        appearCard.addView(langFlow, UiKit.marginTop(this, 6));

        col.addView(appearCard, UiKit.marginBottom(this, 14));

        // 4. About & GitHub Updates Card
        LinearLayout aboutCard = UiKit.createCard(this);
        aboutCard.addView(UiKit.createSectionTitle(this, getString(R.string.cfg_section_about)));

        String versionName = getAppVersionName();
        TextView verText = UiKit.createLabel(this, getString(R.string.cfg_about_version, versionName));
        aboutCard.addView(verText);

        TextView licText = UiKit.createBodyText(this, getString(R.string.cfg_about_license));
        licText.setPadding(0, UiKit.dp(this, 6), 0, 0);
        aboutCard.addView(licText);

        TextView aiText = UiKit.createBodyText(this, getString(R.string.cfg_about_ai));
        aiText.setPadding(0, UiKit.dp(this, 6), 0, 0);
        aboutCard.addView(aiText);

        UiKit.addDivider(this, aboutCard);

        UiKit.addSwitchRow(this, aboutCard, getString(R.string.cfg_auto_update_title),
                getString(R.string.cfg_auto_update_desc), prefs.isAutoUpdateCheckEnabled(),
                checked -> prefs.setAutoUpdateCheckEnabled(checked));

        TextView urlNote = UiKit.createBodyText(this, getString(R.string.cfg_update_url_note));
        urlNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        urlNote.setPadding(0, UiKit.dp(this, 2), 0, UiKit.dp(this, 6));
        aboutCard.addView(urlNote);

        Button checkUpdBtn = UiKit.createButton(this, getString(R.string.cfg_btn_check_update), UiKit.COLOR_ACCENT);
        checkUpdBtn.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.toast_checking_update), Toast.LENGTH_SHORT).show();
            UpdateChecker.checkAsync(this, getAppVersionName(), true, result -> handleUpdateResult(result, true));
        });
        aboutCard.addView(checkUpdBtn, UiKit.marginTop(this, 4));

        TextView obtText = UiKit.createBodyText(this, getString(R.string.cfg_about_obtainium));
        obtText.setPadding(0, UiKit.dp(this, 10), 0, 0);
        aboutCard.addView(obtText);

        Button ghBtn = UiKit.createSecondaryButton(this, getString(R.string.cfg_btn_github));
        ghBtn.setOnClickListener(v -> openUrl(URL_GITHUB));
        aboutCard.addView(ghBtn, UiKit.marginTop(this, 10));

        Button obtBtn = UiKit.createButton(this, getString(R.string.cfg_btn_obtainium), Color.parseColor("#6A1B9A"));
        obtBtn.setOnClickListener(v -> openUrl(URL_OBTAINIUM));
        aboutCard.addView(obtBtn, UiKit.marginTop(this, 8));

        col.addView(aboutCard);
        return col;
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
        }
    }

    // ==================== FULL HISTORY VIEW ====================

    private LinearLayout buildFullHistoryView() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        Button backBtn = UiKit.createSmallButton(this, getString(R.string.btn_back), UiKit.COLOR_BORDER);
        backBtn.setOnClickListener(v -> {
            showingFullHistory = false;
            selectTab(TAB_SHIELD);
        });
        topRow.addView(backBtn);

        View spacer = new View(this);
        topRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        Button clearBtn = UiKit.createSmallButton(this, getString(R.string.btn_clear), UiKit.COLOR_RED);
        clearBtn.setOnClickListener(v -> {
            prefs.clearBlockedHistory();
            prefs.clearRecentCallers();
            refreshFullHistory();
            refreshHistoryPreview();
        });
        topRow.addView(clearBtn);
        col.addView(topRow, UiKit.marginBottom(this, 12));

        LinearLayout card = UiKit.createCard(this);
        card.addView(UiKit.createSectionTitle(this, getString(R.string.section_history_full)));

        historySearchInput = UiKit.createInput(this, getString(R.string.search_hint));
        historySearchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        historySearchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                refreshFullHistory();
            }
        });
        card.addView(historySearchInput, UiKit.marginBottom(this, 10));

        fullHistoryContainer = new LinearLayout(this);
        fullHistoryContainer.setOrientation(LinearLayout.VERTICAL);
        card.addView(fullHistoryContainer, UiKit.marginTop(this, 2));

        col.addView(card);
        return col;
    }

    // ==================== ACTIVITY RESULTS (ROLE + SAF EXPORT/IMPORT) ====================

    private void requestCallScreeningRole() {
        RoleManager roleManager = getSystemService(RoleManager.class);
        if (roleManager == null) {
            Toast.makeText(this, getString(R.string.role_manager_unavailable), Toast.LENGTH_LONG).show();
            return;
        }
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            Intent intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING);
            startActivityForResult(intent, REQ_ROLE_CALL_SCREENING);
        } else {
            Toast.makeText(this, getString(R.string.role_unavailable), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ROLE_CALL_SCREENING) {
            refreshStatus();
        } else if (requestCode == REQ_EXPORT_JSON && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try (OutputStream os = getContentResolver().openOutputStream(data.getData())) {
                if (os != null) {
                    os.write(prefs.exportToJson().getBytes(StandardCharsets.UTF_8));
                    os.flush();
                    Toast.makeText(this, getString(R.string.toast_export_ok), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.toast_export_err), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQ_IMPORT_JSON && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try (InputStream is = getContentResolver().openInputStream(data.getData())) {
                if (is != null) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line).append('\n');
                    }
                    if (prefs.importFromJson(sb.toString())) {
                        Toast.makeText(this, getString(R.string.toast_import_ok), Toast.LENGTH_SHORT).show();
                        recreate();
                    } else {
                        Toast.makeText(this, getString(R.string.toast_import_err), Toast.LENGTH_LONG).show();
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.toast_import_err), Toast.LENGTH_LONG).show();
            }
        }
    }

    // ==================== REFRESH HELPERS ====================

    private String getAppVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "1.6";
        }
    }

    private void checkPostUpdateNotice() {
        try {
            int currentCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
            int lastSeen = prefs.getLastSeenVersionCode();
            if (lastSeen > 0 && currentCode > lastSeen) {
                Toast.makeText(this, getString(R.string.toast_updated_welcome, getAppVersionName()), Toast.LENGTH_LONG).show();
            }
            if (currentCode != lastSeen) {
                prefs.setLastSeenVersionCode(currentCode);
            }
        } catch (Exception ignored) {
        }
    }

    private void handleUpdateResult(UpdateChecker.UpdateResult result, boolean manual) {
        if (result == null) return;
        if (!result.success) {
            if (manual) {
                Toast.makeText(this, getString(R.string.toast_update_error), Toast.LENGTH_SHORT).show();
            }
            return;
        }
        latestUpdateResult = result;
        if (result.updateAvailable) {
            boolean ignored = !manual && result.latestTag.equals(prefs.getIgnoredUpdateTag());
            if (!ignored) {
                updateBannerTitle.setText(getString(R.string.update_banner_title, result.latestTag));
                updateBannerCard.setVisibility(View.VISIBLE);
            }
            if (manual) {
                Toast.makeText(this, getString(R.string.toast_update_found, result.latestTag), Toast.LENGTH_SHORT).show();
            }
        } else {
            updateBannerCard.setVisibility(View.GONE);
            if (manual) {
                Toast.makeText(this, getString(R.string.toast_up_to_date, getAppVersionName()), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("phone", text));
            Toast.makeText(this, getString(R.string.toast_copied, text), Toast.LENGTH_SHORT).show();
        }
    }

    private void startInAppUpdate() {
        if (latestUpdateResult == null || latestUpdateResult.downloadUrl.isEmpty()) {
            openUrl(UpdateChecker.FALLBACK_RELEASES_URL);
            return;
        }
        String dlUrl = latestUpdateResult.downloadUrl;
        if (!dlUrl.endsWith(".apk")) {
            openUrl(dlUrl);
            return;
        }

        if (!getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.update_perm_title))
                    .setMessage(getString(R.string.update_perm_msg))
                    .setPositiveButton(getString(R.string.update_perm_open), (d, w) -> {
                        try {
                            Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                            permIntent.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(permIntent);
                        } catch (Exception e) {
                            openUrl(dlUrl);
                        }
                    })
                    .setNeutralButton(getString(R.string.btn_update_browser), (d, w) -> openUrl(dlUrl))
                    .setNegativeButton(getString(R.string.cfg_cancel), null)
                    .show();
            return;
        }

        TextView progressMsg = new TextView(this);
        progressMsg.setText(getString(R.string.update_downloading));
        progressMsg.setPadding(UiKit.dp(this, 22), UiKit.dp(this, 16), UiKit.dp(this, 22), UiKit.dp(this, 8));
        progressMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);

        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.update_banner_title, latestUpdateResult.latestTag))
                .setView(progressMsg)
                .setNeutralButton(getString(R.string.btn_update_browser), (d, w) -> openUrl(dlUrl))
                .setCancelable(false)
                .show();

        UpdateChecker.downloadAndVerifyApkAsync(
                this,
                dlUrl,
                latestUpdateResult.expectedSha256,
                getAppVersionName(),
                new UpdateChecker.DownloadCallback() {
                    @Override
                    public void onProgress(int percent, boolean verifying) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMsg.setText(verifying
                                ? getString(R.string.update_verifying)
                                : getString(R.string.update_downloading_pct, percent));
                    }

                    @Override
                    public void onComplete(boolean success, boolean hashMismatch) {
                        if (isFinishing() || isDestroyed()) return;
                        try {
                            progressDialog.dismiss();
                        } catch (Exception ignored) {
                        }
                        if (hashMismatch) {
                            Toast.makeText(MainActivity.this, getString(R.string.update_hash_mismatch), Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (!success) {
                            Toast.makeText(MainActivity.this, getString(R.string.update_download_error), Toast.LENGTH_LONG).show();
                            return;
                        }
                        try {
                            Intent installIntent = new Intent(Intent.ACTION_VIEW);
                            installIntent.setDataAndType(
                                    ApkUpdateProvider.CONTENT_URI,
                                    "application/vnd.android.package-archive");
                            installIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(installIntent);
                            Toast.makeText(MainActivity.this, getString(R.string.update_install_launched), Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            openUrl(dlUrl);
                        }
                    }
                }
        );
    }

    private void refreshStatus() {
        RoleManager roleManager = getSystemService(RoleManager.class);
        boolean isDefault = roleManager != null
                && roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);
        boolean paused = prefs.isTemporarilyPaused();

        if (!isDefault) {
            roleStatusText.setText(getString(R.string.role_inactive_text));
            roleStatusText.setTextColor(UiKit.COLOR_AMBER_TEXT);
            roleButton.setText(getString(R.string.role_button_inactive));
            roleButton.setTextColor(Color.WHITE);
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_ACCENT, UiKit.COLOR_ACCENT, 10));
            UiKit.updateStatusPill(this, headerStatusPill, getString(R.string.status_pill_off),
                    UiKit.COLOR_RED, UiKit.COLOR_RED_SOFT, UiKit.COLOR_RED, UiKit.COLOR_RED_TEXT);
        } else if (!prefs.isEnabled()) {
            roleStatusText.setText(getString(R.string.role_paused_text));
            roleStatusText.setTextColor(UiKit.COLOR_AMBER_TEXT);
            roleButton.setText(getString(R.string.role_button_paused));
            roleButton.setTextColor(UiKit.COLOR_BTN_SECONDARY_TEXT);
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_BTN_SECONDARY, UiKit.COLOR_BORDER, 10));
            UiKit.updateStatusPill(this, headerStatusPill, getString(R.string.status_pill_off),
                    UiKit.COLOR_RED, UiKit.COLOR_RED_SOFT, UiKit.COLOR_RED, UiKit.COLOR_RED_TEXT);
        } else if (paused) {
            roleStatusText.setText(getString(R.string.pause_active_msg, prefs.getPauseUntilFormatted()));
            roleStatusText.setTextColor(UiKit.COLOR_AMBER_TEXT);
            roleButton.setText(getString(R.string.role_button_paused));
            roleButton.setTextColor(UiKit.COLOR_BTN_SECONDARY_TEXT);
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_BTN_SECONDARY, UiKit.COLOR_BORDER, 10));
            UiKit.updateStatusPill(this, headerStatusPill, getString(R.string.status_pill_paused),
                    Color.parseColor("#F59E0B"),
                    UiKit.isDarkTheme ? Color.parseColor("#451A03") : Color.parseColor("#FEF3C7"),
                    Color.parseColor("#F59E0B"), UiKit.COLOR_AMBER_TEXT);
        } else {
            roleStatusText.setText(getString(R.string.role_active_text));
            roleStatusText.setTextColor(UiKit.isDarkTheme ? Color.parseColor("#4ADE80") : UiKit.COLOR_GREEN);
            roleButton.setText(getString(R.string.role_button_active));
            roleButton.setTextColor(UiKit.isDarkTheme ? Color.WHITE : UiKit.COLOR_GREEN_TEXT);
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN, 10));
            UiKit.updateStatusPill(this, headerStatusPill, getString(R.string.status_pill_active),
                    UiKit.COLOR_GREEN, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN,
                    UiKit.isDarkTheme ? Color.parseColor("#4ADE80") : UiKit.COLOR_GREEN_TEXT);
        }
    }

    private void refreshPauseSection() {
        if (pauseActionContainer == null) return;
        pauseActionContainer.removeAllViews();

        if (!prefs.isEnabled()) {
            pauseActionContainer.setVisibility(View.GONE);
            return;
        }
        pauseActionContainer.setVisibility(View.VISIBLE);

        if (prefs.isTemporarilyPaused()) {
            TextView msg = UiKit.createLabel(this, getString(R.string.pause_active_msg, prefs.getPauseUntilFormatted()));
            msg.setTextColor(UiKit.COLOR_AMBER_TEXT);
            pauseActionContainer.addView(msg);

            Button resumeBtn = UiKit.createButton(this, getString(R.string.btn_resume_now), UiKit.COLOR_GREEN);
            resumeBtn.setOnClickListener(v -> {
                prefs.clearPause();
                refreshStatus();
                refreshPauseSection();
                Toast.makeText(this, getString(R.string.toast_resumed), Toast.LENGTH_SHORT).show();
            });
            pauseActionContainer.addView(resumeBtn, UiKit.marginTop(this, 6));
        } else {
            pauseActionContainer.addView(UiKit.createBodyText(this, getString(R.string.pause_section_label)));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            Button p30 = UiKit.createSecondaryButton(this, getString(R.string.btn_pause_30m));
            p30.setOnClickListener(v -> {
                prefs.setPauseForMinutes(30);
                refreshStatus();
                refreshPauseSection();
                Toast.makeText(this, getString(R.string.toast_paused_until, prefs.getPauseUntilFormatted()), Toast.LENGTH_SHORT).show();
            });
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp1.rightMargin = UiKit.dp(this, 8);
            row.addView(p30, lp1);

            Button p60 = UiKit.createSecondaryButton(this, getString(R.string.btn_pause_1h));
            p60.setOnClickListener(v -> {
                prefs.setPauseForMinutes(60);
                refreshStatus();
                refreshPauseSection();
                Toast.makeText(this, getString(R.string.toast_paused_until, prefs.getPauseUntilFormatted()), Toast.LENGTH_SHORT).show();
            });
            row.addView(p60, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            pauseActionContainer.addView(row, UiKit.marginTop(this, 6));
        }
    }

    private void refreshScheduleControls() {
        if (scheduleDaysFlow != null) {
            scheduleDaysFlow.removeAllViews();
            int[] calDays = {
                    Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
                    Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
            };
            int[] dayLabels = {
                    R.string.day_mon, R.string.day_tue, R.string.day_wed,
                    R.string.day_thu, R.string.day_fri, R.string.day_sat, R.string.day_sun
            };
            for (int i = 0; i < calDays.length; i++) {
                final int dayConst = calDays[i];
                boolean active = prefs.isScheduleDayActive(dayConst);
                scheduleDaysFlow.addView(UiKit.createSelectableChip(
                        this, getString(dayLabels[i]), active, v -> {
                            prefs.toggleScheduleDay(dayConst);
                            refreshScheduleControls();
                        }));
            }
        }
        if (scheduleTimelineContainer != null) {
            scheduleTimelineContainer.removeAllViews();
            scheduleTimelineContainer.addView(
                    UiKit.createScheduleTimeline(this, prefs.getScheduleStart(), prefs.getScheduleEnd()));
        }
    }

    private void refreshStats() {
        todayCountText.setText(String.valueOf(prefs.getBlockedTodayCount()));
        weekCountText.setText(String.valueOf(prefs.getBlockedLast7DaysCount()));
        totalCountText.setText(String.valueOf(prefs.getTotalBlockedCount()));
        if (weeklyChartContainer != null) {
            weeklyChartContainer.removeAllViews();
            weeklyChartContainer.addView(UiKit.createWeeklyBarChart(this, prefs.getLast7DaysBreakdown()));
        }
        if (reasonBarsContainer != null) {
            reasonBarsContainer.removeAllViews();
            reasonBarsContainer.addView(UiKit.createReasonBars(
                    this, prefs.getBlockReasonBreakdown(), getString(R.string.chart_no_data)));
        }
        String last = prefs.getLastScreenedInfo();
        if (last.isEmpty()) {
            lastScreenedText.setText(getString(R.string.stats_last_none));
        } else {
            lastScreenedText.setText(getString(R.string.stats_last_format, last));
        }
    }

    private void refreshHistoryPreview() {
        historyPreviewContainer.removeAllViews();
        List<SpamPrefs.BlockedRecord> list = prefs.getBlockedHistory();
        viewAllHistoryButton.setText(getString(R.string.btn_view_all_history, list.size()));

        if (list.isEmpty()) {
            historyPreviewContainer.addView(UiKit.createBodyText(this, getString(R.string.history_empty)));
            return;
        }
        int previewCount = Math.min(list.size(), 3);
        for (int i = 0; i < previewCount; i++) {
            SpamPrefs.BlockedRecord rec = list.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(UiKit.dp(this, 10), UiKit.dp(this, 8), UiKit.dp(this, 10), UiKit.dp(this, 8));
            row.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 8));

            TextView num = new TextView(this);
            num.setText(rec.number + "  •  " + rec.time);
            num.setTextColor(UiKit.COLOR_TEXT);
            num.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            num.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(num);

            TextView reason = new TextView(this);
            reason.setText(rec.reason);
            reason.setTextColor(UiKit.COLOR_RED_TEXT);
            reason.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            row.addView(reason);

            row.setOnClickListener(v -> {
                showingFullHistory = true;
                selectTab(activeTab);
            });
            historyPreviewContainer.addView(row, UiKit.marginBottom(this, 6));
        }
    }

    private void refreshFullHistory() {
        String q = historySearchInput != null ? historySearchInput.getText().toString().trim() : "";
        populateBlockedList(fullHistoryContainer, q);
    }

    private void populateBlockedList(LinearLayout container, String filterQuery) {
        if (container == null) return;
        container.removeAllViews();
        List<SpamPrefs.BlockedRecord> list = prefs.getBlockedHistory();
        String q = filterQuery == null ? "" : filterQuery.toLowerCase(Locale.getDefault());
        int shown = 0;

        for (SpamPrefs.BlockedRecord rec : list) {
            if (!q.isEmpty()) {
                String hay = (rec.number + " " + rec.reason + " " + rec.time).toLowerCase(Locale.getDefault());
                if (!hay.contains(q)) continue;
            }
            shown++;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(UiKit.dp(this, 10), UiKit.dp(this, 10), UiKit.dp(this, 10), UiKit.dp(this, 10));
            row.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 8));

            TextView numView = new TextView(this);
            numView.setText(rec.number + "  •  " + rec.time);
            numView.setTextColor(UiKit.COLOR_TEXT);
            numView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            numView.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(numView);

            TextView reasonView = new TextView(this);
            reasonView.setText(rec.reason);
            reasonView.setTextColor(UiKit.COLOR_RED_TEXT);
            reasonView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            row.addView(reasonView);

            if (!SpamPrefs.digitsOnly(rec.number).isEmpty()) {
                LinearLayout actions = new LinearLayout(this);
                actions.setOrientation(LinearLayout.HORIZONTAL);

                Button allowBtn = UiKit.createSmallButton(this, getString(R.string.btn_allow), UiKit.COLOR_GREEN);
                allowBtn.setOnClickListener(v -> {
                    prefs.addToWhitelist(rec.number);
                    refreshListChips();
                    Toast.makeText(this, getString(R.string.toast_added_whitelist, rec.number), Toast.LENGTH_SHORT).show();
                });
                LinearLayout.LayoutParams a1 = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                a1.rightMargin = UiKit.dp(this, 6);
                actions.addView(allowBtn, a1);

                Button blockBtn = UiKit.createSmallButton(this, getString(R.string.btn_block), UiKit.COLOR_RED);
                blockBtn.setOnClickListener(v -> {
                    prefs.addToBlacklist(rec.number);
                    refreshListChips();
                    Toast.makeText(this, getString(R.string.toast_added_blacklist, rec.number), Toast.LENGTH_SHORT).show();
                });
                LinearLayout.LayoutParams a2 = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                a2.rightMargin = UiKit.dp(this, 6);
                actions.addView(blockBtn, a2);

                Button copyBtn = UiKit.createSmallButton(this, getString(R.string.btn_copy), UiKit.COLOR_BTN_SECONDARY);
                copyBtn.setTextColor(UiKit.COLOR_BTN_SECONDARY_TEXT);
                copyBtn.setOnClickListener(v -> copyToClipboard(rec.number));
                actions.addView(copyBtn);

                row.addView(actions, UiKit.marginTop(this, 8));
            }

            container.addView(row, UiKit.marginBottom(this, 8));
        }

        if (shown == 0) {
            container.addView(UiKit.createBodyText(this, getString(R.string.history_empty)));
        }
    }

    private void refreshPrefixChips() {
        List<String> active = prefs.getPrefixes();
        if (activePrefixesLabel != null) {
            activePrefixesLabel.setText(getString(R.string.rule_prefixes_active) + " (" + active.size() + ")");
        }

        recPrefixesFlow.removeAllViews();
        for (String[] item : RECOMMENDED_PREFIXES) {
            boolean selected = active.contains(item[0]);
            recPrefixesFlow.addView(UiKit.createSelectableChip(this, item[1], selected, v -> {
                prefs.togglePrefix(item[0]);
                refreshPrefixChips();
            }));
        }

        activePrefixesFlow.removeAllViews();
        if (active.isEmpty()) {
            activePrefixesFlow.addView(UiKit.createBodyText(this, getString(R.string.none_active)));
        } else {
            int chipText = UiKit.isDarkTheme ? Color.WHITE : Color.parseColor("#1D4ED8");
            for (String p : active) {
                activePrefixesFlow.addView(UiKit.createRemovableChip(
                        this, p, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, chipText, v -> {
                            prefs.removePrefix(p);
                            refreshPrefixChips();
                            Toast.makeText(this, getString(R.string.toast_removed, p), Toast.LENGTH_SHORT).show();
                        }));
            }
        }
    }

    private void refreshDddChips() {
        List<String> active = prefs.getBlockedDdds();

        recDddsFlow.removeAllViews();
        for (String[] item : RECOMMENDED_DDDS) {
            boolean selected = active.contains(item[0]);
            recDddsFlow.addView(UiKit.createSelectableChip(this, item[1], selected, v -> {
                prefs.toggleBlockedDdd(item[0]);
                refreshDddChips();
            }));
        }

        activeDddsFlow.removeAllViews();
        if (active.isEmpty()) {
            activeDddsFlow.addView(UiKit.createBodyText(this, getString(R.string.none_active)));
        } else {
            int chipText = UiKit.isDarkTheme ? Color.WHITE : Color.parseColor("#1D4ED8");
            for (String d : active) {
                activeDddsFlow.addView(UiKit.createRemovableChip(
                        this, d, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, chipText, v -> {
                            prefs.removeBlockedDdd(d);
                            refreshDddChips();
                            Toast.makeText(this, getString(R.string.toast_removed, d), Toast.LENGTH_SHORT).show();
                        }));
            }
        }
    }

    private void refreshListChips() {
        String q = listsSearchInput != null ? listsSearchInput.getText().toString().trim().toLowerCase(Locale.getDefault()) : "";

        List<String> black = prefs.getBlacklist();
        if (blacklistTitleView != null) {
            blacklistTitleView.setText(getString(R.string.blacklist_title) + " (" + black.size() + ")");
        }
        blacklistFlow.removeAllViews();
        int blackShown = 0;
        for (String num : black) {
            if (!q.isEmpty() && !num.toLowerCase(Locale.getDefault()).contains(q)) continue;
            blackShown++;
            blacklistFlow.addView(UiKit.createRemovableChip(
                    this, num, UiKit.COLOR_RED_SOFT, UiKit.COLOR_RED, UiKit.COLOR_RED_TEXT, v -> {
                        prefs.removeFromBlacklist(num);
                        refreshListChips();
                        Toast.makeText(this, getString(R.string.toast_removed, num), Toast.LENGTH_SHORT).show();
                    }));
        }
        if (blackShown == 0) {
            blacklistFlow.addView(UiKit.createBodyText(this, getString(R.string.blacklist_empty)));
        }

        List<String> white = prefs.getWhitelist();
        if (whitelistTitleView != null) {
            whitelistTitleView.setText(getString(R.string.whitelist_title) + " (" + white.size() + ")");
        }
        whitelistFlow.removeAllViews();
        int whiteShown = 0;
        for (String num : white) {
            if (!q.isEmpty() && !num.toLowerCase(Locale.getDefault()).contains(q)) continue;
            whiteShown++;
            whitelistFlow.addView(UiKit.createRemovableChip(
                    this, num, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN, UiKit.COLOR_GREEN_TEXT, v -> {
                        prefs.removeFromWhitelist(num);
                        refreshListChips();
                        Toast.makeText(this, getString(R.string.toast_removed, num), Toast.LENGTH_SHORT).show();
                    }));
        }
        if (whiteShown == 0) {
            whitelistFlow.addView(UiKit.createBodyText(this, getString(R.string.whitelist_empty)));
        }

        if (blockedListTitleView != null) {
            blockedListTitleView.setText(getString(R.string.blocked_list_title) + " (" + prefs.getBlockedHistory().size() + ")");
        }
        populateBlockedList(listsBlockedContainer, q);
    }

    private void refreshAppearanceChips() {
        String currentTheme = prefs.getThemeMode();
        themeFlow.removeAllViews();
        String[][] themes = {
                {SpamPrefs.THEME_SYSTEM, getString(R.string.cfg_theme_system)},
                {SpamPrefs.THEME_DARK, getString(R.string.cfg_theme_dark)},
                {SpamPrefs.THEME_LIGHT, getString(R.string.cfg_theme_light)}
        };
        for (String[] t : themes) {
            boolean sel = t[0].equals(currentTheme);
            themeFlow.addView(UiKit.createSelectableChip(this, t[1], sel, v -> {
                if (!t[0].equals(prefs.getThemeMode())) {
                    prefs.setThemeMode(t[0]);
                    recreate();
                }
            }));
        }

        String currentLang = prefs.getLanguageMode();
        langFlow.removeAllViews();
        String[][] langs = {
                {SpamPrefs.LANG_SYSTEM, "\uD83C\uDF10 " + getString(R.string.cfg_lang_system)},
                {SpamPrefs.LANG_PT, "\uD83C\uDDE7\uD83C\uDDF7 PT"},
                {SpamPrefs.LANG_EN, "\uD83C\uDDFA\uD83C\uDDF8 EN"},
                {SpamPrefs.LANG_ES, "\uD83C\uDDEA\uD83C\uDDF8 ES"}
        };
        for (String[] l : langs) {
            boolean sel = l[0].equals(currentLang);
            langFlow.addView(UiKit.createSelectableChip(this, l[1], sel, v -> {
                if (!l[0].equals(prefs.getLanguageMode())) {
                    prefs.setLanguageMode(l[0]);
                    recreate();
                }
            }));
        }
    }
}

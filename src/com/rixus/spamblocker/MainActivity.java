package com.rixus.spamblocker;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int REQ_ROLE_CALL_SCREENING = 1001;

    private static final int TAB_SHIELD = 0;
    private static final int TAB_RULES = 1;
    private static final int TAB_LISTS = 2;
    private static final int TAB_TEST = 3;

    private static final String[][] RECOMMENDED_PREFIXES = {
            {"0303", "0303 (Telemarketing)"},
            {"0300", "0300"},
            {"4004", "4004"},
            {"4003", "4003"},
            {"3003", "3003"},
            {"0800", "0800"},
            {"1800", "1800 (US)"},
            {"44", "+44 (UK)"}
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

    private LinearLayout contentContainer;
    private ScrollView contentScroll;
    private TextView[] tabButtons = new TextView[4];

    // Shield tab views
    private LinearLayout shieldView;
    private TextView roleStatusText;
    private Button roleButton;
    private TextView todayCountText;
    private TextView totalCountText;
    private TextView lastScreenedText;
    private LinearLayout historyPreviewContainer;
    private Button viewAllHistoryButton;

    // Rules tab views
    private LinearLayout rulesView;
    private UiKit.ChipFlowLayout recPrefixesFlow;
    private UiKit.ChipFlowLayout activePrefixesFlow;
    private EditText customPrefixInput;
    private UiKit.ChipFlowLayout recDddsFlow;
    private UiKit.ChipFlowLayout activeDddsFlow;
    private EditText customDddInput;

    // Lists tab views
    private LinearLayout listsView;
    private EditText blacklistInput;
    private UiKit.ChipFlowLayout blacklistFlow;
    private EditText whitelistInput;
    private UiKit.ChipFlowLayout whitelistFlow;

    // Test tab views
    private LinearLayout testView;
    private EditText testInput;
    private TextView testResultText;

    // Full history overlay view
    private LinearLayout fullHistoryView;
    private LinearLayout fullHistoryContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new SpamPrefs(this);

        LinearLayout outerRoot = new LinearLayout(this);
        outerRoot.setOrientation(LinearLayout.VERTICAL);
        outerRoot.setBackgroundColor(UiKit.COLOR_BG);

        // Top Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackgroundColor(UiKit.COLOR_SURFACE);
        header.setPadding(UiKit.dp(this, 18), UiKit.dp(this, 14), UiKit.dp(this, 18), UiKit.dp(this, 12));

        TextView title = new TextView(this);
        title.setText(getString(R.string.app_name));
        title.setTextColor(UiKit.COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(getString(R.string.app_subtitle));
        subtitle.setTextColor(UiKit.COLOR_MUTED);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        header.addView(subtitle);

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

        contentContainer = new LinearLayout(this);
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
        testView = buildTestTab();
        fullHistoryView = buildFullHistoryView();

        contentContainer.addView(shieldView);
        contentContainer.addView(rulesView);
        contentContainer.addView(listsView);
        contentContainer.addView(testView);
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
                getString(R.string.tab_test)
        };
        for (int i = 0; i < 4; i++) {
            final int tabIdx = i;
            TextView tab = new TextView(this);
            tab.setText(tabLabels[i]);
            tab.setGravity(Gravity.CENTER);
            tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tab.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 10), UiKit.dp(this, 6), UiKit.dp(this, 10));
            tab.setOnClickListener(v -> {
                showingFullHistory = false;
                selectTab(tabIdx);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = UiKit.dp(this, 3);
            lp.rightMargin = UiKit.dp(this, 3);
            bottomNav.addView(tab, lp);
            tabButtons[i] = tab;
        }
        outerRoot.addView(bottomNav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Edge-to-edge inset handling for Android 15/16
        outerRoot.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            header.setPadding(UiKit.dp(this, 18), top + UiKit.dp(this, 12), UiKit.dp(this, 18), UiKit.dp(this, 12));
            bottomNav.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 8), UiKit.dp(this, 8), bottom + UiKit.dp(this, 10));
            return insets;
        });

        setContentView(outerRoot);
        selectTab(TAB_SHIELD);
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
        testView.setVisibility(!showingFullHistory && tabIdx == TAB_TEST ? View.VISIBLE : View.GONE);
        fullHistoryView.setVisibility(showingFullHistory ? View.VISIBLE : View.GONE);

        for (int i = 0; i < 4; i++) {
            boolean selected = !showingFullHistory && i == tabIdx;
            tabButtons[i].setTextColor(selected ? Color.WHITE : UiKit.COLOR_MUTED);
            tabButtons[i].setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tabButtons[i].setBackground(selected
                    ? UiKit.roundedBg(this, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, 10)
                    : null);
        }
        contentScroll.scrollTo(0, 0);
        refreshAll();
    }

    private void refreshAll() {
        refreshStatus();
        refreshStats();
        refreshHistoryPreview();
        refreshPrefixChips();
        refreshDddChips();
        refreshListChips();
        if (showingFullHistory) {
            refreshFullHistory();
        }
    }

    // ==================== TAB 0: SHIELD (MAIN) ====================

    private LinearLayout buildShieldTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // Main Blocking Control Card
        LinearLayout statusCard = UiKit.createCard(this);
        statusCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_status)));

        UiKit.addSwitchRow(this, statusCard, getString(R.string.rule_master_title),
                getString(R.string.rule_master_desc), prefs.isEnabled(),
                checked -> {
                    prefs.setEnabled(checked);
                    refreshStatus();
                });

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

        Button batteryBtn = UiKit.createButton(this, getString(R.string.btn_battery_settings), UiKit.COLOR_BORDER);
        batteryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", getPackageName(), null));
            startActivity(intent);
        });
        statusCard.addView(batteryBtn, UiKit.marginTop(this, 8));

        col.addView(statusCard, UiKit.marginBottom(this, 14));

        // Protection Summary Card
        LinearLayout statsCard = UiKit.createCard(this);
        statsCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_stats)));

        LinearLayout countersRow = new LinearLayout(this);
        countersRow.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout todayBox = new LinearLayout(this);
        todayBox.setOrientation(LinearLayout.VERTICAL);
        todayBox.setGravity(Gravity.CENTER);
        todayBox.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 12), UiKit.dp(this, 12), UiKit.dp(this, 12));
        todayBox.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 10));

        todayCountText = new TextView(this);
        todayCountText.setText("0");
        todayCountText.setGravity(Gravity.CENTER);
        todayCountText.setTextColor(Color.parseColor("#60A5FA"));
        todayCountText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        todayCountText.setTypeface(Typeface.DEFAULT_BOLD);
        todayBox.addView(todayCountText);

        TextView todayLabel = UiKit.createBodyText(this, getString(R.string.stats_today));
        todayLabel.setGravity(Gravity.CENTER);
        todayBox.addView(todayLabel);

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = UiKit.dp(this, 6);
        countersRow.addView(todayBox, leftLp);

        LinearLayout totalBox = new LinearLayout(this);
        totalBox.setOrientation(LinearLayout.VERTICAL);
        totalBox.setGravity(Gravity.CENTER);
        totalBox.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 12), UiKit.dp(this, 12), UiKit.dp(this, 12));
        totalBox.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 10));

        totalCountText = new TextView(this);
        totalCountText.setText("0");
        totalCountText.setGravity(Gravity.CENTER);
        totalCountText.setTextColor(UiKit.COLOR_TEXT);
        totalCountText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        totalCountText.setTypeface(Typeface.DEFAULT_BOLD);
        totalBox.addView(totalCountText);

        TextView totalLabel = UiKit.createBodyText(this, getString(R.string.stats_total));
        totalLabel.setGravity(Gravity.CENTER);
        totalBox.addView(totalLabel);

        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.leftMargin = UiKit.dp(this, 6);
        countersRow.addView(totalBox, rightLp);

        statsCard.addView(countersRow);

        lastScreenedText = UiKit.createBodyText(this, "");
        lastScreenedText.setPadding(0, UiKit.dp(this, 10), 0, 0);
        statsCard.addView(lastScreenedText);

        col.addView(statsCard, UiKit.marginBottom(this, 14));

        // Compact Recent History Card (tappable to open Full History)
        LinearLayout historyCard = UiKit.createCard(this);
        historyCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_history)));

        historyPreviewContainer = new LinearLayout(this);
        historyPreviewContainer.setOrientation(LinearLayout.VERTICAL);
        historyCard.addView(historyPreviewContainer);

        viewAllHistoryButton = UiKit.createButton(this, getString(R.string.btn_view_all_history, 0), UiKit.COLOR_BORDER);
        viewAllHistoryButton.setOnClickListener(v -> {
            showingFullHistory = true;
            selectTab(activeTab);
        });
        historyCard.addView(viewAllHistoryButton, UiKit.marginTop(this, 10));

        col.addView(historyCard);
        return col;
    }

    // ==================== TAB 1: RULES ====================

    private LinearLayout buildRulesTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // Quick Toggles Card
        LinearLayout modesCard = UiKit.createCard(this);
        modesCard.addView(UiKit.createSectionTitle(this, getString(R.string.section_rules)));

        UiKit.addSwitchRow(this, modesCard, getString(R.string.rule_private_title),
                getString(R.string.rule_private_desc), prefs.isBlockPrivate(),
                checked -> prefs.setBlockPrivate(checked));

        UiKit.addDivider(this, modesCard);

        UiKit.addSwitchRow(this, modesCard, getString(R.string.rule_non_contacts_title),
                getString(R.string.rule_non_contacts_desc), prefs.isBlockNonContacts(),
                checked -> prefs.setBlockNonContacts(checked));

        UiKit.addDivider(this, modesCard);

        UiKit.addSwitchRow(this, modesCard, getString(R.string.rule_repeat_caller_title),
                getString(R.string.rule_repeat_caller_desc), prefs.isAllowRepeatCaller(),
                checked -> {
                    prefs.setAllowRepeatCaller(checked);
                    if (!checked) {
                        prefs.clearRecentCallers();
                    }
                });

        UiKit.addDivider(this, modesCard);

        UiKit.addSwitchRow(this, modesCard, getString(R.string.rule_silent_title),
                getString(R.string.rule_silent_desc), prefs.isSkipNotification(),
                checked -> prefs.setSkipNotification(checked));

        UiKit.addDivider(this, modesCard);

        UiKit.addSwitchRow(this, modesCard, getString(R.string.rule_skip_log_title),
                getString(R.string.rule_skip_log_desc), prefs.isSkipCallLog(),
                checked -> prefs.setSkipCallLog(checked));

        col.addView(modesCard, UiKit.marginBottom(this, 14));

        // Interactive Spam Prefixes Card
        LinearLayout prefixCard = UiKit.createCard(this);
        UiKit.addSwitchRow(this, prefixCard, getString(R.string.rule_prefixes_title),
                getString(R.string.rule_prefixes_desc), prefs.isBlockPrefixesEnabled(),
                checked -> prefs.setBlockPrefixesEnabled(checked));

        prefixCard.addView(UiKit.createLabel(this, getString(R.string.rule_prefixes_recommended)),
                UiKit.marginTop(this, 8));
        recPrefixesFlow = new UiKit.ChipFlowLayout(this);
        prefixCard.addView(recPrefixesFlow, UiKit.marginTop(this, 6));

        prefixCard.addView(UiKit.createLabel(this, getString(R.string.rule_prefixes_active)),
                UiKit.marginTop(this, 12));
        activePrefixesFlow = new UiKit.ChipFlowLayout(this);
        prefixCard.addView(activePrefixesFlow, UiKit.marginTop(this, 6));

        LinearLayout addPrefixRow = new LinearLayout(this);
        addPrefixRow.setOrientation(LinearLayout.HORIZONTAL);
        addPrefixRow.setGravity(Gravity.CENTER_VERTICAL);

        customPrefixInput = UiKit.createInput(this, getString(R.string.rule_prefixes_hint));
        customPrefixInput.setInputType(InputType.TYPE_CLASS_PHONE);
        LinearLayout.LayoutParams inpLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inpLp.rightMargin = UiKit.dp(this, 8);
        addPrefixRow.addView(customPrefixInput, inpLp);

        Button addPrefixBtn = UiKit.createSmallButton(this, getString(R.string.btn_add), UiKit.COLOR_ACCENT);
        addPrefixBtn.setOnClickListener(v -> {
            String val = SpamPrefs.digitsOnly(customPrefixInput.getText().toString());
            if (val.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_invalid_number), Toast.LENGTH_SHORT).show();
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

        col.addView(dddCard);
        return col;
    }

    // ==================== TAB 2: LISTS ====================

    private LinearLayout buildListsTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // Blacklist Card
        LinearLayout blackCard = UiKit.createCard(this);
        blackCard.addView(UiKit.createSectionTitle(this, getString(R.string.blacklist_title)));

        LinearLayout addBlRow = new LinearLayout(this);
        addBlRow.setOrientation(LinearLayout.HORIZONTAL);
        addBlRow.setGravity(Gravity.CENTER_VERTICAL);

        blacklistInput = UiKit.createInput(this, getString(R.string.blacklist_hint));
        blacklistInput.setInputType(InputType.TYPE_CLASS_PHONE);
        LinearLayout.LayoutParams blLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blLp.rightMargin = UiKit.dp(this, 8);
        addBlRow.addView(blacklistInput, blLp);

        Button addBlBtn = UiKit.createSmallButton(this, getString(R.string.btn_add), UiKit.COLOR_RED);
        addBlBtn.setOnClickListener(v -> {
            String val = SpamPrefs.digitsOnly(blacklistInput.getText().toString());
            if (val.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_invalid_number), Toast.LENGTH_SHORT).show();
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
        whiteCard.addView(UiKit.createSectionTitle(this, getString(R.string.whitelist_title)));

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

        col.addView(whiteCard);
        return col;
    }

    // ==================== TAB 3: TEST SIMULATOR ====================

    private LinearLayout buildTestTab() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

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

        testCard.addView(UiKit.createLabel(this, getString(R.string.tester_quick_label)),
                UiKit.marginTop(this, 16));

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

        col.addView(testCard);
        return col;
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
            testResultText.setTextColor(Color.parseColor("#FCA5A5"));
        } else {
            testResultText.setText(getString(R.string.result_allowed, res.reason));
            testResultText.setBackground(UiKit.roundedBg(this, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN, 10));
            testResultText.setTextColor(Color.parseColor("#86EFAC"));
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

        fullHistoryContainer = new LinearLayout(this);
        fullHistoryContainer.setOrientation(LinearLayout.VERTICAL);
        card.addView(fullHistoryContainer, UiKit.marginTop(this, 6));

        col.addView(card);
        return col;
    }

    // ==================== REFRESH HELPERS ====================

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
        }
    }

    private void refreshStatus() {
        RoleManager roleManager = getSystemService(RoleManager.class);
        boolean isDefault = roleManager != null
                && roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);

        if (!isDefault) {
            roleStatusText.setText(getString(R.string.role_inactive_text));
            roleStatusText.setTextColor(Color.parseColor("#FBBF24"));
            roleButton.setText(getString(R.string.role_button_inactive));
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_ACCENT, UiKit.COLOR_ACCENT, 10));
        } else if (!prefs.isEnabled()) {
            roleStatusText.setText(getString(R.string.role_paused_text));
            roleStatusText.setTextColor(Color.parseColor("#FBBF24"));
            roleButton.setText(getString(R.string.role_button_paused));
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 10));
        } else {
            roleStatusText.setText(getString(R.string.role_active_text));
            roleStatusText.setTextColor(Color.parseColor("#4ADE80"));
            roleButton.setText(getString(R.string.role_button_active));
            roleButton.setBackground(UiKit.roundedBg(this, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN, 10));
        }
    }

    private void refreshStats() {
        todayCountText.setText(String.valueOf(prefs.getBlockedTodayCount()));
        totalCountText.setText(String.valueOf(prefs.getTotalBlockedCount()));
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
            reason.setTextColor(Color.parseColor("#FCA5A5"));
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
        fullHistoryContainer.removeAllViews();
        List<SpamPrefs.BlockedRecord> list = prefs.getBlockedHistory();
        if (list.isEmpty()) {
            fullHistoryContainer.addView(UiKit.createBodyText(this, getString(R.string.history_empty)));
            return;
        }
        for (SpamPrefs.BlockedRecord rec : list) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(UiKit.dp(this, 10), UiKit.dp(this, 10), UiKit.dp(this, 10), UiKit.dp(this, 10));
            row.setBackground(UiKit.roundedBg(this, UiKit.COLOR_INPUT, UiKit.COLOR_BORDER, 8));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView numView = new TextView(this);
            numView.setText(rec.number + "  •  " + rec.time);
            numView.setTextColor(UiKit.COLOR_TEXT);
            numView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            numView.setTypeface(Typeface.DEFAULT_BOLD);
            info.addView(numView);

            TextView reasonView = new TextView(this);
            reasonView.setText(rec.reason);
            reasonView.setTextColor(Color.parseColor("#FCA5A5"));
            reasonView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(reasonView);

            row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (!SpamPrefs.digitsOnly(rec.number).isEmpty()) {
                Button allowBtn = UiKit.createSmallButton(this, getString(R.string.btn_allow), UiKit.COLOR_GREEN);
                allowBtn.setOnClickListener(v -> {
                    prefs.addToWhitelist(rec.number);
                    refreshListChips();
                    Toast.makeText(this, getString(R.string.toast_added_whitelist, rec.number), Toast.LENGTH_SHORT).show();
                });
                row.addView(allowBtn);
            }

            fullHistoryContainer.addView(row, UiKit.marginBottom(this, 8));
        }
    }

    private void refreshPrefixChips() {
        List<String> active = prefs.getPrefixes();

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
            for (String p : active) {
                activePrefixesFlow.addView(UiKit.createRemovableChip(
                        this, p, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, Color.WHITE, v -> {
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
            for (String d : active) {
                activeDddsFlow.addView(UiKit.createRemovableChip(
                        this, d, UiKit.COLOR_ACCENT_SOFT, UiKit.COLOR_ACCENT, Color.WHITE, v -> {
                            prefs.removeBlockedDdd(d);
                            refreshDddChips();
                            Toast.makeText(this, getString(R.string.toast_removed, d), Toast.LENGTH_SHORT).show();
                        }));
            }
        }
    }

    private void refreshListChips() {
        List<String> black = prefs.getBlacklist();
        blacklistFlow.removeAllViews();
        if (black.isEmpty()) {
            blacklistFlow.addView(UiKit.createBodyText(this, getString(R.string.blacklist_empty)));
        } else {
            for (String num : black) {
                blacklistFlow.addView(UiKit.createRemovableChip(
                        this, num, UiKit.COLOR_RED_SOFT, UiKit.COLOR_RED, Color.parseColor("#FCA5A5"), v -> {
                            prefs.removeFromBlacklist(num);
                            refreshListChips();
                            Toast.makeText(this, getString(R.string.toast_removed, num), Toast.LENGTH_SHORT).show();
                        }));
            }
        }

        List<String> white = prefs.getWhitelist();
        whitelistFlow.removeAllViews();
        if (white.isEmpty()) {
            whitelistFlow.addView(UiKit.createBodyText(this, getString(R.string.whitelist_empty)));
        } else {
            for (String num : white) {
                whitelistFlow.addView(UiKit.createRemovableChip(
                        this, num, UiKit.COLOR_GREEN_SOFT, UiKit.COLOR_GREEN, Color.parseColor("#86EFAC"), v -> {
                            prefs.removeFromWhitelist(num);
                            refreshListChips();
                            Toast.makeText(this, getString(R.string.toast_removed, num), Toast.LENGTH_SHORT).show();
                        }));
            }
        }
    }
}

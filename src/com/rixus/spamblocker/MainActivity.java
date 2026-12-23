package com.rixus.spamblocker;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {

    private static final int REQ_ROLE_CALL_SCREENING = 1001;

    private static final int COLOR_BG = Color.parseColor("#0F172A");
    private static final int COLOR_CARD = Color.parseColor("#1E293B");
    private static final int COLOR_INPUT = Color.parseColor("#0F172A");
    private static final int COLOR_BORDER = Color.parseColor("#334155");
    private static final int COLOR_TEXT = Color.parseColor("#F8FAFC");
    private static final int COLOR_MUTED = Color.parseColor("#94A3B8");
    private static final int COLOR_ACCENT = Color.parseColor("#2563EB");
    private static final int COLOR_GREEN = Color.parseColor("#16A34A");
    private static final int COLOR_RED = Color.parseColor("#DC2626");
    private static final int COLOR_AMBER = Color.parseColor("#D97706");

    private SpamPrefs prefs;

    private TextView roleStatusText;
    private Button roleButton;

    private TextView todayCountText;
    private TextView totalCountText;
    private TextView lastScreenedText;

    private Switch masterSwitch;
    private Switch privateSwitch;
    private Switch prefixesSwitch;
    private Switch silentSwitch;
    private Switch skipLogSwitch;

    private EditText prefixesInput;
    private EditText dddsInput;
    private EditText blacklistInput;
    private EditText whitelistInput;

    private EditText testInput;
    private TextView testResultText;

    private LinearLayout historyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new SpamPrefs(this);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(COLOR_BG);
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(28));
        scrollView.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Handle edge-to-edge insets cleanly on Android 15/16
        scrollView.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            root.setPadding(dp(16), top + dp(16), dp(16), bottom + dp(28));
            return insets;
        });

        // Header
        TextView title = new TextView(this);
        title.setText("Escudo Spam");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Bloqueador local de chamadas de telemarketing e spam");
        subtitle.setTextColor(COLOR_MUTED);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        subtitle.setPadding(0, dp(2), 0, dp(16));
        root.addView(subtitle);

        // 1. Status & Permissions Card
        LinearLayout statusCard = createCard();
        statusCard.addView(createSectionTitle("Status do Sistema"));

        roleStatusText = createBodyText("");
        statusCard.addView(roleStatusText);

        roleButton = createButton("Ativar como Bloqueador Padrão", COLOR_ACCENT);
        roleButton.setOnClickListener(v -> requestCallScreeningRole());
        statusCard.addView(roleButton, marginTop(8));

        TextView privacyText = createBodyText("Privacidade: 100% offline, sem permissão de internet, sem acesso aos contatos e sem backup.");
        privacyText.setPadding(0, dp(10), 0, 0);
        statusCard.addView(privacyText);

        root.addView(statusCard, marginBottom(14));

        // 1.5 Stats / Daily Counter Card
        LinearLayout statsCard = createCard();
        statsCard.addView(createSectionTitle("Resumo de Proteção"));

        LinearLayout countersRow = new LinearLayout(this);
        countersRow.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout todayBox = new LinearLayout(this);
        todayBox.setOrientation(LinearLayout.VERTICAL);
        todayBox.setGravity(Gravity.CENTER);
        todayBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        todayBox.setBackground(roundedBg(COLOR_INPUT, COLOR_BORDER, 10));

        todayCountText = new TextView(this);
        todayCountText.setText("0");
        todayCountText.setTextColor(Color.parseColor("#60A5FA"));
        todayCountText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        todayCountText.setTypeface(Typeface.DEFAULT_BOLD);
        todayBox.addView(todayCountText);

        TextView todayLabel = createBodyText("Bloqueados hoje");
        todayLabel.setGravity(Gravity.CENTER);
        todayBox.addView(todayLabel);

        LinearLayout.LayoutParams leftBoxLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftBoxLp.rightMargin = dp(6);
        countersRow.addView(todayBox, leftBoxLp);

        LinearLayout totalBox = new LinearLayout(this);
        totalBox.setOrientation(LinearLayout.VERTICAL);
        totalBox.setGravity(Gravity.CENTER);
        totalBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        totalBox.setBackground(roundedBg(COLOR_INPUT, COLOR_BORDER, 10));

        totalCountText = new TextView(this);
        totalCountText.setText("0");
        totalCountText.setTextColor(COLOR_TEXT);
        totalCountText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        totalCountText.setTypeface(Typeface.DEFAULT_BOLD);
        totalBox.addView(totalCountText);

        TextView totalLabel = createBodyText("Total bloqueado");
        totalLabel.setGravity(Gravity.CENTER);
        totalBox.addView(totalLabel);

        LinearLayout.LayoutParams rightBoxLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightBoxLp.leftMargin = dp(6);
        countersRow.addView(totalBox, rightBoxLp);

        statsCard.addView(countersRow);

        lastScreenedText = createBodyText("");
        lastScreenedText.setPadding(0, dp(10), 0, 0);
        statsCard.addView(lastScreenedText);

        root.addView(statsCard, marginBottom(14));

        // 2. Master & Rules Card
        LinearLayout rulesCard = createCard();
        rulesCard.addView(createSectionTitle("Regras de Bloqueio"));

        masterSwitch = addSwitchRow(rulesCard, "Proteção ativa",
                "Liga ou desliga todo o bloqueio", prefs.isEnabled(),
                checked -> prefs.setEnabled(checked));

        addDivider(rulesCard);

        privateSwitch = addSwitchRow(rulesCard, "Bloquear privados / ocultos",
                "Rejeita chamadas sem número identificado", prefs.isBlockPrivate(),
                checked -> prefs.setBlockPrivate(checked));

        addDivider(rulesCard);

        prefixesSwitch = addSwitchRow(rulesCard, "Bloquear prefixos de spam",
                "Padrão seguro: 0303 (telemarketing Anatel). Edite se quiser adicionar outros.", prefs.isBlockPrefixesEnabled(),
                checked -> prefs.setBlockPrefixesEnabled(checked));

        prefixesInput = createInput("Ex.: 0303", false);
        prefixesInput.setText(prefs.getPrefixesRaw());
        rulesCard.addView(prefixesInput, marginTop(6));

        addDivider(rulesCard);

        TextView dddLabel = createLabel("DDDs bloqueados (separados por vírgula)");
        rulesCard.addView(dddLabel, marginTop(4));
        dddsInput = createInput("Ex.: 11, 21, 31", false);
        dddsInput.setText(prefs.getBlockedDddsRaw());
        rulesCard.addView(dddsInput, marginTop(6));

        addDivider(rulesCard);

        silentSwitch = addSwitchRow(rulesCard, "Bloqueio silencioso",
                "Rejeita sem tocar e sem notificação de chamada perdida",
                prefs.isSkipNotification(),
                checked -> prefs.setSkipNotification(checked));

        addDivider(rulesCard);

        skipLogSwitch = addSwitchRow(rulesCard, "Ocultar do histórico do celular",
                "Não salva chamadas bloqueadas no app Telefone (mantém só aqui)",
                prefs.isSkipCallLog(),
                checked -> prefs.setSkipCallLog(checked));

        root.addView(rulesCard, marginBottom(14));

        // 3. Blacklist / Whitelist Card
        LinearLayout listsCard = createCard();
        listsCard.addView(createSectionTitle("Lista Negra e Exceções"));

        listsCard.addView(createLabel("Lista Negra (sempre bloquear — 1 por linha ou vírgula)"));
        blacklistInput = createInput("Ex.: 11999990000", true);
        blacklistInput.setText(prefs.getBlacklistRaw());
        listsCard.addView(blacklistInput, marginTop(6));

        TextView wlLabel = createLabel("Lista Branca (sempre permitir — tem prioridade)");
        listsCard.addView(wlLabel, marginTop(12));
        whitelistInput = createInput("Ex.: 11988887777", true);
        whitelistInput.setText(prefs.getWhitelistRaw());
        listsCard.addView(whitelistInput, marginTop(6));

        Button saveButton = createButton("Salvar Regras", COLOR_ACCENT);
        saveButton.setOnClickListener(v -> {
            saveTextFields();
            Toast.makeText(this, "Regras salvas!", Toast.LENGTH_SHORT).show();
        });
        listsCard.addView(saveButton, marginTop(12));

        root.addView(listsCard, marginBottom(14));

        // 4. Tester Card
        LinearLayout testCard = createCard();
        testCard.addView(createSectionTitle("Testar Número"));
        testCard.addView(createBodyText("Simule uma ligação recebida com suas regras atuais:"));

        testInput = createInput("Ex.: 03031234567 ou 11987654321", false);
        testInput.setInputType(InputType.TYPE_CLASS_PHONE);
        testCard.addView(testInput, marginTop(8));

        Button testButton = createButton("Testar agora", COLOR_BORDER);
        testButton.setOnClickListener(v -> {
            saveTextFields();
            String num = testInput.getText().toString().trim();
            int pres = num.isEmpty()
                    ? TelecomManager.PRESENTATION_RESTRICTED
                    : TelecomManager.PRESENTATION_ALLOWED;
            SpamEvaluator.Result res = SpamEvaluator.evaluate(this, num, pres);
            testResultText.setVisibility(View.VISIBLE);
            if (res.shouldBlock) {
                testResultText.setText("BLOQUEADO — " + res.reason);
                testResultText.setBackground(roundedBg(Color.parseColor("#450A0A"), COLOR_RED, 8));
                testResultText.setTextColor(Color.parseColor("#FCA5A5"));
            } else {
                testResultText.setText("PERMITIDO — " + res.reason);
                testResultText.setBackground(roundedBg(Color.parseColor("#052E16"), COLOR_GREEN, 8));
                testResultText.setTextColor(Color.parseColor("#86EFAC"));
            }
        });
        testCard.addView(testButton, marginTop(8));

        testResultText = new TextView(this);
        testResultText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        testResultText.setTypeface(Typeface.DEFAULT_BOLD);
        testResultText.setPadding(dp(12), dp(10), dp(12), dp(10));
        testResultText.setVisibility(View.GONE);
        testCard.addView(testResultText, marginTop(10));

        root.addView(testCard, marginBottom(14));

        // 5. History Card
        LinearLayout historyCard = createCard();
        LinearLayout historyHeader = new LinearLayout(this);
        historyHeader.setOrientation(LinearLayout.HORIZONTAL);
        historyHeader.setGravity(Gravity.CENTER_VERTICAL);

        TextView histTitle = createSectionTitle("Histórico de Bloqueios");
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        historyHeader.addView(histTitle, titleLp);

        Button clearBtn = createSmallButton("Limpar", COLOR_BORDER);
        clearBtn.setOnClickListener(v -> {
            prefs.clearBlockedHistory();
            refreshHistory();
        });
        historyHeader.addView(clearBtn);
        historyCard.addView(historyHeader);

        historyContainer = new LinearLayout(this);
        historyContainer.setOrientation(LinearLayout.VERTICAL);
        historyCard.addView(historyContainer, marginTop(8));

        root.addView(historyCard);

        setContentView(scrollView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        refreshStats();
        refreshHistory();
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveTextFields();
    }

    private void saveTextFields() {
        prefs.setPrefixesRaw(prefixesInput.getText().toString());
        prefs.setBlockedDddsRaw(dddsInput.getText().toString());
        prefs.setBlacklistRaw(blacklistInput.getText().toString());
        prefs.setWhitelistRaw(whitelistInput.getText().toString());
    }

    private void requestCallScreeningRole() {
        RoleManager roleManager = getSystemService(RoleManager.class);
        if (roleManager == null) {
            Toast.makeText(this, "RoleManager indisponível neste aparelho", Toast.LENGTH_LONG).show();
            return;
        }
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            Intent intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING);
            startActivityForResult(intent, REQ_ROLE_CALL_SCREENING);
        } else {
            Toast.makeText(this, "Papel de bloqueio de chamadas indisponível", Toast.LENGTH_LONG).show();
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

        if (isDefault) {
            roleStatusText.setText("ATIVO: Escudo Spam é o bloqueador padrão de chamadas.");
            roleStatusText.setTextColor(Color.parseColor("#4ADE80"));
            roleButton.setText("Bloqueador Padrão Ativado");
            roleButton.setBackground(roundedBg(Color.parseColor("#14532D"), COLOR_GREEN, 10));
        } else {
            roleStatusText.setText("INATIVO: Toque abaixo para definir o Escudo Spam como bloqueador padrão.");
            roleStatusText.setTextColor(Color.parseColor("#FBBF24"));
            roleButton.setText("Ativar como Bloqueador Padrão");
            roleButton.setBackground(roundedBg(COLOR_ACCENT, COLOR_ACCENT, 10));
        }
    }

    private void refreshStats() {
        todayCountText.setText(String.valueOf(prefs.getBlockedTodayCount()));
        totalCountText.setText(String.valueOf(prefs.getTotalBlockedCount()));
        String last = prefs.getLastScreenedInfo();
        if (last.isEmpty()) {
            lastScreenedText.setText("Última chamada analisada: nenhuma ainda (reseta diariamente à meia-noite).");
        } else {
            lastScreenedText.setText("Última chamada analisada: " + last + " • Contador diário reseta à meia-noite.");
        }
    }

    private void refreshHistory() {
        historyContainer.removeAllViews();
        List<SpamPrefs.BlockedRecord> list = prefs.getBlockedHistory();
        if (list.isEmpty()) {
            TextView empty = createBodyText("Nenhuma chamada bloqueada ainda.");
            historyContainer.addView(empty);
            return;
        }
        for (SpamPrefs.BlockedRecord rec : list) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(10), dp(10), dp(10));
            row.setBackground(roundedBg(COLOR_INPUT, COLOR_BORDER, 8));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView numView = new TextView(this);
            numView.setText(rec.number + "  •  " + rec.time);
            numView.setTextColor(COLOR_TEXT);
            numView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            numView.setTypeface(Typeface.DEFAULT_BOLD);
            info.addView(numView);

            TextView reasonView = new TextView(this);
            reasonView.setText(rec.reason);
            reasonView.setTextColor(Color.parseColor("#FCA5A5"));
            reasonView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(reasonView);

            row.addView(info, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (!SpamPrefs.digitsOnly(rec.number).isEmpty()) {
                Button allowBtn = createSmallButton("Permitir", COLOR_GREEN);
                allowBtn.setOnClickListener(v -> {
                    prefs.addToWhitelist(rec.number);
                    whitelistInput.setText(prefs.getWhitelistRaw());
                    Toast.makeText(this, rec.number + " adicionado à Lista Branca", Toast.LENGTH_SHORT).show();
                });
                row.addView(allowBtn);
            }

            historyContainer.addView(row, marginBottom(8));
        }
    }

    // --- UI Helpers ---

    private interface ToggleListener {
        void onChanged(boolean checked);
    }

    private Switch addSwitchRow(LinearLayout parent, String title, String desc,
                                boolean initial, ToggleListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(COLOR_TEXT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextColor(COLOR_MUTED);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textCol.addView(d);

        row.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(this);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onChanged(isChecked));
        row.addView(sw);

        parent.addView(row);
        return sw;
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(16));
        card.setBackground(roundedBg(COLOR_CARD, COLOR_BORDER, 14));
        return card;
    }

    private TextView createSectionTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, 0, 0, dp(8));
        return tv;
    }

    private TextView createLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(COLOR_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView createBodyText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(COLOR_MUTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        return tv;
    }

    private EditText createInput(String hint, boolean multiline) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(Color.parseColor("#64748B"));
        et.setTextColor(COLOR_TEXT);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        et.setBackground(roundedBg(COLOR_INPUT, COLOR_BORDER, 8));
        if (multiline) {
            et.setMinLines(2);
            et.setMaxLines(4);
            et.setGravity(Gravity.TOP | Gravity.START);
        } else {
            et.setSingleLine(true);
        }
        return et;
    }

    private Button createButton(String text, int bgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setBackground(roundedBg(bgColor, bgColor, 10));
        btn.setPadding(dp(14), dp(10), dp(14), dp(10));
        return btn;
    }

    private Button createSmallButton(String text, int bgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setBackground(roundedBg(bgColor, bgColor, 8));
        btn.setMinimumHeight(0);
        btn.setMinHeight(0);
        btn.setMinimumWidth(0);
        btn.setMinWidth(0);
        btn.setPadding(dp(10), dp(6), dp(10), dp(6));
        return btn;
    }

    private void addDivider(LinearLayout parent) {
        View v = new View(this);
        v.setBackgroundColor(COLOR_BORDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.topMargin = dp(6);
        lp.bottomMargin = dp(6);
        parent.addView(v, lp);
    }

    private GradientDrawable roundedBg(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setStroke(dp(1), strokeColor);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private LinearLayout.LayoutParams marginTop(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        return lp;
    }

    private LinearLayout.LayoutParams marginBottom(int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(bottomDp);
        return lp;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}

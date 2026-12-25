package com.rixus.spamblocker;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SpamPrefs {
    private static final String PREFS_NAME = "escudo_spam_prefs";

    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_BLOCK_PRIVATE = "block_private";
    private static final String KEY_BLOCK_PREFIXES_ENABLED = "block_prefixes_enabled";
    private static final String KEY_PREFIXES = "prefixes";
    private static final String KEY_BLOCKED_DDDS = "blocked_ddds";
    private static final String KEY_BLACKLIST = "blacklist";
    private static final String KEY_WHITELIST = "whitelist";
    private static final String KEY_SKIP_NOTIFICATION = "skip_notification";
    private static final String KEY_SKIP_CALL_LOG = "skip_call_log";
    private static final String KEY_HISTORY = "blocked_history";
    private static final String KEY_TODAY_COUNT = "today_blocked_count";
    private static final String KEY_TODAY_DATE = "today_blocked_date";
    private static final String KEY_TOTAL_COUNT = "total_blocked_count";
    private static final String KEY_LAST_SCREENED = "last_screened_info";
    private static final String KEY_BLOCK_NON_CONTACTS = "block_non_contacts";
    private static final String KEY_ALLOW_REPEAT_CALLER = "allow_repeat_caller";
    private static final String KEY_RECENT_CALLERS = "recent_callers_map";

    public static final long REPEAT_CALLER_WINDOW_MS = 3L * 60L * 1000L; // 3 minutes

    private static final String LEGACY_DEFAULT_PREFIXES = "0303, 0300, 0800, 4004, 4003, 4020, 3003";
    public static final String DEFAULT_PREFIXES_BR = "0303";
    private static final int MAX_HISTORY = 100;

    public static String defaultPrefixesForLocale() {
        return "BR".equalsIgnoreCase(Locale.getDefault().getCountry()) ? DEFAULT_PREFIXES_BR : "";
    }

    private final Context appContext;
    private final SharedPreferences prefs;

    public SpamPrefs(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isEnabled() {
        return prefs.getBoolean(KEY_ENABLED, true);
    }

    public void setEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_ENABLED, value).apply();
    }

    public boolean isBlockPrivate() {
        return prefs.getBoolean(KEY_BLOCK_PRIVATE, true);
    }

    public void setBlockPrivate(boolean value) {
        prefs.edit().putBoolean(KEY_BLOCK_PRIVATE, value).apply();
    }

    public boolean isBlockPrefixesEnabled() {
        return prefs.getBoolean(KEY_BLOCK_PREFIXES_ENABLED, true);
    }

    public void setBlockPrefixesEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_BLOCK_PREFIXES_ENABLED, value).apply();
    }

    public String getPrefixesRaw() {
        String defaultVal = defaultPrefixesForLocale();
        String saved = prefs.getString(KEY_PREFIXES, defaultVal);
        if (LEGACY_DEFAULT_PREFIXES.equals(saved)) {
            setPrefixesRaw(defaultVal);
            return defaultVal;
        }
        return saved;
    }

    public void setPrefixesRaw(String raw) {
        prefs.edit().putString(KEY_PREFIXES, raw == null ? "" : raw.trim()).apply();
    }

    public List<String> getPrefixes() {
        return parseDigitList(getPrefixesRaw());
    }

    public String getBlockedDddsRaw() {
        return prefs.getString(KEY_BLOCKED_DDDS, "");
    }

    public void setBlockedDddsRaw(String raw) {
        prefs.edit().putString(KEY_BLOCKED_DDDS, raw == null ? "" : raw.trim()).apply();
    }

    public List<String> getBlockedDdds() {
        return parseDigitList(getBlockedDddsRaw());
    }

    public String getBlacklistRaw() {
        return prefs.getString(KEY_BLACKLIST, "");
    }

    public void setBlacklistRaw(String raw) {
        prefs.edit().putString(KEY_BLACKLIST, raw == null ? "" : raw.trim()).apply();
    }

    public List<String> getBlacklist() {
        return parseDigitList(getBlacklistRaw());
    }

    public String getWhitelistRaw() {
        return prefs.getString(KEY_WHITELIST, "");
    }

    public void setWhitelistRaw(String raw) {
        prefs.edit().putString(KEY_WHITELIST, raw == null ? "" : raw.trim()).apply();
    }

    public List<String> getWhitelist() {
        return parseDigitList(getWhitelistRaw());
    }

    public void addToWhitelist(String number) {
        addDigitItem(KEY_WHITELIST, getWhitelist(), number);
    }

    public boolean togglePrefix(String prefix) {
        return toggleDigitItem(KEY_PREFIXES, getPrefixes(), prefix);
    }

    public boolean addPrefix(String prefix) {
        return addDigitItem(KEY_PREFIXES, getPrefixes(), prefix);
    }

    public void removePrefix(String prefix) {
        removeDigitItem(KEY_PREFIXES, getPrefixes(), prefix);
    }

    public boolean toggleBlockedDdd(String ddd) {
        return toggleDigitItem(KEY_BLOCKED_DDDS, getBlockedDdds(), ddd);
    }

    public boolean addBlockedDdd(String ddd) {
        return addDigitItem(KEY_BLOCKED_DDDS, getBlockedDdds(), ddd);
    }

    public void removeBlockedDdd(String ddd) {
        removeDigitItem(KEY_BLOCKED_DDDS, getBlockedDdds(), ddd);
    }

    public boolean addToBlacklist(String number) {
        return addDigitItem(KEY_BLACKLIST, getBlacklist(), number);
    }

    public void removeFromBlacklist(String number) {
        removeDigitItem(KEY_BLACKLIST, getBlacklist(), number);
    }

    public void removeFromWhitelist(String number) {
        removeDigitItem(KEY_WHITELIST, getWhitelist(), number);
    }

    private boolean toggleDigitItem(String key, List<String> current, String value) {
        String d = digitsOnly(value);
        if (d.isEmpty()) return false;
        List<String> updated = new ArrayList<>(current);
        boolean added;
        if (updated.contains(d)) {
            updated.remove(d);
            added = false;
        } else {
            updated.add(d);
            added = true;
        }
        prefs.edit().putString(key, joinList(updated)).apply();
        return added;
    }

    private boolean addDigitItem(String key, List<String> current, String value) {
        String d = digitsOnly(value);
        if (d.isEmpty()) return false;
        List<String> updated = new ArrayList<>(current);
        if (updated.contains(d)) return false;
        updated.add(d);
        prefs.edit().putString(key, joinList(updated)).apply();
        return true;
    }

    private void removeDigitItem(String key, List<String> current, String value) {
        String d = digitsOnly(value);
        if (d.isEmpty()) return;
        List<String> updated = new ArrayList<>(current);
        updated.remove(d);
        prefs.edit().putString(key, joinList(updated)).apply();
    }

    private static String joinList(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    public boolean isSkipNotification() {
        return prefs.getBoolean(KEY_SKIP_NOTIFICATION, true);
    }

    public void setSkipNotification(boolean value) {
        prefs.edit().putBoolean(KEY_SKIP_NOTIFICATION, value).apply();
    }

    public boolean isSkipCallLog() {
        return prefs.getBoolean(KEY_SKIP_CALL_LOG, false);
    }

    public void setSkipCallLog(boolean value) {
        prefs.edit().putBoolean(KEY_SKIP_CALL_LOG, value).apply();
    }

    public boolean isBlockNonContacts() {
        return prefs.getBoolean(KEY_BLOCK_NON_CONTACTS, false);
    }

    public void setBlockNonContacts(boolean value) {
        prefs.edit().putBoolean(KEY_BLOCK_NON_CONTACTS, value).apply();
    }

    public boolean isAllowRepeatCaller() {
        return prefs.getBoolean(KEY_ALLOW_REPEAT_CALLER, false);
    }

    public void setAllowRepeatCaller(boolean value) {
        prefs.edit().putBoolean(KEY_ALLOW_REPEAT_CALLER, value).apply();
    }

    /**
     * Checks whether the same caller attempted to call within REPEAT_CALLER_WINDOW_MS
     * and records the current attempt timestamp, pruning stale entries.
     */
    public boolean checkAndRecordRepeatCaller(String rawNumber) {
        String digits = digitsOnly(rawNumber);
        if (digits.isEmpty()) return false;
        String key = SpamRulesEngine.toNationalBrDigits(digits);
        long now = System.currentTimeMillis();
        boolean isRepeat = false;

        try {
            JSONObject map = new JSONObject(prefs.getString(KEY_RECENT_CALLERS, "{}"));
            JSONObject cleaned = new JSONObject();
            java.util.Iterator<String> keys = map.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                long ts = map.optLong(k, 0L);
                if (now - ts <= REPEAT_CALLER_WINDOW_MS) {
                    cleaned.put(k, ts);
                    if (k.equals(key)) {
                        isRepeat = true;
                    }
                }
            }
            cleaned.put(key, now);
            prefs.edit().putString(KEY_RECENT_CALLERS, cleaned.toString()).apply();
        } catch (Exception ignored) {
        }
        return isRepeat;
    }

    public void pruneRecentCallers() {
        long now = System.currentTimeMillis();
        try {
            JSONObject map = new JSONObject(prefs.getString(KEY_RECENT_CALLERS, "{}"));
            if (map.length() == 0) return;
            JSONObject cleaned = new JSONObject();
            java.util.Iterator<String> keys = map.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                long ts = map.optLong(k, 0L);
                if (now - ts <= REPEAT_CALLER_WINDOW_MS) {
                    cleaned.put(k, ts);
                }
            }
            if (cleaned.length() != map.length()) {
                prefs.edit().putString(KEY_RECENT_CALLERS, cleaned.toString()).apply();
            }
        } catch (Exception ignored) {
        }
    }

    public void clearRecentCallers() {
        prefs.edit().remove(KEY_RECENT_CALLERS).apply();
    }

    public static class BlockedRecord {
        public final String number;
        public final String reason;
        public final String time;

        public BlockedRecord(String number, String reason, String time) {
            this.number = number;
            this.reason = reason;
            this.time = time;
        }
    }

    public void addBlockedRecord(String number, String reason) {
        try {
            JSONArray existing = new JSONArray(prefs.getString(KEY_HISTORY, "[]"));
            JSONArray updated = new JSONArray();
            JSONObject entry = new JSONObject();
            entry.put("number", (number == null || number.isEmpty())
                    ? appContext.getString(R.string.private_number_label)
                    : number);
            entry.put("reason", reason);
            String now = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
            entry.put("time", now);
            updated.put(entry);

            int limit = Math.min(existing.length(), MAX_HISTORY - 1);
            for (int i = 0; i < limit; i++) {
                updated.put(existing.get(i));
            }
            prefs.edit().putString(KEY_HISTORY, updated.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public List<BlockedRecord> getBlockedHistory() {
        List<BlockedRecord> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_HISTORY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new BlockedRecord(
                        obj.optString("number", "Desconhecido"),
                        obj.optString("reason", "Spam"),
                        obj.optString("time", "")
                ));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public int getBlockedTodayCount() {
        String today = todayKey();
        String savedDate = prefs.getString(KEY_TODAY_DATE, "");
        if (!today.equals(savedDate)) {
            prefs.edit()
                    .putString(KEY_TODAY_DATE, today)
                    .putInt(KEY_TODAY_COUNT, 0)
                    .apply();
            return 0;
        }
        return prefs.getInt(KEY_TODAY_COUNT, 0);
    }

    public int getTotalBlockedCount() {
        return prefs.getInt(KEY_TOTAL_COUNT, 0);
    }

    public void incrementBlockedCounters() {
        int todayCount = getBlockedTodayCount() + 1;
        int totalCount = getTotalBlockedCount() + 1;
        prefs.edit()
                .putString(KEY_TODAY_DATE, todayKey())
                .putInt(KEY_TODAY_COUNT, todayCount)
                .putInt(KEY_TOTAL_COUNT, totalCount)
                .apply();
    }

    public void recordLastScreened(boolean blocked) {
        String now = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
        String status = appContext.getString(blocked ? R.string.status_blocked : R.string.status_allowed);
        prefs.edit().putString(KEY_LAST_SCREENED, now + " (" + status + ")").apply();
    }

    public String getLastScreenedInfo() {
        return prefs.getString(KEY_LAST_SCREENED, "");
    }

    public void clearBlockedHistory() {
        prefs.edit().putString(KEY_HISTORY, "[]").apply();
    }

    public static String digitsOnly(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static List<String> parseDigitList(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return result;
        String[] parts = raw.split("[,;\\n\\r\\s]+");
        for (String p : parts) {
            String d = digitsOnly(p);
            if (!d.isEmpty()) {
                result.add(d);
            }
        }
        return result;
    }
}

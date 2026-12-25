package com.rixus.spamblocker;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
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
    private static final String KEY_WEEKLY_MAP = "weekly_blocked_map";
    private static final String KEY_TOTAL_COUNT = "total_blocked_count";
    private static final String KEY_LAST_SCREENED = "last_screened_info";
    private static final String KEY_BLOCK_NON_CONTACTS = "block_non_contacts";
    private static final String KEY_ALLOW_REPEAT_CALLER = "allow_repeat_caller";
    private static final String KEY_RECENT_CALLERS = "recent_callers_map";
    private static final String KEY_SCHEDULE_ENABLED = "schedule_exception_enabled";
    private static final String KEY_SCHEDULE_START = "schedule_start";
    private static final String KEY_SCHEDULE_END = "schedule_end";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_LANG_MODE = "lang_mode";

    public static final long REPEAT_CALLER_WINDOW_MS = 3L * 60L * 1000L; // 3 minutes
    public static final String THEME_SYSTEM = "system";
    public static final String THEME_DARK = "dark";
    public static final String THEME_LIGHT = "light";

    public static final String LANG_SYSTEM = "system";
    public static final String LANG_PT = "pt";
    public static final String LANG_EN = "en";
    public static final String LANG_ES = "es";

    private static final String LEGACY_DEFAULT_PREFIXES = "0303, 0300, 0800, 4004, 4003, 4020, 3003";
    public static final String DEFAULT_PREFIXES_BR = "0303";
    private static final int MAX_HISTORY = 100;

    private final Context appContext;
    private final SharedPreferences prefs;

    public SpamPrefs(Context context) {
        this.appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static Context wrapLocaleContext(Context base) {
        SharedPreferences sp = base.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lang = sp.getString(KEY_LANG_MODE, LANG_SYSTEM);
        if (LANG_SYSTEM.equals(lang) || lang == null || lang.isEmpty()) {
            return base;
        }
        Locale locale = new Locale(lang);
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(locale);
        return base.createConfigurationContext(config);
    }

    public static String defaultPrefixesForLocale() {
        return "BR".equalsIgnoreCase(Locale.getDefault().getCountry()) ? DEFAULT_PREFIXES_BR : "";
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

    public boolean isScheduleEnabled() {
        return prefs.getBoolean(KEY_SCHEDULE_ENABLED, false);
    }

    public void setScheduleEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_SCHEDULE_ENABLED, value).apply();
    }

    public String getScheduleStart() {
        return prefs.getString(KEY_SCHEDULE_START, "08:00");
    }

    public String getScheduleEnd() {
        return prefs.getString(KEY_SCHEDULE_END, "18:00");
    }

    public void setScheduleWindow(String start, String end) {
        prefs.edit()
                .putString(KEY_SCHEDULE_START, start)
                .putString(KEY_SCHEDULE_END, end)
                .apply();
    }

    public boolean isNowInScheduleWindow() {
        if (!isScheduleEnabled()) return false;
        int start = SpamRulesEngine.parseMinutesOfDay(getScheduleStart());
        int end = SpamRulesEngine.parseMinutesOfDay(getScheduleEnd());
        Calendar cal = Calendar.getInstance();
        int nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        return SpamRulesEngine.isWithinScheduleWindow(nowMin, start, end);
    }

    public String getThemeMode() {
        return prefs.getString(KEY_THEME_MODE, THEME_SYSTEM);
    }

    public void setThemeMode(String mode) {
        prefs.edit().putString(KEY_THEME_MODE, mode).apply();
    }

    public String getLanguageMode() {
        return prefs.getString(KEY_LANG_MODE, LANG_SYSTEM);
    }

    public void setLanguageMode(String mode) {
        prefs.edit().putString(KEY_LANG_MODE, mode).apply();
    }

    // --- Repeat caller cache ---

    public boolean checkAndRecordRepeatCaller(String rawNumber) {
        String digits = digitsOnly(rawNumber);
        if (digits.isEmpty()) return false;
        String key = SpamRulesEngine.toNationalBrDigits(digits);
        long now = System.currentTimeMillis();
        boolean isRepeat = false;

        try {
            JSONObject map = new JSONObject(prefs.getString(KEY_RECENT_CALLERS, "{}"));
            JSONObject cleaned = new JSONObject();
            Iterator<String> keys = map.keys();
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
            Iterator<String> keys = map.keys();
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

    // --- Temp files, cache, and full reset ---

    public void clearTempFiles(Context ctx) {
        deleteChildren(ctx.getCacheDir());
        File codeCache = ctx.getCodeCacheDir();
        if (codeCache != null) {
            deleteChildren(codeCache);
        }
        pruneRecentCallers();
    }

    public void clearCacheData(Context ctx) {
        clearRecentCallers();
        deleteChildren(ctx.getCacheDir());
    }

    public void resetAllToDefaults(Context ctx) {
        prefs.edit().clear().apply();
        deleteChildren(ctx.getCacheDir());
    }

    public void wipeAllLocalData(Context ctx) {
        prefs.edit().clear().commit();
        deleteChildren(ctx.getCacheDir());
        deleteChildren(ctx.getCodeCacheDir());
        deleteChildren(ctx.getExternalCacheDir());
        deleteChildren(ctx.getFilesDir());
        deleteChildren(ctx.getNoBackupFilesDir());
        try {
            File dataDir = ctx.getDataDir();
            if (dataDir != null) {
                deleteChildren(new File(dataDir, "shared_prefs"));
                deleteChildren(new File(dataDir, "databases"));
            }
        } catch (Exception ignored) {
        }
    }

    private static void deleteChildren(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            deleteRecursively(f);
        }
    }

    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) {
                    deleteRecursively(c);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    // --- JSON Export / Import (0 permissions via Android SAF) ---

    public String exportToJson() throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("app", "EscudoSpam");
        obj.put("schema", 1);
        obj.put("enabled", isEnabled());
        obj.put("blockPrivate", isBlockPrivate());
        obj.put("blockPrefixesEnabled", isBlockPrefixesEnabled());
        obj.put("prefixes", getPrefixesRaw());
        obj.put("blockedDdds", getBlockedDddsRaw());
        obj.put("blacklist", getBlacklistRaw());
        obj.put("whitelist", getWhitelistRaw());
        obj.put("skipNotification", isSkipNotification());
        obj.put("skipCallLog", isSkipCallLog());
        obj.put("blockNonContacts", isBlockNonContacts());
        obj.put("allowRepeatCaller", isAllowRepeatCaller());
        obj.put("scheduleEnabled", isScheduleEnabled());
        obj.put("scheduleStart", getScheduleStart());
        obj.put("scheduleEnd", getScheduleEnd());
        return obj.toString(2);
    }

    public boolean importFromJson(String jsonText) {
        try {
            JSONObject obj = new JSONObject(jsonText);
            if (!"EscudoSpam".equals(obj.optString("app", ""))) {
                return false;
            }
            SharedPreferences.Editor ed = prefs.edit();
            if (obj.has("enabled")) ed.putBoolean(KEY_ENABLED, obj.getBoolean("enabled"));
            if (obj.has("blockPrivate")) ed.putBoolean(KEY_BLOCK_PRIVATE, obj.getBoolean("blockPrivate"));
            if (obj.has("blockPrefixesEnabled")) ed.putBoolean(KEY_BLOCK_PREFIXES_ENABLED, obj.getBoolean("blockPrefixesEnabled"));
            if (obj.has("prefixes")) ed.putString(KEY_PREFIXES, obj.optString("prefixes", ""));
            if (obj.has("blockedDdds")) ed.putString(KEY_BLOCKED_DDDS, obj.optString("blockedDdds", ""));
            if (obj.has("blacklist")) ed.putString(KEY_BLACKLIST, obj.optString("blacklist", ""));
            if (obj.has("whitelist")) ed.putString(KEY_WHITELIST, obj.optString("whitelist", ""));
            if (obj.has("skipNotification")) ed.putBoolean(KEY_SKIP_NOTIFICATION, obj.getBoolean("skipNotification"));
            if (obj.has("skipCallLog")) ed.putBoolean(KEY_SKIP_CALL_LOG, obj.getBoolean("skipCallLog"));
            if (obj.has("blockNonContacts")) ed.putBoolean(KEY_BLOCK_NON_CONTACTS, obj.getBoolean("blockNonContacts"));
            if (obj.has("allowRepeatCaller")) ed.putBoolean(KEY_ALLOW_REPEAT_CALLER, obj.getBoolean("allowRepeatCaller"));
            if (obj.has("scheduleEnabled")) ed.putBoolean(KEY_SCHEDULE_ENABLED, obj.getBoolean("scheduleEnabled"));
            String sStart = obj.optString("scheduleStart", "08:00");
            String sEnd = obj.optString("scheduleEnd", "18:00");
            if (SpamRulesEngine.parseMinutesOfDay(sStart) >= 0 && SpamRulesEngine.parseMinutesOfDay(sEnd) >= 0) {
                ed.putString(KEY_SCHEDULE_START, sStart);
                ed.putString(KEY_SCHEDULE_END, sEnd);
            }
            ed.apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // --- History & Counters ---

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
            Context localized = wrapLocaleContext(appContext);
            JSONArray existing = new JSONArray(prefs.getString(KEY_HISTORY, "[]"));
            JSONArray updated = new JSONArray();
            JSONObject entry = new JSONObject();
            entry.put("number", (number == null || number.isEmpty())
                    ? localized.getString(R.string.private_number_label)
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
                        obj.optString("number", "Unknown"),
                        obj.optString("reason", "Spam"),
                        obj.optString("time", "")
                ));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private static String dateKey(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(millis));
    }

    private static String todayKey() {
        return dateKey(System.currentTimeMillis());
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

    public int getBlockedLast7DaysCount() {
        int sum = 0;
        long now = System.currentTimeMillis();
        try {
            JSONObject map = new JSONObject(prefs.getString(KEY_WEEKLY_MAP, "{}"));
            for (int d = 0; d < 7; d++) {
                String k = dateKey(now - d * 24L * 60L * 60L * 1000L);
                sum += map.optInt(k, 0);
            }
        } catch (Exception ignored) {
        }
        return Math.max(sum, getBlockedTodayCount());
    }

    public int getTotalBlockedCount() {
        return prefs.getInt(KEY_TOTAL_COUNT, 0);
    }

    public void incrementBlockedCounters() {
        String today = todayKey();
        int todayCount = getBlockedTodayCount() + 1;
        int totalCount = getTotalBlockedCount() + 1;

        JSONObject cleanedWeek = new JSONObject();
        long now = System.currentTimeMillis();
        try {
            JSONObject oldMap = new JSONObject(prefs.getString(KEY_WEEKLY_MAP, "{}"));
            for (int d = 0; d < 7; d++) {
                String k = dateKey(now - d * 24L * 60L * 60L * 1000L);
                int val = oldMap.optInt(k, 0);
                if (k.equals(today)) {
                    val = todayCount;
                }
                if (val > 0) {
                    cleanedWeek.put(k, val);
                }
            }
        } catch (Exception ignored) {
        }

        prefs.edit()
                .putString(KEY_TODAY_DATE, today)
                .putInt(KEY_TODAY_COUNT, todayCount)
                .putString(KEY_WEEKLY_MAP, cleanedWeek.toString())
                .putInt(KEY_TOTAL_COUNT, totalCount)
                .apply();
    }

    public void recordLastScreened(boolean blocked) {
        Context localized = wrapLocaleContext(appContext);
        String now = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
        String status = localized.getString(blocked ? R.string.status_blocked : R.string.status_allowed);
        prefs.edit().putString(KEY_LAST_SCREENED, now + " (" + status + ")").apply();
    }

    public String getLastScreenedInfo() {
        return prefs.getString(KEY_LAST_SCREENED, "");
    }

    public void clearBlockedHistory() {
        prefs.edit().putString(KEY_HISTORY, "[]").apply();
    }

    // --- List Helpers ---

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

    public static String digitsOnly(String input) {
        return SpamRulesEngine.digitsOnly(input);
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

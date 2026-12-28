package com.rixus.spamblocker;

import java.util.Collections;
import java.util.List;

/**
 * Pure-Java call-screening rules engine (no Android dependencies) so it can be
 * unit-tested directly on any standard JVM.
 */
public class SpamRulesEngine {

    public enum ReasonCode {
        DISABLED,
        PAUSED,
        PRIVATE_BLOCKED,
        PRIVATE_ALLOWED,
        WHITELIST,
        BLACKLIST,
        PREFIX,
        DDD,
        SCHEDULE_ALLOWED,
        REPEAT_CALLER_ALLOWED,
        NON_CONTACT_BLOCKED,
        NONE
    }

    // Weekday bitmask matching Calendar.SUNDAY(1)..Calendar.SATURDAY(7) -> bit 0..6
    public static final int DEFAULT_WORKDAYS_MASK = (1 << 1) | (1 << 2) | (1 << 3) | (1 << 4) | (1 << 5); // Mon-Fri = 62

    public static class Rules {
        public final boolean enabled;
        public final boolean blockPrivate;
        public final boolean blockPrefixesEnabled;
        public final List<String> prefixes;
        public final List<String> blockedDdds;
        public final List<String> blacklist;
        public final List<String> whitelist;
        public final boolean blockNonContacts;
        public final boolean allowRepeatCaller;
        public final boolean scheduleExceptionEnabled;

        public Rules(
                boolean enabled,
                boolean blockPrivate,
                boolean blockPrefixesEnabled,
                List<String> prefixes,
                List<String> blockedDdds,
                List<String> blacklist,
                List<String> whitelist
        ) {
            this(enabled, blockPrivate, blockPrefixesEnabled, prefixes, blockedDdds, blacklist, whitelist, false, false, false);
        }

        public Rules(
                boolean enabled,
                boolean blockPrivate,
                boolean blockPrefixesEnabled,
                List<String> prefixes,
                List<String> blockedDdds,
                List<String> blacklist,
                List<String> whitelist,
                boolean blockNonContacts,
                boolean allowRepeatCaller
        ) {
            this(enabled, blockPrivate, blockPrefixesEnabled, prefixes, blockedDdds, blacklist, whitelist, blockNonContacts, allowRepeatCaller, false);
        }

        public Rules(
                boolean enabled,
                boolean blockPrivate,
                boolean blockPrefixesEnabled,
                List<String> prefixes,
                List<String> blockedDdds,
                List<String> blacklist,
                List<String> whitelist,
                boolean blockNonContacts,
                boolean allowRepeatCaller,
                boolean scheduleExceptionEnabled
        ) {
            this.enabled = enabled;
            this.blockPrivate = blockPrivate;
            this.blockPrefixesEnabled = blockPrefixesEnabled;
            this.prefixes = prefixes == null ? Collections.emptyList() : prefixes;
            this.blockedDdds = blockedDdds == null ? Collections.emptyList() : blockedDdds;
            this.blacklist = blacklist == null ? Collections.emptyList() : blacklist;
            this.whitelist = whitelist == null ? Collections.emptyList() : whitelist;
            this.blockNonContacts = blockNonContacts;
            this.allowRepeatCaller = allowRepeatCaller;
            this.scheduleExceptionEnabled = scheduleExceptionEnabled;
        }
    }

    public static class Result {
        public final boolean shouldBlock;
        public final ReasonCode reasonCode;
        public final String detail;

        public Result(boolean shouldBlock, ReasonCode reasonCode, String detail) {
            this.shouldBlock = shouldBlock;
            this.reasonCode = reasonCode;
            this.detail = detail;
        }
    }

    public static Result evaluate(Rules rules, String rawNumber, boolean presentationPrivate) {
        return evaluate(rules, rawNumber, presentationPrivate, false, false);
    }

    public static Result evaluate(Rules rules, String rawNumber, boolean presentationPrivate, boolean isRepeatCaller) {
        return evaluate(rules, rawNumber, presentationPrivate, isRepeatCaller, false);
    }

    public static Result evaluate(
            Rules rules,
            String rawNumber,
            boolean presentationPrivate,
            boolean isRepeatCaller,
            boolean inScheduleWindow
    ) {
        return evaluate(rules, rawNumber, presentationPrivate, isRepeatCaller, inScheduleWindow, false);
    }

    public static Result evaluate(
            Rules rules,
            String rawNumber,
            boolean presentationPrivate,
            boolean isRepeatCaller,
            boolean inScheduleWindow,
            boolean isTemporarilyPaused
    ) {
        if (!rules.enabled) {
            return new Result(false, ReasonCode.DISABLED, null);
        }
        if (isTemporarilyPaused) {
            return new Result(false, ReasonCode.PAUSED, null);
        }

        String digits = digitsOnly(rawNumber);
        boolean isPrivate = digits.isEmpty() || presentationPrivate;

        if (isPrivate) {
            if (rules.blockPrivate) {
                return new Result(true, ReasonCode.PRIVATE_BLOCKED, null);
            }
            if (rules.blockNonContacts) {
                if (rules.scheduleExceptionEnabled && inScheduleWindow) {
                    return new Result(false, ReasonCode.SCHEDULE_ALLOWED, null);
                }
                return new Result(true, ReasonCode.NON_CONTACT_BLOCKED, null);
            }
            return new Result(false, ReasonCode.PRIVATE_ALLOWED, null);
        }

        String national = toNationalBrDigits(digits);

        // 1. Whitelist always wins
        if (matchesList(digits, national, rules.whitelist)) {
            return new Result(false, ReasonCode.WHITELIST, null);
        }

        // 2. Blacklist always blocks (even on repeat calls or work hours)
        if (matchesList(digits, national, rules.blacklist)) {
            return new Result(true, ReasonCode.BLACKLIST, null);
        }

        // 3. Blocked prefixes (supports exact prefixes or '*' wildcards)
        if (rules.blockPrefixesEnabled) {
            for (String prefix : rules.prefixes) {
                if (prefix == null || prefix.isEmpty()) continue;
                if (prefix.indexOf('*') >= 0) {
                    if (matchesWildcard(digits, prefix)
                            || matchesWildcard(national, prefix)
                            || (digits.startsWith("55") && matchesWildcard(digits.substring(2), prefix))
                            || (digits.startsWith("1") && digits.length() == 11 && matchesWildcard(digits.substring(1), prefix))) {
                        return new Result(true, ReasonCode.PREFIX, prefix);
                    }
                    continue;
                }
                if (digits.startsWith(prefix) || national.startsWith(prefix)) {
                    return new Result(true, ReasonCode.PREFIX, prefix);
                }
                if (digits.startsWith("55") && digits.substring(2).startsWith(prefix)) {
                    return new Result(true, ReasonCode.PREFIX, prefix);
                }
                if (digits.startsWith("1") && digits.length() == 11 && digits.substring(1).startsWith(prefix)) {
                    return new Result(true, ReasonCode.PREFIX, prefix);
                }
            }
        }

        // 4. Blocked area codes (2-digit Brazil DDD or 3-digit US/Canada NANP area code)
        if (!rules.blockedDdds.isEmpty()) {
            String brDdd = extractBrDdd(national);
            if (brDdd != null && rules.blockedDdds.contains(brDdd)) {
                return new Result(true, ReasonCode.DDD, brDdd);
            }
            String nanpArea = extractNanpAreaCode(digits);
            if (nanpArea != null && rules.blockedDdds.contains(nanpArea)) {
                return new Result(true, ReasonCode.DDD, nanpArea);
            }
        }

        // 5. Block all non-contacts (0 permissions on modern Android)
        if (rules.blockNonContacts) {
            if (rules.scheduleExceptionEnabled && inScheduleWindow) {
                return new Result(false, ReasonCode.SCHEDULE_ALLOWED, null);
            }
            if (rules.allowRepeatCaller && isRepeatCaller) {
                return new Result(false, ReasonCode.REPEAT_CALLER_ALLOWED, null);
            }
            return new Result(true, ReasonCode.NON_CONTACT_BLOCKED, null);
        }

        return new Result(false, ReasonCode.NONE, null);
    }

    /**
     * Parses "HH:MM" (00:00..23:59) into minutes since midnight, or -1 if invalid.
     */
    public static int parseMinutesOfDay(String hhmm) {
        if (hhmm == null) return -1;
        String s = hhmm.trim();
        int colon = s.indexOf(':');
        if (colon <= 0 || colon >= s.length() - 1) return -1;
        try {
            int h = Integer.parseInt(s.substring(0, colon));
            int m = Integer.parseInt(s.substring(colon + 1));
            if (h < 0 || h > 23 || m < 0 || m > 59) return -1;
            return h * 60 + m;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Returns true if nowMinutes falls within [startMinutes, endMinutes), supporting overnight windows.
     */
    public static boolean isWithinScheduleWindow(int nowMinutes, int startMinutes, int endMinutes) {
        if (nowMinutes < 0 || startMinutes < 0 || endMinutes < 0) return false;
        if (startMinutes == endMinutes) return false;
        if (startMinutes < endMinutes) {
            return nowMinutes >= startMinutes && nowMinutes < endMinutes;
        }
        // Overnight window (e.g. 22:00 - 06:00)
        return nowMinutes >= startMinutes || nowMinutes < endMinutes;
    }

    /**
     * Checks both weekday bitmask (Calendar.SUNDAY=1..Calendar.SATURDAY=7) and time window.
     */
    public static boolean isWithinSchedule(
            int calendarDayOfWeek,
            int nowMinutes,
            int startMinutes,
            int endMinutes,
            int daysMask
    ) {
        if (calendarDayOfWeek < 1 || calendarDayOfWeek > 7 || daysMask == 0) return false;
        int dayBit = 1 << (calendarDayOfWeek - 1);
        if ((daysMask & dayBit) == 0) return false;
        return isWithinScheduleWindow(nowMinutes, startMinutes, endMinutes);
    }

    /**
     * Linear-time glob matcher supporting '*' wildcard (matches 0 or more digits).
     */
    public static boolean matchesWildcard(String text, String pattern) {
        if (text == null || pattern == null || pattern.isEmpty()) return false;
        int ti = 0, pi = 0, starIdx = -1, matchIdx = 0;
        while (ti < text.length()) {
            if (pi < pattern.length() && pattern.charAt(pi) == text.charAt(ti)) {
                ti++;
                pi++;
            } else if (pi < pattern.length() && pattern.charAt(pi) == '*') {
                starIdx = pi;
                matchIdx = ti;
                pi++;
            } else if (starIdx != -1) {
                pi = starIdx + 1;
                matchIdx++;
                ti = matchIdx;
            } else {
                return false;
            }
        }
        while (pi < pattern.length() && pattern.charAt(pi) == '*') {
            pi++;
        }
        return pi == pattern.length();
    }

    /**
     * Keeps only digits and '*' wildcard characters. Returns empty string if no digits exist.
     */
    public static String patternSanitize(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder();
        boolean hasDigit = false;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
                hasDigit = true;
            } else if (c == '*') {
                if (sb.length() == 0 || sb.charAt(sb.length() - 1) != '*') {
                    sb.append('*');
                }
            }
        }
        return hasDigit ? sb.toString() : "";
    }

    public static String normalizeForDisplay(String rawNumber) {
        String digits = digitsOnly(rawNumber);
        if (digits.isEmpty()) return "";
        return toNationalBrDigits(digits);
    }

    /**
     * Semantic version comparison (e.g. "v1.10" > "v1.9", "1.6" > "1.5.1").
     * Returns > 0 if v1 > v2, < 0 if v1 < v2, 0 if equal.
     */
    public static int compareVersions(String v1, String v2) {
        int[] p1 = parseVersionParts(v1);
        int[] p2 = parseVersionParts(v2);
        int len = Math.max(p1.length, p2.length);
        for (int i = 0; i < len; i++) {
            int a = i < p1.length ? p1[i] : 0;
            int b = i < p2.length ? p2[i] : 0;
            if (a != b) return Integer.compare(a, b);
        }
        return 0;
    }

    private static int[] parseVersionParts(String v) {
        if (v == null) return new int[]{0};
        String s = v.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1);
        }
        int dash = s.indexOf('-');
        if (dash >= 0) s = s.substring(0, dash);
        String[] parts = s.split("\\.");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i].replaceAll("[^0-9]", ""));
            } catch (Exception e) {
                out[i] = 0;
            }
        }
        return out;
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

    public static String toNationalBrDigits(String digits) {
        String d = digits;
        if (d.startsWith("55") && d.length() >= 12 && d.length() <= 13) {
            d = d.substring(2);
        }
        if (d.startsWith("0") && (d.length() == 13 || d.length() == 14)) {
            d = d.substring(3);
        }
        if (d.startsWith("0")
                && !d.startsWith("0300")
                && !d.startsWith("0303")
                && !d.startsWith("0800")
                && !d.startsWith("0500")
                && !d.startsWith("0900")
                && (d.length() == 11 || d.length() == 12)) {
            d = d.substring(1);
        }
        return d;
    }

    public static String extractBrDdd(String national) {
        if (national == null) return null;
        if (national.startsWith("0")) return null;
        if (national.length() == 10 || national.length() == 11) {
            return national.substring(0, 2);
        }
        return null;
    }

    public static String extractNanpAreaCode(String digits) {
        if (digits == null) return null;
        String ten;
        if (digits.length() == 11 && digits.startsWith("1")) {
            ten = digits.substring(1);
        } else if (digits.length() == 10) {
            ten = digits;
        } else {
            return null;
        }
        char first = ten.charAt(0);
        if (first < '2' || first > '9') {
            return null;
        }
        return ten.substring(0, 3);
    }

    private static boolean matchesList(String rawDigits, String national, List<String> entries) {
        for (String entry : entries) {
            if (entry == null || entry.isEmpty()) continue;
            if (entry.indexOf('*') >= 0) {
                String pat = patternSanitize(entry);
                if (!pat.isEmpty() && (matchesWildcard(rawDigits, pat) || matchesWildcard(national, pat))) {
                    return true;
                }
                continue;
            }
            String entryDigits = digitsOnly(entry);
            if (entryDigits.isEmpty()) continue;
            String entryNational = toNationalBrDigits(entryDigits);
            if (rawDigits.equals(entryDigits) || national.equals(entryNational)) {
                return true;
            }
            if (entryNational.length() >= 8 && (national.endsWith(entryNational) || rawDigits.endsWith(entryNational))) {
                return true;
            }
            if (national.length() >= 8 && entryNational.endsWith(national)) {
                return true;
            }
            if (entryDigits.length() >= 8 && rawDigits.endsWith(entryDigits)) {
                return true;
            }
            if (rawDigits.length() >= 8 && entryDigits.endsWith(rawDigits)) {
                return true;
            }
        }
        return false;
    }
}

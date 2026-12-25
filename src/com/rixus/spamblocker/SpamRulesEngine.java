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
        PRIVATE_BLOCKED,
        PRIVATE_ALLOWED,
        WHITELIST,
        BLACKLIST,
        PREFIX,
        DDD,
        REPEAT_CALLER_ALLOWED,
        NON_CONTACT_BLOCKED,
        NONE
    }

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

        public Rules(
                boolean enabled,
                boolean blockPrivate,
                boolean blockPrefixesEnabled,
                List<String> prefixes,
                List<String> blockedDdds,
                List<String> blacklist,
                List<String> whitelist
        ) {
            this(enabled, blockPrivate, blockPrefixesEnabled, prefixes, blockedDdds, blacklist, whitelist, false, false);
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
            this.enabled = enabled;
            this.blockPrivate = blockPrivate;
            this.blockPrefixesEnabled = blockPrefixesEnabled;
            this.prefixes = prefixes == null ? Collections.emptyList() : prefixes;
            this.blockedDdds = blockedDdds == null ? Collections.emptyList() : blockedDdds;
            this.blacklist = blacklist == null ? Collections.emptyList() : blacklist;
            this.whitelist = whitelist == null ? Collections.emptyList() : whitelist;
            this.blockNonContacts = blockNonContacts;
            this.allowRepeatCaller = allowRepeatCaller;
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
        return evaluate(rules, rawNumber, presentationPrivate, false);
    }

    public static Result evaluate(Rules rules, String rawNumber, boolean presentationPrivate, boolean isRepeatCaller) {
        if (!rules.enabled) {
            return new Result(false, ReasonCode.DISABLED, null);
        }

        String digits = digitsOnly(rawNumber);
        boolean isPrivate = digits.isEmpty() || presentationPrivate;

        if (isPrivate) {
            if (rules.blockPrivate) {
                return new Result(true, ReasonCode.PRIVATE_BLOCKED, null);
            }
            if (rules.blockNonContacts) {
                return new Result(true, ReasonCode.NON_CONTACT_BLOCKED, null);
            }
            return new Result(false, ReasonCode.PRIVATE_ALLOWED, null);
        }

        String national = toNationalBrDigits(digits);

        // 1. Whitelist always wins
        if (matchesList(digits, national, rules.whitelist)) {
            return new Result(false, ReasonCode.WHITELIST, null);
        }

        // 2. Blacklist always blocks (even on repeat calls)
        if (matchesList(digits, national, rules.blacklist)) {
            return new Result(true, ReasonCode.BLACKLIST, null);
        }

        // 3. Blocked prefixes (international country/area prefixes, 0303, call-center ranges)
        if (rules.blockPrefixesEnabled) {
            for (String prefix : rules.prefixes) {
                if (prefix == null || prefix.isEmpty()) continue;
                if (digits.startsWith(prefix) || national.startsWith(prefix)) {
                    return new Result(true, ReasonCode.PREFIX, prefix);
                }
                // Handle Brazil +55 followed by prefix (e.g. +550303...)
                if (digits.startsWith("55") && digits.substring(2).startsWith(prefix)) {
                    return new Result(true, ReasonCode.PREFIX, prefix);
                }
                // Handle NANP +1 followed by 10-digit number (e.g. +1800... matching "800")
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

        // 5. Block all non-contacts (zero-permission: Android 10+ never sends saved contacts to CallScreeningService)
        if (rules.blockNonContacts) {
            if (rules.allowRepeatCaller && isRepeatCaller) {
                return new Result(false, ReasonCode.REPEAT_CALLER_ALLOWED, null);
            }
            return new Result(true, ReasonCode.NON_CONTACT_BLOCKED, null);
        }

        return new Result(false, ReasonCode.NONE, null);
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

    /**
     * Normalizes Brazilian phone numbers by stripping country code (55) and carrier selection (0XX).
     */
    public static String toNationalBrDigits(String digits) {
        String d = digits;
        // Strip +55 country code when followed by 10 or 11 digits (or 0300/0303/0800)
        if (d.startsWith("55") && d.length() >= 12 && d.length() <= 13) {
            d = d.substring(2);
        }
        // Strip long-distance carrier code: 0 + 2-digit CSP + 2-digit DDD + 8/9-digit number = 13 or 14 digits
        if (d.startsWith("0") && (d.length() == 13 || d.length() == 14)) {
            d = d.substring(3);
        }
        // Strip single leading 0 before 2-digit DDD + 8/9-digit number = 11 or 12 digits
        // Be careful not to strip 0300, 0303, 0800, 0500, 0900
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

    /**
     * Extracts 3-digit North American (US/Canada NANP) area code from 11-digit (+1 NXX...)
     * or 10-digit (NXX...) numbers, where N is 2-9.
     */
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
            String entryDigits = digitsOnly(entry);
            if (entryDigits.isEmpty()) continue;
            String entryNational = toNationalBrDigits(entryDigits);
            if (rawDigits.equals(entryDigits) || national.equals(entryNational)) {
                return true;
            }
            // Suffix match for numbers stored with/without area or country code (minimum 8 digits)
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

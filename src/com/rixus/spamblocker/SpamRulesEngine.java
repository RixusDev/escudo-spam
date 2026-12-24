package com.rixus.spamblocker;

import java.util.Collections;
import java.util.List;

/**
 * Pure-Java call-screening rules engine (no Android dependencies) so it can be
 * unit-tested directly on any standard JVM.
 */
public class SpamRulesEngine {

    public static class Rules {
        public final boolean enabled;
        public final boolean blockPrivate;
        public final boolean blockPrefixesEnabled;
        public final List<String> prefixes;
        public final List<String> blockedDdds;
        public final List<String> blacklist;
        public final List<String> whitelist;

        public Rules(
                boolean enabled,
                boolean blockPrivate,
                boolean blockPrefixesEnabled,
                List<String> prefixes,
                List<String> blockedDdds,
                List<String> blacklist,
                List<String> whitelist
        ) {
            this.enabled = enabled;
            this.blockPrivate = blockPrivate;
            this.blockPrefixesEnabled = blockPrefixesEnabled;
            this.prefixes = prefixes == null ? Collections.emptyList() : prefixes;
            this.blockedDdds = blockedDdds == null ? Collections.emptyList() : blockedDdds;
            this.blacklist = blacklist == null ? Collections.emptyList() : blacklist;
            this.whitelist = whitelist == null ? Collections.emptyList() : whitelist;
        }
    }

    public static class Result {
        public final boolean shouldBlock;
        public final String reason;

        public Result(boolean shouldBlock, String reason) {
            this.shouldBlock = shouldBlock;
            this.reason = reason;
        }
    }

    public static Result evaluate(Rules rules, String rawNumber, boolean presentationPrivate) {
        if (!rules.enabled) {
            return new Result(false, "Proteção desativada");
        }

        String digits = digitsOnly(rawNumber);
        boolean isPrivate = digits.isEmpty() || presentationPrivate;

        if (isPrivate) {
            if (rules.blockPrivate) {
                return new Result(true, "Número privado ou oculto");
            }
            return new Result(false, "Número privado permitido pelas regras");
        }

        String national = toNationalBrDigits(digits);

        // 1. Whitelist always wins
        if (matchesList(digits, national, rules.whitelist)) {
            return new Result(false, "Permitido pela Lista Branca");
        }

        // 2. Blacklist
        if (matchesList(digits, national, rules.blacklist)) {
            return new Result(true, "Está na Lista Negra");
        }

        // 3. Blocked prefixes (e.g. 0303, call-center ranges)
        if (rules.blockPrefixesEnabled) {
            for (String prefix : rules.prefixes) {
                if (prefix == null || prefix.isEmpty()) continue;
                if (digits.startsWith(prefix) || national.startsWith(prefix)) {
                    return new Result(true, "Prefixo bloqueado (" + prefix + ")");
                }
                // Handle numbers like +55 0303...
                if (digits.startsWith("55") && digits.substring(2).startsWith(prefix)) {
                    return new Result(true, "Prefixo bloqueado (" + prefix + ")");
                }
            }
        }

        // 4. Blocked DDDs (Brazilian 2-digit area codes)
        if (!rules.blockedDdds.isEmpty()) {
            String ddd = extractBrDdd(national);
            if (ddd != null && rules.blockedDdds.contains(ddd)) {
                return new Result(true, "DDD bloqueado (" + ddd + ")");
            }
        }

        return new Result(false, "Nenhuma regra de bloqueio acionada");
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

    private static boolean matchesList(String rawDigits, String national, List<String> entries) {
        for (String entry : entries) {
            if (entry == null || entry.isEmpty()) continue;
            String entryDigits = digitsOnly(entry);
            if (entryDigits.isEmpty()) continue;
            String entryNational = toNationalBrDigits(entryDigits);
            if (rawDigits.equals(entryDigits) || national.equals(entryNational)) {
                return true;
            }
            // Suffix match for numbers stored with/without DDD or country code (minimum 8 digits)
            if (entryNational.length() >= 8 && national.endsWith(entryNational)) {
                return true;
            }
            if (national.length() >= 8 && entryNational.endsWith(national)) {
                return true;
            }
        }
        return false;
    }
}

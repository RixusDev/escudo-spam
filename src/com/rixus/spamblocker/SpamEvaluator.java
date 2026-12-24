package com.rixus.spamblocker;

import android.content.Context;
import android.telecom.TelecomManager;

public class SpamEvaluator {

    public static class Result {
        public final boolean shouldBlock;
        public final String reason;

        public Result(boolean shouldBlock, String reason) {
            this.shouldBlock = shouldBlock;
            this.reason = reason;
        }
    }

    public static Result evaluate(Context context, String rawNumber, int presentation) {
        SpamPrefs prefs = new SpamPrefs(context);

        SpamRulesEngine.Rules rules = new SpamRulesEngine.Rules(
                prefs.isEnabled(),
                prefs.isBlockPrivate(),
                prefs.isBlockPrefixesEnabled(),
                prefs.getPrefixes(),
                prefs.getBlockedDdds(),
                prefs.getBlacklist(),
                prefs.getWhitelist()
        );

        boolean presentationPrivate = presentation == TelecomManager.PRESENTATION_RESTRICTED
                || presentation == TelecomManager.PRESENTATION_UNKNOWN;

        SpamRulesEngine.Result result = SpamRulesEngine.evaluate(rules, rawNumber, presentationPrivate);
        return new Result(result.shouldBlock, result.reason);
    }

    public static String toNationalBrDigits(String digits) {
        return SpamRulesEngine.toNationalBrDigits(digits);
    }

    public static String extractBrDdd(String national) {
        return SpamRulesEngine.extractBrDdd(national);
    }
}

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
        return evaluate(context, rawNumber, presentation, false);
    }

    public static Result evaluate(Context context, String rawNumber, int presentation, boolean isRepeatCaller) {
        Context localized = SpamPrefs.wrapLocaleContext(context);
        SpamPrefs prefs = new SpamPrefs(localized);

        SpamRulesEngine.Rules rules = new SpamRulesEngine.Rules(
                prefs.isEnabled(),
                prefs.isBlockPrivate(),
                prefs.isBlockPrefixesEnabled(),
                prefs.getPrefixes(),
                prefs.getBlockedDdds(),
                prefs.getBlacklist(),
                prefs.getWhitelist(),
                prefs.isBlockNonContacts(),
                prefs.isAllowRepeatCaller(),
                prefs.isScheduleEnabled()
        );

        boolean presentationPrivate = presentation == TelecomManager.PRESENTATION_RESTRICTED
                || presentation == TelecomManager.PRESENTATION_UNKNOWN;
        boolean inSchedule = prefs.isNowInScheduleWindow();
        boolean isPaused = prefs.isTemporarilyPaused();

        SpamRulesEngine.Result result = SpamRulesEngine.evaluate(
                rules, rawNumber, presentationPrivate, isRepeatCaller, inSchedule, isPaused);
        return new Result(result.shouldBlock, formatReason(localized, result));
    }

    private static String formatReason(Context context, SpamRulesEngine.Result result) {
        switch (result.reasonCode) {
            case DISABLED:
                return context.getString(R.string.reason_disabled);
            case PAUSED:
                return context.getString(R.string.reason_paused);
            case PRIVATE_BLOCKED:
                return context.getString(R.string.reason_private_blocked);
            case PRIVATE_ALLOWED:
                return context.getString(R.string.reason_private_allowed);
            case WHITELIST:
                return context.getString(R.string.reason_whitelist);
            case BLACKLIST:
                return context.getString(R.string.reason_blacklist);
            case PREFIX:
                return context.getString(R.string.reason_prefix, result.detail);
            case DDD:
                return context.getString(R.string.reason_ddd, result.detail);
            case SCHEDULE_ALLOWED:
                return context.getString(R.string.reason_schedule_allowed);
            case REPEAT_CALLER_ALLOWED:
                return context.getString(R.string.reason_repeat_caller_allowed);
            case NON_CONTACT_BLOCKED:
                return context.getString(R.string.reason_non_contact_blocked);
            case NONE:
            default:
                return context.getString(R.string.reason_none);
        }
    }

    public static String toNationalBrDigits(String digits) {
        return SpamRulesEngine.toNationalBrDigits(digits);
    }

    public static String extractBrDdd(String national) {
        return SpamRulesEngine.extractBrDdd(national);
    }
}

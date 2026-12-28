package com.rixus.spamblocker;

import android.net.Uri;
import android.telecom.Call;
import android.telecom.CallScreeningService;

public class SpamCallScreeningService extends CallScreeningService {

    @Override
    public void onScreenCall(Call.Details callDetails) {
        if (callDetails == null || callDetails.getCallDirection() != Call.Details.DIRECTION_INCOMING) {
            respondAllow(callDetails);
            return;
        }

        Uri handle = callDetails.getHandle();
        String rawNumber = (handle != null) ? handle.getSchemeSpecificPart() : "";
        int presentation = callDetails.getHandlePresentation();

        SpamPrefs prefs = new SpamPrefs(this);
        boolean isRepeatCaller = false;
        if (prefs.isBlockNonContacts() && prefs.isAllowRepeatCaller()) {
            isRepeatCaller = prefs.checkAndRecordRepeatCaller(rawNumber);
        }

        SpamEvaluator.Result result = SpamEvaluator.evaluate(this, rawNumber, presentation, isRepeatCaller);

        if (result.shouldBlock) {
            prefs.incrementBlockedCounters();
            prefs.recordLastScreened(true);
            prefs.addBlockedRecord(rawNumber, result.reason);
            CallResponse.Builder builder = new CallResponse.Builder();
            if (prefs.isSilenceOnly()) {
                builder.setDisallowCall(false)
                        .setRejectCall(false)
                        .setSilenceCall(true);
            } else {
                builder.setDisallowCall(true)
                        .setRejectCall(true)
                        .setSkipNotification(prefs.isSkipNotification())
                        .setSkipCallLog(prefs.isSkipCallLog());
            }
            respondToCall(callDetails, builder.build());
        } else {
            prefs.recordLastScreened(false);
            respondAllow(callDetails);
        }
    }

    private void respondAllow(Call.Details callDetails) {
        if (callDetails == null) return;
        CallResponse response = new CallResponse.Builder()
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build();
        respondToCall(callDetails, response);
    }
}

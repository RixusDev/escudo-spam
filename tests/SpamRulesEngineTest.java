package com.rixus.spamblocker;

import java.util.Arrays;
import java.util.Collections;

public class SpamRulesEngineTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + name);
        }
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + name + " | expected=" + expected + " actual=" + actual);
        }
    }

    public static void main(String[] args) {
        // 1. Normalization
        assertEquals("strip +55 mobile", "11999998888",
                SpamRulesEngine.toNationalBrDigits("5511999998888"));
        assertEquals("strip +55 landline", "1140001234",
                SpamRulesEngine.toNationalBrDigits("551140001234"));
        assertEquals("strip 015 carrier + mobile", "11999998888",
                SpamRulesEngine.toNationalBrDigits("01511999998888"));
        assertEquals("strip 021 carrier + landline", "3140001234",
                SpamRulesEngine.toNationalBrDigits("0213140001234"));
        assertEquals("strip single leading 0 + DDD", "11999998888",
                SpamRulesEngine.toNationalBrDigits("011999998888"));
        assertEquals("preserve 0303 leading zero", "03031234567",
                SpamRulesEngine.toNationalBrDigits("03031234567"));
        assertEquals("preserve 0800 leading zero", "08007771234",
                SpamRulesEngine.toNationalBrDigits("08007771234"));

        // 2. DDD extraction
        assertEquals("extract DDD mobile", "11", SpamRulesEngine.extractBrDdd("11999998888"));
        assertEquals("extract DDD landline", "31", SpamRulesEngine.extractBrDdd("3140001234"));
        assertEquals("no DDD for 0303", null, SpamRulesEngine.extractBrDdd("03031234567"));

        // 3. Master switch disabled
        SpamRulesEngine.Rules disabledRules = new SpamRulesEngine.Rules(
                false, true, true,
                Collections.singletonList("0303"),
                Collections.singletonList("31"),
                Collections.singletonList("11900001234"),
                Collections.emptyList()
        );
        assertTrue("disabled allows blacklisted",
                !SpamRulesEngine.evaluate(disabledRules, "11900001234", false).shouldBlock);

        // 4. Private / hidden callers
        SpamRulesEngine.Rules blockPrivateRules = new SpamRulesEngine.Rules(
                true, true, true,
                Collections.singletonList("0303"),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
        assertTrue("private empty number blocked",
                SpamRulesEngine.evaluate(blockPrivateRules, "", false).shouldBlock);
        assertTrue("private restricted presentation blocked",
                SpamRulesEngine.evaluate(blockPrivateRules, "11999998888", true).shouldBlock);

        SpamRulesEngine.Rules allowPrivateRules = new SpamRulesEngine.Rules(
                true, false, true,
                Collections.singletonList("0303"),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
        assertTrue("private allowed when toggle is off",
                !SpamRulesEngine.evaluate(allowPrivateRules, "", true).shouldBlock);

        // 5. Prefix blocking (0303 + call-center range)
        SpamRulesEngine.Rules prefixRules = new SpamRulesEngine.Rules(
                true, false, true,
                Arrays.asList("0303", "114000"),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
        assertTrue("0303 blocked",
                SpamRulesEngine.evaluate(prefixRules, "03031234567", false).shouldBlock);
        assertEquals("0303 reasonCode", SpamRulesEngine.ReasonCode.PREFIX,
                SpamRulesEngine.evaluate(prefixRules, "03031234567", false).reasonCode);
        assertEquals("0303 detail", "0303",
                SpamRulesEngine.evaluate(prefixRules, "03031234567", false).detail);
        assertTrue("+55 0303 blocked",
                SpamRulesEngine.evaluate(prefixRules, "+5503031234567", false).shouldBlock);
        assertTrue("+551140001234 blocked by range",
                SpamRulesEngine.evaluate(prefixRules, "+551140001234", false).shouldBlock);
        assertTrue("0151140009999 blocked by range",
                SpamRulesEngine.evaluate(prefixRules, "0151140009999", false).shouldBlock);
        assertTrue("legitimate mobile allowed",
                !SpamRulesEngine.evaluate(prefixRules, "+5511999991234", false).shouldBlock);

        // 6. Whitelist beats Blacklist, Prefix, and DDD
        SpamRulesEngine.Rules priorityRules = new SpamRulesEngine.Rules(
                true, false, true,
                Arrays.asList("0303", "114000"),
                Collections.singletonList("31"),
                Arrays.asList("1140001234", "31988887777"),
                Arrays.asList("1140001234", "988887777")
        );
        assertTrue("whitelist beats blacklist and prefix",
                !SpamRulesEngine.evaluate(priorityRules, "+551140001234", false).shouldBlock);
        assertTrue("whitelist suffix beats blacklist and DDD",
                !SpamRulesEngine.evaluate(priorityRules, "+5531988887777", false).shouldBlock);
        assertTrue("other number in blocked DDD is blocked",
                SpamRulesEngine.evaluate(priorityRules, "+5531977776666", false).shouldBlock);
        assertTrue("carrier-prefixed number in blocked DDD is blocked",
                SpamRulesEngine.evaluate(priorityRules, "0153133334444", false).shouldBlock);

        // 7. Blacklist matching
        SpamRulesEngine.Rules blacklistRules = new SpamRulesEngine.Rules(
                true, false, false,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.singletonList("11900001234"),
                Collections.emptyList()
        );
        assertTrue("blacklist matches with +55",
                SpamRulesEngine.evaluate(blacklistRules, "+55 (11) 90000-1234", false).shouldBlock);
        assertTrue("blacklist matches with carrier code",
                SpamRulesEngine.evaluate(blacklistRules, "01511900001234", false).shouldBlock);
        assertTrue("non-blacklisted number allowed",
                !SpamRulesEngine.evaluate(blacklistRules, "+5511911112222", false).shouldBlock);

        // 8. International numbers (US/CA NANP + UK + Portugal)
        assertEquals("extract NANP +1 area code", "415",
                SpamRulesEngine.extractNanpAreaCode("14155551234"));
        assertEquals("extract NANP 10-digit area code", "800",
                SpamRulesEngine.extractNanpAreaCode("8005551234"));
        assertEquals("BR mobile not treated as NANP", null,
                SpamRulesEngine.extractNanpAreaCode("5511988887777"));

        SpamRulesEngine.Rules intlRules = new SpamRulesEngine.Rules(
                true, false, true,
                Arrays.asList("800", "44"),
                Collections.singletonList("415"),
                Collections.singletonList("+351211234567"),
                Collections.singletonList("+14155559999")
        );
        assertTrue("US +1-415 blocked by 3-digit area code",
                SpamRulesEngine.evaluate(intlRules, "+1 (415) 555-1234", false).shouldBlock);
        assertEquals("US +1-415 reasonCode", SpamRulesEngine.ReasonCode.DDD,
                SpamRulesEngine.evaluate(intlRules, "+1 (415) 555-1234", false).reasonCode);
        assertTrue("US whitelist overrides 3-digit area code",
                !SpamRulesEngine.evaluate(intlRules, "+14155559999", false).shouldBlock);
        assertTrue("US +1-800 blocked by prefix 800",
                SpamRulesEngine.evaluate(intlRules, "+18005551234", false).shouldBlock);
        assertTrue("UK +44 blocked by country prefix",
                SpamRulesEngine.evaluate(intlRules, "+44 20 7946 0958", false).shouldBlock);
        assertTrue("Portugal blacklist matched without country code",
                SpamRulesEngine.evaluate(intlRules, "211234567", false).shouldBlock);
        assertTrue("unrelated US number allowed",
                !SpamRulesEngine.evaluate(intlRules, "+12125551234", false).shouldBlock);

        // 9. Block all non-contacts + repeat caller exception (0-permission mode)
        SpamRulesEngine.Rules nonContactRules = new SpamRulesEngine.Rules(
                true, false, false,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.singletonList("11900001234"),
                Collections.singletonList("11988887777"),
                true,
                true
        );
        assertTrue("unknown caller blocked on 1st attempt",
                SpamRulesEngine.evaluate(nonContactRules, "+5511977776666", false, false).shouldBlock);
        assertEquals("non-contact reasonCode", SpamRulesEngine.ReasonCode.NON_CONTACT_BLOCKED,
                SpamRulesEngine.evaluate(nonContactRules, "+5511977776666", false, false).reasonCode);
        assertTrue("repeat caller allowed on 2nd attempt within 3 min",
                !SpamRulesEngine.evaluate(nonContactRules, "+5511977776666", false, true).shouldBlock);
        assertEquals("repeat caller reasonCode", SpamRulesEngine.ReasonCode.REPEAT_CALLER_ALLOWED,
                SpamRulesEngine.evaluate(nonContactRules, "+5511977776666", false, true).reasonCode);
        assertTrue("whitelist beats non-contact blocking",
                !SpamRulesEngine.evaluate(nonContactRules, "+5511988887777", false, false).shouldBlock);
        assertTrue("blacklist STILL blocks even on repeat attempt",
                SpamRulesEngine.evaluate(nonContactRules, "+5511900001234", false, true).shouldBlock);

        SpamRulesEngine.Rules strictNonContactRules = new SpamRulesEngine.Rules(
                true, false, false,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                true,
                false
        );
        assertTrue("strict non-contact blocks even repeat caller when toggle is off",
                SpamRulesEngine.evaluate(strictNonContactRules, "+5511977776666", false, true).shouldBlock);
        assertTrue("non-contact mode also blocks private/hidden callers",
                SpamRulesEngine.evaluate(strictNonContactRules, "", true, false).shouldBlock);
        assertEquals("non-contact private reasonCode", SpamRulesEngine.ReasonCode.NON_CONTACT_BLOCKED,
                SpamRulesEngine.evaluate(strictNonContactRules, "", true, false).reasonCode);

        // 10. Work hours schedule exception
        assertEquals("parse 08:00", 480, SpamRulesEngine.parseMinutesOfDay("08:00"));
        assertEquals("parse 18:30", 1110, SpamRulesEngine.parseMinutesOfDay("18:30"));
        assertEquals("parse invalid", -1, SpamRulesEngine.parseMinutesOfDay("25:00"));
        assertTrue("09:00 inside 08:00-18:00",
                SpamRulesEngine.isWithinScheduleWindow(540, 480, 1080));
        assertTrue("20:00 outside 08:00-18:00",
                !SpamRulesEngine.isWithinScheduleWindow(1200, 480, 1080));
        assertTrue("23:00 inside overnight 22:00-06:00",
                SpamRulesEngine.isWithinScheduleWindow(23 * 60, 22 * 60, 6 * 60));
        assertTrue("02:00 inside overnight 22:00-06:00",
                SpamRulesEngine.isWithinScheduleWindow(2 * 60, 22 * 60, 6 * 60));
        assertTrue("12:00 outside overnight 22:00-06:00",
                !SpamRulesEngine.isWithinScheduleWindow(12 * 60, 22 * 60, 6 * 60));

        SpamRulesEngine.Rules scheduleRules = new SpamRulesEngine.Rules(
                true, false, false,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.singletonList("11900001234"),
                Collections.emptyList(),
                true,
                false,
                true
        );
        assertTrue("unknown allowed during work hours",
                !SpamRulesEngine.evaluate(scheduleRules, "+5511977776666", false, false, true).shouldBlock);
        assertEquals("work hours reasonCode", SpamRulesEngine.ReasonCode.SCHEDULE_ALLOWED,
                SpamRulesEngine.evaluate(scheduleRules, "+5511977776666", false, false, true).reasonCode);
        assertTrue("unknown blocked outside work hours",
                SpamRulesEngine.evaluate(scheduleRules, "+5511977776666", false, false, false).shouldBlock);
        assertTrue("blacklist STILL blocks during work hours",
                SpamRulesEngine.evaluate(scheduleRules, "+5511900001234", false, false, true).shouldBlock);

        // 11. v1.6: Temporary pause
        assertTrue("paused allows blacklisted number",
                !SpamRulesEngine.evaluate(scheduleRules, "+5511900001234", false, false, false, true).shouldBlock);
        assertEquals("paused reasonCode", SpamRulesEngine.ReasonCode.PAUSED,
                SpamRulesEngine.evaluate(scheduleRules, "+5511900001234", false, false, false, true).reasonCode);

        // 12. v1.6: Weekdays schedule bitmask (Mon-Fri = 62)
        int monFri = SpamRulesEngine.DEFAULT_WORKDAYS_MASK;
        assertTrue("Monday 09:00 active in Mon-Fri",
                SpamRulesEngine.isWithinSchedule(2, 540, 480, 1080, monFri));
        assertTrue("Sunday 09:00 NOT active in Mon-Fri",
                !SpamRulesEngine.isWithinSchedule(1, 540, 480, 1080, monFri));
        assertTrue("Saturday 09:00 NOT active in Mon-Fri",
                !SpamRulesEngine.isWithinSchedule(7, 540, 480, 1080, monFri));

        // 13. v1.6: Wildcards (*) in prefixes and lists
        assertTrue("wildcard 11999* matches 11999123456",
                SpamRulesEngine.matchesWildcard("11999123456", "11999*"));
        assertTrue("wildcard *4004* matches 1140049999",
                SpamRulesEngine.matchesWildcard("1140049999", "*4004*"));
        assertTrue("wildcard *4004* does not match 11988887777",
                !SpamRulesEngine.matchesWildcard("11988887777", "*4004*"));
        assertEquals("patternSanitize keeps digits and *", "11999*",
                SpamRulesEngine.patternSanitize("+11 999**"));
        assertEquals("patternSanitize rejects star-only", "",
                SpamRulesEngine.patternSanitize("***"));

        SpamRulesEngine.Rules wildcardRules = new SpamRulesEngine.Rules(
                true, false, true,
                Collections.singletonList("*4004*"),
                Collections.emptyList(),
                Collections.singletonList("11999*"),
                Collections.singletonList("11999000000")
        );
        assertTrue("wildcard prefix blocks +551140041234",
                SpamRulesEngine.evaluate(wildcardRules, "+551140041234", false).shouldBlock);
        assertTrue("wildcard blacklist blocks 11999888777",
                SpamRulesEngine.evaluate(wildcardRules, "11999888777", false).shouldBlock);
        assertTrue("exact whitelist beats wildcard blacklist",
                !SpamRulesEngine.evaluate(wildcardRules, "11999000000", false).shouldBlock);

        // 14. v1.6: SemVer comparison
        assertTrue("v1.6 > v1.5", SpamRulesEngine.compareVersions("v1.6", "1.5") > 0);
        assertTrue("v1.10 > v1.9", SpamRulesEngine.compareVersions("v1.10", "v1.9") > 0);
        assertTrue("v1.5 == 1.5.0", SpamRulesEngine.compareVersions("v1.5", "1.5.0") == 0);
        assertTrue("v1.4.1 < v1.5", SpamRulesEngine.compareVersions("v1.4.1", "v1.5") < 0);

        System.out.println("SpamRulesEngineTest: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}

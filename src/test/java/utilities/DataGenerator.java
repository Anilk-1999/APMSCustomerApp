package utilities;

import java.util.Random;

/**
 * Centralised random test-data factory.
 * Replaces TestRandomDataGenerator + RandomElements (merged here).
 */
public class DataGenerator {

    private static final Random RNG = new Random();

    // ── Activities ────────────────────────────────────────────────────────────

    public static String randomActivityName()      { return "Activity_"  + uniqueSuffix(); }
    public static String randomActivityGroupName() { return "ActGroup_"  + uniqueSuffix(); }

    // ── Holidays ──────────────────────────────────────────────────────────────

    public static String randomHolidayName() { return "Holiday_" + fourDigit(); }

    // ── Operator Teams ────────────────────────────────────────────────────────

    public static String randomOperatorTeamName()        { return "OpTeam_" + fourDigit(); }
    public static String randomOperatorTeamCode()        { return "TC" + Long.toString(System.currentTimeMillis(), 36).toUpperCase(); }
    public static String randomOperatorTeamDescription() { return "Team description " + fourDigit(); }

    // ── Machines / Machine Groups ─────────────────────────────────────────────

    public static String randomMachineName()       { return "Machine_"   + fourDigit(); }
    public static String randomMachineCode()       { return "MCH"        + fourDigit(); }
    public static String randomMachineGroupName()  { return "MchGrp_"   + uniqueSuffix(); }
    public static String randomHealthMachineName() { return "HealthMc_" + uniqueSuffix(); }

    // ── Health Parameters ─────────────────────────────────────────────────────

    public static String randomHealthName()        { return "Health_"   + uniqueSuffix(); }

    // ── Products / Product Groups ─────────────────────────────────────────────

    public static String randomProductGroupName()  { return "PG_"  + uniqueSuffix(); }
    public static String randomProductGroupCode()  { return "PGC" + uniqueSuffix(); }
    public static String randomProductGroupDescription() { return "PG description " + uniqueSuffix(); }
    public static String randomProductName()       { return "Product_"  + fourDigit(); }
    public static String randomProductCode()       { return "PRD"       + fourDigit(); }
    public static String randomProductSetupName()  { return "PSType_"   + fourDigit(); }

    // ── Raw Materials / Scraps ────────────────────────────────────────────────

    public static String randomRawMaterialName()   { return "RawMat_"   + fourDigit(); }
    public static String randomScrapName()         { return "Scrap_"    + fourDigit(); }
    public static String randomShiftName()         { return "Shift_"    + fourDigit(); }

    // ── Spares ───────────────────────────────────────────────────────────────

    public static String randomSpareName()         { return "Spare_"    + uniqueSuffix(); }
    public static String randomSpareCode()         { return "SPR"       + uniqueSuffix(); }
    public static String randomSpareDescription()  { return "Spare description " + uniqueSuffix(); }

    // ── Reasons / Reason Groups ───────────────────────────────────────────────

    public static String randomReasonName()        { return "Reason_"   + fourDigit(); }
    public static String randomReasonGroupName()   { return "RsnGrp_"  + fourDigit(); }

    // ── Users / Operators ─────────────────────────────────────────────────────

    public static String randomUserName()          { return "User_"     + uniqueSuffix(); }

    // ── Picker dates ──────────────────────────────────────────────────────────
    //
    // Both dates are derived from TODAY rather than written into the steps, and both are chosen
    // to cost the date picker as little work as possible:
    //
    //   * the MONTH is always the current month, so the picker — which opens on today's month —
    //     needs ZERO arrow taps. Walking the month arrows was the expensive part: up to 11 taps
    //     per date, and the loop that did it used to take 55-138 s for a single date;
    //   * the YEAR is as near the present as the app's rule allows. A hard-coded 1990 was ~36
    //     rows away in the year list; these are 20 and 1.
    //
    // The app requires DOJ year >= DOB year + 18. These give a 19-year gap, one clear of the
    // boundary so a build that compares whole dates rather than years still accepts them.

    // DOJ costs the picker NOTHING: the current year is the one the picker already shows, and
    // selectDateInPicker skips the whole year block when the header already carries the target
    // year; the current month means the month-arrow loop exits on its first check. Day 1 of the
    // current month is never in the future, so only the day tap and OK are left.
    // DOB cannot escape a year scroll — the app requires DOJ year >= DOB year + 18 — but 19 rows
    // is reachable, where the old hard-coded 1990 was ~36 rows away, past the 5-scroll cap, and
    // so failed outright after three 40-second attempts.
    private static final int DOB_YEARS_AGO = 19;
    private static final int DOJ_YEARS_AGO = 0;

    private static final String[] MONTHS = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    /** {month, year, day} for Date of Birth — 19 years back, so DOJ clears the 18-year rule. */
    public static String[] dobForPicker() { return pickerDate(DOB_YEARS_AGO); }

    /** {month, year, day} for Date of Joining — the current month, which the picker already shows. */
    public static String[] dojForPicker() { return pickerDate(DOJ_YEARS_AGO); }

    private static String[] pickerDate(int yearsAgo) {
        java.time.LocalDate today = java.time.LocalDate.now();
        return new String[] {
            MONTHS[today.getMonthValue() - 1],
            String.valueOf(today.getYear() - yearsAgo),
            "1"                       // valid in every month, and never later than today
        };
    }
    // uniqueSuffix (time-based) — the 4-digit pool saturates as the backend accumulates records
    // (proven with user emails: duplicates then fail creation randomly)
    public static String randomOperatorName()      { return "Oper_"     + uniqueSuffix(); }
    public static String randomOperatorCode()      { return "OPR"       + uniqueSuffix(); }
    public static String randomEmpCode()           { return "EMP"       + fourDigit(); }
    // Email must be GLOBALLY UNIQUE: the backend rejects duplicates, and the 4-digit pool
    // (9,000 values) saturated after ~1,000 created users — creations then failed randomly
    // with "still on Add New User screen". Timestamp + 2 random digits can never collide
    // with past runs.
    //
    // The DOMAIN is not free either, and the allow-list is PER UNIT: the app accepts that unit's
    // own domain plus apms.ai, and answers anything else with "Email must belong to one of these
    // domains: ...". Unit-5 allows gmail.com and apms.ai; another unit allows a different pair.
    // apms.ai is the one domain every unit accepts, so it is the default; override with
    // -DtestEmailDomain when a unit's own domain is wanted instead.
    private static final String EMAIL_DOMAIN = System.getProperty("testEmailDomain", "apms.ai");

    public static String randomEmail()             { return "user" + System.currentTimeMillis() + RNG.nextInt(90) + "@" + EMAIL_DOMAIN; }
    public static String randomPhone()             { return "9"         + nineDigit(); }
    public static String randomPinCode()           { return String.valueOf(100000 + RNG.nextInt(899999)); }
    public static String randomAddress()           { return "BTM Layout " + (1 + RNG.nextInt(9)) + " Stage"; }

    public static String randomBloodGroup() {
        String[] groups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        return groups[RNG.nextInt(groups.length)];
    }

    // ── Stock ─────────────────────────────────────────────────────────────────

    /** Returns a value like "12345.67" — valid for Current Stock field (max 6 digits, 2 decimals). */
    public static String randomStockValue() {
        int wholePart    = RNG.nextInt(999999);          // 0 – 999999
        int decimalPart  = RNG.nextInt(100);             // 00 – 99
        return String.format("%d.%02d", wholePart, decimalPart);
    }

    // ── Descriptions ─────────────────────────────────────────────────────────

    public static String randomDescription() { return "Desc_" + fourDigit(); }

    // ── Internals ─────────────────────────────────────────────────────────────

    private static String fourDigit()   { return String.format("%04d", RNG.nextInt(9999)); }
    private static String nineDigit()   { return String.format("%09d", RNG.nextInt(999999999)); }
    // Combines last 4 digits of timestamp with 2 random digits — ~1M combinations, collision-safe across flows
    private static String uniqueSuffix() { return String.format("%04d%02d", System.currentTimeMillis() % 10000, RNG.nextInt(100)); }
}

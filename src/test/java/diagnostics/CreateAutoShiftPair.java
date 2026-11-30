package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.shifts.ShiftCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fixture tool (not a test) — creates the two shifts every Machine scenario needs on a new tenant:
 *
 *     AUTO Day    00:00:00 - 11:59:59
 *     AUTO Night  12:00:00 - 23:59:59
 *
 * A machine is only saved with shifts that cover exactly 1440 minutes without overlapping, and
 * MachineCreatePage.selectShiftsByPrefix looks for this pair by its "AUTO" prefix. Without it every
 * creation falls back to walking the tenant's shifts, which found none on the 1.0.22 stage tenant.
 *
 * Creates only what is missing, so running it twice adds nothing. Each time is checked on the form
 * before Submit (hour and minute exact) and each shift is found by search afterwards.
 *
 *   mvn test -Dtest=CreateAutoShiftPair -Dudid=emulator-5554 -DdevicePin=1234
 */
public class CreateAutoShiftPair {

    private static final String DAY = "AUTO Day";
    private static final String NIGHT = "AUTO Night";

    /**
     * The Start/End picker's wheels are found by their column labels ("Hour", "Minute", "Second"),
     * not by the break picker's timeRangePicker_* ids, so ShiftCreatePage.setPickerTo cannot drive
     * them. This moves each labelled wheel with the page's own wheelValue / dragWheelColumn.
     */
    private static class Shifts extends ShiftCreatePage {
        private static final int ROW_PX = 52;          // one wheel row, as ShiftCreatePage measures it
        private static final int MAX_ROWS_PER_DRAG = 6; // a longer drag flings past the target

        Shifts(AndroidDriver driver) { super(driver); }

        void setOpenPickerTo(long secondsOfDay) {
            setWheelTo("Hour", (int) (secondsOfDay / 3600));
            setWheelTo("Minute", (int) ((secondsOfDay % 3600) / 60));
            if (wheelValue("Second") != null) setWheelTo("Second", (int) (secondsOfDay % 60));
        }

        /** Drags toward the target and re-reads after every drag; dragging down shows smaller values. */
        void setWheelTo(String label, int target) {
            java.util.List<Integer> trail = new java.util.ArrayList<>();
            for (int attempt = 0; attempt < 25; attempt++) {
                Integer current = wheelValue(label);
                trail.add(current);
                if (current == null) throw new AssertionError("The time picker shows no " + label + " wheel");
                if (current == target) return;
                int rows = current - target;
                if (Math.abs(rows) == 1) {
                    // A one-row drag is often swallowed, and the break picker's "overshoot by two"
                    // bounced 12 <-> 10 around 11 here (a 3-row drag moved 2). A row and a half moves one.
                    dragWheelColumn(label, rows * ROW_PX * 3 / 2);
                    continue;
                }
                rows = Math.max(-MAX_ROWS_PER_DRAG, Math.min(MAX_ROWS_PER_DRAG, rows));
                dragWheelColumn(label, rows * ROW_PX);
            }
            throw new AssertionError("The " + label + " wheel did not reach " + target + "; it read " + trail);
        }
    }

    @Test
    public void createPair() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Shifts");

            Shifts shifts = new Shifts(driver);
            createIfMissing(shifts, DAY, 0, 11 * 3600 + 59 * 60 + 59);
            createIfMissing(shifts, NIGHT, 12 * 3600, 23 * 3600 + 59 * 60 + 59);
            for (String name : new String[] {DAY, NIGHT}) {
                shifts.searchRecord(name);
                if (shifts.rowsNamed(name) < 1) {
                    throw new AssertionError("'" + name + "' is not listed after creating it");
                }
                System.out.println("[AUTO] '" + name + "' is listed");
                shifts.exitSearch();
            }
        } finally {
            base.quitDriver();
        }
    }

    private void createIfMissing(Shifts shifts, String name, long start, long end) {
        shifts.searchRecord(name);
        int existing = shifts.rowsNamed(name);
        shifts.exitSearch();
        if (existing > 0) {
            System.out.println("[AUTO] '" + name + "' already exists (" + existing + ") - not creating it again");
            return;
        }
        shifts.clickAddButton();
        if (!shifts.isAddPopupDisplayed()) throw new AssertionError("Add New Shift did not open");
        shifts.enterShiftName(name);

        shifts.openShiftStartPicker();
        if (!shifts.isStartTimePickerDisplayed()) throw new AssertionError("Start Time picker did not open");
        shifts.setOpenPickerTo(start);
        shifts.clickTimePickerSave();
        requireTime("Shift Start", shifts.getSettledShiftStartValue(), start);

        shifts.openShiftEndPicker();
        if (!shifts.isEndTimePickerDisplayed()) throw new AssertionError("End Time picker did not open");
        shifts.setOpenPickerTo(end);
        shifts.clickTimePickerSave();
        requireTime("Shift End", shifts.getSettledShiftEndValue(), end);

        shifts.clickSubmitButton();
        if (!shifts.waitForCreateSuccess(30)) {
            throw new AssertionError("'" + name + "' was not saved. On screen: " + shifts.visibleMessages());
        }
        System.out.println("[AUTO] created '" + name + "'");
    }

    /** Hour and minute must be exact (the machine form counts minutes); a second off is only reported. */
    private void requireTime(String field, String shown, long wanted) {
        Matcher m = Pattern.compile("(\\d{1,2}):(\\d{2}):(\\d{2})").matcher(shown == null ? "" : shown);
        if (!m.matches()) throw new AssertionError(field + " shows '" + shown + "', not a time");
        long hours = Long.parseLong(m.group(1)), minutes = Long.parseLong(m.group(2)), seconds = Long.parseLong(m.group(3));
        if (hours != wanted / 3600 || minutes != (wanted % 3600) / 60) {
            throw new AssertionError(field + " shows " + shown + " but should read "
                    + String.format("%02d:%02d:%02d", wanted / 3600, (wanted % 3600) / 60, wanted % 60));
        }
        if (seconds != wanted % 60) {
            System.out.println("[AUTO] " + field + " seconds landed on " + seconds + " (wanted " + wanted % 60 + ")");
        }
        System.out.println("[AUTO] " + field + " = " + shown);
    }

    private void login(AndroidDriver driver) throws Exception {
        String feature = new String(Files.readAllBytes(Paths.get(
                "src/test/resources/features/CustomerLogin/01_Login.feature")), "UTF-8");
        Matcher email = Pattern.compile("the user enters email \"([^\"]+)\"").matcher(feature);
        Matcher password = Pattern.compile("the user enters password \"([^\"]+)\"").matcher(feature);
        if (!email.find() || !password.find()) throw new AssertionError("No login in 01_Login.feature");
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail(email.group(1));
        login.enterPassword(password.group(1));
        login.clickLogin();
        if (!login.isLoginSuccessful()) throw new AssertionError("Login failed");
    }
}

package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.users.UserCreatePage;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Captures the resource-ids of the Add New Machine screen for the PRODUCTION license type.
 *
 * The form is one long scrolling screen and Flutter only publishes the semantics of what is on
 * screen, so it is walked top to bottom and everything seen is merged into one ordered table.
 * A second walk runs after every switch has been turned ON, which is the only way the dependent
 * controls (Downtime, the target percentages, the timers, Raw Material Load Alert) appear at all.
 *
 *   mvn test -Dtest=InspectMachineIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectMachineIds {

    private static final Path OUT = Paths.get("target", "ids");
    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final By ANY_LABEL = AppiumBy.xpath("//*[string-length(@content-desc)>0]");
    private static final By SWITCHES = AppiumBy.className("android.widget.Switch");

    /** id -> one printable line, kept in the order the ids were first seen. */
    private final Map<String, String> seen = new LinkedHashMap<>();
    private final Map<String, String> labels = new LinkedHashMap<>();

    @Test
    public void dumpProductionForm() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            openConfigurationsMachines(driver, nav);
            dump(driver, "machine-01-list");
            collect(driver);

            openAddScreen(driver);
            dump(driver, "machine-02-add-top");
            collect(driver);

            selectProductionLicense(driver);
            System.out.println("[MC] Production license selected");

            System.out.println("[MC] ---- pass 1: walking the form as it opens ----");
            walk(driver, "machine-03-pass1");

            System.out.println("[MC] ---- pass 2: every switch ON, walking again ----");
            scrollToTop(driver);
            turnEverySwitchOn(driver);
            walk(driver, "machine-04-pass2");

            report("machine-production");
        } finally {
            base.quitDriver();
        }
    }

    /**
     * QA build 1.0.22: the Quality and Setup sections left the Production form, and a "Control Plan"
     * section with one button (addMachine_controlPlanBtn, "The approvals and entries the HMI asks
     * on this machine.") took their place. This opens it and walks what it shows, as opened and
     * again with every toggle on. Nothing is saved or submitted.
     *
     *   mvn test -Dtest=InspectMachineIds#dumpControlPlan -Dudid=emulator-5554 -DdevicePin=1234
     */
    @Test
    public void dumpControlPlan() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            openControlPlan(driver);
            seen.clear();
            labels.clear();
            walk(driver, "control-plan-1");
            System.out.println("[MC] ---- every toggle ON, walking again ----");
            scrollToTop(driver);
            for (int step = 0; step < 14; step++) {
                for (WebElement toggle : driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceIdMatches(\".*[Tt]oggle.*\")"))) {
                    try {
                        Rectangle t = toggle.getRect();
                        driver.executeScript("mobile: clickGesture", Map.of(
                                "x", t.getX() + t.getWidth() - 46, "y", t.getY() + t.getHeight() / 2));
                    } catch (Exception rebuilt) { /* re-flowed — the next stop catches it */ }
                }
                collect(driver);
                String before = signature(driver);
                swipe(driver, 0.75, 0.30);
                if (signature(driver).equals(before)) break;
            }
            walk(driver, "control-plan-2");
            report("control-plan");
        } finally {
            base.quitDriver();
        }
    }

    /**
     * One level deeper than {@link #dumpControlPlan}: what each Control Plan card opens (events,
     * mandatory, approvers, evidence), and how a saved Control Plan shows on View Machine, read from
     * an existing machine (-DviewMachine, default "Control plan Machine"). Read-only: no card is
     * saved, the Add form is left with "Yes, Exit", nothing is submitted.
     *
     *   mvn test -Dtest=InspectMachineIds#dumpControlPlanDetails -Dudid=emulator-5554 -DdevicePin=1234
     */
    @Test
    public void dumpControlPlanDetails() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            openControlPlan(driver);
            By planOpen = Locators.id("controlPlan_section_approvals");
            for (String code : List.of("FPI", "SVA", "IPQC", "REJ", "SCRAP")) {
                By card = Locators.id("controlPlan_box_" + code);
                scrollToTop(driver);
                for (int step = 0; step < 6 && driver.findElements(card).isEmpty(); step++) swipe(driver, 0.75, 0.45);
                List<WebElement> found = driver.findElements(card);
                if (found.isEmpty()) { System.out.println("[MC] card " + code + " not found"); continue; }
                Rectangle r = found.get(0).getRect();
                driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 3,
                        "y", r.getY() + r.getHeight() / 2));
                System.out.println("[MC] opened card " + code);
                seen.clear();
                labels.clear();
                walk(driver, "cp-" + code);
                report("cp-" + code);
                // Leave the card the way a user would: its own back control, never Android Back.
                WebElement back = null;
                for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceIdMatches(\"(?i).*(back|close).*\")"))) {
                    String id = e.getAttribute("resource-id");
                    if (!"controlPlan_backBtn".equals(id) && !"common_backButton".equals(id)) { back = e; break; }
                }
                if (back == null && driver.findElements(planOpen).isEmpty()) {
                    back = driver.findElements(Locators.id("controlPlan_backBtn")).stream().findFirst().orElse(null);
                }
                if (back != null) {
                    System.out.println("[MC] leaving card " + code + " by " + back.getAttribute("resource-id"));
                    back.click();
                }
                if (!waitFor(driver, planOpen, 10)) {
                    System.out.println("[MC] did not get back to the Control Plan from " + code + " - stopping the card walk");
                    break;
                }
            }

            // Out of the Add form without saving anything, then View Machine for a saved plan.
            for (String id : List.of("controlPlan_backBtn", "addMachine_backBtn")) {
                driver.findElements(Locators.id(id)).stream().findFirst().ifPresent(WebElement::click);
                waitFor(driver, AppiumBy.accessibilityId("Yes, Exit"), 3);
                driver.findElements(AppiumBy.accessibilityId("Yes, Exit")).stream().findFirst().ifPresent(WebElement::click);
            }
            String name = System.getProperty("viewMachine", "Control plan Machine");
            new utilities.SearchUtils(driver).searchRecord(name);
            List<WebElement> rows = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"" + name + "\")"));
            if (rows.isEmpty()) throw new AssertionError("'" + name + "' is not listed");
            rows.get(0).click();
            waitFor(driver, AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"View Machine\")"), 15);
            seen.clear();
            labels.clear();
            walk(driver, "view-control-plan");
            report("view-control-plan");
        } finally {
            base.quitDriver();
        }
    }

    /**
     * The Machines screens the other dumps never reached on 1.0.22: the list with search open, the
     * Monitor form with its Select Operator sheet, the Select Shifts sheet, and — for a machine named
     * by -DsubsMachine — the Action Menus sheet, both subscription screens and their timer popups.
     * Read-only: the Add form is left with "Yes, Exit", popups with their close X, subscription
     * screens with Back; nothing is submitted.
     *
     *   mvn test -Dtest=InspectMachineIds#dumpRemainingScreens -Dudid=emulator-5554 -DdevicePin=1234
     *       -DsubsMachine=Machine_1234
     */
    @Test
    public void dumpRemainingScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            openConfigurationsMachines(driver, nav);
            seen.clear();
            labels.clear();

            utilities.SearchUtils search = new utilities.SearchUtils(driver);
            search.tapSearchInput();
            dump(driver, "machine-05-list-search");
            collect(driver);
            search.ensureSearchClosed();

            pageObject.configurations.machines.MachineCreatePage form =
                    new pageObject.configurations.machines.MachineCreatePage(driver);
            form.clickAddButton();
            form.clickAddShiftButton();
            if (!form.isSelectShiftsSheetDisplayed()) throw new AssertionError("Select Shifts did not open");
            dump(driver, "machine-13-shift-sheet");
            collect(driver);
            form.dismissShiftSheet();

            form.selectLicenseType("Monitor");
            walk(driver, "machine-11-monitor");
            form.openOperatorDropdown();
            if (!form.isSelectOperatorSheetDisplayed()) throw new AssertionError("Select Operator did not open");
            dump(driver, "machine-12-operator-sheet");
            collect(driver);
            form.dismissSheetIfOpen("Select Operator");
            form.clickBackArrow();
            if (waitFor(driver, AppiumBy.accessibilityId("Yes, Exit"), 5)) {
                driver.findElement(AppiumBy.accessibilityId("Yes, Exit")).click();
            }

            String machine = System.getProperty("subsMachine", "");
            if (!machine.isBlank()) {
                if (!waitFor(driver, Locators.BOTTOM_BAR_SEARCH, 15)) throw new AssertionError("Not back on the list");
                pageObject.configurations.machines.MachineProductSetupTypeSubscriptionPage pstype =
                        new pageObject.configurations.machines.MachineProductSetupTypeSubscriptionPage(driver);
                form.searchRecord(machine);
                form.longPressRecord(machine);
                if (!form.isActionMenusBottomSheetDisplayed()) throw new AssertionError("Action Menus did not open");
                dump(driver, "machine-06-action-menu");
                collect(driver);
                pstype.clickProductSetupTypeSubscriptionOption();
                dump(driver, "machine-07-pstype-sub");
                collect(driver);
                if (!pstype.isProductSetupTypeSubscriptionEmpty()) {
                    pstype.openEditTimerForFirstSubscribedRecord();
                    if (pstype.isEditProductSetupTimerPopupDisplayed()) {
                        dump(driver, "machine-08-pstype-edit-timer");
                        collect(driver);
                        pstype.clickEditProductSetupTimerClose();
                    }
                }
                pstype.clickProductSetupTypeBack();

                pageObject.configurations.machines.MachineReasonSubscriptionPage reasons =
                        new pageObject.configurations.machines.MachineReasonSubscriptionPage(driver);
                form.longPressRecord(machine);
                if (!form.isActionMenusBottomSheetDisplayed()) throw new AssertionError("Action Menus did not reopen");
                reasons.clickReasonSubscriptionOption();
                dump(driver, "machine-09-reason-sub");
                collect(driver);
                if (reasons.hasReasonsInSubscription()) {
                    reasons.openEditTimeoutForFirstSubscribedReason();
                    if (reasons.isEditReasonTimeoutPopupDisplayed()) {
                        dump(driver, "machine-10-reason-edit");
                        collect(driver);
                        reasons.clickEditReasonTimeoutClose();
                    }
                }
                reasons.clickReasonBack();
            }
            report("machine-remaining");
        } finally {
            base.quitDriver();
        }
    }

    /**
     * The Control Plan rules the first dumps could not show, all on an UNSAVED Add form:
     *  - Rejection Entry turned on with one event on (what "mandatory" is), and its Default Reminder
     *    after Pieces and after Running Time;
     *  - First Piece Approval turned on: the Team and Role approver pickers and the evidence wheel;
     *  - a card dragged above another (the reorder).
     * Then, for -DcpMachine (a machine saved with a plan), Machine -> long press -> Action Menus ->
     * Control Plan, where the user says a saved plan shows. Nothing is saved: every editor is left
     * with its close X, the form with "Yes, Exit", the saved machine's plan with its back arrow.
     *
     *   mvn test -Dtest=InspectMachineIds#dumpControlPlanRules -Dudid=emulator-5554 -DdevicePin=1234
     *       -DcpMachine=Machine_1234
     */
    @Test
    public void dumpControlPlanRules() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            openControlPlan(driver);
            seen.clear();
            labels.clear();

            openCard(driver, "REJ");
            tapId(driver, "controlPlan_popupToggle_REJ");
            tapId(driver, "controlPlan_enableToggle_REJ_operator_change");
            dumpDown(driver, "cpr-REJ-on", 4);
            for (String chip : List.of("controlPlan_reminderChip_REJ_1", "controlPlan_reminderChip_REJ_2")) {
                tapId(driver, chip);
                dumpDown(driver, "cpr-REJ-" + chip.substring(chip.length() - 1), 2);
            }
            tapId(driver, "popupTitle_close");
            waitFor(driver, Locators.id("controlPlan_section_approvals"), 10);

            openCard(driver, "FPI");
            tapId(driver, "controlPlan_popupToggle_FPI");
            dumpDown(driver, "cpr-FPI-on", 4);
            for (String approver : List.of("Team", "Role")) {
                scrollToTop(driver);
                for (int step = 0; step < 4 && driver.findElements(AppiumBy.accessibilityId(approver)).isEmpty(); step++) {
                    swipe(driver, 0.70, 0.45);
                }
                List<WebElement> button = driver.findElements(AppiumBy.accessibilityId(approver));
                if (button.isEmpty()) { System.out.println("[MC] no " + approver + " approver button"); continue; }
                String before = signature(driver);
                button.get(0).click();
                waitForChange(driver, before, 5);
                dumpDown(driver, "cpr-FPI-" + approver.toLowerCase(), 3);
                List<WebElement> dismiss = driver.findElements(Locators.SCRIM_DISMISS);
                if (!dismiss.isEmpty()) dismiss.get(0).click();
            }
            tapId(driver, "popupTitle_close");
            waitFor(driver, Locators.id("controlPlan_section_approvals"), 10);

            // Reorder: hold Setup Verification and drag it above First Piece Approval.
            scrollToTop(driver);
            List<WebElement> fpi = driver.findElements(Locators.id("controlPlan_box_FPI"));
            List<WebElement> sva = driver.findElements(Locators.id("controlPlan_box_SVA"));
            if (!fpi.isEmpty() && !sva.isEmpty()) {
                Rectangle from = sva.get(0).getRect();
                Rectangle to = fpi.get(0).getRect();
                driver.executeScript("mobile: longClickGesture", Map.of(
                        "x", from.getX() + from.getWidth() / 3, "y", from.getY() + from.getHeight() / 2, "duration", 800));
                org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                        org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
                org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
                int x = from.getX() + from.getWidth() / 3;
                drag.addAction(finger.createPointerMove(Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, from.getY() + from.getHeight() / 2));
                drag.addAction(finger.createPointerDown(0));
                drag.addAction(finger.createPointerMove(Duration.ofMillis(900), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, from.getY() + from.getHeight() / 2 + 2));
                drag.addAction(finger.createPointerMove(Duration.ofMillis(900), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, to.getY() + 10));
                drag.addAction(finger.createPointerMove(Duration.ofMillis(300), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), x, to.getY() + 10));
                drag.addAction(finger.createPointerUp(0));
                String before = signature(driver);
                driver.perform(List.of(drag));
                waitForChange(driver, before, 5);
                dump(driver, "cpr-reordered");
                System.out.println("[MC] FPI y=" + driver.findElement(Locators.id("controlPlan_box_FPI")).getRect().getY()
                        + "  SVA y=" + driver.findElement(Locators.id("controlPlan_box_SVA")).getRect().getY());
            }
            tapId(driver, "controlPlan_backBtn");
            if (waitFor(driver, AppiumBy.accessibilityId("Yes, Exit"), 4)) {
                driver.findElement(AppiumBy.accessibilityId("Yes, Exit")).click();
            }
            if (waitFor(driver, Locators.id("addMachine_backBtn"), 6)) {
                tapId(driver, "addMachine_backBtn");
                if (waitFor(driver, AppiumBy.accessibilityId("Yes, Exit"), 5)) {
                    driver.findElement(AppiumBy.accessibilityId("Yes, Exit")).click();
                }
            }

            String machine = System.getProperty("cpMachine", "");
            if (!machine.isBlank()) {
                pageObject.configurations.machines.MachineCreatePage list =
                        new pageObject.configurations.machines.MachineCreatePage(driver);
                if (!waitFor(driver, Locators.BOTTOM_BAR_SEARCH, 15)) throw new AssertionError("Not back on the list");
                list.searchRecord(machine);
                list.longPressRecord(machine);
                if (!list.isActionMenusBottomSheetDisplayed()) throw new AssertionError("Action Menus did not open");
                dumpDown(driver, "cpr-action-menus", 3);
                List<WebElement> option = driver.findElements(AppiumBy.accessibilityId("Control Plan"));
                if (option.isEmpty()) {
                    option = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionStartsWith(\"Control Plan\")"));
                }
                if (option.isEmpty()) throw new AssertionError("Action Menus shows no Control Plan option");
                option.get(0).click();
                if (!waitFor(driver, Locators.id("controlPlan_section_approvals"), 15)) {
                    dump(driver, "cpr-saved-plan-FAILED");
                    throw new AssertionError("Action Menus > Control Plan did not open the plan");
                }
                dumpDown(driver, "cpr-saved-plan", 3);
                openCard(driver, "REJ");
                dumpDown(driver, "cpr-saved-REJ", 4);
                tapId(driver, "popupTitle_close");
                tapId(driver, "controlPlan_backBtn");
                if (waitFor(driver, AppiumBy.accessibilityId("Yes, Exit"), 4)) {
                    driver.findElement(AppiumBy.accessibilityId("Yes, Exit")).click();
                }
            }
            report("cpr");
        } finally {
            base.quitDriver();
        }
    }

    private void openCard(AndroidDriver driver, String code) {
        By card = Locators.id("controlPlan_box_" + code);
        scrollToTop(driver);
        for (int step = 0; step < 6 && driver.findElements(card).isEmpty(); step++) swipe(driver, 0.75, 0.45);
        List<WebElement> found = driver.findElements(card);
        if (found.isEmpty()) throw new AssertionError("No " + code + " card on the Control Plan");
        Rectangle r = found.get(0).getRect();
        driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 3,
                "y", r.getY() + r.getHeight() / 2));
        if (!waitFor(driver, Locators.id("popupTitle_close"), 10)) throw new AssertionError("The " + code + " editor did not open");
    }

    /** Taps an id'd control, scrolling down a few times when it is below the fold. */
    private void tapId(AndroidDriver driver, String id) {
        By by = Locators.id(id);
        for (int step = 0; step < 5 && driver.findElements(by).isEmpty(); step++) swipe(driver, 0.70, 0.45);
        List<WebElement> found = driver.findElements(by);
        if (found.isEmpty()) { System.out.println("[MC] no " + id + " to tap"); return; }
        Rectangle r = found.get(0).getRect();
        driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 2,
                "y", r.getY() + r.getHeight() / 2));
        waitFor(driver, by, 2);
    }

    /** Polls until what is on screen differs from {@code before}, or the time runs out. */
    private void waitForChange(AndroidDriver driver, String before, int seconds) {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end && signature(driver).equals(before)) { /* poll */ }
    }

    /** Dumps the screen, then up to {@code stops - 1} more times a step further down. */
    private void dumpDown(AndroidDriver driver, String tag, int stops) throws Exception {
        String previous = "";
        for (int stop = 0; stop < stops; stop++) {
            collect(driver);
            dump(driver, tag + "-" + stop);
            String now = signature(driver);
            if (now.equals(previous)) return;
            previous = now;
            swipe(driver, 0.70, 0.45);
        }
    }

    /** Production Add form -> the Control Plan screen (addMachine_controlPlanBtn). */
    private void openControlPlan(AndroidDriver driver) throws Exception {
        Files.createDirectories(OUT);
        new utilities.AuthGate(driver).clearIfShowing(60);
        login(driver);
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        openConfigurationsMachines(driver, nav);
        openAddScreen(driver);
        if (!waitFor(driver, Locators.id("addMachine_licenseTypeDropdown"), 20)) {
            throw new AssertionError("The Add New Machine form never drew its License Type dropdown");
        }
        selectProductionLicense(driver);

        By button = Locators.id("addMachine_controlPlanBtn");
        for (int step = 0; step < 14 && driver.findElements(button).isEmpty(); step++) {
            swipe(driver, 0.75, 0.40);
            dismissKeyboard(driver);
        }
        List<WebElement> found = driver.findElements(button);
        if (found.isEmpty()) throw new AssertionError("No Control Plan button on the Production form");
        Rectangle r = found.get(0).getRect();
        driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 2,
                "y", r.getY() + r.getHeight() / 2));
        if (!waitFor(driver, Locators.id("controlPlan_section_approvals"), 15)) {
            throw new AssertionError("The Control Plan screen did not open");
        }
        System.out.println("[MC] tapped Control Plan");
    }

    // ── walking ──────────────────────────────────────────────────────────────

    /** Scrolls the form from where it is to the bottom, collecting ids at every stop. */
    private void walk(AndroidDriver driver, String tag) throws Exception {
        dismissKeyboard(driver);
        scrollToTop(driver);
        String previous = "";
        for (int step = 0; step < 14; step++) {
            collect(driver);
            dump(driver, tag + "-" + step);
            String signature = signature(driver);
            if (signature.equals(previous)) {
                System.out.println("[MC] reached the bottom after " + step + " scrolls");
                return;
            }
            previous = signature;
            swipe(driver, 0.75, 0.30);          // finger up = content moves up = scroll down
            dismissKeyboard(driver);            // a swipe can land on a field and raise the IME,
                                                // which then hides the rest of the form
        }
    }

    /**
     * What is on screen right now. Keyed on content-desc, NOT ids: everything below Add Shift has
     * no id at all, so an id-based fingerprint stayed empty and the walk declared the bottom
     * reached while most of the form was still below.
     */
    private String signature(AndroidDriver driver) {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : driver.findElements(ANY_LABEL)) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc == null || desc.isBlank()) continue;
                if (desc.matches(".*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
                sb.append(desc, 0, Math.min(24, desc.length()))
                  .append('@').append(e.getLocation().getY()).append(';');
            } catch (Exception stale) { /* skip */ }
        }
        return sb.toString();
    }

    private void collect(AndroidDriver driver) {
        for (WebElement e : driver.findElements(ANY_ID)) {
            try {
                String id = e.getAttribute("resource-id");
                if (id == null || id.startsWith("com.android") || id.startsWith("android")) continue;
                if (seen.containsKey(id)) continue;
                Rectangle r = e.getRect();
                seen.put(id, String.format("%-44s class=%-26s desc=%-34s hint=%-26s y=%d",
                        id,
                        String.valueOf(e.getAttribute("className")).replace("android.widget.", "w.")
                                .replace("android.view.", "v."),
                        trim(e.getAttribute("content-desc")),
                        trim(e.getAttribute("hint")),
                        r.getY()));
            } catch (Exception stale) { /* skip */ }
        }
        // labels carry the section headers and the switch captions, which have no ids at all
        for (WebElement e : driver.findElements(ANY_LABEL)) {
            try {
                String desc = e.getAttribute("content-desc");
                if (desc == null || desc.isBlank()) continue;
                if (desc.matches(".*(Wifi|Battery|Phone|notification|Overview|Home|Back).*")) continue;
                labels.putIfAbsent(desc.trim(), String.valueOf(e.getAttribute("className")));
            } catch (Exception stale) { /* skip */ }
        }
    }

    private String trim(String v) {
        if (v == null) return "";
        v = v.replace('\n', '/');
        return v.length() > 32 ? v.substring(0, 32) + "…" : v;
    }

    // ── navigation ───────────────────────────────────────────────────────────

    /**
     * "Machines" is listed twice on Account Preferences: an Insights dashboard tile near the top
     * and the Configurations row further down. UserCreatePage.clickOnFeature resolved the Insights one
     * here, so the row under the "Machine" group divider is clicked explicitly and the landing
     * screen is verified before anything is captured.
     */
    private void openConfigurationsMachines(AndroidDriver driver, UserCreatePage nav) {
        nav.clickOnFeature("Machines");
        if (onConfigMachinesList(driver)) {
            System.out.println("[MC] on the Configurations > Machines list");
            return;
        }
        System.out.println("[MC] landed on the Insights Machines dashboard — taking the "
                + "Configurations row instead");
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))"
                    + ".scrollIntoView(new UiSelector().description(\"Machine\"))"));
        } catch (Exception noDivider) {
            System.out.println("[MC] 'Machine' group divider not found");
        }
        for (int attempt = 0; attempt < 5; attempt++) {
            WebElement lowest = null;
            for (WebElement row : driver.findElements(AppiumBy.accessibilityId("Machines"))) {
                try {
                    if (lowest == null || row.getLocation().getY() > lowest.getLocation().getY()) {
                        lowest = row;
                    }
                } catch (Exception stale) { /* skip */ }
            }
            if (lowest != null) {
                lowest.click();
                if (onConfigMachinesList(driver)) {
                    System.out.println("[MC] on the Configurations > Machines list");
                    return;
                }
            }
            swipe(driver, 0.75, 0.40);
        }
        System.out.println("[MC] STILL not on the Configurations Machines list — dumping the drawer");
        listIds(driver);
    }

    /** The configuration list carries the shared bottom bar; the Insights dashboard has tabs. */
    private boolean onConfigMachinesList(AndroidDriver driver) {
        boolean tabs = !driver.findElements(Locators.id("machinePage_tab_all")).isEmpty();
        boolean bar = !driver.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()
                || !driver.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty();
        return bar && !tabs;
    }

    private void listIds(AndroidDriver driver) {
        for (WebElement e : driver.findElements(ANY_ID)) {
            try {
                String id = e.getAttribute("resource-id");
                if (id != null && !id.startsWith("com.android") && !id.startsWith("android")) {
                    System.out.println("[MC]    " + id + "  desc=" + e.getAttribute("content-desc"));
                }
            } catch (Exception stale) { /* skip */ }
        }
    }

    // ── actions ──────────────────────────────────────────────────────────────

    private void openAddScreen(AndroidDriver driver) {
        for (By candidate : List.of(Locators.BOTTOM_BAR_ADD,
                                    AppiumBy.accessibilityId("+ Add"),
                                    Locators.BOTTOM_BAR_ADD)) {
            List<WebElement> found = driver.findElements(candidate);
            if (!found.isEmpty()) {
                found.get(0).click();
                if (waitFor(driver, AppiumBy.accessibilityId("Add New Machine"), 15)) return;
            }
        }
        System.out.println("[MC] could not open Add New Machine — what is on screen:");
        listIds(driver);
    }

    /** Opens the Machine License Type dropdown and picks Production. */
    private void selectProductionLicense(AndroidDriver driver) {
        List<WebElement> field = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"Machine License Type\")"));
        if (field.isEmpty()) {
            field = driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Machine License Type\")"));
        }
        if (field.isEmpty()) { System.out.println("[MC] license field not found"); return; }
        field.get(0).click();
        waitFor(driver, AppiumBy.accessibilityId("Production"), 10);
        List<WebElement> option = driver.findElements(AppiumBy.accessibilityId("Production"));
        if (!option.isEmpty()) option.get(0).click();
    }

    /**
     * Turns every switch on, scrolling the whole form, because a dependent control only enters
     * the tree once its parent is on. Runs a few sweeps: switching one on can reveal another.
     */
    private void turnEverySwitchOn(AndroidDriver driver) {
        for (int sweep = 1; sweep <= 3; sweep++) {
            scrollToTop(driver);
            int flipped = 0;
            for (int step = 0; step < 14; step++) {
                // The switches are plain Views whose content-desc starts with the caption; tapping
                // the row's right edge is what flips them.
                for (String caption : List.of("Enable Authorization Feature", "Machine Operated By Team",
                        "Enable Maintenance", "Maintenance Login", "Enable Production Plan",
                        "Stop Machine on Target Quantity", "Quality Approval (QA)",
                        "Stop Machine Without QA Image", "Raw Material Entry",
                        "HMI Raw Material Entry", "Raw Material Load Interlock", "Setup Approval",
                        "Image Require for Setup Approval", "Image Require for Stop Reason")) {
                    for (WebElement row : driver.findElements(AppiumBy.androidUIAutomator(
                            "new UiSelector().descriptionStartsWith(\"" + caption + "\")"))) {
                        try {
                            Rectangle r = row.getRect();
                            driver.executeScript("mobile: clickGesture", Map.of(
                                    "x", r.getX() + r.getWidth() - 46,
                                    "y", r.getY() + r.getHeight() / 2));
                            flipped++;
                        } catch (Exception rebuilt) { /* re-flowed — a later sweep catches it */ }
                    }
                }
                collect(driver);
                swipe(driver, 0.75, 0.30);
            }
            System.out.println("[MC] sweep " + sweep + ": switched on " + flipped);
            if (flipped == 0) return;
        }
    }

    /** Puts the soft keyboard away without pressing Back (Back would leave the form). */
    private void dismissKeyboard(AndroidDriver driver) {
        try {
            if (!driver.isKeyboardShown()) return;
            driver.executeScript("mobile: performEditorAction", Map.of("action", "done"));
        } catch (Exception noIme) { /* nothing to dismiss */ }
    }

    private void scrollToTop(AndroidDriver driver) {
        for (int i = 0; i < 14; i++) {
            String before = signature(driver);
            swipe(driver, 0.30, 0.75);
            if (signature(driver).equals(before)) return;
        }
    }

    private void swipe(AndroidDriver driver, double fromRatio, double toRatio) {
        Dimension size = driver.manage().window().getSize();
        int x = size.getWidth() / 2;
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", x, "startY", (int) (size.getHeight() * fromRatio),
                "endX", x, "endY", (int) (size.getHeight() * toRatio),
                "speed", 1200));
    }

    private boolean waitFor(AndroidDriver driver, By locator, int seconds) {
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .pollingEvery(Duration.ofMillis(300))
                    .until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception notThere) {
            return false;
        }
    }

    // ── output ───────────────────────────────────────────────────────────────

    private void report(String name) throws Exception {
        System.out.println();
        System.out.println("[MC] ================= RESOURCE IDS (" + seen.size() + ") =================");
        List<String> lines = new ArrayList<>(seen.values());
        lines.forEach(l -> System.out.println("[MC] " + l));
        Files.write(OUT.resolve(name + "-ids.txt"), lines);

        System.out.println();
        System.out.println("[MC] ================= LABELS (" + labels.size() + ") =================");
        List<String> labelLines = new ArrayList<>();
        labels.forEach((desc, cls) -> labelLines.add(String.format("%-60s %s", desc, cls)));
        labelLines.forEach(l -> System.out.println("[MC] " + l));
        Files.write(OUT.resolve(name + "-labels.txt"), labelLines);
        System.out.println("[MC] written to " + OUT.toAbsolutePath());
    }

    private void dump(AndroidDriver driver, String tag) throws Exception {
        Files.writeString(OUT.resolve(tag + ".xml"), driver.getPageSource());
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[MC] login ok: " + login.isLoginSuccessful());
    }
}

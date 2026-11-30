package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic — walks Insights > Maintenance > Maintenance Tracker and the BDM Request Form (qa.52) and records every
 * id and label per screen, so the Maintenance feature, page and steps are built on confirmed locators.
 *
 * Read-only: the only Submit is on an EMPTY form (it only raises the validation), and every picker, sheet and popup
 * is closed without saving. Fails at the end when a screen never opened, so a missing dump cannot pass for a capture.
 *
 *   mvn test -Dtest=InspectMaintenanceIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectMaintenanceIds {

    private static final Path OUT = Paths.get("target", "ids", "maintenance");
    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final java.util.regex.Pattern NODE = java.util.regex.Pattern.compile("<([\\w.$]+)\\s([^>]*?)/?>");
    private static final java.util.regex.Pattern ATTR = java.util.regex.Pattern.compile("([\\w:-]+)=\"([^\"]*)\"");
    private static final java.util.regex.Pattern TOP = java.util.regex.Pattern.compile("\\[\\d+,(\\d+)\\]");
    /** The Select Duration popup's ids at runtime (qa.52): durationSelector_*, not the static list's timerSelector_*. */
    private static final By DURATION_APPLY = Locators.id("durationSelector_applyButton");
    private static final By DURATION_CLOSE = Locators.id("durationSelector_closeButton");
    private static final By DURATION_DRUMS = AppiumBy.className("android.widget.SeekBar");
    /** One drag on a drum; the logged readings show how many values it moves, which the page object needs. */
    private static final int DRUM_DRAG_PX = 70;
    private static final By TRACKER_ADD = Locators.id("maintenanceAnalysis_addBtn");
    private static final By ANY_BACK_BTN = Locators.idMatching(".*_backBtn");
    private static final By ANY_BDM_TAB = Locators.idMatching(".*Page_bdmTab");
    private static final By ANY_LIST_ITEM = Locators.idMatching(".*Page_[a-zA-Z]+Item_.*");
    private static final String FORM = "newRequestForm_";
    /** The machine the user set aside for Maintenance automation on stage; only selected, never saved. */
    private static final String AUTOMATION_MACHINE = "Quick QA APMS Production Machine";

    private static final String[][] TRACKER_TILES = {
            {"upcoming", "maintenanceAnalysis_upcomingTile"},
            {"delayed", "maintenanceAnalysis_delayedTile"},
            {"completed", "maintenanceAnalysis_completedTile"},
            {"periodic", "maintenanceAnalysis_periodicTile"},
            {"cancelled", "maintenanceAnalysis_cancelledTile"},
            {"rescheduled", "maintenanceAnalysis_rescheduledTile"},
    };

    private final Map<String, String> seen = new LinkedHashMap<>();
    private final Map<String, String> labels = new LinkedHashMap<>();
    private final List<String> captured = new ArrayList<>();
    private final List<String> missed = new ArrayList<>();

    private AndroidDriver driver;
    private ElementUtils wait;
    private UserCreatePage nav;
    private String screen = "start";

    @Test
    public void dumpMaintenanceScreens() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            wait = new ElementUtils(driver);
            nav = new UserCreatePage(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            if (Boolean.getBoolean("mt.onlyMachineView")) {
                System.out.println("[MT] only the Active Machines route (-Dmt.onlyMachineView=true)");
            } else if (openTrackerFromDrawer()) {
                if (Boolean.getBoolean("mt.skipLists")) System.out.println("[MT] list pages skipped (-Dmt.skipLists=true)");
                else listPages();
                if (requestTypeSheet() && bdmForm()) leaveForm();
            }
            machineViewPath();
        } finally {
            report();
            base.quitDriver();
        }
        if (!missed.isEmpty()) {
            throw new AssertionError("Screens never opened: " + missed + " — captured: " + captured);
        }
    }

    // ── tracker and its lists ────────────────────────────────────────────────

    private boolean openTrackerFromDrawer() throws Exception {
        nav.clickOnProfileIcon();
        capture("drawer", true, 1);
        WebElement tile = findScrolling(Locators.id("drawerComponent_menuItem_Maintenance"), 4);
        if (tile == null) tile = findScrolling(AppiumBy.accessibilityId("Maintenance"), 4);
        if (tile == null) return miss("Insights Maintenance tile");
        tapCentre(tile);
        boolean tracker = wait.waitForPresence(TRACKER_ADD, 10);
        capture("maintenance-landing", true, 2);
        if (!tracker) {
            // the tile may open a Maintenance menu that lists the tracker
            WebElement entry = findScrolling(Locators.descriptionStartingWith("Maintenance Tracker"), 3);
            if (entry != null) {
                tapCentre(entry);
                tracker = wait.waitForPresence(TRACKER_ADD, 15);
            }
        }
        return capture("tracker", tracker, 2);
    }

    private void listPages() throws Exception {
        for (String[] t : TRACKER_TILES) {
            String name = t[0];
            if (!onTracker()) { miss(name + " list (not back on the tracker)"); continue; }
            scrollToTop();                      // the tiles sit at the top; earlier captures scrolled down
            WebElement tile = findScrolling(Locators.id(t[1]), 3);
            if (tile == null) { miss(name + " tile"); continue; }
            tapCentre(tile);
            boolean left = wait.waitUntilTrue(name + " list", 10, () -> !onTracker());
            if (!capture(name + "-list", left, 2)) continue;

            WebElement bdmTab = wait.firstOrNull(ANY_BDM_TAB);
            if (bdmTab != null) {
                String before = signature();
                tapCentre(bdmTab);
                waitForChange(before, 5);
                capture(name + "-bdm-tab", true, 2);
            }
            // the read-back targets: open one record to see what its view shows
            if (name.equals("upcoming") || name.equals("completed")) {
                WebElement item = wait.firstOrNull(ANY_LIST_ITEM);
                if (item == null) item = firstRowBelowTabs();
                if (item != null) {
                    String before = signature();
                    tapCentre(item);
                    waitForChange(before, 8);
                    capture(name + "-record-view", true, 4);
                    listClickables(name + "-record-view");
                    backTo(() -> wait.isPresent(ANY_BDM_TAB) || onTracker(), name + " list");
                } else {
                    System.out.println("[MT] no record to open on the " + name + " BDM tab");
                }
            }
            backTo(this::onTracker, "tracker");
        }
    }

    /** Upcoming has no item id in qa.52: the first labelled clickable under the tabs is the first card. */
    private WebElement firstRowBelowTabs() {
        WebElement tab = wait.firstOrNull(ANY_BDM_TAB);
        int below = tab == null ? 0 : tab.getRect().getY() + tab.getRect().getHeight();
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true' and string-length(@content-desc)>20]"))) {
            try {
                if (e.getRect().getY() > below) return e;
            } catch (Exception stale) { /* next */ }
        }
        return null;
    }

    // ── add flow ─────────────────────────────────────────────────────────────

    private boolean requestTypeSheet() throws Exception {
        if (!onTracker()) return miss("request type sheet (not on the tracker)");
        tapCentre(wait.firstOrNull(TRACKER_ADD));
        boolean open = wait.waitUntilTrue("request type sheet", 10,
                () -> wait.isPresent(Locators.descriptionContaining("Breakdown")));
        listClickables("request-type-sheet");
        return capture("request-type-sheet", open, 1);
    }

    private boolean bdmForm() throws Exception {
        tapCentre(wait.firstOrNull(Locators.descriptionContaining("Breakdown")));
        boolean form = wait.waitForPresence(Locators.id(FORM + "scheduleMachineDropdown"), 15);
        if (!capture("bdm-schedule-top", form, 1)) return false;
        if (Boolean.getBoolean("mt.skipFormBasics")) {
            System.out.println("[MT] empty Submit, dropdown, pickers and duration skipped (-Dmt.skipFormBasics=true)");
        } else {
            formBasics();
        }
        sheetsAndServiced();
        return true;
    }

    /** Empty Submit, the form walk, machine dropdown, the date pickers and the duration (all captured by pass 3). */
    private void formBasics() throws Exception {
        // empty Submit first, while every field is still empty: the banner, then the per-field errors
        WebElement submit = findScrolling(Locators.id(FORM + "scheduleSubmitBtn"), 12);
        if (submit == null) {
            miss("schedule Submit button");
        } else {
            tapCentre(submit);
            // the banner slides in a beat after the tap (run 1 dumped before it arrived)
            boolean banner = wait.waitUntilTrue("mandatory banner", 6,
                    () -> wait.isPresent(Locators.descriptionContaining("Mandatory"))
                            || wait.isPresent(Locators.textContaining("Mandatory")));
            System.out.println("[MT] mandatory-fields banner seen: " + banner);
            capture("bdm-empty-submit-banner", true, 1);
            scrollToTop();
            capture("bdm-empty-submit-errors", true, 10);
        }
        scrollToTop();
        capture("bdm-schedule-form", true, 10);

        scrollToTop();
        WebElement dropdown = findScrolling(Locators.id(FORM + "scheduleMachineDropdown"), 2);
        if (dropdown != null) {
            String before = signature();
            tapCentre(dropdown);
            waitForChange(before, 8);
            capture("machine-dropdown", true, 2);
            listClickables("machine-dropdown");
            WebElement machine = wait.firstOrNull(Locators.descriptionContaining(AUTOMATION_MACHINE));
            if (machine != null) tapCentre(machine); else tapScrim();
            waitForChange(signature(), 5);
            capture("after-machine-select", true, 1);
        } else {
            miss("machine dropdown");
        }

        pickDateTime("reporting", FORM + "scheduleReportingDateField", true);
        pickDateTime("schedule", FORM + "scheduleDateField", true);
        // run 1: the popup is titled "Select Duration"; run 2: its ids are durationSelector_applyButton/_closeButton
        openAndClose("duration-popup", FORM + "durationField", DURATION_APPLY, this::setDurationInside,
                this::closeDurationPopup);
        pickDateTime("stop", FORM + "stopDateField", false);
    }

    /** The members and activity sheets (each with its "+"), custom activity, image options and the Serviced form. */
    private void sheetsAndServiced() throws Exception {
        openAndClose("members-sheet", FORM + "scheduleAddMemberBtn", null, null, this::tapScrim);
        // pass 3: both sheets use addFormsNActivities_* ids; the "+" is addFormsNActivities_addBtn, and the activities
        // sheet is titled "Select Activity" (not the static list's addActivityTrack_*)
        openAndClose("activity-group-sheet", FORM + "scheduleAddActivityGroupBtn",
                Locators.descriptionContaining("Select Activity Group"), this::openAddInside, this::tapScrim);
        openAndClose("select-activities-sheet", FORM + "scheduleAddAdditionalActivityBtn",
                Locators.description("Select Activity"), this::openAddInside, this::tapScrim);
        openAndClose("custom-activity-dialog", FORM + "scheduleAddCustomActivityBtn",
                Locators.id("customActivityDialog_activityField"), null,
                () -> tapCentre(wait.firstOrNull(Locators.id("customActivityDialog_closeBtn"))));
        openAndClose("image-options", FORM + "scheduleAddImageBtn",
                Locators.id("imagePickerOptions_galleryBtn"), null, this::tapScrim);

        // Serviced
        scrollToTop();
        WebElement serviced = findScrolling(Locators.id(FORM + "servicedModeRadio"), 2);
        if (serviced == null) {
            miss("Serviced radio");
        } else {
            tapCentre(serviced);
            boolean on = wait.waitForPresence(Locators.id(FORM + "servicedStartDateField"), 10);
            if (capture("bdm-serviced-form", on, 10)) {
                pickDateTime("serviced-start", FORM + "servicedStartDateField", false);
                scrollToTop();
                WebElement servicedSubmit = findScrolling(Locators.id(FORM + "servicedSubmitBtn"), 12);
                if (servicedSubmit != null) {
                    tapCentre(servicedSubmit);
                    capture("serviced-empty-submit-banner", true, 1);
                    scrollToTop();
                    capture("serviced-empty-submit-errors", true, 10);
                }
            }
        }
    }

    /** The form's back arrow; an exit confirmation is captured and only "leave" answers are tapped. */
    private void leaveForm() throws Exception {
        scrollToTop();
        WebElement back = wait.firstOrNull(Locators.id(FORM + "backBtn"));
        if (back == null) { miss("form back button"); return; }
        String before = signature();
        tapCentre(back);
        waitForChange(before, 8);
        if (onTracker()) { capture("form-back-lands-on-tracker", true, 1); return; }
        capture("form-back-confirmation", true, 1);
        listClickables("form-back-confirmation");
        for (String answer : List.of("Yes, Exit", "Yes", "Discard", "Leave", "Exit")) {   // pass 4: "Yes, Exit"
            WebElement b = wait.firstOrNull(AppiumBy.accessibilityId(answer));
            if (b != null) {
                tapCentre(b);
                wait.waitForPresence(TRACKER_ADD, 10);
                capture("after-form-exit", true, 1);
                return;
            }
        }
        System.out.println("[MT] no leave answer on the exit confirmation; see form-back-confirmation dump");
    }

    // ── second path: Active Machines > machine > Maintenance ─────────────────

    private void machineViewPath() throws Exception {
        for (int i = 0; i < 4 && !wait.isPresent(Locators.PROFILE_BUTTON); i++) {
            if (wait.isPresent(Locators.id(FORM + "backBtn"))) { miss("dashboard (still in the BDM form)"); return; }
            WebElement back = wait.firstOrNull(ANY_BACK_BTN);
            if (back != null) tapCentre(back); else if (!nav.clickAppBarBackArrow()) break;
            wait.waitForPresence(Locators.PROFILE_BUTTON, 5);
        }
        if (!capture("dashboard", wait.isPresent(Locators.PROFILE_BUTTON), 1)) return;
        // run 1: the drawer tile lands on the dashboard's Maintenance tab; the machines are on its Machines tab
        WebElement machinesTab = wait.firstOrNull(Locators.id("dashboardPage_navMachines"));
        if (machinesTab != null) {
            String before = signature();
            tapCentre(machinesTab);
            waitForChange(before, 10);
            capture("dashboard-machines-tab", true, 2);
            scrollToTop();
        }
        // pass 5: cards are allMachines_machineCard_<machine id>. Pass 6: machine 64 (no HMI data yet) opens only an
        // alert, "No data has been generated by the Machine.", so the route goes through machine 5 (Quick QA APMS
        // Production Machine, which the MQTT suite feeds) - navigation only, no BDM is created on it.
        WebElement card = findScrolling(Locators.id("allMachines_machineCard_5"), 5);
        if (card == null) { miss("a machine card on the Machines tab"); return; }
        tapCentre(card);
        WebElement widget = null;
        if (wait.waitUntilTrue("machine view", 15, () -> !wait.isPresent(Locators.PROFILE_BUTTON))) {
            capture("machine-view-top", true, 1);
            widget = findScrolling(Locators.id("m2MaintenanceWidget_upcomingCard"), 12);
        }
        if (!capture("machine-view-maintenance", widget != null, 2)) return;
        WebElement add = wait.firstOrNull(Locators.id("m2MaintenanceWidget_addButton"));
        if (add != null) {
            String before = signature();
            tapCentre(add);
            waitForChange(before, 8);
            capture("machine-view-add", true, 1);
            listClickables("machine-view-add");
            tapScrim();
        }
        String before = signature();
        tapCentre(widget);
        waitForChange(before, 8);
        capture("machine-view-upcoming", true, 2);
    }

    // ── actions ──────────────────────────────────────────────────────────────

    /** Opens a date field's calendar, takes OK there and on the clock (or Cancel), capturing each step. */
    private void pickDateTime(String name, String fieldId, boolean accept) throws Exception {
        WebElement field = findScrolling(Locators.id(fieldId), 8);
        if (field == null) { miss(name + " date field"); return; }
        tapCentre(field);
        boolean calendar = wait.waitUntilTrue(name + " calendar", 8, () -> dialogButton("OK") != null);
        if (!capture(name + "-calendar", calendar, 1)) return;
        listClickables(name + "-calendar");
        if (!accept) {
            WebElement cancel = dialogButton("Cancel");
            if (cancel != null) tapCentre(cancel); else tapScrim();
            wait.waitUntilTrue(name + " calendar closed", 5, () -> dialogButton("OK") == null);
            return;
        }
        String calendarScreen = signature();
        tapCentre(dialogButton("OK"));
        waitForChange(calendarScreen, 6);
        boolean clock = dialogButton("OK") != null;
        if (capture(name + "-clock", clock, 1)) {
            listClickables(name + "-clock");
            tapCentre(dialogButton("OK"));
            wait.waitUntilTrue(name + " clock closed", 6, () -> dialogButton("OK") == null);
        }
        capture("after-" + name, true, 1);
    }

    /** Opens a popup or sheet, captures it, runs {@code inside} (may be null) with the ids that were already on the
     *  form, closes it and checks the form is back. */
    private void openAndClose(String name, String buttonId, By openedMarker,
                              java.util.function.BiConsumer<String, java.util.Set<String>> inside,
                              Runnable close) throws Exception {
        WebElement button = findScrolling(Locators.id(buttonId), 10);
        if (button == null) { miss(name + " (no " + buttonId + ")"); return; }
        java.util.Set<String> formIds = idsOnScreen();
        String before = signature();
        tapCentre(button);
        boolean open = openedMarker != null
                ? wait.waitForPresence(openedMarker, 10)
                : wait.waitUntilTrue(name, 10, () -> !signature().equals(before));
        if (!capture(name, open, 2)) {
            // pass 3: a sheet that opened without the expected marker stayed open and blocked every later step
            if (!signature().equals(before)) {
                listClickables(name + "-unrecognised");
                close.run();
                wait.waitUntilTrue(name + " closed", 8, () -> wait.isPresent(Locators.id(buttonId)));
            }
            return;
        }
        listClickables(name);
        if (inside != null) inside.accept(name, formIds);
        close.run();
        boolean closed = wait.waitUntilTrue(name + " closed", 8, () -> wait.isPresent(Locators.id(buttonId)));
        if (!closed) System.out.println("[MT] " + name + " did not close — the next steps may miss");
    }

    /** The "+" inside a sheet (requirement: activities and groups can be added from the sheets): pass 3 found it as
     *  addFormsNActivities_addBtn (a "contains add" guess tapped the search field). Its popup is captured and closed
     *  with nothing typed, so nothing is created. */
    private void openAddInside(String sheet, java.util.Set<String> formIds) {
        try {
            WebElement add = wait.firstOrNull(Locators.id("addFormsNActivities_addBtn"));
            if (add == null) { System.out.println("[MT] no addFormsNActivities_addBtn inside " + sheet + " — see its clickables"); return; }
            System.out.println("[MT] " + sheet + ": opening its add button addFormsNActivities_addBtn");
            String before = signature();
            tapCentre(add);
            waitForChange(before, 8);
            capture(sheet + "-add-popup", true, 3);
            listClickables(sheet + "-add-popup");
            WebElement x = wait.firstOrNull(Locators.POPUP_CLOSE);
            if (x == null) x = wait.firstOrNull(Locators.idMatching("(?i).*close.*"));
            if (x != null) tapCentre(x); else tapScrim();
            waitForChange(signature(), 6);
            capture(sheet + "-after-add-popup", true, 1);
        } catch (Exception e) {
            System.out.println("[MT] add popup inside " + sheet + " failed: " + e.getMessage());
        }
    }

    /**
     * Sets the user's duration, 2 day 2 hour 2 min, by dragging each drum one short drag at a time and logging every
     * reading (how far one drag moves a drum is what the page object needs), then Applies and captures the field.
     */
    private void setDurationInside(String name, java.util.Set<String> formIds) {
        try {
            for (int drum = 0; drum < 3; drum++) {
                for (int drag = 0; drag <= 6; drag++) {
                    List<WebElement> drums = driver.findElements(DURATION_DRUMS);
                    if (drums.size() < 3) { System.out.println("[MT] duration drums found: " + drums.size()); return; }
                    WebElement d = drums.get(drum);
                    String reading = String.valueOf(d.getAttribute("content-desc"));
                    System.out.println("[MT] duration drum " + drum + " after " + drag + " drag(s): '" + reading + "'");
                    if (reading.startsWith("2 ") || drag == 6) break;
                    Rectangle r = d.getRect();
                    int x = r.getX() + r.getWidth() / 2, y = r.getY() + r.getHeight() / 2;
                    driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", y,
                            "endX", x, "endY", y - DRUM_DRAG_PX, "speed", 300));
                    final int index = drum;
                    wait.waitUntilTrue("duration drum moved", 3, () -> {
                        List<WebElement> now = driver.findElements(DURATION_DRUMS);
                        return now.size() > index && !reading.equals(now.get(index).getAttribute("content-desc"));
                    });
                }
            }
            capture("duration-set", true, 1);
            tapCentre(wait.firstOrNull(DURATION_APPLY));
            boolean applied = wait.waitUntilTrue("duration applied", 5, () -> !wait.isPresent(DURATION_APPLY));
            System.out.println("[MT] duration Apply closed the popup: " + applied);
            capture("after-duration", true, 1);
        } catch (Exception e) {
            System.out.println("[MT] setting the duration failed: " + e.getMessage());
        }
    }

    /** Apply normally closed it already; otherwise its X (durationSelector_closeButton). */
    private void closeDurationPopup() {
        if (!wait.isPresent(DURATION_APPLY)) return;
        WebElement x = wait.firstOrNull(DURATION_CLOSE);
        if (x != null) tapCentre(x); else tapScrim();
        boolean closed = wait.waitUntilTrue("duration popup closed", 5, () -> !wait.isPresent(DURATION_APPLY));
        System.out.println("[MT] duration popup closed by " + (x != null ? "durationSelector_closeButton" : "the scrim")
                + ": " + closed);
    }

    private java.util.Set<String> idsOnScreen() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (WebElement e : driver.findElements(ANY_ID)) {
            try { ids.add(e.getAttribute("resource-id")); } catch (Exception stale) { /* skip */ }
        }
        return ids;
    }

    private WebElement dialogButton(String label) {
        WebElement b = wait.firstOrNull(AppiumBy.accessibilityId(label));
        if (b == null) b = wait.firstOrNull(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + label + "\")"));
        if (b == null) b = wait.firstOrNull(AppiumBy.accessibilityId(label.toUpperCase()));
        return b;
    }

    private void backTo(java.util.function.BooleanSupplier arrived, String where) {
        if (arrived.getAsBoolean()) return;
        WebElement back = wait.firstOrNull(ANY_BACK_BTN);
        if (back != null) tapCentre(back); else nav.clickAppBarBackArrow();
        if (!wait.waitUntilTrue("back to " + where, 10, arrived)) {
            System.out.println("[MT] did not get back to " + where + " — on " + labelsOnScreen());
        }
    }

    private boolean onTracker() {
        return wait.isPresent(TRACKER_ADD);
    }

    private void tapCentre(WebElement e) {
        if (e == null) throw new IllegalStateException("Nothing to tap on " + screen + ": " + labelsOnScreen());
        Rectangle r = e.getRect();
        driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 2,
                "y", r.getY() + r.getHeight() / 2));
    }

    /** Above every sheet, dialog and dropdown: the scrim strip under the status bar. */
    private void tapScrim() {
        Dimension size = driver.manage().window().getSize();
        driver.executeScript("mobile: clickGesture", Map.of("x", size.getWidth() / 2, "y", (int) (size.getHeight() * 0.12)));
    }

    private WebElement findScrolling(By locator, int swipes) {
        for (int i = 0; i <= swipes; i++) {
            WebElement e = wait.firstOrNull(locator);
            if (e != null) return e;
            if (i < swipes) swipe(0.70, 0.45);
        }
        return null;
    }

    private void scrollToTop() {
        for (int i = 0; i < 14; i++) {
            String before = signature();
            swipe(0.30, 0.75);
            if (signature().equals(before)) return;
        }
    }

    /** Drags in the left gutter: a drag that starts on a text field is swallowed by it. */
    private void swipe(double fromRatio, double toRatio) {
        Dimension size = driver.manage().window().getSize();
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", 12, "startY", (int) (size.getHeight() * fromRatio),
                "endX", 12, "endY", (int) (size.getHeight() * toRatio), "speed", 1200));
    }

    private void waitForChange(String before, int seconds) {
        wait.waitUntilTrue("screen change", seconds, () -> !signature().equals(before));
    }

    // ── capture and output ───────────────────────────────────────────────────

    /** When {@code opened}: dumps the screen (and up to {@code stops - 1} more a step further down) and collects. */
    private boolean capture(String name, boolean opened, int stops) throws Exception {
        if (!opened) return miss(name);
        screen = name;
        captured.add(name);
        String previous = "";
        for (int stop = 0; stop < stops; stop++) {
            collect();
            Files.writeString(OUT.resolve(name + "-" + stop + ".xml"), driver.getPageSource());
            String now = signature();
            if (now.equals(previous)) break;
            previous = now;
            if (stop < stops - 1) swipe(0.70, 0.45);
        }
        System.out.println("[MT] captured " + name);
        return true;
    }

    private boolean miss(String name) {
        missed.add(name);
        System.out.println("[MT] MISSED " + name + " — on screen: " + labelsOnScreen());
        return false;
    }

    /**
     * Every node of one page source with its attributes. Pass 2 read each attribute of each element in its own call
     * (~60 ms each), hundreds per check on the long lists, and spent 45 min; one page source is one call.
     */
    private List<Map<String, String>> nodes() {
        List<Map<String, String>> out = new ArrayList<>();
        java.util.regex.Matcher node = NODE.matcher(driver.getPageSource());
        while (node.find()) {
            Map<String, String> attrs = new LinkedHashMap<>();
            attrs.put("class", node.group(1));
            java.util.regex.Matcher a = ATTR.matcher(node.group(2));
            while (a.find()) attrs.put(a.group(1), unescape(a.group(2)));
            out.add(attrs);
        }
        return out;
    }

    private static String unescape(String v) {
        return v.replace("&#10;", "\n").replace("&quot;", "\"").replace("&apos;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }

    private static int top(Map<String, String> node) {
        java.util.regex.Matcher m = TOP.matcher(node.getOrDefault("bounds", ""));
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    private String signature() {
        StringBuilder sb = new StringBuilder();
        for (Map<String, String> n : nodes()) {
            String desc = n.getOrDefault("content-desc", "");
            if (desc.isEmpty() || desc.matches("(?s).*(Wifi|Battery|Phone|notification|[0-9]{1,2}:[0-9]{2}).*")) continue;
            sb.append(desc, 0, Math.min(24, desc.length())).append('@').append(top(n)).append(';');
        }
        return sb.toString();
    }

    private String labelsOnScreen() {
        List<String> out = new ArrayList<>();
        for (Map<String, String> n : nodes()) {
            String d = n.getOrDefault("content-desc", "");
            if (!d.isBlank()) out.add(trim(d));
            if (out.size() >= 15) break;
        }
        return out.toString();
    }

    private void collect() {
        for (Map<String, String> n : nodes()) {
            String id = n.getOrDefault("resource-id", "");
            String desc = n.getOrDefault("content-desc", "");
            String cls = n.get("class").replace("android.widget.", "w.").replace("android.view.", "v.");
            if (!id.isEmpty() && !id.startsWith("com.android") && !id.startsWith("android") && !seen.containsKey(id)) {
                seen.put(id, String.format("%-52s screen=%-28s class=%-22s desc=%-34s hint=%s",
                        id, screen, cls, trim(desc), trim(n.getOrDefault("hint", ""))));
            }
            if (!desc.isBlank()) labels.putIfAbsent(desc.trim().replace('\n', '/'), screen + "  " + cls);
        }
    }

    /** Every clickable node with its id, label and bounds — the sheets without ids are tapped by these. */
    private void listClickables(String name) throws Exception {
        List<String> lines = new ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[@clickable='true']"))) {
            try {
                lines.add(String.format("class=%-26s id=%-44s desc=%-40s bounds=%s",
                        e.getAttribute("className"), e.getAttribute("resource-id"),
                        trim(e.getAttribute("content-desc")), e.getAttribute("bounds")));
            } catch (Exception stale) { /* skip */ }
        }
        Files.write(OUT.resolve(name + "-clickables.txt"), lines);
    }

    private String trim(String v) {
        if (v == null) return "";
        v = v.replace('\n', '/');
        return v.length() > 40 ? v.substring(0, 40) + "…" : v;
    }

    private void report() throws Exception {
        Files.write(OUT.resolve("ids.txt"), new ArrayList<>(seen.values()));
        List<String> labelLines = new ArrayList<>();
        labels.forEach((desc, where) -> labelLines.add(String.format("%-70s %s", desc, where)));
        Files.write(OUT.resolve("labels.txt"), labelLines);
        List<String> summary = new ArrayList<>();
        summary.add("captured: " + captured);
        summary.add("missed:   " + missed);
        Files.write(OUT.resolve("summary.txt"), summary);
        System.out.println("[MT] ids " + seen.size() + ", labels " + labels.size() + ", captured " + captured.size()
                + ", missed " + missed + " — written to " + OUT.toAbsolutePath());
    }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[MT] login ok: " + login.isLoginSuccessful());
    }
}

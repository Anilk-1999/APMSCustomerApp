package pageObject.configurations.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.Map;

/**
 * The Control Plan screen of the Production machine form (QA build 1.0.22), reached from the form's
 * "Control Plan" button. It replaced the form's Quality and Setup sections.
 *
 * Two sections of cards — Approvals (First Piece Approval, Setup Verification, In-Process Quality
 * Check) and Entries (Rejection Entry, Scrap Entry). Tapping a card opens its "Edit <card>" editor
 * with its own on/off toggle, its event(s), and for approvals the approver and evidence settings.
 * "Saved when the machine is added": nothing is stored until the machine form is submitted.
 *
 * No toggle on these screens publishes its position (checked="false" always), so state is read from
 * what the app does show: the editor's "Turn on <card> to edit ..." notice while a card is off, and
 * each card's summary line ("2 of 7 events · 0 mandatory") on the Control Plan screen.
 */
public class MachineControlPlanPage extends MachineCreatePage {

    public MachineControlPlanPage(AndroidDriver driver) { super(driver); }

    /** Card name -> the code the app builds the card's ids from. */
    public static final Map<String, String> CARD_CODES = Map.of(
            "First Piece Approval", "FPI",
            "Setup Verification", "SVA",
            "In-Process Quality Check", "IPQC",
            "Rejection Entry", "REJ",
            "Scrap Entry", "SCRAP");

    /** Event caption -> the key in its toggle id (controlPlan_enableToggle_<card>_<key>). */
    private static final Map<String, String> EVENT_KEYS = Map.ofEntries(
            Map.entry("Setup to Production", "product_setup"),
            Map.entry("Operator Change", "operator_change"),
            Map.entry("Product Change", "product_change"),
            Map.entry("Manual Button", "manual_button"),
            Map.entry("Exit From Production", "exit_from_production"),
            Map.entry("Exit From Setup", "exit_from_setup"),
            Map.entry("Production To Setup", "production_to_setup"),
            Map.entry("Tentative Reason", "tentative_reason"),
            Map.entry("Actual Reason", "actual_reason"),
            Map.entry("Idle to Production", "idle_to_production"));

    protected static final By CONTROL_PLAN_BTN = Locators.id("addMachine_controlPlanBtn");
    protected static final By PLAN_APPROVALS   = Locators.id("controlPlan_section_approvals");
    protected static final By PLAN_ENTRIES     = Locators.id("controlPlan_section_entries");
    protected static final By PLAN_DONE        = Locators.id("controlPlan_updateBtn");
    protected static final By PLAN_BACK        = Locators.id("controlPlan_backBtn");
    protected static final By EDITOR_CLOSE     = Locators.id("popupTitle_close");
    protected static final By APPROVAL_DONE    = Locators.id("controlPlan_approvalDoneBtn");
    protected static final By EVENTS_DONE      = Locators.id("controlPlan_eventsDoneBtn");

    // ── the form's Control Plan button ───────────────────────────────────────

    public void openControlPlan() {
        scrollFormToBy(CONTROL_PLAN_BTN);
        tapRequired(CONTROL_PLAN_BTN, "the form's Control Plan button");
        if (!elementUtils.waitForPresence(PLAN_APPROVALS, 15)) {
            throw new IllegalStateException("The Control Plan screen did not open. On screen: " + visibleMessages());
        }
    }

    public boolean isControlPlanOpen() { return elementUtils.waitForPresence(PLAN_APPROVALS, 10); }

    public boolean isControlPlanClosed() { return elementUtils.waitForAbsence(PLAN_APPROVALS, 10); }

    /** Done shows only once something on the plan has changed; an untouched plan has none. */
    public boolean isDoneVisible() { return elementUtils.waitForPresence(PLAN_DONE, 5); }

    public boolean isDoneHidden() { return !elementUtils.waitForPresence(PLAN_DONE, 2); }

    public void clickDone() { tapRequired(PLAN_DONE, "the Control Plan's Done button"); }

    public void clickBack() { tapRequired(PLAN_BACK, "the Control Plan's back arrow"); }

    /** "Approvals" or "Entries" -> its label: the title, a line break, then the explanation. */
    public String sectionText(String section) {
        By by = "Entries".equals(section) ? PLAN_ENTRIES : PLAN_APPROVALS;
        WebElement el = revealOnPlan(by);
        return el == null ? null : el.getAttribute("content-desc");
    }

    public String cardName(String card)        { return planText("controlPlan_box_", card); }

    public String cardDescription(String card) { return planText("controlPlan_desc_", card); }

    public String cardSummary(String card)     { return planText("controlPlan_summary_", card); }

    private String planText(String idPrefix, String card) {
        WebElement el = revealOnPlan(Locators.id(idPrefix + code(card)));
        return el == null ? null : el.getAttribute("content-desc");
    }

    /** The Control Plan screen scrolls; the Entries cards start below the fold. */
    protected WebElement revealOnPlan(By by) {
        for (int step = 0; step < 6; step++) {
            WebElement el = elementUtils.waitForFirst(by, step == 0 ? 3 : 1);
            if (el != null && el.getRect().getY() < viewport().getHeight() * 0.85) return el;
            dragScreen(step < 3 ? 0.70 : 0.35, step < 3 ? 0.40 : 0.65);   // down three times, then back up
        }
        return elementUtils.firstOrNull(by);
    }

    // ── a card's editor ──────────────────────────────────────────────────────

    public void openCard(String card) {
        WebElement box = revealOnPlan(Locators.id("controlPlan_box_" + code(card)));
        if (box == null) throw new NoSuchElementException("No \"" + card + "\" card on the Control Plan");
        Rectangle r = box.getRect();
        tapAt(r.getX() + r.getWidth() / 3, r.getY() + r.getHeight() / 2);   // clear of the card's toggle
        if (!isEditorOpen(card)) {
            throw new IllegalStateException("The \"" + card + "\" editor did not open. On screen: " + visibleMessages());
        }
    }

    public boolean isEditorOpen(String card) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId("Edit " + card), 10);
    }

    public boolean isEditorClosed(String card) {
        return elementUtils.waitForAbsence(AppiumBy.accessibilityId("Edit " + card), 10);
    }

    /** The notice an editor shows while its card is off: "Turn on <card> to edit it / its events". */
    public boolean isEditorLocked(String card) {
        return elementUtils.isPresent(Locators.descriptionStartingWith("Turn on " + card + " to edit"));
    }

    public String editorNotice(String card) {
        WebElement el = elementUtils.waitForFirst(Locators.descriptionStartingWith("Turn on " + card + " to edit"), 3);
        return el == null ? null : el.getAttribute("content-desc");
    }

    /** Drives the editor's own toggle to the wanted position, read back through the lock notice. */
    public void setCardOn(String card, boolean on) {
        By toggle = Locators.id("controlPlan_popupToggle_" + code(card));
        for (int attempt = 0; attempt < 2; attempt++) {
            if (isEditorLocked(card) != on) return;
            tapRequired(toggle, "the \"" + card + "\" editor's toggle");
            boolean wantedNotice = !on;
            if (elementUtils.waitUntilTrue("\"" + card + "\" " + (on ? "on" : "off"), 3,
                    () -> isEditorLocked(card) == wantedNotice)) return;
        }
        throw new IllegalStateException("\"" + card + "\" did not turn " + (on ? "on" : "off") + " after two taps");
    }

    /** Flips one event toggle; its position is read back from the card summary after Done. */
    public void toggleEvent(String card, String event) {
        String key = EVENT_KEYS.get(event);
        if (key == null) throw new IllegalArgumentException("No event \"" + event + "\" is known");
        By toggle = Locators.id("controlPlan_enableToggle_" + code(card) + "_" + key);
        WebElement el = revealInEditor(toggle);
        if (el == null) throw new NoSuchElementException("The \"" + card + "\" editor has no \"" + event + "\" event");
        Rectangle r = el.getRect();
        tapAt(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
    }

    /** Self, Team or Role — the approver buttons carry their own labels. */
    public void chooseApprover(String approver) {
        WebElement button = revealInEditor(AppiumBy.accessibilityId(approver));
        if (button == null) throw new NoSuchElementException("No \"" + approver + "\" approver option");
        tapElementRealistic(button);
    }

    public boolean isEditorShowing(String text) {
        return revealInEditor(Locators.descriptionStartingWith(text)) != null;
    }

    public void clickEditorDone() {
        WebElement done = revealInEditor(APPROVAL_DONE);
        if (done == null) done = revealInEditor(EVENTS_DONE);
        if (done == null) throw new NoSuchElementException("The card editor shows no Done button");
        tapElementRealistic(done);
    }

    public void closeEditor() { tapRequired(EDITOR_CLOSE, "the card editor's close X"); }

    /** The editor is a scrolling popup; its later events and Done sit below the fold. */
    protected WebElement revealInEditor(By by) {
        for (int step = 0; step < 5; step++) {
            WebElement el = elementUtils.waitForFirst(by, step == 0 ? 3 : 1);
            if (el != null) return el;
            dragScreen(0.70, 0.45);
        }
        return null;
    }

    /** A W3C finger drag: ~0.7 s and the exact distance (mobile: dragGesture costs ~3 s a call). */
    protected void dragScreen(double fromRatio, double toRatio) {
        int x = viewport().getWidth() / 2;
        org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(),
                x, (int) (viewport().getHeight() * fromRatio)));
        drag.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(java.time.Duration.ofMillis(300), org.openqa.selenium.interactions.PointerInput.Origin.viewport(),
                x, (int) (viewport().getHeight() * toRatio)));
        drag.addAction(new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(60)));
        drag.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(java.util.List.of(drag));
    }

    // ── mandatory events (Entries) ───────────────────────────────────────────

    /** An Entries event's "mandatory" switch: the HMI operator must then enter the value at that event. */
    public void makeMandatory(String card, String event) {
        By toggle = Locators.id("controlPlan_mandateToggle_" + code(card) + "_" + eventKey(event));
        WebElement el = revealInEditor(toggle);
        if (el == null) {
            throw new NoSuchElementException("The \"" + card + "\" editor has no mandatory switch for \"" + event + "\". On screen: " + visibleMessages());
        }
        Rectangle r = el.getRect();
        tapAt(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
    }

    private static String eventKey(String event) {
        String key = EVENT_KEYS.get(event);
        if (key == null) throw new IllegalArgumentException("Test setup problem, not an app defect: no Control Plan event \"" + event + "\" is known");
        return key;
    }

    /** Cards read off the Control Plan screen: name -> the code in its ids, in screen order. */
    private static final Map<String, String> FOUND_CODES = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>());
    private static final By CARD_BOXES = Locators.idMatching("controlPlan_box_.+");

    /**
     * Every card the open Control Plan screen lists, in screen order - found on the screen (controlPlan_box_<CODE>, its
     * name the first line of its label), never listed in code or feature (user, 2026-11-18: "today there are 5 options,
     * tomorrow there may be more"). Read once per run; the screen is walked down until two looks add no card.
     */
    public java.util.List<String> cards() {
        synchronized (FOUND_CODES) {
            if (!FOUND_CODES.isEmpty()) return new java.util.ArrayList<>(FOUND_CODES.keySet());
        }
        Map<String, String> found = new java.util.LinkedHashMap<>();
        int quiet = 0;
        for (int look = 0; look < 8 && quiet < 2; look++) {
            int before = found.size();
            for (WebElement box : driver.findElements(CARD_BOXES)) {
                String id = String.valueOf(box.getAttribute("resource-id"));
                String code = id.substring(id.indexOf("controlPlan_box_") + "controlPlan_box_".length());
                String name = String.valueOf(box.getAttribute("content-desc")).split("\n")[0].trim();
                if (!name.isEmpty() && !name.equals("null")) found.putIfAbsent(name, code);
            }
            quiet = found.size() == before ? quiet + 1 : 0;
            if (quiet < 2) dragScreen(0.70, 0.40);
        }
        if (found.isEmpty()) throw new IllegalStateException("The Control Plan screen shows no cards. On screen: " + visibleMessages());
        FOUND_CODES.putAll(found);
        System.out.println("[MachineControlPlan] cards on the screen: " + found);
        return new java.util.ArrayList<>(found.keySet());
    }

    /** Every card's summary line, card -> "2 of 7 events · 1 mandatory". */
    public Map<String, String> allSummaries() {
        Map<String, String> summaries = new java.util.LinkedHashMap<>();
        for (String card : cards()) summaries.put(card, cardSummary(card));
        return summaries;
    }

    // ── the SAVED plan: Machines list -> long press -> Action Menus -> Control Plan ──

    public void openSavedControlPlan(String machine) {
        // the list holds 20+ machines and the new one is not on the first screen: search for it and press it WHILE the list
        // is filtered (searchAndCountRecords closes the search again before it returns)
        exitSearch();
        searchRecord(machine);
        longPressRecord(machine);
        if (!elementUtils.waitForPresence(ACTION_MENUS_SHEET, 10)) {
            throw new IllegalStateException("Long-pressing \"" + machine + "\" opened no Action Menus. On screen: " + visibleMessages());
        }
        openSubscriptionFromActionMenus(Locators.id("confBottomSheet_controlPlan"), "Control Plan", PLAN_APPROVALS);
    }

    private pageObject.insights.machines.ProductionPlanMachineControlPlanPage reader() {
        return new pageObject.insights.machines.ProductionPlanMachineControlPlanPage(driver);
    }

    /** The saved card's master switch, read from its colour (the switches publish no state). */
    public boolean savedCheckOn(String card) { return reader().machineSwitchOn(card); }

    public String savedSummary(String card) { return reader().machineSummary(card); }

    /**
     * The saved card's events, read in its editor and closed with the X (nothing changes): "on" = the events switched on,
     * "mandatory" = those whose mandatory switch is on.
     */
    public Map<String, java.util.List<String>> savedEvents(String card) {
        pageObject.insights.machines.ProductionPlanMachineControlPlanPage r = reader();
        r.openEvents(card);
        Map<String, Boolean> states = r.eventStates(card);
        java.util.List<String> on = new java.util.ArrayList<>();
        java.util.List<String> mandatory = new java.util.ArrayList<>();
        for (Map.Entry<String, String> e : EVENT_KEYS.entrySet()) {
            if (Boolean.TRUE.equals(states.get("controlPlan_enableToggle_" + code(card) + "_" + e.getValue()))) on.add(e.getKey());
            if (Boolean.TRUE.equals(states.get("controlPlan_mandateToggle_" + code(card) + "_" + e.getValue()))) mandatory.add(e.getKey());
        }
        java.util.Collections.sort(on);
        java.util.Collections.sort(mandatory);
        closeEditor();
        if (!elementUtils.waitForAbsence(EDITOR_CLOSE, 8)) {
            throw new IllegalStateException("The saved \"" + card + "\" editor did not close with its X. On screen: " + visibleMessages());
        }
        return Map.of("on", on, "mandatory", mandatory);
    }

    protected static String code(String card) {
        String code = FOUND_CODES.getOrDefault(card, CARD_CODES.get(card));
        if (code == null) throw new IllegalArgumentException("No Control Plan card \"" + card + "\" (found on the screen: " + FOUND_CODES.keySet() + ")");
        return code;
    }
}

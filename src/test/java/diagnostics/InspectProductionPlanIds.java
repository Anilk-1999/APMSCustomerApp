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
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — walks the Production Plan (job sheet) screens of qa.52 and records every id and label per screen:
 * Insights > Machines, a machine's view (M2) and its Production Plan widget, the "+" add menu, the Add Production Plan
 * form with its product sheet, Add New Product popup, raw material sheet and Control Plan (Reminder) screen, the six
 * plan lists, a plan's view, the swipe actions with their Reschedule and Cancel popups, and the dashboard Plan tab.
 *
 * Read-only: the only Submit tapped is on a form with empty dates (validation blocks it); popups close with their X,
 * forms are left with "Yes, Exit". Fails at the end when a screen never opened.
 *
 *   mvn test -Dtest=InspectProductionPlanIds -Dudid=emulator-5554 -DdevicePin=1234 [-Dpp.parts=drawer,fab,form,lists,plantab]
 */
public class InspectProductionPlanIds {

    private static final Path OUT = Paths.get("target", "ids", "production-plan");
    private static final Pattern NODE = Pattern.compile("<([\\w.$]+)\\s([^>]*?)/?>");
    private static final Pattern ATTR = Pattern.compile("([\\w:-]+)=\"([^\"]*)\"");
    private static final Pattern TOP = Pattern.compile("\\[\\d+,(\\d+)\\]");
    private static final By ANY_ID = AppiumBy.xpath("//*[string-length(@resource-id)>0]");
    private static final By ANY_BACK = Locators.idMatching(".*_backBtn|.*_backButton");
    private static final By FAB = Locators.id("machine2Page_addFabBtn");
    private static final By SECTION_ADD = Locators.id("m2ProductionPlan_addBtn");
    private static final By NEW_CELL = Locators.id("m2ProductionPlan_newJobCell");
    private static final By FORM_SUBMIT = Locators.id("addNewPlan_submitBtn");
    private static final By FORM_START = Locators.id("addNewPlan_scheduleStartDateField");
    private static final By FORM_END = Locators.id("addNewPlan_scheduleEndDateField");
    private static final By EXIT_CONFIRM = Locators.idMatching("jobAlert_confirmExitBtn|backPop_confirmExitBtn");
    private static final By ANY_CLOSE = Locators.idMatching(".*_closeBtn|.*_closeButton|popupTitleMain_close|popupTitle_close");
    private static final By PLAN_CARD = Locators.idMatching("m2PlanWidget_viewCard_.*|jobSheetWidget_viewCard_.*");
    private static final String MACHINE_CARD = System.getProperty("pp.machineCard", "allMachines_machineCard_5");
    private static final List<String> PARTS = List.of(System.getProperty("pp.parts", "drawer,fab,form,lists,plantab").split(","));
    private static final String[][] CELLS = {
            {"new", "m2ProductionPlan_newJobCell"},
            {"inprogress", "m2ProductionPlan_inprogressJobCell"},
            {"onhold", "m2ProductionPlan_onHoldJobCell"},
            {"template", "m2ProductionPlan_templateJobCell"},
            {"completed", "m2ProductionPlan_completedJobCell"},
            {"cancelled", "m2ProductionPlan_cancelledJobCell"},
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
    public void dumpProductionPlanScreens() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            wait = new ElementUtils(driver);
            nav = new UserCreatePage(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            wait.waitForPresence(Locators.PROFILE_BUTTON, 30);
            if (PARTS.contains("drawer")) guarded("drawer route", this::drawerRoute);
            if (guarded("machine view", this::machineView)) {
                if (PARTS.contains("fab")) { guarded("add menu", this::addMenu); backToMachineView(); }
                if (PARTS.contains("form")) { guarded("add form", this::addForm); backToMachineView(); }
                if (PARTS.contains("lists")) { guarded("plan lists", this::planLists); backToMachineView(); }
                if (PARTS.contains("swipe")) { guarded("swipe actions", this::newListSwipe); backToMachineView(); }
                if (PARTS.contains("templateform")) { guarded("template form", this::templateForm); backToMachineView(); }
                if (PARTS.contains("cp2")) { guarded("control plan rows", this::controlPlanRows); backToMachineView(); }
                if (PARTS.contains("config")) {
                    guarded("machine control plan", this::machineControlPlan); backToMachineView();
                    guarded("product and ppp", this::productPppControlPlan); backToMachineView();
                }
            }
            if (PARTS.contains("plantab")) guarded("plan tab", this::planTab);
        } finally {
            report();
            base.quitDriver();
        }
        if (!missed.isEmpty()) throw new AssertionError("Screens never opened: " + missed + " — captured: " + captured);
    }

    // ── routes ───────────────────────────────────────────────────────────────

    private void drawerRoute() throws Exception {
        nav.clickOnProfileIcon();
        if (!capture("drawer", wait.waitForPresence(Locators.id("drawerComponent_menuItem_Machines"), 10), 1)) return;
        listClickables("drawer");
        String before = signature();
        tapCentre(wait.firstOrNull(Locators.id("drawerComponent_menuItem_Machines")));
        waitForChange(before, 10);
        capture("drawer-machines", wait.waitForPresence(Locators.idMatching("machinePage_tab_.*"), 15), 1);
        nav.clickOnProfileIcon();
        WebElement plan = wait.waitForPresence(Locators.id("drawerComponent_menuItem_Plan"), 10)
                ? wait.firstOrNull(Locators.id("drawerComponent_menuItem_Plan")) : null;
        if (plan == null) { miss("drawer Plan tile"); return; }
        before = signature();
        tapCentre(plan);
        waitForChange(before, 10);
        capture("drawer-plan", true, 2);
        listClickables("drawer-plan");
    }

    private void machineView() throws Exception {
        WebElement machinesTab = wait.firstOrNull(Locators.id("dashboardPage_navMachines"));
        if (machinesTab == null) throw new IllegalStateException("no dashboardPage_navMachines on " + labelsOnScreen());
        tapCentre(machinesTab);
        if (!capture("machines-tab", wait.waitForPresence(Locators.idMatching("machinePage_tab_.*"), 15), 1)) return;
        if (!wait.waitForPresence(Locators.idMatching("allMachines_machineCard_.*"), 30)) throw new IllegalStateException("no machine cards after 30 s");
        WebElement card = findScrolling(Locators.id(MACHINE_CARD), 8);
        if (card == null) throw new IllegalStateException("no " + MACHINE_CARD + " on the Machines tab");
        tapCentre(card);
        if (!capture("m2-top", wait.waitForPresence(FAB, 20), 1)) throw new IllegalStateException("machine view did not open");
        WebElement cell = findScrolling(NEW_CELL, 14);
        if (!capture("m2-production-plan", cell != null, 2)) throw new IllegalStateException("no Production Plan widget");
        listClickables("m2-production-plan");
    }

    private void addMenu() throws Exception {
        String before = signature();
        tapCentre(wait.firstOrNull(FAB));
        waitForChange(before, 8);
        if (!capture("m2-add-menu", wait.waitForPresence(Locators.idMatching("machine2Page_addMenuItem_.*"), 6), 1)) return;
        listClickables("m2-add-menu");
        WebElement item = wait.firstOrNull(Locators.descriptionContaining("Production Plan"));
        if (item == null) { miss("Production Plan item in the add menu"); tapScrim(); return; }
        tapCentre(item);
        capture("form-from-add-menu", wait.waitForPresence(FORM_SUBMIT, 15), 1);
        leaveForm();
    }

    // ── the Add Production Plan form ─────────────────────────────────────────

    private void addForm() throws Exception {
        WebElement add = findScrolling(SECTION_ADD, 6);
        if (add == null) { miss("Production Plan section +"); return; }
        tapCentre(add);
        if (!capture("form", wait.waitForPresence(FORM_SUBMIT, 15), 1)) return;
        sweep("form");
        scrollToTop();

        tapCentre(wait.firstOrNull(FORM_SUBMIT));
        capture("form-empty-submit", wait.waitForPresence(Locators.descriptionContaining("required"), 8), 1);
        sweep("form-empty-submit");
        scrollToTop();

        WebElement template = findScrolling(Locators.id("addNewPlan_templateSwitch"), 4);
        if (template != null) {
            tapCentre(template);
            capture("form-template-on", wait.waitForPresence(Locators.id("addNewPlan_templateNameField"), 6), 2);
            tapCentre(findScrolling(Locators.id("addNewPlan_templateSwitch"), 4));
            wait.waitUntilTrue("template fields gone", 6, () -> !wait.isPresent(Locators.id("addNewPlan_templateNameField")));
        } else {
            miss("template switch");
        }
        scrollToTop();

        pickDate("start", FORM_START, true);
        pickDate("end", FORM_END, false);

        productSheet();
        rawMaterialSheet();
        controlPlan();
        leaveForm();
    }

    private void pickDate(String name, By field, boolean accept) throws Exception {
        WebElement f = findScrolling(field, 4);
        if (f == null) { miss(name + " date field"); return; }
        tapCentre(f);
        if (!capture(name + "-calendar", wait.waitUntilTrue(name + " calendar", 8, () -> dialogButton("OK") != null), 1)) return;
        listClickables(name + "-calendar");
        if (!accept) {
            tapCentre(dialogButton("Cancel"));
            wait.waitUntilTrue(name + " calendar closed", 5, () -> dialogButton("OK") == null);
            return;
        }
        String calendar = signature();
        tapCentre(dialogButton("OK"));
        waitForChange(calendar, 6);
        if (capture(name + "-clock", dialogButton("OK") != null, 1)) {
            listClickables(name + "-clock");
            tapCentre(dialogButton("OK"));
            wait.waitUntilTrue(name + " clock closed", 6, () -> dialogButton("OK") == null);
        }
        capture("form-after-" + name, true, 1);
    }

    private void productSheet() throws Exception {
        WebElement add = findScrolling(Locators.id("addNewPlan_addProductBtn"), 6);
        if (add == null) { miss("Add Products +"); return; }
        tapCentre(add);
        if (!capture("product-sheet", wait.waitForPresence(Locators.idMatching("productSheet_.*"), 10), 1)) return;
        listClickables("product-sheet");
        sweepSheet("product-sheet");

        WebElement plus = wait.firstOrNull(Locators.idMatching("productSheet_addProductBtn.*"));
        if (plus != null) {
            Set<String> before = idsOnScreen();
            tapCentre(plus);
            if (capture("new-product-popup", wait.waitForPresence(Locators.description("Add New Product"), 10), 1)) {
                listClickables("new-product-popup");
                WebElement close = wait.firstOrNull(Locators.id("popupTitleMain_close"));
                if (close == null) close = firstNewCloser(before);
                tapCentre(close);
                wait.waitUntilTrue("new product popup closed", 8, () -> !wait.isPresent(Locators.description("Add New Product")));
            }
        } else {
            miss("productSheet_addProductBtn");
        }

        WebElement item = wait.firstOrNull(Locators.idMatching("productSheet_(un)?subscribedItem_.*"));
        if (item == null) { miss("a product in the sheet"); tapCentre(wait.firstOrNull(Locators.id("productSheet_closeBtn"))); return; }
        System.out.println("[PP] picking product " + trim(item.getAttribute("content-desc")) + " " + item.getAttribute("resource-id"));
        tapCentre(item);
        capture("product-sheet-selected", true, 1);
        tapCentre(wait.firstOrNull(Locators.id("productSheet_submitBtn")));
        if (capture("form-with-product", wait.waitForPresence(Locators.idMatching("addNewPlan_targetQuantityField_.*"), 10), 1)) sweep("form-with-product");
    }

    private void rawMaterialSheet() throws Exception {
        WebElement add = findScrolling(Locators.idMatching("addNewPlan_addRawMaterialBtn_.*"), 8);
        if (add == null) { miss("Raw Materials +"); return; }
        tapCentre(add);
        By sheet = Locators.idMatching("rawMaterialBottomSheet_.*|rawMaterialSelection_.*");
        if (!capture("rm-sheet", wait.waitForPresence(sheet, 10), 1)) return;
        listClickables("rm-sheet");
        WebElement item = wait.firstOrNull(Locators.idMatching("rawMaterialBottomSheet_rawItem_.*|rawMaterialSelection_item(Checkbox|Row)_.*"));
        if (item == null) { miss("a raw material in the sheet"); tapScrim(); return; }
        tapCentre(item);
        capture("rm-sheet-selected", true, 1);
        listClickables("rm-sheet-selected");
        WebElement submit = wait.firstOrNull(Locators.idMatching("rawMaterialBottomSheet_submitButton|rawMaterialSelection_submitBtn"));
        if (submit == null) { miss("raw material sheet submit"); tapScrim(); return; }
        tapCentre(submit);
        if (capture("form-with-rm", wait.waitForPresence(Locators.idMatching("addNewPlan_rmSerialNoField_.*"), 10), 1)) sweep("form-with-rm");
    }

    private void controlPlan() throws Exception {
        WebElement row = findScrolling(Locators.descriptionStartingWith("Control Plan"), 8);
        if (row == null) { miss("Control Plan (Reminder) row"); return; }
        tapCentre(row);
        if (!capture("cp", wait.waitForPresence(Locators.idMatching("jsCp_.*"), 10), 1)) return;
        listClickables("cp");
        sweep("cp");
        scrollToTop();
        WebElement back = wait.firstOrNull(Locators.id("jsCp_backBtn"));
        if (back == null) back = wait.firstOrNull(ANY_BACK);
        String before = signature();
        tapCentre(back);
        waitForChange(before, 6);
        if (wait.isPresent(EXIT_CONFIRM) || wait.isPresent(Locators.descriptionContaining("Discard"))) {
            capture("cp-leave-alert", true, 1);
            listClickables("cp-leave-alert");
            WebElement confirm = wait.firstOrNull(EXIT_CONFIRM);
            if (confirm != null) tapCentre(confirm);
        }
        capture("form-after-cp", wait.waitForPresence(FORM_SUBMIT, 8), 1);
    }

    private void leaveForm() throws Exception {
        if (!wait.isPresent(FORM_SUBMIT)) return;
        WebElement back = wait.firstOrNull(ANY_BACK);
        if (back == null) { miss("the form's back arrow"); nav.clickAppBarBackArrow(); }
        else { System.out.println("[PP] form back id: " + back.getAttribute("resource-id")); tapCentre(back); }
        if (wait.waitForPresence(EXIT_CONFIRM, 5)) {
            capture("form-leave-alert", true, 1);
            listClickables("form-leave-alert");
            tapCentre(wait.firstOrNull(EXIT_CONFIRM));
        }
        wait.waitUntilTrue("form closed", 10, () -> !wait.isPresent(FORM_SUBMIT));
    }

    // ── lists, view, swipe actions ───────────────────────────────────────────

    private void planLists() throws Exception {
        for (String[] cell : CELLS) {
            WebElement c = findScrolling(Locators.id(cell[1]), 6);
            if (c == null) { miss("cell " + cell[0]); continue; }
            String before = signature();
            tapCentre(c);
            waitForChange(before, 10);
            if (!capture("list-" + cell[0], !wait.isPresent(FAB), 3)) continue;
            listClickables("list-" + cell[0]);
            scrollToTop();
            WebElement card = cell[0].equals("new") ? cardWith("New") : wait.firstOrNull(PLAN_CARD);
            if (card != null) {
                String list = signature();
                tapCentre(card);
                waitForChange(list, 10);
                if (capture("view-" + cell[0], true, 1)) sweep("view-" + cell[0]);
                backOnce();
                if (cell[0].equals("new")) swipeActions();
            } else {
                System.out.println("[PP] list " + cell[0] + " has no plan card: " + labelsOnScreen());
            }
            backToMachineView();
        }
    }

    private void swipeActions() throws Exception {
        String[][] actions = {{"reschedule", "m2PlanWidget_rescheduleBtn_.*|jobSheetWidget_rescheduleBtn_.*"},
                {"cancel", "m2PlanWidget_cancelBtn_.*|jobSheetWidget_cancelBtn_.*"},
                {"edit", "m2PlanWidget_editBtn_.*|jobSheetWidget_editBtn_.*"}};
        for (String[] action : actions) {
            WebElement card = cardWith("New");
            if (card == null) { miss("a New plan card to swipe"); return; }
            swipeLeft(card);
            By button = Locators.idMatching(action[1]);
            if (!wait.waitForPresence(button, 5)) { miss("swipe action " + action[0]); continue; }
            capture("swipe-actions", true, 1);
            listClickables("swipe-actions");
            Set<String> before = idsOnScreen();
            String list = signature();
            tapCentre(wait.firstOrNull(button));
            waitForChange(list, 8);
            if (action[0].equals("edit")) {
                if (capture("edit-form", wait.waitForPresence(FORM_SUBMIT, 10), 1)) sweep("edit-form");
                leaveForm();
                continue;
            }
            if (!capture(action[0] + "-popup", true, 1)) continue;
            listClickables(action[0] + "-popup");
            WebElement close = wait.firstOrNull(Locators.idMatching("rescheduleJob_closeBtn|cancelledJobSheet_closeBtn"));
            if (close == null) close = firstNewCloser(before);
            if (close == null) { miss(action[0] + " popup close"); tapScrim(); continue; }
            tapCentre(close);
            wait.waitUntilTrue(action[0] + " popup closed", 8, () -> !wait.isPresent(Locators.idMatching("rescheduleJob_.*|cancelledJobSheet_.*")));
        }
    }

    private void newListSwipe() throws Exception {
        WebElement c = findScrolling(NEW_CELL, 6);
        if (c == null) { miss("New cell"); return; }
        tapCentre(c);
        if (!capture("all-list", wait.waitForPresence(PLAN_CARD, 20), 1)) return;
        WebElement card = cardWith("New");
        String list = signature();
        tapCentre(card);
        waitForChange(list, 10);
        if (wait.waitForPresence(Locators.description("View Production Plan"), 10)
                && capture("view-new", wait.waitForPresence(Locators.id("addNewPlan_machineDropdown"), 20), 1)) {
            listClickables("view-new");
            sweep("view-new");
        }
        backOnce();
        if (!wait.waitForPresence(PLAN_CARD, 15)) { miss("list after the view"); return; }
        swipeActions();
    }

    private void templateForm() throws Exception {
        WebElement cell = findScrolling(Locators.id("m2ProductionPlan_templateJobCell"), 6);
        if (cell == null) { miss("Template cell"); return; }
        tapCentre(cell);
        if (!wait.waitForPresence(Locators.id("jobTemplate_addBtn"), 15)) { miss("Template list"); return; }
        tapCentre(wait.firstOrNull(Locators.id("jobTemplate_addBtn")));
        if (!capture("template-form", wait.waitForPresence(Locators.idMatching("addTemplatePlan_.*"), 15), 1)) return;
        listClickables("template-form");
        sweep("template-form");
        scrollToTop();
        WebElement submit = findScrolling(Locators.id("addTemplatePlan_submitBtn"), 4);
        if (submit != null) {
            tapCentre(submit);
            capture("template-form-empty-submit", wait.waitForPresence(Locators.descriptionContaining("required"), 8), 1);
            sweep("template-form-empty-submit");
        }
        WebElement back = wait.firstOrNull(Locators.idMatching("addTemplatePlan_backBtn|common_backButton"));
        if (back != null) tapCentre(back);
        if (wait.waitForPresence(EXIT_CONFIRM, 5)) { capture("template-leave-alert", true, 1); tapCentre(wait.firstOrNull(EXIT_CONFIRM)); }
    }

    private void controlPlanRows() throws Exception {
        WebElement add = findScrolling(SECTION_ADD, 6);
        if (add == null) { miss("Production Plan section +"); return; }
        tapCentre(add);
        if (!wait.waitForPresence(FORM_SUBMIT, 15)) { miss("form for cp2"); return; }
        tapCentre(findScrolling(Locators.id("addNewPlan_addProductBtn"), 6));
        if (!wait.waitForPresence(Locators.id("productSheet_searchField"), 10)) { miss("product sheet for cp2"); return; }
        WebElement product = wait.firstOrNull(Locators.description(System.getProperty("pp.product", "10*10 Products")));
        if (product == null) { miss("product " + System.getProperty("pp.product", "10*10 Products")); return; }
        tapCentre(product);
        capture("product-sheet-one-selected", true, 1);
        tapCentre(wait.firstOrNull(Locators.id("productSheet_submitBtn")));
        WebElement row = findScrolling(Locators.idMatching("jsCp_row_.*"), 8);
        if (row == null) { miss("jsCp_row for the product"); return; }
        capture("form-cp-row", true, 1);
        tapCentre(row);
        if (!capture("cp2", wait.waitForPresence(Locators.id("jsCp_doneBtn"), 10), 1)) return;
        listClickables("cp2");
        List<String> expanders = new ArrayList<>();
        for (Map<String, String> n : nodes()) {
            String id = n.getOrDefault("resource-id", "");
            if (id.endsWith("_expandBtn")) expanders.add(id);
        }
        int k = 0;
        for (String id : expanders) {
            k++;
            WebElement e = findScrolling(Locators.id(id), 6);
            if (e == null) { miss("expander " + id); continue; }
            String label = trim(e.getAttribute("content-desc"));
            tapCentre(e);
            waitForChange(signature(), 3);
            capture("cp2-open-" + k, true, 1);
            listClickables("cp2-open-" + k);
            sweep("cp2-open-" + k);
            if (!Boolean.getBoolean("pp.skipReasons")) popupFrom("cp2-" + k + "-reasons", Locators.descriptionContaining("Rejection Reasons"));
            popupFrom("cp2-" + k + "-scraps", Locators.descriptionMatching("(?s).*(Scrap Items|Scraps).*"));
            popupFrom("cp2-" + k + "-duration", Locators.description("Running Time"));
            System.out.println("[PP] opened " + label);
            scrollToTop();
        }
        WebElement back = wait.firstOrNull(Locators.id("jsCp_backBtn"));
        String before = signature();
        tapCentre(back);
        waitForChange(before, 6);
        if (!wait.isPresent(FORM_SUBMIT)) { capture("cp2-leave", true, 1); listClickables("cp2-leave"); }
        backToMachineView();
    }

    private boolean openActionMenu(String item) throws Exception {
        WebElement more = wait.firstOrNull(Locators.id("machine2Page_moreMenuBtn"));
        if (more == null) { miss("machine2Page_moreMenuBtn"); return false; }
        tapCentre(more);
        if (!capture("more-menu", wait.waitForPresence(Locators.description("Action Menus"), 10), 1)) return false;
        String menu = signature();
        tapCentre(wait.firstOrNull(Locators.description("Action Menus")));
        waitForChange(menu, 10);
        if (!capture("action-menus", !wait.isPresent(Locators.description("Control Plan Logs")), 1)) return false;
        listClickables("action-menus");
        sweep("action-menus");
        WebElement entry = findScrolling(Locators.descriptionMatching("(?s)" + java.util.regex.Pattern.quote(item) + "(\\nBeta)?"), 8);
        if (entry == null) entry = findScrolling(Locators.descriptionStartingWith(item + "\n"), 4);
        if (entry == null) { miss("Action Menus item " + item); tapScrim(); return false; }
        System.out.println("[PP] action menu item " + item + " id=" + entry.getAttribute("resource-id"));
        tapCentre(entry);
        return true;
    }

    private void machineControlPlan() throws Exception {
        if (!openActionMenu("Control Plan")) return;
        if (!capture("machine-cp", wait.waitForPresence(Locators.idMatching("controlPlan_.*"), 15), 1)) return;
        listClickables("machine-cp");
        sweep("machine-cp");
        for (String key : new String[] {"SVA", "IPQC", "FPI", "REJ", "SCRAP"}) {
            scrollToTop();
            WebElement summary = findScrolling(Locators.idMatching("controlPlan_summary_" + key + ".*"), 6);
            if (summary == null) { miss("controlPlan_summary_" + key); continue; }
            Set<String> before = idsOnScreen();
            String screenBefore = signature();
            tapCentre(summary);
            waitForChange(screenBefore, 8);
            if (!capture("machine-cp-edit-" + key, wait.waitForPresence(Locators.descriptionStartingWith("Edit "), 6), 1)) continue;
            listClickables("machine-cp-edit-" + key);
            popupSweep("machine-cp-edit-" + key);
            WebElement close = wait.firstOrNull(Locators.id("popupTitleMain_close"));
            if (close == null) close = firstNewCloser(before);
            if (close == null) { miss("close X of the " + key + " popup"); tapScrim(); continue; }
            tapCentre(close);
            wait.waitUntilTrue(key + " popup closed", 6, () -> !wait.isPresent(Locators.descriptionStartingWith("Edit ")));
        }
        WebElement back = wait.firstOrNull(Locators.id("controlPlan_backBtn"));
        if (back != null) tapCentre(back);
        if (wait.waitForPresence(EXIT_CONFIRM, 4)) { capture("machine-cp-leave-alert", true, 1); tapCentre(wait.firstOrNull(EXIT_CONFIRM)); }
    }

    private void productPppControlPlan() throws Exception {
        if (!openActionMenu("Product & PPP")) return;
        if (!capture("ppp-list", wait.waitForPresence(Locators.descriptionContaining("#PSA"), 15), 1)) return;
        listClickables("ppp-list");
        WebElement link = wait.firstOrNull(Locators.descriptionContaining("Control Plan (Reminder)"));
        if (link == null) { miss("Control Plan (Reminder) link on a Product & PPP card"); return; }
        String list = signature();
        tapCentre(link);
        waitForChange(list, 10);
        if (!capture("ppp-cp", wait.waitForPresence(Locators.descriptionStartingWith("Control Plan (Reminder)"), 10), 1)) return;
        listClickables("ppp-cp");
        List<String> expanders = new ArrayList<>();
        for (Map<String, String> n : nodes()) {
            String id = n.getOrDefault("resource-id", "");
            if (id.endsWith("_expandBtn") || id.contains("expand")) expanders.add(id);
        }
        System.out.println("[PP] ppp-cp expanders: " + expanders);
        int k = 0;
        for (String id : expanders) {
            WebElement e = findScrolling(Locators.id(id), 6);
            if (e == null) continue;
            tapCentre(e);
            waitForChange(signature(), 3);
            k++;
            capture("ppp-cp-open-" + k, true, 1);
            listClickables("ppp-cp-open-" + k);
            sweep("ppp-cp-open-" + k);
            scrollToTop();
        }
        backOnce();
    }

    private void popupSweep(String name) throws Exception {
        Dimension size = driver.manage().window().getSize();
        String previous = signature();
        for (int i = 1; i < 8; i++) {
            driver.executeScript("mobile: dragGesture", Map.of("startX", 30, "startY", (int) (size.getHeight() * 0.80),
                    "endX", 30, "endY", (int) (size.getHeight() * 0.45), "speed", 1200));
            String now = signature();
            if (now.equals(previous)) break;
            previous = now;
            collect();
            Files.writeString(OUT.resolve(name + "-scroll" + i + ".xml"), driver.getPageSource());
        }
    }

    private void popupFrom(String name, By opener) throws Exception {
        WebElement o = findScrolling(opener, 3);
        if (o == null) return;
        Set<String> before = idsOnScreen();
        String screenBefore = signature();
        tapCentre(o);
        waitForChange(screenBefore, 6);
        if (signature().equals(screenBefore)) return;
        capture(name, true, 1);
        listClickables(name);
        WebElement plus = wait.firstOrNull(Locators.idMatching(".*_addBtn|.*_addButton"));
        if (plus != null && !before.contains(plus.getAttribute("resource-id"))) {
            Set<String> inPopup = idsOnScreen();
            String popup = signature();
            tapCentre(plus);
            waitForChange(popup, 6);
            capture(name + "-sheet", true, 1);
            listClickables(name + "-sheet");
            WebElement sheetClose = firstNewCloser(inPopup);
            if (sheetClose != null) tapCentre(sheetClose); else tapScrim();
            waitForChange(signature(), 4);
        }
        WebElement close = firstNewCloser(before);
        if (close != null) tapCentre(close); else tapScrim();
        wait.waitUntilTrue(name + " closed", 6, () -> signature().equals(screenBefore) || wait.isPresent(Locators.id("jsCp_doneBtn")));
    }

    private WebElement cardWith(String status) {
        List<WebElement> cards = driver.findElements(Locators.descriptionMatching("(?s)#JS.*"));
        for (WebElement c : cards) {
            String desc = String.valueOf(c.getAttribute("content-desc"));
            if (List.of(desc.split("\n")).contains(status)) return c;
        }
        System.out.println("[PP] no card reads " + status + "; cards: " + cards.size());
        return cards.isEmpty() ? null : cards.get(cards.size() - 1);
    }

    private void swipeLeft(WebElement card) {
        Rectangle r = card.getRect();
        int y = r.getY() + r.getHeight() / 2;
        org.openqa.selenium.interactions.PointerInput finger =
                new org.openqa.selenium.interactions.PointerInput(org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(),
                r.getX() + (int) (r.getWidth() * 0.60), y));
        drag.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(120)));
        drag.addAction(finger.createPointerMove(java.time.Duration.ofMillis(700), org.openqa.selenium.interactions.PointerInput.Origin.viewport(),
                r.getX() + (int) (r.getWidth() * 0.05), y));
        drag.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        try { capture("after-swipe", true, 1); listClickables("after-swipe"); } catch (Exception e) { System.out.println("[PP] after-swipe dump failed: " + e); }
    }

    // ── the dashboard Plan tab ───────────────────────────────────────────────

    private void planTab() throws Exception {
        for (int i = 0; i < 5 && !wait.isPresent(Locators.id("dashboardPage_navPlan")); i++) backOnce();
        WebElement tab = wait.firstOrNull(Locators.id("dashboardPage_navPlan"));
        if (tab == null) { miss("dashboardPage_navPlan"); return; }
        String before = signature();
        tapCentre(tab);
        waitForChange(before, 10);
        if (!capture("plan-tab", wait.waitForPresence(Locators.idMatching("jobSheetPage_.*"), 15), 2)) return;
        listClickables("plan-tab");
        scrollToTop();
        WebElement add = wait.firstOrNull(Locators.id("jobSheetPage_addPlanButton"));
        if (add == null) { miss("jobSheetPage_addPlanButton"); return; }
        tapCentre(add);
        if (!wait.waitForPresence(FORM_SUBMIT, 8) && wait.isPresent(Locators.id("jobSheetPage_addPlanButton"))) {
            System.out.println("[PP] Plan tab + tap dropped - tapping again");
            tapCentre(wait.firstOrNull(Locators.id("jobSheetPage_addPlanButton")));
        }
        if (!capture("plan-tab-form", wait.waitForPresence(FORM_SUBMIT, 15), 1)) return;
        tapCentre(wait.firstOrNull(FORM_SUBMIT));
        capture("plan-tab-form-empty-submit", wait.waitForPresence(Locators.descriptionContaining("required"), 8), 1);
        WebElement dropdown = wait.firstOrNull(Locators.id("addNewPlan_machineDropdown"));
        if (dropdown != null) {
            Set<String> ids = idsOnScreen();
            String form = signature();
            tapCentre(dropdown);
            waitForChange(form, 8);
            capture("plan-tab-machine-dropdown", true, 2);
            listClickables("plan-tab-machine-dropdown");
            WebElement close = firstNewCloser(ids);
            if (close != null) tapCentre(close); else tapScrim();
            wait.waitForPresence(FORM_SUBMIT, 6);
        } else {
            miss("addNewPlan_machineDropdown");
        }
        leaveForm();
        WebElement inProgress = wait.firstOrNull(Locators.id("jobSheetPage_inprogressJobCard"));
        if (inProgress != null) {
            String tabScreen = signature();
            tapCentre(inProgress);
            waitForChange(tabScreen, 10);
            capture("plan-tab-inprogress-list", true, 2);
            listClickables("plan-tab-inprogress-list");
            backOnce();
        }
    }

    // ── navigation helpers ───────────────────────────────────────────────────

    private boolean guarded(String part, ThrowingRunnable body) {
        try {
            body.run();
            return true;
        } catch (Exception | AssertionError e) {
            miss(part + " (" + e.getClass().getSimpleName() + ": " + trim(String.valueOf(e.getMessage())) + ")");
            return false;
        }
    }

    private interface ThrowingRunnable { void run() throws Exception; }

    private void backToMachineView() {
        for (int i = 0; i < 6 && !wait.isPresent(FAB); i++) {
            if (wait.isPresent(EXIT_CONFIRM)) { tapCentre(wait.firstOrNull(EXIT_CONFIRM)); wait.waitUntilTrue("alert gone", 5, () -> !wait.isPresent(EXIT_CONFIRM)); continue; }
            WebElement close = wait.firstOrNull(ANY_CLOSE);
            if (close != null && !wait.isPresent(ANY_BACK)) { tapCentre(close); waitForChange("", 2); continue; }
            backOnce();
        }
        if (!wait.waitForPresence(FAB, 5)) System.out.println("[PP] not back on the machine view: " + labelsOnScreen());
    }

    private void backOnce() {
        String before = signature();
        WebElement back = wait.firstOrNull(ANY_BACK);
        if (back != null) tapCentre(back); else nav.clickAppBarBackArrow();
        waitForChange(before, 8);
    }

    private WebElement firstNewCloser(Set<String> before) {
        for (WebElement e : driver.findElements(ANY_CLOSE)) {
            try { if (!before.contains(e.getAttribute("resource-id"))) return e; } catch (Exception stale) { /* next */ }
        }
        return null;
    }

    private Set<String> idsOnScreen() {
        Set<String> ids = new java.util.HashSet<>();
        for (Map<String, String> n : nodes()) {
            String id = n.getOrDefault("resource-id", "");
            if (!id.isEmpty()) ids.add(id);
        }
        return ids;
    }

    private WebElement dialogButton(String label) {
        WebElement b = wait.firstOrNull(AppiumBy.accessibilityId(label));
        if (b == null) b = wait.firstOrNull(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + label + "\")"));
        if (b == null) b = wait.firstOrNull(AppiumBy.accessibilityId(label.toUpperCase()));
        return b;
    }

    private void tapCentre(WebElement e) {
        if (e == null) throw new IllegalStateException("Nothing to tap on " + screen + ": " + labelsOnScreen());
        Rectangle r = e.getRect();
        driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 2, "y", r.getY() + r.getHeight() / 2));
    }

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

    private void swipe(double fromRatio, double toRatio) {
        Dimension size = driver.manage().window().getSize();
        driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", (int) (size.getHeight() * fromRatio),
                "endX", 12, "endY", (int) (size.getHeight() * toRatio), "speed", 1200));
    }

    private void sweepSheet(String name) throws Exception {
        Dimension size = driver.manage().window().getSize();
        String previous = signature();
        for (int i = 1; i < 4; i++) {
            driver.executeScript("mobile: dragGesture", Map.of("startX", size.getWidth() / 2, "startY", (int) (size.getHeight() * 0.85),
                    "endX", size.getWidth() / 2, "endY", (int) (size.getHeight() * 0.65), "speed", 1200));
            String now = signature();
            if (now.equals(previous)) break;
            previous = now;
            collect();
            Files.writeString(OUT.resolve(name + "-scroll" + i + ".xml"), driver.getPageSource());
        }
    }

    private void sweep(String name) throws Exception {
        String previous = signature();
        for (int i = 1; i < 10; i++) {
            swipe(0.70, 0.40);
            String now = signature();
            if (now.equals(previous)) break;
            previous = now;
            collect();
            Files.writeString(OUT.resolve(name + "-scroll" + i + ".xml"), driver.getPageSource());
        }
        System.out.println("[PP] swept " + name);
    }

    private void waitForChange(String before, int seconds) {
        wait.waitUntilTrue("screen change", seconds, () -> !signature().equals(before));
    }

    // ── capture and output ───────────────────────────────────────────────────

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
        System.out.println("[PP] captured " + name);
        return true;
    }

    private boolean miss(String name) {
        missed.add(name);
        System.out.println("[PP] MISSED " + name + " — on screen: " + labelsOnScreen());
        return false;
    }

    private List<Map<String, String>> nodes() {
        List<Map<String, String>> out = new ArrayList<>();
        Matcher node = NODE.matcher(driver.getPageSource());
        while (node.find()) {
            Map<String, String> attrs = new LinkedHashMap<>();
            attrs.put("class", node.group(1));
            Matcher a = ATTR.matcher(node.group(2));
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
        Matcher m = TOP.matcher(node.getOrDefault("bounds", ""));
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
                seen.put(id, String.format("%-52s screen=%-28s class=%-22s desc=%-34s hint=%s bounds=%s",
                        id, screen, cls, trim(desc), trim(n.getOrDefault("hint", "")), n.getOrDefault("bounds", "")));
            }
            if (!desc.isBlank()) labels.putIfAbsent(desc.trim().replace('\n', '/'), screen + "  " + cls);
        }
    }

    private void listClickables(String name) throws Exception {
        List<String> lines = new ArrayList<>();
        for (Map<String, String> n : nodes()) {
            if (!"true".equals(n.get("clickable")) && !"true".equals(n.get("checkable"))) continue;
            lines.add(String.format("class=%-26s id=%-44s desc=%-40s chk=%-5s bounds=%s",
                    n.get("class"), n.getOrDefault("resource-id", ""), trim(n.getOrDefault("content-desc", "")),
                    n.getOrDefault("checked", ""), n.getOrDefault("bounds", "")));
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
        Files.write(OUT.resolve("summary.txt"), List.of("captured: " + captured, "missed:   " + missed));
        System.out.println("[PP] ids " + seen.size() + ", labels " + labels.size() + ", captured " + captured.size()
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
        System.out.println("[PP] login ok: " + login.isLoginSuccessful());
    }
}

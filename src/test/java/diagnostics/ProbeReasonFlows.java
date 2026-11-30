package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.DeviceMetrics;
import utilities.KeyboardUtils;
import utilities.Locators;
import utilities.SearchUtils;
import utilities.SwipeHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeReasonFlows -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=a,b]
 *
 * Reason rules on the current build, part B. Creates ONE Reason with the first free Reason Name, learns the create,
 * View, Edit, long-press and Machine Subscription flows on it, and deletes it again. It deletes only the Reason it
 * created, found by the #ID it was given; it never touches another Reason. Machines it subscribes are unsubscribed
 * before the delete.
 * Sections: create, view, edit, menu, subscription, delete.
 */
public class ProbeReasonFlows {

    private static final String SECTIONS = System.getProperty("flows", "all");
    private static final String DURATIONS = System.getProperty("durations", "00:01:00");
    private static final By DURATION = Locators.descriptionStartingWith("Select Duration");
    private static final By DURATION_CLOSE = Locators.id("timerSelector_closeBtn");
    private static final By DURATION_SAVE = Locators.id("timerSelector_saveBtn");

    private static final By ADD = Locators.id("reason_addBtn");
    private static final By ROWS = Locators.idMatching("reasonWidget_row_[0-9]+");
    private static final By HEADER = Locators.descriptionContaining("All Reasons In The Unit");
    private static final By NAME_DD = Locators.id("addNewPage_reasonNameDropdown");
    private static final By NAME_FIELD = Locators.id("addNewPage_reasonNameField");
    private static final By TYPE_DD = Locators.id("addNewPage_reasonTypeDropdown");
    private static final By GROUP_DD = Locators.id("addNewPage_reasonGroupDropdown");
    private static final By TIMEOUT = Locators.id("addNewPage_timeoutSwitch");
    private static final By STOP = Locators.id("addNewPage_stopTriggerField");
    private static final By SUBMIT = Locators.id("addNewPage_submitBtn");
    private static final By CLOSE = Locators.id("popupTitle_close");
    private static final By BARRIER = AppiumBy.accessibilityId("Dismiss");
    private static final By EXIT_ALERT = AppiumBy.accessibilityId("Confirmation Alert");
    private static final By EXIT_CONFIRM = Locators.id("backPop_confirmExitBtn");
    private static final By DELETE_POPUP = AppiumBy.accessibilityId("Delete Confirmation");
    private static final By DELETE_CONFIRM = Locators.id("deletePopup_deleteBtn");
    private static final By OPTIONS = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").descriptionMatches(\".+\")");

    private AndroidDriver driver;
    private ActionHelper act;
    private SwipeHelper swipe;
    private SearchUtils search;
    private int dumpNo = 0;
    private String createdName;
    private String createdId;

    @Test
    public void probeReasonFlows() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        swipe = new SwipeHelper(driver);
        search = new SearchUtils(driver);
        try {
            start();
            section("create", this::create);
            if (createdId == null) {
                System.out.println("[RF] nothing was created, so nothing else is probed");
                return;
            }
            section("view", this::view);
            section("edit", this::edit);
            section("menu", this::longPressMenu);
            section("subscription", this::subscription);
            section("delete", this::deleteOwn);
            section("durations", this::durations);
        } finally {
            if (createdId != null) System.out.println("[RF] REASON LEFT BEHIND? created " + createdId + " '" + createdName + "' - see the delete section");
            base.quitDriver();
        }
    }

    private interface Section { void run() throws Exception; }

    private void section(String name, Section body) {
        if (!"all".equals(SECTIONS) && !List.of(SECTIONS.split(",")).contains(name) && !"create".equals(name) && !"delete".equals(name)) return;
        System.out.println("[RF] ===== " + name.toUpperCase() + " =====");
        try {
            body.run();
        } catch (Exception | AssertionError e) {
            System.out.println("[RF] SECTION " + name + " FAILED: " + e);
            dumpQuietly("failed-" + name);
        }
        recover();
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    private void create() throws Exception {
        int before = headerCount();
        System.out.println("[RF] header before: " + headerText());
        tap(ADD, "Add");
        waitFor(NAME_DD, 10);
        List<String> names = optionsOf(NAME_DD);
        System.out.println("[RF] free names (first screen): " + names);
        if (names.isEmpty()) throw new IllegalStateException("No free Reason Name: nothing can be created");
        createdName = plainName(names);
        choose(NAME_DD, createdName);
        printField("Name after choosing", NAME_DD);
        String type = "Downtime";
        choose(TYPE_DD, type);
        List<String> groups = List.of("Mechanical");
        choose(GROUP_DD, groups.get(0));
        for (By f : List.of(NAME_DD, TYPE_DD, GROUP_DD, TIMEOUT)) printField("before Submit", f);
        tap(SUBMIT, "Submit");
        watch("after Submit (banner)", 4);
        System.out.println("[RF] header after: " + headerText() + " (before " + before + ")");
        searchFor(createdName);
        dump("created-row");
        for (WebElement row : driver.findElements(ROWS)) {
            String d = row.getAttribute("content-desc");
            System.out.println("[RF] row: " + d.replace("\n", " / ") + " id=" + row.getAttribute("resource-id"));
            String[] lines = d.split("\n");
            if (lines.length > 1 && lines[1].trim().equals(createdName)) createdId = lines[0].trim();
        }
        System.out.println("[RF] CREATED " + createdId + " '" + createdName + "' type " + type + " group " + groups.get(0));
    }

    private void view() throws Exception {
        tapRow();
        watch("View", 2);
        dump("view");
        for (By f : List.of(NAME_FIELD, NAME_DD, TYPE_DD, GROUP_DD, TIMEOUT, STOP)) printField("View", f);
        printLabelled("View Reason");
        tap(TYPE_DD, "View: Reason Type");
        System.out.println("[RF] View: Type menu opened: " + waitPresent(BARRIER, 3));
        dismissMenu();
        boolean stopBefore = !driver.findElements(STOP).isEmpty();
        tap(TIMEOUT, "View: Timeout switch");
        watch("View after tapping Timeout", 2);
        System.out.println("[RF] View: Stop Trigger shown before/after tapping Timeout: " + stopBefore + "/" + !driver.findElements(STOP).isEmpty());
        tap(NAME_FIELD, "View: Reason Name");
        System.out.println("[RF] View: keyboard after tapping Reason Name: " + new KeyboardUtils(driver).isKeyboardVisible());
        close("View");
    }

    private void edit() throws Exception {
        WebElement row = ownRow();
        swipe.swipeRightToLeft(row);
        watch("after swipe", 1);
        dump("row-swiped");
        WebElement editBtn = waitFor(Locators.idMatching("reasonWidget_row_[0-9]+_edit"), 5);
        act.tapElementRealistic(editBtn);
        waitFor(TYPE_DD, 10);
        watch("Edit", 2);
        dump("edit");
        for (By f : List.of(NAME_FIELD, NAME_DD, TYPE_DD, GROUP_DD, TIMEOUT, STOP)) printField("Edit", f);
        printLabelled("Edit Reason");
        List<String> types = optionsOf(TYPE_DD);
        System.out.println("[RF] Edit type options: " + types);
        String other = "Downtime".equals(valueOf(TYPE_DD)) ? "All" : "Downtime";
        if (other != null) {
            choose(TYPE_DD, other);
            printField("Group after changing the type to " + other, GROUP_DD);
            List<String> groups = optionsOf(GROUP_DD);
            System.out.println("[RF] Edit group options for " + other + ": " + groups);
            if (!groups.isEmpty()) choose(GROUP_DD, groups.get(0));
        }
        tap(TIMEOUT, "Edit: Timeout on");
        waitFor(STOP, 5);
        tap(STOP, "Edit: Stop Trigger");
        waitFor(DURATION, 6);
        System.out.println("[RF] Edit picker opens at " + waitFor(DURATION, 5).getAttribute("content-desc").replace("\n", " / "));
        setWheel("min", 2);
        act.tapElementRealistic(waitFor(DURATION_SAVE, 5));
        watch("after picker Save 00:02:00 in Edit", 2);
        printField("Edit Stop Trigger after 2 min", STOP);
        tap(SUBMIT, "Save");
        watch("after Save (banner)", 4);
        searchFor(createdName);
        for (WebElement r : driver.findElements(ROWS)) System.out.println("[RF] row after edit: " + r.getAttribute("content-desc").replace("\n", " / "));
        tapRow();
        watch("View after the edit", 2);
        for (By f : List.of(NAME_FIELD, TYPE_DD, GROUP_DD, STOP)) printField("View after edit", f);
        close("View after edit");
        swipe.swipeRightToLeft(ownRow());
        act.tapElementRealistic(waitFor(Locators.idMatching("reasonWidget_row_[0-9]+_edit"), 5));
        waitFor(TYPE_DD, 10);
        printField("Edit again: Stop Trigger", STOP);
        tap(STOP, "Edit again: Stop Trigger");
        if (waitPresent(DURATION, 5)) {
            System.out.println("[RF] Edit picker opens at the saved value: " + waitFor(DURATION, 5).getAttribute("content-desc").replace("\n", " / "));
            act.tapElementRealistic(waitFor(DURATION_CLOSE, 5));
            waitAbsent(DURATION, 5);
        }
        close("Edit again, untouched");
    }

    private void longPressMenu() throws Exception {
        WebElement row = ownRow();
        swipe.longPress(row);
        watch("after long press", 2);
        dump("action-menus");
        printLabelled("Action Menus");
        dismissSheet();
    }

    private void subscription() throws Exception {
        WebElement row = ownRow();
        swipe.longPress(row);
        watch("after long press", 2);
        WebElement option = firstPresent(List.of(AppiumBy.accessibilityId("Machine Subscription"),
                Locators.descriptionContaining("Machine"), Locators.idMatching("mainBottomSheet_.*")), 5);
        if (option == null) {
            System.out.println("[RF] no Machine Subscription option in the Action Menus");
            dismissSheet();
            return;
        }
        System.out.println("[RF] tapping " + option.getAttribute("resource-id") + " '" + option.getAttribute("content-desc") + "'");
        act.tapElementRealistic(option);
        watch("Machine Subscription", 3);
        dump("machine-subscription");
        printLabelled("Machine Subscription");
        WebElement plus = firstPresent(List.of(Locators.idMatching(".*[Aa]dd.*"), AppiumBy.accessibilityId("+")), 5);
        if (plus == null) {
            System.out.println("[RF] no add control in Machine Subscription");
            closeAny("Machine Subscription");
            return;
        }
        act.tapElementRealistic(plus);
        watch("after +", 3);
        dump("select-machines");
        printLabelled("Select Machines");
        List<WebElement> checks = driver.findElements(By.className("android.widget.CheckBox"));
        System.out.println("[RF] machine checkboxes: " + checks.size());
        if (!checks.isEmpty()) {
            act.tapElementRealistic(checks.get(0));
            watch("after ticking one machine", 2);
            dump("select-machines-one");
            WebElement submit = firstPresent(List.of(AppiumBy.accessibilityId("Submit"), Locators.descriptionContaining("Submit")), 4);
            if (submit != null) {
                act.tapElementRealistic(submit);
                watch("after sheet Submit", 3);
                dump("subscription-one-added");
                printLabelled("Machine Subscription with one machine");
            }
        }
        closeAny("Machine Subscription (discarding)");
    }

    /** Deletes the Reason this probe created - found by its #ID - and checks whether its name is offered again. */
    private void deleteOwn() throws Exception {
        int before = headerCount();
        searchFor(createdName);
        WebElement row = ownRow();
        String desc = row.getAttribute("content-desc");
        if (!desc.startsWith(createdId + "\n")) throw new IllegalStateException("Refusing to delete: the row is not " + createdId + ": " + desc);
        swipe.swipeRightToLeft(row);
        watch("after swipe", 1);
        act.tapElementRealistic(waitFor(Locators.idMatching("reasonWidget_row_[0-9]+_delete"), 5));
        watch("delete confirmation", 2);
        dump("delete-confirmation");
        printLabelled("Delete Confirmation");
        act.tapElementRealistic(waitFor(DELETE_CONFIRM, 5));
        watch("after Delete (banner)", 4);
        System.out.println("[RF] header after delete: " + headerText() + " (before " + before + ")");
        for (WebElement r : driver.findElements(ROWS)) System.out.println("[RF] row still listed: " + r.getAttribute("content-desc").replace("\n", " / "));
        search.ensureSearchClosed();
        tap(ADD, "Add");
        waitFor(NAME_DD, 10);
        List<String> names = allOptionsOf(NAME_DD);
        System.out.println("[RF] '" + createdName + "' offered again right after the delete: " + names.contains(createdName));
        createdId = null;
        close("Add after delete");
    }

    /**
     * Which Stop Trigger a save accepts: each try fills a whole Reason with the first free name; one that saves is
     * found by its #ID and deleted at once.
     */
    private void durations() throws Exception {
        for (String duration : DURATIONS.split(",")) {
            System.out.println("[RF] --- duration " + duration + " ---");
            int before = headerCount();
            tap(ADD, "Add");
            waitFor(NAME_DD, 10);
            String name = plainName(optionsOf(NAME_DD));
            choose(NAME_DD, name);
            choose(TYPE_DD, "Downtime");
            choose(GROUP_DD, optionsOf(GROUP_DD).get(0));
            tap(TIMEOUT, "Timeout switch");
            waitFor(STOP, 5);
            tap(STOP, "Stop Trigger");
            waitFor(DURATION, 6);
            String[] p = duration.split(":");
            setWheel("hour", Integer.parseInt(p[0]));
            setWheel("min", Integer.parseInt(p[1]));
            setWheel("sec", Integer.parseInt(p[2]));
            act.tapElementRealistic(waitFor(DURATION_SAVE, 5));
            watch("after picker Save " + duration, 2);
            if (!driver.findElements(DURATION).isEmpty()) {
                System.out.println("[RF] picker refused " + duration);
                waitAbsent(Locators.descriptionMatching("Alert"), 10);
                act.tapElementRealistic(waitFor(DURATION_CLOSE, 5));
                waitAbsent(DURATION, 5);
            }
            printField("Stop Trigger before Submit, " + duration, STOP);
            tap(SUBMIT, "Submit with " + duration);
            watch("after Submit with " + duration, 4);
            if (driver.findElements(NAME_DD).isEmpty() && driver.findElements(TYPE_DD).isEmpty()) {
                System.out.println("[RF] SAVED with " + duration + " (header " + headerText() + ", before " + before + ")");
                createdName = name;
                createdId = null;
                searchFor(name);
                for (WebElement row : driver.findElements(ROWS)) {
                    String[] lines = row.getAttribute("content-desc").split("\n");
                    if (lines.length > 1 && lines[1].trim().equals(name)) createdId = lines[0].trim();
                }
                tapRow();
                watch("View of the " + duration + " Reason", 2);
                printField("View Stop Trigger, " + duration, STOP);
                close("View");
                deleteOwn();
            } else {
                for (By f : List.of(NAME_DD, TYPE_DD, GROUP_DD, STOP)) printField("refused " + duration, f);
                close("refused " + duration);
            }
        }
    }

    /** A name of letters, digits and spaces with at least 4 characters: searchable as typed. */
    private static String plainName(List<String> names) {
        return names.stream().filter(n -> n.matches("[A-Za-z0-9 ]{4,}")).findFirst().orElse(names.get(0));
    }

    private int wheelValue(String unit) {
        List<WebElement> wheel = driver.findElements(Locators.descriptionMatching("[0-9]+ " + unit));
        if (wheel.isEmpty()) throw new IllegalStateException("No " + unit + " wheel");
        return Integer.parseInt(wheel.get(0).getAttribute("content-desc").split(" ")[0]);
    }

    private void setWheel(String unit, int target) {
        for (int attempt = 0; attempt < 80 && wheelValue(unit) != target; attempt++) {
            int current = wheelValue(unit);
            Rectangle r = waitFor(Locators.descriptionMatching("[0-9]+ " + unit), 5).getRect();
            int x = r.getX() + r.getWidth() / 2;
            int y = r.getY() + r.getHeight() / 2;
            int notches = Math.max(-6, Math.min(6, target - current));
            driver.executeScript("mobile: dragGesture", java.util.Map.of("startX", x, "startY", y, "endX", x,
                    "endY", y - notches * 50, "speed", 300));
            long end = System.currentTimeMillis() + 2000;
            while (System.currentTimeMillis() < end && wheelValue(unit) == current) { }
        }
        if (wheelValue(unit) != target) throw new IllegalStateException("The " + unit + " wheel stopped at " + wheelValue(unit) + ", not " + target);
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST
    // ═══════════════════════════════════════════════════════════

    private String headerText() {
        List<WebElement> h = driver.findElements(HEADER);
        return h.isEmpty() ? "ABSENT" : h.get(0).getAttribute("content-desc").replace("\n", " / ");
    }

    private int headerCount() {
        String[] parts = headerText().split(" / ");
        try {
            return Integer.parseInt(parts[1].trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private void searchFor(String name) {
        search.ensureSearchClosed();
        search.searchRecord(name);
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        watch("search '" + name + "'", 2);
    }

    private WebElement ownRow() {
        long end = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < end) {
            for (WebElement row : driver.findElements(ROWS)) {
                String d = row.getAttribute("content-desc");
                if (d != null && d.split("\n")[0].trim().equals(createdId)) return row;
            }
        }
        searchFor(createdName);
        for (WebElement row : driver.findElements(ROWS)) {
            String d = row.getAttribute("content-desc");
            if (d != null && d.split("\n")[0].trim().equals(createdId)) return row;
        }
        throw new IllegalStateException("Own Reason " + createdId + " not listed");
    }

    private void tapRow() {
        act.tapElementRealistic(ownRow());
    }

    // ═══════════════════════════════════════════════════════════
    //  DROPDOWNS
    // ═══════════════════════════════════════════════════════════

    private List<WebElement> optionElements() {
        List<WebElement> out = new ArrayList<>();
        for (WebElement o : driver.findElements(OPTIONS)) {
            try {
                String d = o.getAttribute("content-desc");
                if (!isFormButton(d)) out.add(o);
            } catch (Exception stale) {
                return out;
            }
        }
        return out;
    }

    private List<String> optionLabels() {
        List<String> out = new ArrayList<>();
        for (WebElement o : optionElements()) {
            try {
                out.add(o.getAttribute("content-desc").replace("\n", " / "));
            } catch (Exception stale) {
                return out;
            }
        }
        return out;
    }

    private static boolean isFormButton(String d) {
        return d == null || d.equals("Dismiss") || d.startsWith("Reason Name") || d.startsWith("Reason Type")
                || d.startsWith("Reason Group") || d.equals("Submit") || d.equals("Save") || d.equals("Add Image");
    }

    private List<String> optionsOf(By dropdown) {
        tap(dropdown, "dropdown " + dropdown);
        waitPresent(BARRIER, 5);
        List<String> labels = optionLabels();
        dismissMenu();
        return labels;
    }

    private List<String> allOptionsOf(By dropdown) {
        tap(dropdown, "dropdown " + dropdown);
        waitPresent(BARRIER, 5);
        Set<String> seen = new LinkedHashSet<>(optionLabels());
        for (int drag = 0; drag < 15; drag++) {
            List<WebElement> options = optionElements();
            if (options.isEmpty()) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            act.dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
            if (!seen.addAll(optionLabels())) break;
        }
        dismissMenu();
        return new ArrayList<>(seen);
    }

    private void choose(By dropdown, String label) {
        tap(dropdown, "dropdown for '" + label + "'");
        waitPresent(BARRIER, 5);
        List<WebElement> search = driver.findElements(AppiumBy.xpath("//android.widget.EditText[@hint='Search...']"));
        if (!search.isEmpty()) {
            new KeyboardUtils(driver).clearAndType(search.get(0), label);
            new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        }
        for (int drag = 0; drag < 15; drag++) {
            for (WebElement o : optionElements()) {
                if (label.equals(o.getAttribute("content-desc").replace("\n", " / ")) && o.getRect().getHeight() >= 40) {
                    act.tapElementRealistic(o);
                    waitAbsent(BARRIER, 4);
                    System.out.println("[RF] chose '" + label + "'");
                    return;
                }
            }
            List<WebElement> options = optionElements();
            if (options.size() < 2) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            act.dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
        }
        dismissMenu();
        throw new IllegalStateException("option '" + label + "' not found");
    }

    private String valueOf(By dropdown) {
        String d = waitFor(dropdown, 5).getAttribute("content-desc");
        String[] lines = d.split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    private void dismissMenu() {
        if (driver.findElements(BARRIER).isEmpty()) return;
        act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 60);
        waitAbsent(BARRIER, 4);
    }

    /** A bottom sheet closes on a tap of its scrim, high above the sheet. */
    private void dismissSheet() {
        act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 60);
        watch("after scrim tap", 1);
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    private void close(String label) {
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        dismissMenu();
        Rectangle r = waitFor(CLOSE, 8).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, DeviceMetrics.statusBarHeight(driver) + 12), r.getY() + r.getHeight() - 4);
        act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
        boolean alert = waitPresent(EXIT_ALERT, 3);
        System.out.println("[RF] CLOSE '" + label + "' -> Confirmation Alert: " + alert);
        if (alert) {
            act.tapElementRealistic(waitFor(EXIT_CONFIRM, 5));
            waitAbsent(EXIT_ALERT, 5);
        }
        waitAbsent(CLOSE, 8);
    }

    private void closeAny(String label) {
        for (int i = 0; i < 3 && !driver.findElements(CLOSE).isEmpty(); i++) {
            try {
                close(label);
            } catch (Exception e) {
                System.out.println("[RF] close failed: " + e);
            }
        }
    }

    private void recover() {
        dismissMenu();
        closeAny("recovery");
    }

    private WebElement firstPresent(List<By> candidates, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (By by : candidates) {
                List<WebElement> found = driver.findElements(by);
                if (!found.isEmpty()) return found.get(0);
            }
        }
        return null;
    }

    private void tap(By by, String what) {
        act.tapElementRealistic(waitFor(by, 8));
        System.out.println("[RF] tapped " + what);
    }

    private WebElement waitFor(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            List<WebElement> found = driver.findElements(by);
            if (!found.isEmpty()) return found.get(0);
        }
        throw new IllegalStateException("Not found within " + secs + " s: " + by);
    }

    private boolean waitPresent(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            if (!driver.findElements(by).isEmpty()) return true;
        }
        return false;
    }

    private void waitAbsent(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            if (driver.findElements(by).isEmpty()) return;
        }
        System.out.println("[RF] still present after " + secs + " s: " + by);
    }

    private void printField(String when, By f) {
        List<WebElement> found = driver.findElements(f);
        if (found.isEmpty()) {
            System.out.println("[RF] " + when + ": " + f + " ABSENT");
            return;
        }
        WebElement e = found.get(0);
        System.out.println("[RF] " + when + ": " + e.getAttribute("resource-id") + " class=" + e.getAttribute("className")
                + " text='" + e.getText() + "' desc='" + String.valueOf(e.getAttribute("content-desc")).replace("\n", " / ")
                + "' hint='" + e.getAttribute("hint") + "' enabled=" + e.isEnabled() + " clickable=" + e.getAttribute("clickable"));
    }

    private void watch(String tag, int secs) {
        System.out.println("[RF] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RF]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[RF]    <stale node>");
                }
            }
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[RF] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), text = attr(node, "text"), hint = attr(node, "hint");
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty() && !node.startsWith("android.widget.CheckBox")) continue;
            System.out.println("[RF]    " + attr(node, "class").replaceAll(".*\\.", "") + " id=" + id + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled") + " clickable=" + attr(node, "clickable")
                    + " checked=" + attr(node, "checked") + " bounds=" + attr(node, "bounds"));
        }
    }

    private static String attr(String node, String name) {
        int i = node.indexOf(" " + name + "=\"");
        if (i < 0) return "";
        int start = i + name.length() + 3;
        int end = node.indexOf('"', start);
        return end < 0 ? "" : node.substring(start, end);
    }

    private void dump(String screen) throws Exception {
        Path out = Paths.get("target", "ids", String.format("reasonflows-%02d-%s.xml", ++dumpNo, screen));
        Files.createDirectories(out.getParent());
        Files.writeString(out, driver.getPageSource());
        System.out.println("[RF] dumped " + out);
    }

    private void dumpQuietly(String screen) {
        try {
            dump(screen);
            printLabelled(screen);
        } catch (Exception e) {
            System.out.println("[RF] could not dump " + screen + ": " + e);
        }
    }

    private void start() {
        new utilities.AuthGate(driver).clearIfShowing(60);
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (login.isLoginScreenVisible()) {
            login.switchToTestEnvIfNeeded();
            login.enterEmail("anilkumar.m@apms.ai");
            login.enterPassword("1234");
            login.clickLogin();
        }
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Reasons");
        waitFor(ROWS, 20);
    }
}

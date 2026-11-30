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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeReasonRules -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=a,b]
 *
 * Reason rules on the current build, part A: creates and deletes nothing. Every popup it opens is closed without a
 * Submit that could save.
 * Sections: names, types, timeout, validation, exit.
 */
public class ProbeReasonRules {

    private static final String SECTIONS = System.getProperty("sections", "all");

    private static final By ADD = Locators.id("reason_addBtn");
    private static final By ROWS = Locators.idMatching("reasonWidget_row_[0-9]+");
    private static final By NAME_DD = Locators.id("addNewPage_reasonNameDropdown");
    private static final By TYPE_DD = Locators.id("addNewPage_reasonTypeDropdown");
    private static final By GROUP_DD = Locators.id("addNewPage_reasonGroupDropdown");
    private static final By TIMEOUT = Locators.id("addNewPage_timeoutSwitch");
    private static final By STOP = Locators.id("addNewPage_stopTriggerField");
    private static final By SUBMIT = Locators.id("addNewPage_submitBtn");
    private static final By CLOSE = Locators.id("popupTitle_close");
    private static final By BARRIER = AppiumBy.accessibilityId("Dismiss");
    private static final By EXIT_ALERT = AppiumBy.accessibilityId("Confirmation Alert");
    private static final By EXIT_CONFIRM = Locators.id("backPop_confirmExitBtn");
    private static final By DURATION = Locators.descriptionStartingWith("Select Duration");
    private static final By DURATION_CLOSE = Locators.id("timerSelector_closeBtn");
    private static final By DURATION_SAVE = Locators.id("timerSelector_saveBtn");
    private static final By OPTIONS = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").descriptionMatches(\".+\")");

    private AndroidDriver driver;
    private ActionHelper act;
    private int dumpNo = 0;

    @Test
    public void probeReasonRules() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            start();
            section("names", this::names);
            section("types", this::typesAndGroups);
            section("alltypes", this::allTypesAndGroups);
            section("namesearch", this::nameSearch);
            section("timeout", this::timeout);
            section("picker", this::picker);
            section("validation", this::validation);
            section("exit", this::exitRules);
        } finally {
            base.quitDriver();
        }
    }

    private interface Section { void run() throws Exception; }

    private void section(String name, Section body) {
        if (!"all".equals(SECTIONS) && !List.of(SECTIONS.split(",")).contains(name)) return;
        System.out.println("[RR] ===== " + name.toUpperCase() + " =====");
        try {
            body.run();
        } catch (Exception | AssertionError e) {
            System.out.println("[RR] SECTION " + name + " FAILED: " + e);
            dumpQuietly("failed-" + name);
        }
        recoverToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    /** Every Reason Name still free: the pool. The list is dragged until a drag shows nothing new. */
    private void names() throws Exception {
        openAdd();
        tap(NAME_DD, "Reason Name dropdown");
        waitPresent(BARRIER, 5);
        dump("name-options");
        Set<String> seen = new LinkedHashSet<>(optionLabels());
        for (int drag = 0; drag < 15; drag++) {
            List<WebElement> options = optionElements();
            if (options.isEmpty()) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            act.dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
            watch("after drag " + (drag + 1), 1);
            if (!seen.addAll(optionLabels())) break;
        }
        System.out.println("[RR] Reason Name pool (" + seen.size() + " free): " + seen);
        System.out.println("[RR] search field in the Reason Name dropdown: " + !driver.findElements(
                AppiumBy.xpath("//android.widget.EditText[@hint='Search...']")).isEmpty());
        dismissMenu();
        printField("Reason Name after closing its dropdown", NAME_DD);
    }

    /** Each Reason Type, and the Reason Groups the Group dropdown offers once that type is chosen. */
    private void typesAndGroups() throws Exception {
        openAdd();
        printField("Group before any type", GROUP_DD);
        tap(TYPE_DD, "Reason Type dropdown");
        waitPresent(BARRIER, 5);
        dump("type-options");
        List<String> types = optionLabels();
        System.out.println("[RR] Reason Type options: " + types);
        dismissMenu();
        for (String type : types) {
            choose(TYPE_DD, type);
            printField("Type after choosing '" + type + "'", TYPE_DD);
            printField("Group after choosing type '" + type + "'", GROUP_DD);
            if ("true".equals(waitFor(GROUP_DD, 5).getAttribute("clickable"))) {
                tap(GROUP_DD, "Reason Group dropdown for '" + type + "'");
                waitPresent(BARRIER, 5);
                System.out.println("[RR] Reason Group options for type '" + type + "': " + optionLabels());
                dumpQuietly("group-options-" + type.replaceAll("[^A-Za-z]", ""));
                dismissMenu();
            } else {
                System.out.println("[RR] Reason Group is not clickable for type '" + type + "'");
            }
        }
    }

    /** Every Reason Type (the list is dragged to its end) and the Reason Groups each one offers. */
    private void allTypesAndGroups() throws Exception {
        openAdd();
        tap(TYPE_DD, "Reason Type dropdown");
        waitPresent(BARRIER, 5);
        Set<String> types = new LinkedHashSet<>(optionLabels());
        for (int drag = 0; drag < 15; drag++) {
            List<WebElement> options = optionElements();
            if (options.isEmpty()) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            act.dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
            watch("types after drag " + (drag + 1), 1);
            if (!types.addAll(optionLabels())) break;
        }
        System.out.println("[RR] ALL Reason Types (" + types.size() + "): " + types);
        System.out.println("[RR] search field in the Reason Type dropdown: " + !driver.findElements(
                AppiumBy.xpath("//android.widget.EditText[@hint='Search...']")).isEmpty());
        dismissMenu();
        for (String type : types) {
            chooseBySearch(TYPE_DD, type);
            String group = waitFor(GROUP_DD, 5).getAttribute("content-desc").replace("\n", " / ");
            if ("true".equals(waitFor(GROUP_DD, 5).getAttribute("clickable"))) {
                tap(GROUP_DD, "Reason Group dropdown for '" + type + "'");
                waitPresent(BARRIER, 5);
                System.out.println("[RR] TYPE '" + type + "' -> groups " + optionLabels() + " (group field '" + group + "')");
                dismissMenu();
            } else {
                System.out.println("[RR] TYPE '" + type + "' -> no groups (group field '" + group + "')");
            }
        }
    }

    /** The Reason Name dropdown's own search: what a partial and an upper-case term list. */
    private void nameSearch() throws Exception {
        openAdd();
        for (String term : List.of("Pipe", "PIPE", "pipe sl", "zzzz")) {
            tap(NAME_DD, "Reason Name dropdown");
            waitPresent(BARRIER, 5);
            WebElement field = waitFor(AppiumBy.xpath("//android.widget.EditText[@hint='Search...']"), 5);
            new KeyboardUtils(driver).clearAndType(field, term);
            new KeyboardUtils(driver).dismissKeyboardWithoutBack();
            watch("name search '" + term + "'", 2);
            System.out.println("[RR] name search '" + term + "' lists " + optionLabels());
            dismissMenu();
        }
        printField("Reason Name after the searches", NAME_DD);
    }

    /** The Select Duration wheels: their ranges, what Save does with 0, and how the field shows a duration. */
    private void picker() throws Exception {
        openAdd();
        tap(TIMEOUT, "Timeout switch");
        waitFor(STOP, 5);
        for (int[] d : List.of(new int[] {0, 0, 59}, new int[] {0, 1, 0}, new int[] {0, 1, 30}, new int[] {0, 10, 0},
                new int[] {1, 0, 0}, new int[] {2, 5, 7})) {
            openPicker();
            System.out.println("[RR] picker opens at: " + durationTitle());
            setWheel("hour", d[0]);
            setWheel("min", d[1]);
            setWheel("sec", d[2]);
            System.out.println("[RR] picker title before Save: " + durationTitle());
            tap(DURATION_SAVE, "Save " + d[0] + ":" + d[1] + ":" + d[2]);
            watch("after Save " + d[0] + ":" + d[1] + ":" + d[2], 2);
            if (!driver.findElements(DURATION).isEmpty()) {
                System.out.println("[RR] picker stayed open after Save " + d[0] + ":" + d[1] + ":" + d[2]);
                waitAbsent(Locators.descriptionMatching("Alert"), 10);
                tap(DURATION_CLOSE, "picker X");
                waitAbsent(DURATION, 5);
            }
            printField("Stop Trigger after " + d[0] + ":" + d[1] + ":" + d[2], STOP);
        }
        openPicker();
        for (String unit : List.of("hour", "min", "sec")) {
            int max = pushWheelToEnd(unit, true);
            int min = pushWheelToEnd(unit, false);
            System.out.println("[RR] " + unit + " wheel runs " + min + " .. " + max);
        }
        tap(DURATION_CLOSE, "picker X");
        watch("after picker X", 1);
        printField("Stop Trigger after closing the picker with X", STOP);
        dump("picker-done");
    }

    private void timeout() throws Exception {
        openAdd();
        printField("Timeout switch, fresh", TIMEOUT);
        System.out.println("[RR] Stop Trigger present before Timeout on: " + !driver.findElements(STOP).isEmpty());
        tap(TIMEOUT, "Timeout switch");
        watch("after Timeout on", 2);
        printField("Timeout switch after one tap", TIMEOUT);
        printField("Stop Trigger after Timeout on", STOP);
        dump("timeout-on");
        tap(STOP, "Stop Trigger field");
        watch("after tapping Stop Trigger", 3);
        dump("stop-trigger-picker");
        printLabelled("Stop Trigger picker, every node");
        closePickerIfOpen();
        printField("Stop Trigger after closing the picker", STOP);
        tap(TIMEOUT, "Timeout switch (off again)");
        watch("after Timeout off", 2);
        System.out.println("[RR] Stop Trigger present after Timeout off: " + !driver.findElements(STOP).isEmpty());
    }

    /**
     * Submit with Timeout on and no Stop Trigger, then with a 10-second one; the Reason Name stays empty, so nothing
     * can be saved.
     */
    private void validation() throws Exception {
        openAdd();
        tap(SUBMIT, "Submit, everything empty, Timeout off");
        watch("after Submit (Timeout off)", 3);
        for (By f : List.of(NAME_DD, TYPE_DD, GROUP_DD)) printField("after empty Submit", f);
        tap(TIMEOUT, "Timeout switch");
        watch("after Timeout on", 2);
        tap(SUBMIT, "Submit, everything empty, Timeout on");
        watch("after Submit (Timeout on)", 3);
        for (By f : List.of(NAME_DD, TYPE_DD, GROUP_DD, STOP)) printField("after Submit", f);
        dump("validation-timeout-on");
        openPicker();
        setWheel("sec", 10);
        tap(DURATION_SAVE, "Save 0:0:10");
        watch("after Save 0:0:10", 2);
        closePickerIfOpen();
        tap(SUBMIT, "Submit, name/type/group empty, Stop Trigger 10 s");
        watch("after Submit (10 s)", 3);
        for (By f : List.of(NAME_DD, TYPE_DD, GROUP_DD, STOP)) printField("after Submit with 10 s", f);
        dump("validation-10s");
    }

    private void exitRules() throws Exception {
        openAdd();
        close("Add, untouched");
        openAdd();
        List<String> types = optionsOf(TYPE_DD);
        if (!types.isEmpty()) choose(TYPE_DD, types.get(0));
        close("Add, Reason Type chosen");
        openAdd();
        tap(TIMEOUT, "Timeout switch");
        close("Add, Timeout turned on only");
        openAdd();
        tap(TIMEOUT, "Timeout switch");
        tap(TIMEOUT, "Timeout switch (back off)");
        close("Add, Timeout on then off");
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

    private void choose(By dropdown, String label) {
        tap(dropdown, "dropdown for '" + label + "'");
        waitPresent(BARRIER, 5);
        for (WebElement o : optionElements()) {
            if (label.equals(o.getAttribute("content-desc").replace("\n", " / "))) {
                act.tapElementRealistic(o);
                waitAbsent(BARRIER, 4);
                System.out.println("[RR] chose '" + label + "'");
                return;
            }
        }
        System.out.println("[RR] option '" + label + "' not found");
        dismissMenu();
    }

    /** The barrier covers the screen; tap it high above the menu, below the status bar. */
    private void dismissMenu() {
        if (driver.findElements(BARRIER).isEmpty()) return;
        act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, DeviceMetrics.statusBarHeight(driver) + 60);
        waitAbsent(BARRIER, 4);
    }

    private void closePickerIfOpen() {
        if (driver.findElements(DURATION).isEmpty()) return;
        act.tapElementRealistic(waitFor(DURATION_CLOSE, 5));
        waitAbsent(DURATION, 5);
        System.out.println("[RR] closed the picker with its X");
    }

    private void openPicker() {
        tap(STOP, "Stop Trigger field");
        if (!waitPresent(DURATION, 6)) throw new IllegalStateException("Select Duration did not open");
    }

    private String durationTitle() {
        String[] lines = waitFor(DURATION, 5).getAttribute("content-desc").split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    private int wheelValue(String unit) {
        List<WebElement> wheel = driver.findElements(Locators.descriptionMatching("[0-9]+ " + unit));
        if (wheel.isEmpty()) throw new IllegalStateException("No " + unit + " wheel");
        return Integer.parseInt(wheel.get(0).getAttribute("content-desc").split(" ")[0]);
    }

    private void setWheel(String unit, int target) {
        for (int attempt = 0; attempt < 80 && wheelValue(unit) != target; attempt++) {
            int current = wheelValue(unit);
            dragWheel(unit, Math.max(-6, Math.min(6, target - current)));
            long end = System.currentTimeMillis() + 2000;
            while (System.currentTimeMillis() < end && wheelValue(unit) == current) { }
        }
        if (wheelValue(unit) != target) throw new IllegalStateException("The " + unit + " wheel stopped at " + wheelValue(unit) + ", not " + target);
    }

    private void dragWheel(String unit, int notches) {
        Rectangle r = waitFor(Locators.descriptionMatching("[0-9]+ " + unit), 5).getRect();
        int x = r.getX() + r.getWidth() / 2;
        int y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", java.util.Map.of("startX", x, "startY", y, "endX", x,
                "endY", y - notches * 50, "speed", 300));
    }

    /** Drags a wheel 6 notches at a time until it stops moving: its last (up) or first (down) value. */
    private int pushWheelToEnd(String unit, boolean up) {
        int last = wheelValue(unit);
        for (int i = 0; i < 40; i++) {
            dragWheel(unit, up ? 6 : -6);
            long end = System.currentTimeMillis() + 1500;
            while (System.currentTimeMillis() < end && wheelValue(unit) == last) { }
            int now = wheelValue(unit);
            if (now == last) return now;
            if (up ? now < last : now > last) {
                System.out.println("[RR] " + unit + " wheel wrapped from " + last + " to " + now);
                return last;
            }
            last = now;
        }
        return last;
    }

    /** Picks an option the list may show only after scrolling: through the dropdown's search when it has one. */
    private void chooseBySearch(By dropdown, String label) {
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
                    return;
                }
            }
            List<WebElement> options = optionElements();
            if (options.isEmpty()) break;
            Rectangle last = options.get(options.size() - 1).getRect();
            Rectangle first = options.get(0).getRect();
            act.dragFromTo(last.getX() + last.getWidth() / 2, last.getY() - 10, first.getX() + first.getWidth() / 2, first.getY() + 10);
        }
        dismissMenu();
        throw new IllegalStateException("option '" + label + "' not found");
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    private void openAdd() {
        tap(ADD, "Add");
        waitFor(NAME_DD, 10);
        watch("Add New Reason", 1);
    }

    /** Tap the close X inside its bounds but below the status bar; confirm the exit alert when it comes. */
    private void close(String label) {
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        dismissMenu();
        Rectangle r = waitFor(CLOSE, 8).getRect();
        int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, DeviceMetrics.statusBarHeight(driver) + 12), r.getY() + r.getHeight() - 4);
        act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
        boolean alert = waitPresent(EXIT_ALERT, 3);
        System.out.println("[RR] EXIT CASE '" + label + "' -> Confirmation Alert: " + alert);
        if (alert) {
            act.tapElementRealistic(waitFor(EXIT_CONFIRM, 5));
            waitAbsent(EXIT_ALERT, 5);
        }
        waitAbsent(NAME_DD, 8);
    }

    private void recoverToList() {
        try {
            closePickerIfOpen();
        } catch (Exception e) {
            System.out.println("[RR] recovery could not close the picker: " + e);
        }
        for (int i = 0; i < 3 && (!driver.findElements(BARRIER).isEmpty() || !driver.findElements(NAME_DD).isEmpty()); i++) {
            try {
                close("recovery");
            } catch (Exception e) {
                System.out.println("[RR] recovery close failed: " + e);
            }
        }
    }

    private void tap(By by, String what) {
        act.tapElementRealistic(waitFor(by, 8));
        System.out.println("[RR] tapped " + what);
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
        System.out.println("[RR] still present after " + secs + " s: " + by);
    }

    private void printField(String when, By f) {
        List<WebElement> found = driver.findElements(f);
        if (found.isEmpty()) {
            System.out.println("[RR] " + when + ": " + f + " ABSENT");
            return;
        }
        WebElement e = found.get(0);
        System.out.println("[RR] " + when + ": " + e.getAttribute("resource-id") + " class=" + e.getAttribute("className")
                + " text='" + e.getText() + "' desc='" + String.valueOf(e.getAttribute("content-desc")).replace("\n", " / ")
                + "' hint='" + e.getAttribute("hint") + "' enabled=" + e.isEnabled() + " clickable=" + e.getAttribute("clickable")
                + " checked=" + e.getAttribute("checked"));
    }

    private void watch(String tag, int secs) {
        System.out.println("[RR] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RR]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[RR]    <stale node>");
                }
            }
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[RR] --- nodes on " + tag + " ---");
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String id = attr(node, "resource-id"), desc = attr(node, "content-desc"), text = attr(node, "text"), hint = attr(node, "hint");
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty() && !node.startsWith("android.widget.SeekBar")) continue;
            System.out.println("[RR]    " + attr(node, "class").replaceAll(".*\\.", "") + " id=" + id + " desc=\"" + desc.replace("&#10;", " / ")
                    + "\" text=\"" + text + "\" hint=\"" + hint + "\" enabled=" + attr(node, "enabled") + " clickable=" + attr(node, "clickable")
                    + " bounds=" + attr(node, "bounds"));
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
        Path out = Paths.get("target", "ids", String.format("reasonrules-%02d-%s.xml", ++dumpNo, screen));
        Files.createDirectories(out.getParent());
        Files.writeString(out, driver.getPageSource());
        System.out.println("[RR] dumped " + out);
    }

    private void dumpQuietly(String screen) {
        try {
            dump(screen);
            printLabelled(screen);
        } catch (Exception e) {
            System.out.println("[RR] could not dump " + screen + ": " + e);
        }
    }

    private void start() {
        closePickerIfOpen();
        if (!driver.findElements(NAME_DD).isEmpty() || !driver.findElements(TYPE_DD).isEmpty()) close("left open by an earlier run");
        if (!driver.findElements(ROWS).isEmpty()) return;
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

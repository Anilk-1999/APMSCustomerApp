package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageObject.BasePage;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machines.MachineCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeHealthRules -Dudid=emulator-5554 -DdevicePin=1234 [-Dmachine=Machine_8989] [-Dsections=a,b]
 *
 * Health Parameter behaviour on the test machine. The only record it saves is named HealthProbe_….
 */
public class ProbeHealthRules {

    private static final Path OUT = Paths.get("target", "ids");
    private static final String MACHINE = System.getProperty("machine", "Machine_8989");
    private static final String SECTIONS = System.getProperty("sections", "all");

    private static final By LIST_HEADER = Locators.descriptionContaining("All Health Parameter Information");
    private static final By ADD_SCREEN = AppiumBy.accessibilityId("Add New Health");
    private static final By BACK = Locators.id("addHealth_backButton");
    private static final By NAME = Locators.id("addHealth_healthNameField");
    private static final By DESCRIPTION = Locators.id("addHealth_descriptionField");
    private static final By DATA_SOURCE = Locators.id("addHealth_dataSourceDropdown");
    private static final By MACHINE_STATUS = Locators.id("addHealth_machineStatusDropdown");
    private static final By PARAMETER = Locators.id("addHealth_parameterDropdown");
    private static final By UOM = Locators.id("addHealth_uomDropdown");
    private static final By RANGE_TYPE = Locators.id("addHealth_rangeTypeDropdown");
    private static final By DECIMAL = Locators.descriptionStartingWith("No of Decimal");
    private static final By SAFE_MIN = Locators.id("addHealth_safeMinField");
    private static final By SAFE_MAX = Locators.id("addHealth_safeMaxField");
    private static final By CRIT_MIN = Locators.id("addHealth_criticalMinField");
    private static final By CRIT_MAX = Locators.id("addHealth_criticalMaxField");
    private static final By TIMEOUT_TOGGLE = Locators.id("addHealth_stopTriggerToggle");
    private static final By PDF_BTN = Locators.id("addHealth_uploadPdfButton");
    private static final By IMAGE_ADD = Locators.id("addImageTile_addBtn");
    private static final By SUBMIT = Locators.id("addHealth_submitBtn");
    private static final By ADD_STATUS = Locators.id("addHealth_addStatusButton");
    private static final By REMINDER = Locators.id("addHealth_reminderField");
    private static final By ADD_USER = Locators.id("addHealth_addUserButton");
    private static final By DISMISS = AppiumBy.accessibilityId("Dismiss");

    private BaseClass base;
    private AndroidDriver driver;
    private Form form;

    @Test
    public void probeHealthRules() throws Exception {
        base = new BaseClass();
        driver = base.initDriver();
        Files.createDirectories(OUT);
        try {
            start();
            section("exit", this::exitRules);
            section("dropdowns", this::dropdowns);
            section("ranges", this::ranges);
            section("timeout", this::timeout);
            section("status", this::digitalStatus);
            section("manual", this::manual);
            section("uploads", this::uploads);
            section("save", this::saveAndRead);
            section("ranges2", this::ranges2);
            section("timeout2", this::timeout2);
            section("status2", this::status2);
            section("manual2", this::manual2);
            section("uploads2", this::uploads2);
            section("save2", this::save2);
            section("images3", this::images3);
            section("timer3", this::timer3);
            section("reminder3", this::reminder3);
            section("status3", this::status3);
            section("save3", this::save3);
            section("timer4", this::timer4);
            section("reminder4", this::reminder4);
            section("toggles5", this::toggles5);
            section("manual5", this::manual5);
            section("status5", this::status5);
            section("extras6", this::extras6);
            section("editscroll", this::editScroll);
            section("camera", this::camera);
            section("wheels", this::wheels);
            section("dropsearch", this::dropSearch);
            section("gaps7", this::gaps7);
            section("gaps8", this::gaps8);
            section("gaps9", this::gaps9);
            section("addcap", this::addCap);
            section("hrsdefault", this::hrsDefault);
            section("spaces", this::spacesRefocus);
            section("searchrule", this::searchRule);
            section("manualusers", this::manualUsers);
            section("resetwheels", this::resetWheels);
            section("listrows", this::listRows);
        } finally {
            base.quitDriver();
        }
    }

    private interface Section { void run() throws Exception; }

    private void section(String name, Section body) throws Exception {
        if (!SECTIONS.equals("all") && !List.of(SECTIONS.split(",")).contains(name)) return;
        System.out.println("[HR] ================= " + name.toUpperCase() + " =================");
        try {
            body.run();
        } catch (Throwable t) {
            System.out.println("[HR] SECTION " + name + " FAILED: " + t);
            printLabelled("failure in " + name);
            base.quitDriver();
            driver = base.initDriver();
            start();
        }
        leaveToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    private void exitRules() throws Exception {
        openAdd();
        tap(BACK, "back arrow on an untouched form");
        System.out.println("[HR] untouched form: list back=" + waitFor(LIST_HEADER, 6) + " alert=" + present(AppiumBy.accessibilityId("Confirmation Alert")));
        openAdd();
        choose(DATA_SOURCE, "Analog");
        tap(BACK, "back arrow after choosing only a Data Source");
        System.out.println("[HR] dropdown-only change: alert=" + waitFor(AppiumBy.accessibilityId("Confirmation Alert"), 4)
                + " list=" + present(LIST_HEADER));
        if (present(AppiumBy.accessibilityId("Confirmation Alert"))) {
            printLabelled("alert after dropdown-only change");
            tap(Locators.id("backPop_confirmExitBtn"), "Yes, Exit");
            waitFor(LIST_HEADER, 8);
        }
        openAdd();
        form.type(NAME, "Health name", "HealthProbe_exit");
        tap(BACK, "back arrow after typing a name");
        System.out.println("[HR] typed name: alert=" + waitFor(AppiumBy.accessibilityId("Confirmation Alert"), 4));
        printLabelled("exit alert");
        dump("10-exit-alert");
        tap(Locators.id("backPop_closeBtn"), "alert X");
        System.out.println("[HR] after alert X: add screen=" + waitFor(ADD_SCREEN, 4) + " name='" + text(NAME) + "'");
        tap(BACK, "back arrow again");
        waitFor(AppiumBy.accessibilityId("Confirmation Alert"), 4);
        tap(Locators.id("backPop_confirmExitBtn"), "Yes, Exit");
        System.out.println("[HR] after Yes, Exit: list=" + waitFor(LIST_HEADER, 8));
    }

    private void dropdowns() throws Exception {
        openAdd();
        System.out.println("[HR] before a Data Source: parameter enabled=" + attr(PARAMETER, "clickable") + " uom=" + attr(UOM, "clickable")
                + " machineStatus clickable=" + attr(MACHINE_STATUS, "clickable"));
        System.out.println("[HR] Machine Status options BEFORE a source: " + options(MACHINE_STATUS));
        for (String source : List.of("Analog", "Digital Duration", "Digital Counter", "Digital Status", "Digital Meter", "Manual")) {
            choose(DATA_SOURCE, source);
            form.scrollTo(MACHINE_STATUS);
            System.out.println("[HR] " + source + ": machineStatus='" + attr(MACHINE_STATUS, "content-desc") + "' clickable=" + attr(MACHINE_STATUS, "clickable"));
            if ("true".equals(attr(MACHINE_STATUS, "clickable"))) System.out.println("[HR] " + source + " Machine Status options: " + options(MACHINE_STATUS));
            if (present(PARAMETER)) {
                System.out.println("[HR] " + source + " parameters: " + options(PARAMETER));
            }
            if (form.scrollTo(RANGE_TYPE) && "true".equals(attr(RANGE_TYPE, "clickable"))) {
                System.out.println("[HR] " + source + " range types: " + options(RANGE_TYPE));
            }
            if (form.scrollTo(DECIMAL)) System.out.println("[HR] " + source + " decimals: " + options(DECIMAL));
            form.scrollTo(DATA_SOURCE);
        }
        choose(DATA_SOURCE, "Analog");
        form.scrollTo(PARAMETER);
        tap(PARAMETER, "Parameter Name");
        waitFor(DISMISS, 4);
        printLabelled("parameter dropdown open");
        dump("11-parameter-dropdown");
        dismissOverlay();
        List<String> params = options(PARAMETER);
        for (String p : params.subList(0, Math.min(params.size(), 40))) {
            choose(PARAMETER, p);
            System.out.println("[HR] UOM for '" + p + "': " + options(UOM) + " uom now='" + attr(UOM, "content-desc") + "'");
        }
        choose(PARAMETER, params.get(0));
        String uomFirst = attr(UOM, "content-desc");
        choose(PARAMETER, params.get(1));
        System.out.println("[HR] UOM after changing parameter: before='" + uomFirst + "' after='" + attr(UOM, "content-desc") + "'");
        tap(PARAMETER, "Parameter Name (search)");
        waitFor(DISMISS, 4);
        List<WebElement> search = driver.findElements(By.className("android.widget.EditText"));
        System.out.println("[HR] edit texts with dropdown open: " + search.size());
        for (WebElement e : search) System.out.println("[HR]    hint=" + e.getAttribute("hint") + " id=" + e.getAttribute("resource-id") + " bounds=" + e.getAttribute("bounds"));
        WebElement last = search.get(search.size() - 1);
        last.click();
        last.sendKeys("cur");
        waitChange(2);
        System.out.println("[HR] parameter options after searching 'cur': " + overlayOptions());
        last.clear();
        last.sendKeys("zzzz");
        waitChange(2);
        printLabelled("parameter search zzzz");
        dismissOverlay();
    }

    private void ranges() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        form.scrollTo(SAFE_MIN);
        rawType(SAFE_MIN, "ab-c");
        System.out.println("[HR] Safe Min after typing 'ab-c': '" + text(SAFE_MIN) + "'");
        rawType(SAFE_MIN, "-5");
        System.out.println("[HR] Safe Min after typing '-5': '" + text(SAFE_MIN) + "'");
        rawType(SAFE_MIN, "10.55");
        System.out.println("[HR] Safe Min after typing '10.55' with 0 decimals: '" + text(SAFE_MIN) + "'");
        choose(DECIMAL, "2");
        rawType(SAFE_MIN, "10.555");
        System.out.println("[HR] Safe Min after typing '10.555' with 2 decimals: '" + text(SAFE_MIN) + "'");
        rawType(SAFE_MIN, "1234567890123");
        System.out.println("[HR] Safe Min after typing 13 digits: '" + text(SAFE_MIN) + "'");
        choose(DECIMAL, "0");

        String[][] both = {
                {"empty", "", "", "", ""},
                {"valid 10/20/5/25", "10", "20", "5", "25"},
                {"safeMin = safeMax", "10", "10", "5", "25"},
                {"safeMin > safeMax", "20", "10", "5", "25"},
                {"critMin = safeMin", "10", "20", "10", "25"},
                {"critMin > safeMin", "10", "20", "15", "25"},
                {"critMax = safeMax", "10", "20", "5", "20"},
                {"critMax < safeMax", "10", "20", "5", "15"},
        };
        for (String[] c : both) {
            form.scrollTo(SAFE_MIN);
            rawType(SAFE_MIN, c[1]);
            rawType(SAFE_MAX, c[2]);
            rawType(CRIT_MIN, c[3]);
            rawType(CRIT_MAX, c[4]);
            submitAndPrintRange("Both " + c[0]);
        }
        for (String type : List.of("Upper Limit Only", "Lower Limit Only")) {
            form.scrollTo(RANGE_TYPE);
            choose(RANGE_TYPE, type);
            printRangeArea(type + " layout");
            By safe = type.startsWith("Upper") ? SAFE_MAX : SAFE_MIN;
            By crit = type.startsWith("Upper") ? CRIT_MAX : CRIT_MIN;
            String[][] cases = type.startsWith("Upper")
                    ? new String[][]{{"empty", "", ""}, {"safe < critical", "10", "20"}, {"safe = critical", "10", "10"}, {"safe > critical", "20", "10"}}
                    : new String[][]{{"empty", "", ""}, {"safe > critical", "20", "10"}, {"safe = critical", "10", "10"}, {"safe < critical", "10", "20"}};
            for (String[] c : cases) {
                form.scrollTo(safe);
                rawType(safe, c[1]);
                rawType(crit, c[2]);
                submitAndPrintRange(type + " " + c[0]);
            }
        }
        form.scrollTo(RANGE_TYPE);
        choose(RANGE_TYPE, "Both");
        printRangeArea("back to Both (values kept?)");
        for (String source : List.of("Digital Duration", "Digital Counter")) {
            form.scrollTo(DATA_SOURCE);
            choose(DATA_SOURCE, source);
            for (String[] c : new String[][]{{"safe = critical", "10", "10"}, {"safe > critical", "20", "10"}, {"safe < critical", "10", "20"}}) {
                form.scrollTo(SAFE_MAX);
                rawType(SAFE_MAX, c[1]);
                rawType(CRIT_MAX, c[2]);
                submitAndPrintRange(source + " " + c[0]);
            }
        }
    }

    private void timeout() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        form.scrollTo(TIMEOUT_TOGGLE);
        System.out.println("[HR] toggle checked before: " + attr(TIMEOUT_TOGGLE, "checked"));
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle");
        waitChange(3);
        System.out.println("[HR] toggle checked after: " + attr(TIMEOUT_TOGGLE, "checked"));
        printLabelled("timeout on");
        submitAndPrint("timeout on, stop trigger empty");
        WebElement trigger = firstByHint("Stop Trigger");
        if (trigger == null) trigger = first(Locators.idMatching("(?i)addHealth_.*(stopTrigger|duration|trigger)(Field|Input).*"));
        if (trigger == null) throw new IllegalStateException("No Stop Trigger field");
        System.out.println("[HR] stop trigger field id=" + trigger.getAttribute("resource-id") + " class=" + trigger.getAttribute("className"));
        form.tapIt(trigger);
        waitFor(AppiumBy.accessibilityId("Select Duration"), 6);
        printLabelled("Select Duration popup");
        dump("12-select-duration");
        tap(Locators.id("popupTitle_close"), "duration X");
        System.out.println("[HR] duration popup closed=" + waitGone(AppiumBy.accessibilityId("Select Duration"), 4));
        form.tapIt(firstByHint("Stop Trigger"));
        waitFor(AppiumBy.accessibilityId("Select Duration"), 6);
        WebElement save = first(Locators.descriptionContaining("Save"));
        if (save != null) form.tapIt(save);
        waitChange(3);
        printLabelled("after Save with 00:00");
        if (present(AppiumBy.accessibilityId("Select Duration"))) {
            List<WebElement> wheels = driver.findElements(Locators.descriptionMatching("[0-9]+ (hour|min|sec)"));
            System.out.println("[HR] wheel items: " + wheels.size());
            for (WebElement w : wheels) System.out.println("[HR]    " + w.getAttribute("content-desc") + " " + w.getAttribute("bounds"));
            WebElement oneMin = first(AppiumBy.accessibilityId("1 min"));
            if (oneMin != null) form.tapIt(oneMin);
            WebElement fiveSec = first(AppiumBy.accessibilityId("2 sec"));
            if (fiveSec != null) form.tapIt(fiveSec);
            waitChange(2);
            printLabelled("after picking 1 min 2 sec");
            save = first(Locators.descriptionContaining("Save"));
            if (save != null) form.tapIt(save);
            waitChange(3);
        }
        printLabelled("stop trigger after save");
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle off");
        waitChange(3);
        System.out.println("[HR] trigger field after toggle off: " + (firstByHint("Stop Trigger") != null));
    }

    private void digitalStatus() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Digital Status");
        submitAndPrint("digital status, no statuses");
        form.scrollTo(ADD_STATUS);
        tap(ADD_STATUS, "Add status +");
        waitChange(4);
        printLabelled("add status sheet");
        dump("13-add-status-sheet");
        WebElement add = first(Locators.idMatching("(?i).*status.*(add|submit).*Btn"));
        if (add == null) add = first(AppiumBy.accessibilityId("Add"));
        System.out.println("[HR] sheet Add: " + (add == null ? "NONE" : add.getAttribute("resource-id") + " enabled=" + add.getAttribute("enabled")));
        if (add != null) { form.tapIt(add); waitChange(3); printLabelled("sheet after empty Add"); }
        List<WebElement> fields = driver.findElements(By.className("android.widget.EditText"));
        for (WebElement f : fields) System.out.println("[HR]    field hint=" + f.getAttribute("hint") + " id=" + f.getAttribute("resource-id"));
        WebElement value = null, name = null;
        for (WebElement f : fields) {
            String hint = String.valueOf(f.getAttribute("hint"));
            if (hint.startsWith("Status Value")) value = f;
            if (hint.startsWith("Status Name")) name = f;
        }
        if (value != null) {
            value.click(); value.sendKeys("ab1.5-2");
            System.out.println("[HR] Status Value after 'ab1.5-2': '" + value.getAttribute("text") + "'");
        }
        if (name != null) { name.click(); name.sendKeys("Running @#1"); }
        form.closeKeyboard();
        printLabelled("sheet filled, no colour");
        if (add != null) { form.tapIt(first(Locators.idMatching("(?i).*status.*(add|submit).*Btn"), AppiumBy.accessibilityId("Add"))); waitChange(3); printLabelled("sheet after Add without colour"); }
        List<WebElement> colours = driver.findElements(Locators.idMatching("(?i).*colou?r.*"));
        System.out.println("[HR] colour nodes: " + colours.size());
        for (WebElement c : colours) System.out.println("[HR]    " + c.getAttribute("resource-id") + " desc=" + c.getAttribute("content-desc") + " checked=" + c.getAttribute("checked") + " " + c.getAttribute("bounds"));
        if (colours.size() >= 2) {
            form.tapIt(colours.get(0)); waitChange(2);
            form.tapIt(colours.get(1)); waitChange(2);
            for (WebElement c : driver.findElements(Locators.idMatching("(?i).*colou?r.*"))) System.out.println("[HR]    after 2 taps " + c.getAttribute("resource-id") + " checked=" + c.getAttribute("checked") + " selected=" + c.getAttribute("selected"));
        }
        form.tapIt(first(Locators.idMatching("(?i).*status.*(add|submit).*Btn"), AppiumBy.accessibilityId("Add")));
        waitChange(4);
        printLabelled("form after the first status");
        submitAndPrint("digital status with one status");
        form.scrollTo(ADD_STATUS);
        tap(ADD_STATUS, "Add status + (second)");
        waitChange(4);
        for (WebElement f : driver.findElements(By.className("android.widget.EditText"))) {
            String hint = String.valueOf(f.getAttribute("hint"));
            f.click();
            f.sendKeys(hint.startsWith("Status Value") ? "1" : "Running @#1");
        }
        form.closeKeyboard();
        List<WebElement> colours2 = driver.findElements(Locators.idMatching("(?i).*colou?r.*"));
        if (!colours2.isEmpty()) form.tapIt(colours2.get(0));
        form.tapIt(first(Locators.idMatching("(?i).*status.*(add|submit).*Btn"), AppiumBy.accessibilityId("Add")));
        waitChange(4);
        printLabelled("after a duplicate name+value status");
        dump("14-two-statuses");
        List<WebElement> remove = driver.findElements(Locators.idMatching("(?i)addHealth_.*(remove|delete).*"));
        System.out.println("[HR] remove controls: " + remove.size());
        for (WebElement r : remove) System.out.println("[HR]    " + r.getAttribute("resource-id") + " " + r.getAttribute("bounds"));
    }

    private void manual() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Manual");
        submitAndPrint("manual empty");
        form.scrollTo(REMINDER);
        tap(REMINDER, "Set Reminder");
        waitFor(AppiumBy.accessibilityId("Manual Health Reminder"), 6);
        printLabelled("reminder popup");
        dump("15-reminder-popup");
        WebElement submit = first(Locators.idMatching("(?i).*reminder.*submit.*"), AppiumBy.accessibilityId("Submit"));
        System.out.println("[HR] reminder submit id=" + (submit == null ? "NONE" : submit.getAttribute("resource-id")));
        if (submit != null) { form.tapIt(submit); waitChange(3); printLabelled("reminder submit without a slot"); }
        WebElement plus = first(Locators.idMatching("(?i).*(timeSlot|slot).*(add|plus).*"));
        System.out.println("[HR] add slot id=" + (plus == null ? "NONE" : plus.getAttribute("resource-id")));
        if (plus != null) {
            form.tapIt(plus);
            waitFor(AppiumBy.accessibilityId("Add Time Slot"), 6);
            printLabelled("add time slot popup");
            dump("16-add-time-slot");
            WebElement save = first(Locators.idMatching("(?i).*slot.*save.*"), AppiumBy.accessibilityId("Save"));
            if (save != null) { form.tapIt(save); waitChange(3); }
            printLabelled("reminder popup with a slot");
        }
        for (String day : List.of("Mon", "Wed")) {
            WebElement d = first(AppiumBy.accessibilityId(day));
            if (d != null) { form.tapIt(d); waitChange(2); }
        }
        printLabelled("after tapping Mon and Wed");
        WebElement stop = first(Locators.idMatching("(?i).*(machineStop|stopTrigger).*"));
        if (stop != null) { form.tapIt(stop); waitChange(3); printLabelled("machine stop trigger on"); }
        submit = first(Locators.idMatching("(?i).*reminder.*submit.*"), AppiumBy.accessibilityId("Submit"));
        if (submit != null) { form.tapIt(submit); waitChange(3); }
        printLabelled("form after the reminder submit");
        form.scrollTo(ADD_USER);
        tap(ADD_USER, "Add Users +");
        waitFor(AppiumBy.accessibilityId("Select Users"), 6);
        printLabelled("select users sheet");
        dump("17-select-users");
        List<WebElement> boxes = driver.findElements(By.className("android.widget.CheckBox"));
        if (!boxes.isEmpty()) { form.tapIt(boxes.get(0)); waitChange(2); }
        WebElement usersSubmit = first(Locators.idMatching("(?i).*user.*submit.*"));
        if (usersSubmit != null) { form.tapIt(usersSubmit); waitChange(3); }
        printLabelled("form after picking a user");
    }

    private void uploads() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Digital Meter");
        for (int i = 1; i <= 3; i++) {
            form.scrollTo(PDF_BTN);
            tap(PDF_BTN, "Upload PDF #" + i);
            waitChange(5);
            if (driver.getPageSource().contains("com.google.android.documentsui") || driver.getPageSource().contains("com.android.documentsui")) {
                if (i == 1) dump("18-pdf-picker");
                pickFromPicker("health-doc-" + i);
            } else {
                System.out.println("[HR] Upload PDF #" + i + " opened no picker");
            }
            waitFor(ADD_SCREEN, 10);
            waitChange(3);
            printMessages("PDF #" + i);
        }
        printLabelled("after three PDF attempts");
        dump("19-pdfs-attached");
        for (int i = 1; i <= 3; i++) {
            form.scrollTo(IMAGE_ADD);
            if (!present(IMAGE_ADD)) { System.out.println("[HR] no Add Image tile before image #" + i); break; }
            tap(IMAGE_ADD, "Add Image #" + i);
            waitChange(4);
            if (i == 1) { printLabelled("image source sheet"); dump("20-image-sheet"); }
            WebElement gallery = first(Locators.idMatching("(?i).*gallery.*"), AppiumBy.accessibilityId("Choose from Gallery"));
            if (gallery == null) throw new IllegalStateException("No Choose from Gallery option");
            System.out.println("[HR] gallery option id=" + gallery.getAttribute("resource-id"));
            form.tapIt(gallery);
            waitChange(6);
            if (i == 1) { printPackages(); dump("21-gallery-picker"); }
            pickFromPicker("health-img-" + i);
            waitChange(6);
            if (!present(ADD_SCREEN)) {
                printPackages();
                if (i == 1) { printLabelled("after choosing an image"); dump("22-after-image-pick"); }
                WebElement done = first(Locators.descriptionMatching("(?i)(done|save|ok|✓)"), AppiumBy.xpath("//*[@clickable='true' and contains(@resource-id,'done')]"));
                System.out.println("[HR] editor confirm: " + (done == null ? "NONE" : done.getAttribute("content-desc") + " " + done.getAttribute("resource-id")));
                if (done != null) form.tapIt(done);
                waitFor(ADD_SCREEN, 10);
            }
            waitChange(3);
            printMessages("image #" + i);
        }
        printLabelled("after image attempts");
        dump("23-images-attached");
    }

    private void saveAndRead() throws Exception {
        openAdd();
        String name = "HealthProbe_" + (System.currentTimeMillis() % 100000);
        form.type(NAME, "Health name", name);
        form.type(DESCRIPTION, "Description", "Probe description");
        choose(DATA_SOURCE, "Digital Meter");
        List<String> params = options(PARAMETER);
        choose(PARAMETER, params.get(0));
        List<String> uoms = options(UOM);
        choose(UOM, uoms.get(0));
        submitAndPrint("digital meter without PDF or image");
        form.scrollTo(PDF_BTN);
        tap(PDF_BTN, "Upload PDF");
        waitChange(5);
        pickFromPicker("health-doc-1");
        waitFor(ADD_SCREEN, 10);
        submitAndPrint("digital meter with PDF, no image");
        form.scrollTo(IMAGE_ADD);
        tap(IMAGE_ADD, "Add Image");
        waitChange(4);
        form.tapIt(first(Locators.idMatching("(?i).*gallery.*"), AppiumBy.accessibilityId("Choose from Gallery")));
        waitChange(6);
        pickFromPicker("health-img-1");
        waitChange(6);
        if (!present(ADD_SCREEN)) {
            WebElement done = first(Locators.descriptionMatching("(?i)(done|save|ok|✓)"), AppiumBy.xpath("//*[@clickable='true' and contains(@resource-id,'done')]"));
            if (done != null) form.tapIt(done);
            waitFor(ADD_SCREEN, 10);
        }
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit (valid)");
        for (int i = 0; i < 20; i++) {
            Set<String> seen = messages();
            if (!seen.isEmpty()) System.out.println("[HR] +" + i + " messages " + seen);
            if (present(LIST_HEADER)) break;
            waitChange(1);
        }
        System.out.println("[HR] saved '" + name + "' list=" + waitFor(LIST_HEADER, 20));
        printLabelled("list after save");
        dump("24-list-after-save");
        WebElement row = first(Locators.descriptionContaining(name));
        if (row == null) throw new IllegalStateException("Saved row not listed");
        System.out.println("[HR] row id=" + row.getAttribute("resource-id") + " desc=\"" + oneLine(row.getAttribute("content-desc")) + "\"");
        form.tapIt(row);
        waitFor(AppiumBy.accessibilityId("View Health"), 15);
        waitChange(3);
        sweep("25-view");
        leaveToList();
        row = first(Locators.descriptionContaining(name));
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        waitChange(3);
        printLabelled("swiped row");
        WebElement edit = first(Locators.idMatching("(?i).*editBtn.*"), AppiumBy.accessibilityId("Edit"));
        form.tapIt(edit);
        waitFor(AppiumBy.accessibilityId("Edit Health"), 15);
        waitChange(3);
        sweep("26-edit");
        form.scrollTo(Locators.descriptionMatching("(Active|Inactive)"));
        WebElement status = first(Locators.descriptionMatching("(Active|Inactive)"));
        if (status != null) {
            System.out.println("[HR] status chip id=" + status.getAttribute("resource-id") + " clickable=" + status.getAttribute("clickable"));
            form.tapIt(status);
            waitChange(3);
            printLabelled("after tapping the status chip");
            dump("27-status-chip");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SECOND ROUND
    // ═══════════════════════════════════════════════════════════

    private void ranges2() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        form.scrollTo(SAFE_MIN);
        form.tapIt(first(SAFE_MIN));
        System.out.println("[HR] keypad on Safe Min: digits=" + form.digitKeys() + " letters=" + form.letterKeys() + " keys=" + keyLabels());
        form.closeKeyboard();
        String[][] cases = {
                {"0 dp, decimals typed", "0", "10.5", "20", "5", "25"},
                {"2 dp, 2 decimals", "2", "10.55", "20.55", "5.55", "25.55"},
                {"2 dp, 3 decimals", "2", "10.555", "20", "5", "25"},
                {"0 dp, 8 digits", "0", "10000000", "20000000", "5000000", "30000000"},
                {"0 dp, 9 digits", "0", "10", "20", "5", "123456789"},
                {"0 dp, negatives", "0", "-10", "20", "-15", "25"},
        };
        for (String[] c : cases) {
            choose(DECIMAL, c[1]);
            rawType(SAFE_MIN, c[2]);
            rawType(SAFE_MAX, c[3]);
            rawType(CRIT_MIN, c[4]);
            rawType(CRIT_MAX, c[5]);
            System.out.println("[HR] typed " + c[0] + ": " + text(SAFE_MIN) + "/" + text(SAFE_MAX) + "/" + text(CRIT_MIN) + "/" + text(CRIT_MAX));
            submitAndPrintRange("ranges2 " + c[0]);
            printReserved("ranges2 " + c[0]);
        }
        choose(PARAMETER, "Count");
        form.scrollTo(DECIMAL);
        System.out.println("[HR] after Count: decimal desc='" + oneLine(attr(DECIMAL, "content-desc")) + "' clickable=" + attr(DECIMAL, "clickable") + " uom='" + oneLine(attr(UOM, "content-desc")) + "'");
        List<String> uoms = options(UOM);
        if (!uoms.isEmpty()) choose(UOM, uoms.get(0));
        rawType(SAFE_MIN, "10");
        rawType(SAFE_MAX, "20");
        rawType(CRIT_MIN, "5");
        rawType(CRIT_MAX, "15");
        submitAndPrintRange("Count, crit max < safe max");
        printReserved("Count with UOM");
        form.scrollTo(RANGE_TYPE);
        choose(RANGE_TYPE, "Upper Limit Only");
        rawType(SAFE_MAX, "20");
        rawType(CRIT_MAX, "30");
        printReserved("upper only");
        choose(RANGE_TYPE, "Lower Limit Only");
        rawType(SAFE_MIN, "20");
        rawType(CRIT_MIN, "10");
        printReserved("lower only");
        form.scrollTo(NAME);
        String longName = "N".repeat(120);
        rawType(NAME, longName);
        System.out.println("[HR] Health Name length after typing 120: " + text(NAME).length() + " hint=" + attr(NAME, "hint"));
        rawType(DESCRIPTION, "D".repeat(300));
        System.out.println("[HR] Description length after typing 300: " + text(DESCRIPTION).length() + " hint=" + attr(DESCRIPTION, "hint"));
        By hardware = Locators.id("addHealth_hardwareDescField");
        rawType(hardware, "H".repeat(300));
        System.out.println("[HR] Hardware Description length after typing 300: " + text(hardware).length() + " hint=" + attr(hardware, "hint"));
        rawType(NAME, "   ");
        submitAndPrint("spaces-only name");
    }

    private void timeout2() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        By trigger = Locators.id("addHealth_stopTriggerField");
        form.scrollTo(TIMEOUT_TOGGLE);
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle");
        System.out.println("[HR] trigger field shown=" + waitFor(trigger, 4));
        form.scrollTo(trigger);
        tap(trigger, "Stop Trigger field");
        System.out.println("[HR] Select Duration open=" + waitFor(AppiumBy.accessibilityId("Select Duration"), 6));
        printLabelled("select duration");
        dump("30-select-duration");
        printIdsOnScreen("select duration");
        tap(Locators.id("popupTitle_close"), "duration X");
        System.out.println("[HR] closed by X=" + waitGone(AppiumBy.accessibilityId("Select Duration"), 4) + " field='" + oneLine(attr(trigger, "content-desc")) + "' hint='" + attr(trigger, "hint") + "' text='" + attr(trigger, "text") + "'");
        tap(trigger, "Stop Trigger field again");
        waitFor(AppiumBy.accessibilityId("Select Duration"), 6);
        WebElement minWheel = first(AppiumBy.accessibilityId("0 min"));
        if (minWheel != null) {
            Rectangle r = minWheel.getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                    "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - 2 * r.getHeight(), "speed", 300));
            waitChange(2);
        }
        WebElement secWheel = first(AppiumBy.accessibilityId("0 sec"));
        if (secWheel != null) {
            Rectangle r = secWheel.getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                    "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - r.getHeight(), "speed", 300));
            waitChange(2);
        }
        printLabelled("duration after dragging min and sec");
        WebElement save = first(Locators.idMatching("(?i).*duration.*save.*"), AppiumBy.accessibilityId("Save"));
        System.out.println("[HR] duration save: " + (save == null ? "NONE" : save.getAttribute("resource-id")));
        if (save != null) form.tapIt(save);
        waitGone(AppiumBy.accessibilityId("Select Duration"), 4);
        form.scrollTo(trigger);
        System.out.println("[HR] trigger after save: desc='" + oneLine(attr(trigger, "content-desc")) + "' hint='" + attr(trigger, "hint") + "' text='" + attr(trigger, "text") + "'");
        printNear(trigger, "trigger area");
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle off");
        System.out.println("[HR] trigger gone after toggle off=" + waitGone(trigger, 4));
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle on again");
        waitFor(trigger, 4);
        System.out.println("[HR] trigger after toggling back on: hint='" + attr(trigger, "hint") + "' text='" + attr(trigger, "text") + "' desc='" + oneLine(attr(trigger, "content-desc")) + "'");
    }

    private void status2() throws Exception {
        openAdd();
        form.type(NAME, "Health name", "HealthProbe_status");
        choose(DATA_SOURCE, "Digital Status");
        By sheet = AppiumBy.accessibilityId("Add Status and Values");
        By sName = Locators.id("healthData_statusNameInput");
        By sValue = Locators.id("healthData_statusValueInput");
        By sAdd = Locators.id("healthData_submitBtn");
        tap(ADD_STATUS, "Add status +");
        waitFor(sheet, 5);
        printIdsOnScreen("status sheet");
        form.tapIt(first(sValue));
        System.out.println("[HR] keypad on Status value: digits=" + form.digitKeys() + " letters=" + form.letterKeys() + " keys=" + keyLabels());
        form.closeKeyboard();
        for (String v : List.of("123456789", "1.5", "-1", "")) {
            rawType(sValue, v);
            rawType(sName, "On");
            tap(sAdd, "status Add");
            waitChange(2);
            System.out.println("[HR] status value '" + v + "' -> field='" + text(sValue) + "' hint='" + attr(sValue, "hint") + "' sheet open=" + present(sheet) + " msgs=" + messages());
            if (!present(sheet)) { tap(ADD_STATUS, "Add status + again"); waitFor(sheet, 5); }
        }
        byte[][] before = swatches();
        form.tapIt(first(Locators.id("healthData_colorSwatch_1")));
        waitChange(1);
        byte[][] green = swatches();
        form.tapIt(first(Locators.id("healthData_colorSwatch_2")));
        waitChange(1);
        byte[][] red = swatches();
        for (int i = 0; i < 4; i++) {
            System.out.println("[HR] swatch " + (i + 1) + ": untouched=" + java.util.Arrays.hashCode(before[i]) + " afterGreen=" + java.util.Arrays.hashCode(green[i]) + " afterRed=" + java.util.Arrays.hashCode(red[i]));
        }
        System.out.println("[HR] 'Please select a color' still shown: " + present(AppiumBy.accessibilityId("Please select a color")));
        rawType(sValue, "1");
        rawType(sName, "On");
        tap(sAdd, "status Add (On/1/Red)");
        System.out.println("[HR] sheet closed after valid Add=" + waitGone(sheet, 4));
        submitAndPrint("one status");
        tap(ADD_STATUS, "Add status + second");
        waitFor(sheet, 5);
        rawType(sValue, "1");
        rawType(sName, "Off");
        form.tapIt(first(Locators.id("healthData_colorSwatch_4")));
        tap(sAdd, "status Add (Off/1 duplicate value)");
        waitChange(2);
        System.out.println("[HR] duplicate value: sheet open=" + present(sheet) + " msgs=" + messages() + " value hint=" + attr(sValue, "hint"));
        if (present(sheet)) {
            rawType(sValue, "0");
            tap(sAdd, "status Add (Off/0)");
            waitGone(sheet, 4);
        }
        tap(ADD_STATUS, "Add status + third");
        waitFor(sheet, 5);
        rawType(sValue, "2");
        rawType(sName, "On");
        form.tapIt(first(Locators.id("healthData_colorSwatch_3")));
        tap(sAdd, "status Add (On duplicate name)");
        waitChange(2);
        System.out.println("[HR] duplicate name: sheet open=" + present(sheet) + " msgs=" + messages() + " name hint=" + attr(sName, "hint"));
        if (present(sheet)) tap(Locators.id("popupTitleShift_close"), "status sheet X");
        waitGone(sheet, 4);
        printStatusRows("statuses");
        WebElement item = first(Locators.id("addHealth_statusItem_0"));
        if (item != null) {
            form.tapIt(item);
            waitChange(2);
            System.out.println("[HR] tapping a status row opened the sheet=" + present(sheet));
            printLabelled("after tapping status row 0");
            if (present(sheet)) tap(Locators.id("popupTitleShift_close"), "status sheet X");
            waitGone(sheet, 4);
        }
        tap(Locators.id("addHealth_deleteStatusButton_0"), "delete status 0");
        waitChange(2);
        printStatusRows("after deleting status 0");
        submitAndPrint("after delete");
        tap(ADD_STATUS, "Add status + to test X");
        waitFor(sheet, 5);
        rawType(sName, "Discarded");
        tap(Locators.id("popupTitleShift_close"), "status sheet X with typed name");
        System.out.println("[HR] X closed the sheet=" + waitGone(sheet, 4));
        printStatusRows("after X");
    }

    private void manual2() throws Exception {
        openAdd();
        form.type(NAME, "Health name", "HealthProbe_manual");
        choose(DATA_SOURCE, "Manual");
        By popup = AppiumBy.accessibilityId("Manual Health Reminder");
        tap(REMINDER, "Set Reminder");
        System.out.println("[HR] reminder popup open=" + waitFor(popup, 6));
        printIdsOnScreen("reminder popup");
        printLabelled("reminder popup");
        dump("31-reminder");
        WebElement submit = byIdOrDesc("(?i).*reminder.*(submit|save).*", "Submit");
        System.out.println("[HR] reminder submit: " + describeEl(submit));
        form.tapIt(submit);
        for (int i = 0; i < 6; i++) { System.out.println("[HR] +" + i + " after reminder submit without slot: " + messages()); waitChange(1); }
        WebElement plus = byIdOrDesc("(?i).*(timeslot|time_slot|slot).*(add|plus|btn).*", null);
        System.out.println("[HR] add slot: " + describeEl(plus));
        if (plus != null) {
            form.tapIt(plus);
            System.out.println("[HR] Add Time Slot open=" + waitFor(AppiumBy.accessibilityId("Add Time Slot"), 5));
            printIdsOnScreen("add time slot");
            printLabelled("add time slot");
            dump("32-add-time-slot");
            WebElement save = byIdOrDesc("(?i).*slot.*(save|submit).*", "Save");
            form.tapIt(save);
            waitGone(AppiumBy.accessibilityId("Add Time Slot"), 4);
            printLabelled("reminder popup with one slot");
        }
        for (String day : List.of("Mon", "Tue")) {
            WebElement d = first(AppiumBy.accessibilityId(day), Locators.descriptionStartingWith(day));
            if (d != null) { form.tapIt(d); waitChange(1); }
            System.out.println("[HR] after tapping " + day + ": info=" + infoLine());
        }
        WebElement stop = byIdOrDesc("(?i).*(machinestop|stoptrigger|toggle).*", null);
        System.out.println("[HR] machine stop toggle: " + describeEl(stop));
        if (stop != null) { form.tapIt(stop); waitChange(2); printLabelled("machine stop on"); }
        WebElement notif = byIdOrDesc("(?i).*notification.*", null);
        System.out.println("[HR] user notification control: " + describeEl(notif));
        if (notif != null) { form.tapIt(notif); waitChange(2); printLabelled("after tapping user notification"); dump("33-notification-wheel"); }
        submit = byIdOrDesc("(?i).*reminder.*(submit|save).*", "Submit");
        form.tapIt(submit);
        System.out.println("[HR] reminder popup closed=" + waitGone(popup, 5) + " msgs=" + messages());
        form.scrollTo(REMINDER);
        System.out.println("[HR] reminder field: desc='" + oneLine(attr(REMINDER, "content-desc")) + "' text='" + attr(REMINDER, "text") + "' hint='" + attr(REMINDER, "hint") + "'");
        printNear(REMINDER, "reminder area");
        tap(ADD_USER, "Add Users +");
        System.out.println("[HR] select users open=" + waitFor(AppiumBy.accessibilityId("Select Users"), 6));
        printIdsOnScreen("select users");
        dump("34-select-users");
        List<WebElement> boxes = driver.findElements(By.className("android.widget.CheckBox"));
        System.out.println("[HR] user check boxes: " + boxes.size());
        WebElement usersSubmit = byIdOrDesc("(?i).*user.*submit.*", null);
        System.out.println("[HR] users submit before tick: " + describeEl(usersSubmit));
        if (!boxes.isEmpty()) { form.tapIt(boxes.get(0)); waitChange(1); }
        usersSubmit = byIdOrDesc("(?i).*user.*submit.*", null);
        System.out.println("[HR] users submit after tick: " + describeEl(usersSubmit));
        if (usersSubmit != null) form.tapIt(usersSubmit);
        waitGone(AppiumBy.accessibilityId("Select Users"), 5);
        printNear(ADD_USER, "users area");
        printIdsOnScreen("form after users");
        submitAndPrint("manual after reminder + user");
    }

    private void uploads2() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Digital Meter");
        for (int i = 1; i <= 3; i++) {
            form.scrollTo(PDF_BTN);
            tap(PDF_BTN, "Upload PDF #" + i);
            boolean picker = waitForPackage("documentsui", 6);
            if (picker) {
                pickExact("health-doc-" + i + ".pdf");
                waitFor(ADD_SCREEN, 10);
            } else {
                for (int t = 0; t < 4; t++) System.out.println("[HR] PDF #" + i + " no picker; msgs=" + messages());
            }
            printPdfRows("after PDF #" + i);
        }
        tap(Locators.id("addHealth_pdfFile_0_delete"), "PDF 0 delete");
        waitChange(2);
        System.out.println("[HR] after deleting PDF 0: msgs=" + messages());
        printLabelled("after PDF delete tap");
        printPdfRows("after PDF delete");
        for (int i = 1; i <= 3; i++) {
            form.scrollTo(IMAGE_ADD);
            if (!present(IMAGE_ADD)) { System.out.println("[HR] Add Image tile gone before image #" + i); printNear(Locators.descriptionContaining("Uploaded"), "image area"); break; }
            tap(IMAGE_ADD, "Add Image #" + i);
            waitFor(Locators.id("imagePickerOptions_galleryBtn"), 5);
            tap(Locators.id("imagePickerOptions_galleryBtn"), "Choose from Gallery");
            waitForPackage("documentsui", 8);
            pickExact("health-img-" + i + ".jpg");
            for (int t = 0; t < 10 && !present(ADD_SCREEN); t++) {
                printPackages();
                if (t == 0) { printLabelled("after picking image " + i); dump("35-after-image-pick-" + i); }
                waitChange(2);
            }
            printNear(Locators.descriptionContaining("Uploaded"), "image area after #" + i);
        }
        dump("36-images");
        printIdsOnScreen("form with images");
    }

    private void save2() throws Exception {
        openAdd();
        String name = "HealthProbe_" + (System.currentTimeMillis() % 100000);
        form.type(NAME, "Health name", name);
        form.type(DESCRIPTION, "Description", "Probe description");
        form.type(Locators.id("addHealth_hardwareDescField"), "Hardware", "Probe hardware");
        choose(DATA_SOURCE, "Analog");
        List<String> params = options(PARAMETER);
        String param = null;
        for (String p : params) {
            choose(PARAMETER, p);
            if ("true".equals(attr(UOM, "clickable"))) { param = p; break; }
        }
        List<String> uoms = options(UOM);
        choose(UOM, uoms.get(0));
        choose(DECIMAL, "2");
        rawType(SAFE_MIN, "10.5");
        rawType(SAFE_MAX, "20.25");
        rawType(CRIT_MIN, "5");
        rawType(CRIT_MAX, "25");
        form.scrollTo(PDF_BTN);
        tap(PDF_BTN, "Upload PDF");
        waitForPackage("documentsui", 6);
        pickExact("health-doc-1.pdf");
        waitFor(ADD_SCREEN, 10);
        form.scrollTo(IMAGE_ADD);
        tap(IMAGE_ADD, "Add Image");
        waitFor(Locators.id("imagePickerOptions_galleryBtn"), 5);
        tap(Locators.id("imagePickerOptions_galleryBtn"), "Choose from Gallery");
        waitForPackage("documentsui", 8);
        pickExact("health-img-1.jpg");
        for (int t = 0; t < 10 && !present(ADD_SCREEN); t++) waitChange(2);
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit (valid)");
        for (int i = 0; i < 25 && !present(LIST_HEADER); i++) {
            Set<String> seen = messages();
            if (!seen.isEmpty()) System.out.println("[HR] +" + i + " " + seen);
            waitChange(1);
        }
        for (int i = 0; i < 4; i++) { System.out.println("[HR] on list +" + i + " " + messages()); waitChange(1); }
        System.out.println("[HR] saved '" + name + "' param=" + param + " list=" + present(LIST_HEADER));
        WebElement row = first(Locators.descriptionContaining(name));
        if (row == null) throw new IllegalStateException("Saved row not listed");
        System.out.println("[HR] row id=" + row.getAttribute("resource-id") + " desc=\"" + oneLine(row.getAttribute("content-desc")) + "\"");
        printLabelled("list with the saved row");
        form.tapIt(row);
        waitFor(AppiumBy.accessibilityId("View Health"), 15);
        sweep("37-view");
        printIdsOnScreen("view");
        leaveToList();
        row = first(Locators.descriptionContaining(name));
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        waitChange(2);
        printIdsOnScreen("swiped row");
        WebElement edit = first(Locators.idMatching("(?i).*edit.*"), AppiumBy.accessibilityId("Edit"));
        form.tapIt(edit);
        waitFor(AppiumBy.accessibilityId("Edit Health"), 15);
        sweep("38-edit");
        printIdsOnScreen("edit");
        form.scrollToTop();
        WebElement status = first(Locators.descriptionMatching("(Active|Inactive)"));
        System.out.println("[HR] status chip: " + describeEl(status));
        if (status != null) {
            form.tapIt(status);
            waitChange(2);
            printLabelled("after tapping the status chip");
            WebElement cancel = first(AppiumBy.accessibilityId("Cancel"), Locators.id("popupTitle_close"));
            if (cancel != null && !present(AppiumBy.accessibilityId("Edit Health"))) form.tapIt(cancel);
        }
        By save = Locators.id("addHealth_submitBtn");
        form.scrollTo(save);
        tap(save, "Save without changes");
        for (int i = 0; i < 12; i++) {
            Set<String> seen = messages();
            if (!seen.isEmpty()) System.out.println("[HR] save-no-change +" + i + " " + seen + " list=" + present(LIST_HEADER));
            waitChange(1);
        }
        System.out.println("[HR] after Save without changes: list=" + present(LIST_HEADER) + " edit=" + present(AppiumBy.accessibilityId("Edit Health")));
    }

    // ═══════════════════════════════════════════════════════════
    //  THIRD ROUND
    // ═══════════════════════════════════════════════════════════

    private void addImage(String file) {
        form.scrollTo(IMAGE_ADD);
        tap(IMAGE_ADD, "Add Image");
        waitFor(Locators.id("imagePickerOptions_galleryBtn"), 5);
        tap(Locators.id("imagePickerOptions_galleryBtn"), "Choose from Gallery");
        waitForPackage("documentsui", 8);
        pickExact(file);
        System.out.println("[HR] editor shown=" + waitFor(AppiumBy.accessibilityId("Crop"), 10));
        confirmEditor();
        System.out.println("[HR] back on form=" + waitFor(ADD_SCREEN, 10) + " msgs=" + messages());
    }

    private void confirmEditor() {
        WebElement best = null;
        for (WebElement b : driver.findElements(By.className("android.widget.Button"))) {
            String d = b.getAttribute("content-desc");
            Rectangle r = b.getRect();
            boolean unlabelled = d == null || d.isEmpty() || d.equals("null");
            if (unlabelled && r.getY() < 300 && (best == null || r.getX() > best.getRect().getX())) best = b;
        }
        if (best == null) throw new IllegalStateException("No editor confirm button");
        System.out.println("[HR] editor confirm at " + best.getAttribute("bounds"));
        form.tapIt(best);
    }

    private void images3() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Digital Meter");
        addImage("health-img-1.jpg");
        printNear(Locators.descriptionContaining("Upload Image"), "images after #1");
        printIdsOnScreen("form after image 1");
        dump("40-one-image");
        addImage("health-img-2.jpg");
        printNear(Locators.descriptionContaining("Upload Image"), "images after #2");
        System.out.println("[HR] Add Image tile present at 2/2: " + present(IMAGE_ADD));
        if (present(IMAGE_ADD)) {
            tap(IMAGE_ADD, "Add Image #3");
            for (int i = 0; i < 4; i++) { System.out.println("[HR] image #3 msgs=" + messages() + " sheet=" + present(Locators.id("imagePickerOptions_galleryBtn"))); waitChange(1); }
            dismissOverlay();
        }
        WebElement remove = first(Locators.idMatching("(?i).*(image|img).*(remove|delete|close).*"));
        System.out.println("[HR] image remove control: " + describeEl(remove));
        if (remove != null) {
            form.tapIt(remove);
            waitChange(2);
            System.out.println("[HR] after remove: msgs=" + messages());
            printLabelled("after image remove tap");
            WebElement confirm = first(Locators.id("deletePopup_deleteBtn"));
            if (confirm != null) { form.tapIt(confirm); waitChange(2); }
            printNear(Locators.descriptionContaining("Upload Image"), "images after remove");
        }
        WebElement tile = first(Locators.idMatching("(?i).*image.*tile.*|.*imageTile.*"));
        System.out.println("[HR] image tile: " + describeEl(tile));
        if (tile != null) { form.tapIt(tile); waitChange(2); printLabelled("after tapping an image tile"); dismissOverlay(); }
    }

    private void timer3() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        By trigger = Locators.id("addHealth_stopTriggerField");
        By popup = Locators.descriptionStartingWith("Select Duration");
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle");
        waitFor(trigger, 4);
        tap(trigger, "Stop Trigger");
        System.out.println("[HR] duration popup=" + waitFor(popup, 6));
        tap(Locators.id("timerSelector_closeBtn"), "duration X");
        System.out.println("[HR] X closed=" + waitGone(popup, 4) + " trigger text='" + attr(trigger, "text") + "' hint='" + attr(trigger, "hint") + "'");
        tap(trigger, "Stop Trigger again");
        waitFor(popup, 6);
        tap(Locators.id("timerSelector_saveBtn"), "duration Save at 00:00");
        waitChange(2);
        System.out.println("[HR] save at 00:00: popup still=" + present(popup) + " msgs=" + messages() + " trigger text='" + attr(trigger, "text") + "'");
        if (!present(popup)) { tap(trigger, "Stop Trigger third"); waitFor(popup, 6); }
        for (String wheel : List.of("hour", "min", "sec")) {
            WebElement w = first(Locators.descriptionMatching("[0-9]+ " + wheel));
            Rectangle r = w.getRect();
            int step = 50;
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                    "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - step * (wheel.equals("hour") ? 1 : 2), "speed", 200));
            waitChange(2);
            System.out.println("[HR] after dragging " + wheel + ": title='" + oneLine(attr(popup, "content-desc")) + "' wheel='" + oneLine(first(Locators.descriptionMatching("[0-9]+ " + wheel)).getAttribute("content-desc")) + "'");
        }
        WebElement sec = first(Locators.descriptionMatching("[0-9]+ sec"));
        System.out.println("[HR] seekbar sec value attrs: text=" + sec.getAttribute("text") + " value=" + safeAttr(sec, "value") + " rangeInfo=" + safeAttr(sec, "range-info"));
        tap(Locators.id("timerSelector_saveBtn"), "duration Save");
        waitGone(popup, 4);
        System.out.println("[HR] trigger after save: text='" + attr(trigger, "text") + "' hint='" + attr(trigger, "hint") + "' desc='" + oneLine(attr(trigger, "content-desc")) + "'");
        tap(trigger, "Stop Trigger reopen");
        waitFor(popup, 6);
        System.out.println("[HR] reopened title='" + oneLine(attr(popup, "content-desc")) + "' wheels=" + wheelValues());
        tap(Locators.id("timerSelector_closeBtn"), "duration X");
    }

    private void reminder3() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Manual");
        By popup = AppiumBy.accessibilityId("Manual Health Reminder");
        tap(REMINDER, "Set Reminder");
        waitFor(popup, 6);
        System.out.println("[HR] initial info=" + infoLine());
        dayShots("initial");
        tap(Locators.id("manualAlert_dayChip_1"), "Mon");
        waitChange(1);
        System.out.println("[HR] after Mon tap info=" + infoLine());
        dayShots("after Mon");
        tap(Locators.id("manualAlert_dayChip_1"), "Mon again");
        waitChange(1);
        System.out.println("[HR] after Mon twice info=" + infoLine());
        tap(Locators.id("manualAlert_addTimeSlotBtn"), "add slot");
        waitFor(AppiumBy.accessibilityId("Add Time Slot"), 5);
        WebElement hour = first(Locators.descriptionMatching("[0-9]{2}"));
        System.out.println("[HR] hour node: " + describeEl(hour));
        if (hour != null) {
            Rectangle r = hour.getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                    "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - 120, "speed", 300));
            waitChange(2);
            printLabelled("add time slot after hour drag");
            form.tapIt(hour);
            waitChange(2);
            printLabelled("add time slot after tapping the hour");
        }
        tap(Locators.id("healthAlertTimer_saveBtn"), "slot Save");
        waitChange(2);
        tap(Locators.id("manualAlert_addTimeSlotBtn"), "add second slot");
        waitFor(AppiumBy.accessibilityId("Add Time Slot"), 5);
        tap(Locators.id("healthAlertTimer_saveBtn"), "slot Save (same time)");
        waitChange(1);
        System.out.println("[HR] duplicate slot msgs=" + messages() + " info=" + infoLine());
        if (present(AppiumBy.accessibilityId("Add Time Slot"))) tap(Locators.id("popupTitle_close"), "slot X");
        List<String> slots = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.idMatching("manualAlert_removeTimeSlotBtn_.*"))) slots.add(e.getAttribute("resource-id"));
        System.out.println("[HR] slots: " + slots);
        WebElement notif = first(AppiumBy.accessibilityId("05"));
        System.out.println("[HR] 05 node: " + describeEl(notif));
        if (notif != null) {
            form.tapIt(notif);
            waitChange(2);
            printLabelled("after tapping 05");
            dump("41-after-05");
            Rectangle r = notif.getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                    "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - 80, "speed", 300));
            waitChange(2);
            printNear(Locators.descriptionContaining("User Notification"), "after dragging 05");
        }
        tap(Locators.id("manualAlert_stopTriggerToggle"), "machine stop toggle");
        waitChange(2);
        printNear(Locators.descriptionContaining("Set Machine Stop Trigger"), "stop trigger on");
        System.out.println("[HR] info with stop trigger=" + infoLine());
        dump("42-reminder-stop-on");
        tap(Locators.id("manualAlert_submitBtn"), "reminder Submit");
        waitGone(popup, 5);
        System.out.println("[HR] reminder field='" + attr(REMINDER, "text") + "'");
        tap(REMINDER, "reopen reminder");
        waitFor(popup, 6);
        System.out.println("[HR] reopened info=" + infoLine());
        for (WebElement e : driver.findElements(Locators.idMatching("manualAlert_dayChip_[0-9]"))) {
            if (e.getAttribute("content-desc").equals("Tue")) { form.tapIt(e); break; }
        }
        waitChange(1);
        tap(Locators.id("popupTitle_close"), "reminder X after a change");
        waitGone(popup, 5);
        System.out.println("[HR] after X: reminder field='" + attr(REMINDER, "text") + "'");
        tap(ADD_USER, "Add Users");
        waitFor(AppiumBy.accessibilityId("Select Users"), 6);
        WebElement box = first(Locators.idMatching("healthUser_userCheckbox_.*"));
        System.out.println("[HR] checkbox before: " + describeEl(box) + " checked=" + box.getAttribute("checked"));
        form.tapIt(box);
        waitChange(1);
        box = first(Locators.idMatching("healthUser_userCheckbox_.*"));
        System.out.println("[HR] checkbox after: checked=" + box.getAttribute("checked") + " title=" + titleOf("Select Users"));
        WebElement submit = first(Locators.id("healthUser_submitBtn"), Locators.id("healthUser_submitBtn"));
        System.out.println("[HR] users submit: " + describeEl(submit));
        form.tapIt(submit);
        System.out.println("[HR] users sheet closed=" + waitGone(AppiumBy.accessibilityId("Select Users"), 5));
        printNear(Locators.descriptionContaining("Add Users"), "users area after submit");
        printIdsOnScreen("form after a user");
        tap(ADD_USER, "Add Users again");
        waitFor(AppiumBy.accessibilityId("Select Users"), 6);
        System.out.println("[HR] reopened users: checked=" + first(Locators.idMatching("healthUser_userCheckbox_.*")).getAttribute("checked"));
        tap(Locators.id("healthUser_selectAllBtn"), "Select All");
        waitChange(1);
        System.out.println("[HR] after Select All: checked=" + first(Locators.idMatching("healthUser_userCheckbox_.*")).getAttribute("checked"));
        WebElement search = first(Locators.id("healthUser_searchInput"));
        form.tapIt(search);
        search.sendKeys("zzzz");
        waitChange(2);
        printLabelled("users search zzzz");
        dismissOverlay();
    }

    private void status3() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Digital Status");
        By sheet = AppiumBy.accessibilityId("Add Status and Values");
        String[][] statuses = {{"On", "1", "1"}, {"Off", "0", "2"}, {"On", "2", "3"}};
        for (String[] s : statuses) {
            tap(ADD_STATUS, "Add status +");
            waitFor(sheet, 5);
            rawType(Locators.id("healthData_statusNameInput"), s[0]);
            rawType(Locators.id("healthData_statusValueInput"), s[1]);
            form.tapIt(first(Locators.id("healthData_colorSwatch_" + s[2])));
            tap(Locators.id("healthData_submitBtn"), "status Add");
            for (int i = 0; i < 3; i++) { Set<String> m = messages(); if (!m.isEmpty()) System.out.println("[HR] status " + s[0] + "/" + s[1] + " msgs=" + m); waitChange(1); }
            System.out.println("[HR] status " + s[0] + "/" + s[1] + " sheet open=" + present(sheet));
            if (present(sheet)) tap(Locators.id("popupTitleShift_close"), "sheet X");
        }
        form.scrollTo(Locators.id("addHealth_statusItem_2"));
        printStatusRows("three statuses");
        tap(Locators.id("addHealth_statusItem_0"), "status row 0");
        waitFor(sheet, 5);
        rawType(Locators.id("healthData_statusNameInput"), "Running");
        tap(Locators.id("healthData_submitBtn"), "status Save");
        waitGone(sheet, 4);
        printStatusRows("after editing row 0");
        tap(Locators.id("addHealth_deleteStatusButton_1"), "delete row 1");
        waitFor(AppiumBy.accessibilityId("Delete Confirmation"), 4);
        tap(Locators.id("deletePopup_closeBtn"), "delete X");
        waitGone(AppiumBy.accessibilityId("Delete Confirmation"), 4);
        printStatusRows("after delete X");
        tap(Locators.id("addHealth_deleteStatusButton_1"), "delete row 1 again");
        waitFor(AppiumBy.accessibilityId("Delete Confirmation"), 4);
        tap(Locators.id("deletePopup_deleteBtn"), "Delete");
        waitGone(AppiumBy.accessibilityId("Delete Confirmation"), 4);
        printStatusRows("after delete");
        tap(Locators.id("addHealth_deleteStatusButton_1"), "delete row 1 (to one status)");
        waitFor(AppiumBy.accessibilityId("Delete Confirmation"), 4);
        tap(Locators.id("deletePopup_deleteBtn"), "Delete");
        waitGone(AppiumBy.accessibilityId("Delete Confirmation"), 4);
        printStatusRows("one status left");
        form.type(NAME, "Health name", "HealthProbe_one_status");
        form.scrollTo(PDF_BTN);
        tap(PDF_BTN, "Upload PDF");
        waitForPackage("documentsui", 6);
        pickExact("health-doc-1.pdf");
        waitFor(ADD_SCREEN, 10);
        addImage("health-img-1.jpg");
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit with one status");
        for (int i = 0; i < 6; i++) { System.out.println("[HR] one-status submit +" + i + " msgs=" + messages() + " list=" + present(LIST_HEADER)); waitChange(1); }
    }

    private void save3() throws Exception {
        openAdd();
        String name = "HealthProbe_" + (System.currentTimeMillis() % 100000);
        form.type(NAME, "Health name", name);
        form.type(DESCRIPTION, "Description", "Probe description");
        form.type(Locators.id("addHealth_hardwareDescField"), "Hardware", "Probe hardware");
        choose(DATA_SOURCE, "Analog");
        choose(MACHINE_STATUS, "Running");
        for (String p : options(PARAMETER)) {
            if (p.equals("Count")) continue;
            choose(PARAMETER, p);
            if ("true".equals(attr(UOM, "clickable"))) break;
        }
        List<String> uoms = options(UOM);
        choose(UOM, uoms.get(0));
        choose(DECIMAL, "2");
        form.type(SAFE_MIN, "Safe Min", "10.5");
        form.type(SAFE_MAX, "Safe Max", "20.25");
        form.type(CRIT_MIN, "Critical Min", "5");
        form.type(CRIT_MAX, "Critical Max", "25");
        tap(TIMEOUT_TOGGLE, "Health Timeout");
        By trigger = Locators.id("addHealth_stopTriggerField");
        waitFor(trigger, 4);
        tap(trigger, "Stop Trigger");
        waitFor(Locators.descriptionStartingWith("Select Duration"), 6);
        WebElement w = first(Locators.descriptionMatching("[0-9]+ min"));
        Rectangle r = w.getRect();
        driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - 100, "speed", 200));
        waitChange(2);
        tap(Locators.id("timerSelector_saveBtn"), "duration Save");
        waitGone(Locators.descriptionStartingWith("Select Duration"), 4);
        System.out.println("[HR] trigger='" + attr(trigger, "text") + "'");
        form.scrollTo(PDF_BTN);
        tap(PDF_BTN, "Upload PDF");
        waitForPackage("documentsui", 6);
        pickExact("health-doc-1.pdf");
        waitFor(ADD_SCREEN, 10);
        addImage("health-img-1.jpg");
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit (valid)");
        for (int i = 0; i < 25 && !present(LIST_HEADER); i++) {
            Set<String> seen = messages();
            if (!seen.isEmpty()) System.out.println("[HR] +" + i + " " + seen);
            waitChange(1);
        }
        for (int i = 0; i < 4; i++) { System.out.println("[HR] on list +" + i + " " + messages()); waitChange(1); }
        WebElement row = first(Locators.descriptionContaining(name));
        if (row == null) throw new IllegalStateException("Saved row not listed");
        System.out.println("[HR] row id=" + row.getAttribute("resource-id") + " desc=\"" + oneLine(row.getAttribute("content-desc")) + "\"");
        printLabelled("list with the saved row");
        form.tapIt(row);
        waitFor(AppiumBy.accessibilityId("View Health"), 15);
        sweep("43-view");
        printIdsOnScreen("view bottom");
        form.scrollToTop();
        printIdsOnScreen("view top");
        leaveToList();
        row = first(Locators.descriptionContaining(name));
        driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                "direction", "left", "percent", 0.75));
        waitChange(2);
        printIdsOnScreen("swiped row");
        WebElement edit = first(Locators.idMatching(".*[Ee]dit[A-Za-z]*_?[0-9]*"), AppiumBy.accessibilityId("Edit"));
        form.tapIt(edit);
        waitFor(AppiumBy.accessibilityId("Edit Health"), 15);
        sweep("44-edit");
        printIdsOnScreen("edit bottom");
        form.scrollToTop();
        printIdsOnScreen("edit top");
        WebElement status = first(Locators.descriptionMatching("(Active|Inactive)"));
        System.out.println("[HR] status chip: " + describeEl(status));
        By save = Locators.id("addHealth_submitBtn");
        form.scrollTo(save);
        tap(save, "Save without changes");
        for (int i = 0; i < 10; i++) {
            Set<String> seen = messages();
            System.out.println("[HR] save-no-change +" + i + " " + seen + " list=" + present(LIST_HEADER));
            if (present(LIST_HEADER) && seen.isEmpty()) break;
            waitChange(1);
        }
        System.out.println("[HR] after Save without changes: list=" + present(LIST_HEADER) + " edit=" + present(AppiumBy.accessibilityId("Edit Health")));
    }

    private void dragWheel(By wheel, int notches) {
        WebElement w = first(wheel);
        Rectangle r = w.getRect();
        int x = r.getX() + r.getWidth() / 2, y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of("startX", x, "startY", y, "endX", x, "endY", y - notches * 50, "speed", 200));
        waitChange(2);
    }

    private void timer4() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        By trigger = Locators.id("addHealth_stopTriggerField");
        By popup = Locators.descriptionStartingWith("Select Duration");
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle");
        waitFor(trigger, 4);
        tap(trigger, "Stop Trigger");
        waitFor(popup, 6);
        dragWheel(Locators.descriptionMatching("[0-9]+ min"), 1);
        System.out.println("[HR] 0h 1m 0s -> title='" + oneLine(attr(popup, "content-desc")) + "' wheels=" + wheelValues());
        dragWheel(Locators.descriptionMatching("[0-9]+ sec"), 2);
        waitChange(1);
        System.out.println("[HR] 0h 1m 2s -> title='" + oneLine(attr(popup, "content-desc")) + "' wheels=" + wheelValues());
        tap(Locators.id("timerSelector_saveBtn"), "duration Save");
        waitGone(popup, 4);
        System.out.println("[HR] field for 0h 1m 2s='" + attr(trigger, "text") + "'");
        tap(trigger, "Stop Trigger again");
        waitFor(popup, 6);
        for (int i = 0; i < 30; i++) dragWheel(Locators.descriptionMatching("[0-9]+ hour"), 3);
        System.out.println("[HR] hour wheel max: " + wheelValues());
        for (int i = 0; i < 25; i++) dragWheel(Locators.descriptionMatching("[0-9]+ min"), 3);
        System.out.println("[HR] min wheel max: " + wheelValues() + " title='" + oneLine(attr(popup, "content-desc")) + "'");
        tap(Locators.id("timerSelector_saveBtn"), "duration Save at max");
        waitGone(popup, 4);
        System.out.println("[HR] field at max='" + attr(trigger, "text") + "' msgs=" + messages());
    }

    private void reminder4() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Manual");
        By popup = AppiumBy.accessibilityId("Manual Health Reminder");
        tap(REMINDER, "Set Reminder");
        waitFor(popup, 6);
        printNear(Locators.descriptionContaining("User Notification"), "fresh popup values");
        By notif = AppiumBy.xpath("//*[@content-desc='User Notification (Mins)']/following-sibling::*[string-length(@content-desc)>0][1]");
        By hours = AppiumBy.xpath("//*[@content-desc='Manual Health Reminder (Hrs)']/following-sibling::*[string-length(@content-desc)>0 and not(starts-with(@content-desc,'Set the'))][1]");
        System.out.println("[HR] notif node=" + describeEl(first(notif)) + " hours node=" + describeEl(first(hours)));
        List<String> seen = new ArrayList<>();
        for (int i = 0; i < 15; i++) { dragWheel(notif, 1); seen.add(first(notif).getAttribute("content-desc")); }
        System.out.println("[HR] notification wheel upward: " + seen);
        seen.clear();
        for (int i = 0; i < 15; i++) { dragWheel(notif, -1); seen.add(first(notif).getAttribute("content-desc")); }
        System.out.println("[HR] notification wheel downward: " + seen);
        seen.clear();
        for (int i = 0; i < 14; i++) { dragWheel(hours, 1); seen.add(first(hours).getAttribute("content-desc")); }
        System.out.println("[HR] hours wheel upward: " + seen);
        seen.clear();
        for (int i = 0; i < 14; i++) { dragWheel(hours, -1); seen.add(first(hours).getAttribute("content-desc")); }
        System.out.println("[HR] hours wheel downward: " + seen);
        tap(Locators.id("manualAlert_stopTriggerToggle"), "machine stop toggle");
        waitChange(2);
        form.dragUp();
        printLabelled("reminder popup scrolled with stop trigger on");
        dump("45-reminder-stop-on-scrolled");
        tap(Locators.id("manualAlert_addTimeSlotBtn"), "add slot");
        waitFor(AppiumBy.accessibilityId("Add Time Slot"), 5);
        By minute = AppiumBy.xpath("//*[@content-desc=':']/following-sibling::*[string-length(@content-desc)>0][1]");
        System.out.println("[HR] minute node=" + describeEl(first(minute)));
        seen.clear();
        for (int i = 0; i < 6; i++) {
            dragWheel(minute, 1);
            List<String> now = new ArrayList<>();
            for (WebElement e : driver.findElements(Locators.descriptionMatching("[0-9]{2}"))) now.add(e.getAttribute("content-desc"));
            seen.add(now.toString());
        }
        System.out.println("[HR] minute wheel: " + seen);
        tap(Locators.id("healthAlertTimer_saveBtn"), "slot Save");
        waitChange(2);
        String slot = "";
        for (WebElement e : driver.findElements(Locators.idMatching("manualAlert_removeTimeSlotBtn_.*"))) slot = e.getAttribute("resource-id");
        System.out.println("[HR] saved slot " + slot + " info=" + infoLine());
        tap(Locators.id("manualAlert_addTimeSlotBtn"), "add same slot again");
        waitFor(AppiumBy.accessibilityId("Add Time Slot"), 5);
        for (int i = 0; i < 6; i++) dragWheel(minute, 1);
        tap(Locators.id("healthAlertTimer_saveBtn"), "slot Save again");
        for (int i = 0; i < 3; i++) { System.out.println("[HR] same slot again msgs=" + messages()); waitChange(1); }
        List<String> slots = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.idMatching("manualAlert_removeTimeSlotBtn_.*"))) slots.add(e.getAttribute("resource-id"));
        System.out.println("[HR] slots now " + slots + " popup slot open=" + present(AppiumBy.accessibilityId("Add Time Slot")));
        if (present(AppiumBy.accessibilityId("Add Time Slot"))) tap(Locators.id("popupTitle_close"), "slot X");
        tap(Locators.id("manualAlert_submitBtn"), "reminder Submit");
        waitGone(popup, 5);
        tap(ADD_USER, "Add Users");
        waitFor(AppiumBy.accessibilityId("Select Users"), 6);
        form.tapIt(first(Locators.idMatching("healthUser_userCheckbox_.*")));
        waitChange(1);
        tap(Locators.id("healthUser_submitBtn"), "users Submit");
        waitGone(AppiumBy.accessibilityId("Select Users"), 5);
        form.dragUp();
        form.dragUp();
        printNear(Locators.descriptionContaining("Add Users"), "users area after scrolling");
        printIdsOnScreen("form after users, scrolled");
        WebElement userChip = first(Locators.idMatching("(?i)addHealth_.*user.*(item|chip|row|remove|delete).*"));
        System.out.println("[HR] user chip/remove: " + describeEl(userChip));
    }

    private void openRow(String nameFragment, boolean edit) {
        WebElement row = first(AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"healthConf_card_[0-9]+\").descriptionContains(\"" + nameFragment + "\")"));
        if (row == null) throw new IllegalStateException("No row for " + nameFragment);
        if (!edit) {
            form.tapIt(row);
            waitFor(AppiumBy.accessibilityId("View Health"), 15);
        } else {
            driver.executeScript("mobile: swipeGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) row).getId(),
                    "direction", "left", "percent", 0.75));
            waitFor(Locators.idMatching("healthConf_editBtn_[0-9]+"), 4);
            form.tapIt(first(Locators.idMatching("healthConf_editBtn_[0-9]+")));
            waitFor(AppiumBy.accessibilityId("Edit Health"), 15);
        }
        waitChange(2);
    }

    private void toggles5() throws Exception {
        openRow("HealthProbe_", true);
        By toggle = Locators.id("addHealth_statusToggle");
        System.out.println("[HR] edit status before: " + describeEl(first(toggle)));
        tap(toggle, "status toggle in Edit");
        waitChange(2);
        System.out.println("[HR] after tapping status in Edit: msgs=" + messages());
        printLabelled("after status tap in Edit");
        dump("50-status-tap-edit");
        WebElement cancel = first(AppiumBy.accessibilityId("Cancel"), Locators.id("popupTitle_close"), Locators.id("deletePopup_closeBtn"));
        System.out.println("[HR] cancel control: " + describeEl(cancel));
        if (cancel != null) { form.tapIt(cancel); waitChange(2); }
        System.out.println("[HR] status after cancel: " + describeEl(first(toggle)));
        leaveToList();
        openRow("HealthProbe_", false);
        System.out.println("[HR] view status before: " + describeEl(first(toggle)));
        tap(toggle, "status toggle in View");
        waitChange(2);
        System.out.println("[HR] after tapping status in View: msgs=" + messages());
        printLabelled("after status tap in View");
        if (present(AppiumBy.accessibilityId("Cancel"))) tap(AppiumBy.accessibilityId("Cancel"), "Cancel");
        form.scrollTo(TIMEOUT_TOGGLE);
        tap(TIMEOUT_TOGGLE, "Health Timeout toggle in View");
        waitChange(2);
        System.out.println("[HR] after tapping timeout in View: trigger present=" + present(Locators.id("addHealth_stopTriggerField")) + " msgs=" + messages());
        WebElement pdf = first(Locators.idMatching("addHealth_savedPdfFile_.*"));
        if (pdf != null) {
            form.tapIt(pdf);
            waitChange(4);
            printPackages();
            printLabelled("after tapping the saved PDF in View");
            if (!String.valueOf(driver.getCurrentPackage()).equals(testBase.BaseClass.APP_PACKAGE)) driver.activateApp(testBase.BaseClass.APP_PACKAGE);
        }
    }

    private void createWithUploads() {
        form.scrollTo(PDF_BTN);
        tap(PDF_BTN, "Upload PDF");
        waitForPackage("documentsui", 6);
        pickExact("health-doc-1.pdf");
        waitFor(ADD_SCREEN, 10);
        addImage("health-img-1.jpg");
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit (valid)");
        for (int i = 0; i < 25 && !present(LIST_HEADER); i++) {
            Set<String> seen = messages();
            if (!seen.isEmpty()) System.out.println("[HR] +" + i + " " + seen);
            waitChange(1);
        }
    }

    private void manual5() throws Exception {
        openAdd();
        String name = "HealthProbeM_" + (System.currentTimeMillis() % 100000);
        form.type(NAME, "Health name", name);
        choose(DATA_SOURCE, "Manual");
        for (String p : options(PARAMETER)) {
            if (p.equals("Count")) continue;
            choose(PARAMETER, p);
            if ("true".equals(attr(UOM, "clickable"))) break;
        }
        choose(UOM, options(UOM).get(0));
        tap(REMINDER, "Set Reminder");
        waitFor(AppiumBy.accessibilityId("Manual Health Reminder"), 6);
        tap(Locators.id("manualAlert_addTimeSlotBtn"), "add slot");
        waitFor(AppiumBy.accessibilityId("Add Time Slot"), 5);
        tap(Locators.id("healthAlertTimer_saveBtn"), "slot Save");
        waitChange(2);
        tap(Locators.id("manualAlert_submitBtn"), "reminder Submit");
        waitGone(AppiumBy.accessibilityId("Manual Health Reminder"), 5);
        tap(ADD_USER, "Add Users");
        waitFor(AppiumBy.accessibilityId("Select Users"), 6);
        form.tapIt(first(Locators.idMatching("healthUser_userCheckbox_.*")));
        waitChange(1);
        tap(Locators.id("healthUser_submitBtn"), "users Submit");
        waitGone(AppiumBy.accessibilityId("Select Users"), 5);
        form.type(SAFE_MIN, "Safe Min", "10");
        form.type(SAFE_MAX, "Safe Max", "20");
        form.type(CRIT_MIN, "Critical Min", "5");
        form.type(CRIT_MAX, "Critical Max", "25");
        createWithUploads();
        WebElement row = first(Locators.descriptionContaining(name));
        System.out.println("[HR] manual row: " + (row == null ? "NONE" : oneLine(row.getAttribute("content-desc"))));
        openRow(name, false);
        sweep("51-manual-view");
        leaveToList();
        openRow(name, true);
        sweep("52-manual-edit");
        form.scrollTo(ADD_USER);
        tap(ADD_USER, "Add Users in Edit");
        waitFor(Locators.descriptionStartingWith("Select Users"), 6);
        printLabelled("select users from Edit");
        dismissOverlay();
    }

    private void status5() throws Exception {
        openAdd();
        String name = "HealthProbeS_" + (System.currentTimeMillis() % 100000);
        form.type(NAME, "Health name", name);
        choose(DATA_SOURCE, "Digital Status");
        By sheet = AppiumBy.accessibilityId("Add Status and Values");
        String[][] statuses = {{"On", "1", "1"}, {"Off", "0", "2"}};
        for (String[] s : statuses) {
            tap(ADD_STATUS, "Add status +");
            waitFor(sheet, 5);
            rawType(Locators.id("healthData_statusNameInput"), s[0]);
            rawType(Locators.id("healthData_statusValueInput"), s[1]);
            form.tapIt(first(Locators.id("healthData_colorSwatch_" + s[2])));
            tap(Locators.id("healthData_submitBtn"), "status Add");
            waitGone(sheet, 4);
        }
        createWithUploads();
        WebElement row = first(Locators.descriptionContaining(name));
        System.out.println("[HR] status row: " + (row == null ? "NONE" : oneLine(row.getAttribute("content-desc"))));
        openRow(name, false);
        sweep("53-status-view");
        WebElement item = first(Locators.idMatching("addHealth_statusItem_[0-9]+"));
        if (item != null) { form.tapIt(item); waitChange(2); System.out.println("[HR] tapping a status in View opened sheet=" + present(sheet)); if (present(sheet)) tap(Locators.id("popupTitleShift_close"), "sheet X"); }
        leaveToList();
        openRow(name, true);
        sweep("54-status-edit");
    }

    private void dropSearch() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Analog");
        form.scrollTo(PARAMETER);
        tap(PARAMETER, "Parameter Name");
        waitFor(DISMISS, 5);
        By search = AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'Search')]");
        WebElement box = first(search);
        System.out.println("[HR] search box: " + describeEl(box) + " focused=" + safeAttr(box, "focused") + " text=" + safeAttr(box, "text"));
        form.tapIt(box);
        waitChange(2);
        System.out.println("[HR] after tap: keyboard=" + driver.isKeyboardShown() + " dropdown open=" + present(DISMISS) + " box=" + describeEl(first(search)));
        box = first(search);
        if (box != null) {
            box.sendKeys("Cou");
            waitChange(2);
            System.out.println("[HR] after sendKeys: text='" + safeAttr(first(search), "text") + "' keyboard=" + driver.isKeyboardShown() + " options=" + overlayOptions());
        }
        driver.executeScript("mobile: hideKeyboard", Map.of());
        waitChange(2);
        System.out.println("[HR] after hideKeyboard: open=" + present(DISMISS) + " text='" + safeAttr(first(search), "text") + "' options=" + overlayOptions());
        if (!present(DISMISS)) { tap(PARAMETER, "Parameter Name again"); waitFor(DISMISS, 5); }
        box = first(search);
        form.tapIt(box);
        waitChange(1);
        driver.executeScript("mobile: type", Map.of("text", "Cur"));
        waitChange(2);
        System.out.println("[HR] after mobile: type: text='" + safeAttr(first(search), "text") + "' options=" + overlayOptions());
        printLabelled("dropdown with search typed");
        dismissOverlay();
    }

    /** Users left out of a Manual record, a padded name, a Data Source switch, PDF tap in View, Select All twice, editor Back. */
    private void gaps7() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        String sfx = utilities.DataGenerator.randomHealthName().replace("Health_", "");

        hp.clickAdd();
        hp.typeField("Health Name", "HealthProbe_U" + sfx);
        hp.select("Data Source", "Manual");
        hp.selectParameterWithUom();
        hp.openReminder();
        hp.openSlotPopup();
        hp.saveSlot();
        hp.submitReminderAndWait();
        hp.typeField("Safe Min", "10");
        hp.typeField("Safe Max", "20");
        hp.typeField("Critical Min", "5");
        hp.typeField("Critical Max", "25");
        hp.uploadPdf("health-doc-1.pdf");
        hp.uploadImage("health-img-1.jpg");
        hp.clickSubmit();
        for (int i = 0; i < 6; i++) { System.out.println("[HR] manual without users +" + i + ": " + hp.labelsOnScreen()); waitChange(1); }
        System.out.println("[HR] manual without users: still on form=" + present(ADD_SCREEN) + " list=" + present(LIST_HEADER));
        leaveToList();

        String padded = "  HealthProbe_T" + sfx + "  ";
        hp.clickAdd();
        hp.typeRaw("Health Name", padded);
        System.out.println("[HR] padded name typed: '" + hp.fieldText("Health Name") + "'");
        hp.select("Data Source", "Digital Meter");
        hp.selectParameterWithUom();
        hp.uploadPdf("health-doc-1.pdf");
        hp.uploadImage("health-img-1.jpg");
        hp.clickSubmit();
        for (int i = 0; i < 6; i++) { System.out.println("[HR] padded submit +" + i + ": " + hp.labelsOnScreen()); waitChange(1); }
        if (present(LIST_HEADER)) {
            System.out.println("[HR] padded row trimmed=" + hp.findRow("HealthProbe_T" + sfx) + " padded=" + hp.findRow(padded));
        }
        leaveToList();

        hp.clickAdd();
        hp.typeField("Health Name", "HealthProbe_S" + sfx);
        hp.select("Data Source", "Analog");
        String parameter = hp.selectParameterWithUom();
        hp.typeField("Safe Min", "10");
        hp.typeField("Safe Max", "20");
        hp.select("Data Source", "Digital Meter");
        System.out.println("[HR] Analog->Meter: parameter=" + hp.dropdown("Parameter Name") + " uom=" + hp.dropdown("UOM")
                + " status=" + hp.dropdown("Machine Status") + " (chose " + parameter + ")");
        hp.select("Data Source", "Analog");
        System.out.println("[HR] Meter->Analog: parameter=" + hp.dropdown("Parameter Name") + " uom=" + hp.dropdown("UOM")
                + " range=" + hp.dropdown("Range Type") + " safeMin='" + hp.fieldText("Safe Min") + "' safeMax='" + hp.fieldText("Safe Max") + "'");
        hp.select("Data Source", "Digital Status");
        System.out.println("[HR] Analog->Status: name='" + hp.fieldText("Health Name") + "' " + hp.labelsOnScreen());
        leaveToList();

        if (hp.findRow("HealthProbe_T" + sfx) != null || hp.findRow(padded) != null) {
            hp.openView(hp.findRow("HealthProbe_T" + sfx) != null ? "HealthProbe_T" + sfx : padded);
            By pdf = Locators.idMatching("addHealth_savedPdfFile_.*");
            form.scrollTo(pdf);
            System.out.println("[HR] view pdf row: " + describeEl(first(pdf)));
            tap(pdf, "saved PDF in View");
            for (int i = 0; i < 6; i++) { System.out.println("[HR] after PDF tap +" + i + ": pkg=" + driver.getCurrentPackage() + " " + hp.labelsOnScreen()); waitChange(1); }
            sweep("70-after-pdf-tap");
            leaveToList();
        }

        hp.clickAdd();
        hp.select("Data Source", "Manual");
        hp.openUsers();
        List<String> users = hp.listedUsers();
        System.out.println("[HR] users listed: " + users + " ticks=" + hp.userTicks() + " title=" + hp.usersTitle());
        hp.clickUsersSelectAll();
        waitChange(1);
        System.out.println("[HR] after Select All: ticks=" + hp.userTicks() + " title=" + hp.usersTitle());
        hp.clickUsersSelectAll();
        waitChange(1);
        System.out.println("[HR] after Select All twice: ticks=" + hp.userTicks() + " title=" + hp.usersTitle());
        if (!users.isEmpty()) {
            String letters = users.get(0).substring(0, Math.min(4, users.get(0).length()));
            hp.searchUsers(letters);
            System.out.println("[HR] search '" + letters + "': " + hp.listedUsers() + " title=" + hp.usersTitle());
            hp.searchUsers("");
        }
        tap(Locators.id("healthUser_submitBtn"), "Submit with nothing ticked");
        waitChange(2);
        System.out.println("[HR] submit with none ticked: users open=" + hp.isUsersOpen(1) + " " + hp.labelsOnScreen());
        leaveToList();

        hp.clickAdd();
        form.scrollTo(IMAGE_ADD);
        tap(IMAGE_ADD, "Add Image");
        hp.chooseImageSource("Choose from Gallery");
        hp.pickInPicker("health-img-1.jpg");
        System.out.println("[HR] editor shown=" + hp.isImageEditorShown(12));
        tap(AppiumBy.accessibilityId("Back"), "editor Back");
        waitChange(2);
        System.out.println("[HR] after editor Back: pkg=" + driver.getCurrentPackage() + " " + hp.labelsOnScreen());
        System.out.println("[HR] after editor Back: images=" + hp.imageTileCount() + " counter=" + hp.imageCounter());
        leaveToList();
    }

    /** Where a Manual form without users says so, PDF Preview Download/Share, image Preview controls, Duplicate's Machine Name. */
    private void gaps8() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        hp.clickAdd();
        hp.typeField("Health Name", "HealthProbe_U" + utilities.DataGenerator.randomHealthName().replace("Health_", ""));
        hp.select("Data Source", "Manual");
        hp.selectParameterWithUom();
        hp.openReminder();
        hp.openSlotPopup();
        hp.saveSlot();
        hp.submitReminderAndWait();
        hp.typeField("Safe Min", "10");
        hp.typeField("Safe Max", "20");
        hp.typeField("Critical Min", "5");
        hp.typeField("Critical Max", "25");
        hp.uploadPdf("health-doc-1.pdf");
        hp.uploadImage("health-img-1.jpg");
        hp.clickSubmit();
        waitChange(2);
        By usersLabel = Locators.descriptionMatching("(?s)(Add )?Users \\*.*");
        form.scrollTo(usersLabel);
        System.out.println("[HR] users label after submit: " + describeEl(first(usersLabel)));
        System.out.println("[HR] around users after submit: " + hp.labelsOnScreen());
        printIdsOnScreen("manual without users");
        leaveToList();

        String meter = null;
        for (var row : hp.renderedRows()) if (row.name().startsWith("HealthProbe_T")) meter = row.name();
        if (meter != null) {
            hp.openView(meter);
            By pdf = Locators.idMatching("addHealth_savedPdfFile_.*");
            form.scrollTo(pdf);
            tap(pdf, "saved PDF");
            waitFor(AppiumBy.accessibilityId("PDF Preview"), 8);
            tap(Locators.id("pdfViewer_downloadBtn"), "PDF Download");
            for (int i = 0; i < 5; i++) { System.out.println("[HR] after Download +" + i + ": pkg=" + driver.getCurrentPackage() + " " + hp.labelsOnScreen()); waitChange(1); }
            if (present(AppiumBy.accessibilityId("PDF Preview"))) {
                tap(Locators.id("pdfViewer_shareBtn"), "PDF Share");
                for (int i = 0; i < 4; i++) { System.out.println("[HR] after Share +" + i + ": pkg=" + driver.getCurrentPackage() + " " + hp.labelsOnScreen()); waitChange(1); }
                sweep("71-after-pdf-share");
            }
            leaveToList();
            hp.openView(meter);
            By tile = Locators.idMatching("(remoteImageTile|uploadedImageTile)_[0-9]+");
            form.scrollTo(tile);
            tap(tile, "first image");
            waitFor(AppiumBy.accessibilityId("Preview"), 8);
            printIdsOnScreen("image preview");
            leaveToList();
        }

        String manual = null;
        for (var row : hp.renderedRows()) if (row.name().startsWith("HealthProbeM_")) manual = row.name();
        if (manual != null) {
            hp.openView(manual);
            By button = Locators.id("addHealth_submitBtn");
            form.scrollTo(button);
            tap(button, "Duplicate");
            waitFor(ADD_SCREEN, 10);
            form.scrollToTop();
            System.out.println("[HR] duplicate machine dropdown: " + hp.dropdown("Machine Name"));
            hp.openDropdown("Machine Name");
            System.out.println("[HR] machine dropdown search=" + hp.dropdownHasSearch() + " options=" + hp.visibleDropdownOptions());
            if (hp.dropdownHasSearch()) {
                hp.searchOpenDropdown("Machine_89");
                System.out.println("[HR] machine dropdown after search: " + hp.visibleDropdownOptions());
            }
            hp.dismissDropdown();
            leaveToList();
        }
    }

    /** Every message a Manual form without users raises; where PDF Download's SAVE and Share lead. */
    /**
     * run161: once the run's machine held 45 records, Add on the list never opened the form again (46 scenarios).
     * Read-only: taps Add, watches the screen for a banner that is gone before a step's failure is reported, and
     * leaves the form untouched if it does open.
     */
    private void addCap() throws Exception {
        WebElement header = driver.findElements(LIST_HEADER).isEmpty() ? null : driver.findElements(LIST_HEADER).get(0);
        System.out.println("[HR] addcap header=" + (header == null ? "none" : header.getAttribute("content-desc").replace("\n", " / ")));
        for (int attempt = 1; attempt <= 2; attempt++) {
            tap(Locators.id("healthVitals_addBtn"), "Add (attempt " + attempt + ")");
            long started = System.currentTimeMillis();
            boolean opened = false;
            while (System.currentTimeMillis() - started < 8000) {
                opened = present(ADD_SCREEN);
                System.out.println("[HR] addcap #" + attempt + " +" + (System.currentTimeMillis() - started) + "ms screen="
                        + (opened ? "form" : present(LIST_HEADER) ? "list" : "other") + " msgs=" + messages());
                if (opened) break;
            }
            if (opened) {
                dump("health-80-add-at-cap");
                leaveToList();
                return;
            }
            dump("health-80-add-refused-" + attempt);
        }
    }

    /**
     * The reminder wheels do not start at the spec's defaults: Hrs read 1 in run160/161 and 12 in run162 (after pm
     * clear, on a new machine), and Trigger to HMI read 15 when Edit switched the stop trigger on (spec: 05).
     * Finds what the popup starts from: a change closed with X, a reminder submitted into an unsaved form, or a
     * SAVED record. Saves one record, named HealthProbe_R*, on the -Dmachine given (must be a HealthMc_ test machine).
     */
    private void hrsDefault() throws Exception {
        if (!MACHINE.startsWith("HealthMc_")) throw new IllegalStateException("hrsdefault saves a record: pass a HealthMc_ test machine");
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        String hrs = "Manual Health Reminder (Hrs)";
        String hmi = "Trigger to HMI (Mins)";

        openManualReminder(hp);
        System.out.println("[HR] wheels A fresh form: " + wheels(hp));
        String turned = turnTo(hp, hrs, hp.valueBeside(hrs));
        System.out.println("[HR] wheels B Hrs turned to " + turned + ", closing with X");
        hp.closeReminder();
        hp.openReminder();
        System.out.println("[HR] wheels C reopened on the same form after X: " + wheels(hp));
        hp.closeReminder();
        leaveToList();

        openManualReminder(hp);
        System.out.println("[HR] wheels D new form after an X-closed change: " + wheels(hp));
        String submitted = turnTo(hp, hrs, hp.valueBeside(hrs));
        hp.openSlotPopup();
        hp.saveSlot();
        hp.submitReminderAndWait();
        System.out.println("[HR] wheels E submitted Hrs " + submitted + " into an unsaved form; summary=" + hp.fieldText("Set Reminder"));
        leaveToList();

        openManualReminder(hp);
        System.out.println("[HR] wheels F new form after an unsaved submit: " + wheels(hp));
        hp.closeReminder();
        hp.typeField("Health Name", "HealthProbe_R" + utilities.DataGenerator.randomHealthName().replace("Health_", ""));
        hp.selectParameterWithUom();
        hp.openReminder();
        String savedHrs = turnTo(hp, hrs, hp.valueBeside(hrs));
        hp.setReminderStop(true);
        String savedHmi = turnTo(hp, hmi, hp.valueBeside(hmi));
        hp.openSlotPopup();
        hp.saveSlot();
        hp.submitReminderAndWait();
        hp.openUsers();
        hp.tickFirstUser();
        hp.submitUsers();
        hp.typeField("Safe Min", "10");
        hp.typeField("Safe Max", "20");
        hp.typeField("Critical Min", "5");
        hp.typeField("Critical Max", "25");
        hp.uploadPdf("health-doc-1.pdf");
        hp.uploadImage("health-img-1.jpg");
        hp.clickSubmit();
        System.out.println("[HR] wheels G saved a record with Hrs " + savedHrs + " and HMI " + savedHmi
                + ": created=" + hp.waitForCreated(15) + " msgs=" + messages());
        leaveToList();

        openManualReminder(hp);
        System.out.println("[HR] wheels H new form after the saved record: " + wheels(hp));
        hp.closeReminder();
        leaveToList();
    }

    private void openManualReminder(pageObject.configurations.healthparameters.HealthParameterCreatePage hp) {
        hp.clickAdd();
        hp.select("Data Source", "Manual");
        hp.openReminder();
    }

    /** All three reminder wheels as they stand. Trigger to HMI shows only with the stop trigger on, so it is switched on and back off. */
    private String wheels(pageObject.configurations.healthparameters.HealthParameterCreatePage hp) {
        String notification = hp.valueBeside("User Notification (Mins)");
        String hours = hp.valueBeside("Manual Health Reminder (Hrs)");
        hp.setReminderStop(true);
        String hmi = hp.valueBeside("Trigger to HMI (Mins)");
        hp.setReminderStop(false);
        return "UserNotification=" + notification + " Hrs=" + hours + " TriggerToHMI=" + hmi;
    }

    /**
     * run162: all six "Health Name of only spaces" scenarios found no Submit: the keyboard was up again, the cursor
     * back in Health Name and "This field is required" already under it. Watches focus and the keyboard after
     * the title tap that closes it. Saves nothing: the form is left through its exit alert.
     */
    private void spacesRefocus() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        hp.clickAdd();
        hp.select("Data Source", "Analog");
        WebElement name = driver.findElement(NAME);
        form.tapIt(name);
        name = driver.findElement(NAME);
        name.sendKeys("     ");
        System.out.println("[HR] spaces typed: keyboard=" + new utilities.KeyboardUtils(driver).isKeyboardVisible()
                + " focused=" + driver.findElement(NAME).getAttribute("focused") + " hint=" + driver.findElement(NAME).getAttribute("hint"));
        WebElement title = driver.findElement(ADD_SCREEN);
        org.openqa.selenium.Rectangle r = title.getRect();
        new utilities.ActionHelper(driver).tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
        long started = System.currentTimeMillis();
        while (System.currentTimeMillis() - started < 4000) {
            WebElement field = driver.findElements(NAME).isEmpty() ? null : driver.findElements(NAME).get(0);
            System.out.println("[HR] spaces after title tap +" + (System.currentTimeMillis() - started) + "ms keyboard="
                    + new utilities.KeyboardUtils(driver).isKeyboardVisible() + " focused=" + (field == null ? "-" : field.getAttribute("focused"))
                    + " hint=" + (field == null ? "-" : field.getAttribute("hint").replace("\n", " / ")) + " submit=" + present(SUBMIT));
        }
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
        System.out.println("[HR] spaces after hideKeyboard: keyboard=" + new utilities.KeyboardUtils(driver).isKeyboardVisible()
                + " focused=" + driver.findElement(NAME).getAttribute("focused") + " submit=" + present(SUBMIT));
        leaveToList();
    }

    /**
     * run161 + run162: the Parameter Name search box is missing for Digital Duration (one option, "Usage") and
     * Digital Meter. Per Data Source: how many options the list holds and whether it offers a search box, to find
     * the app's threshold. Read-only: the dropdown is dismissed and the form left without saving.
     */
    private void searchRule() throws Exception {
        By search = AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'Search')]");
        openAdd();
        for (String source : List.of("Analog", "Digital Duration", "Digital Counter", "Digital Status", "Digital Meter", "Manual")) {
            choose(DATA_SOURCE, source);
            if (driver.findElements(PARAMETER).isEmpty()) form.scrollTo(PARAMETER);
            if (driver.findElements(PARAMETER).isEmpty()) {
                System.out.println("[HR] searchrule " + source + ": no Parameter Name on the form");
                continue;
            }
            tap(PARAMETER, "Parameter Name for " + source);
            waitFor(DISMISS, 5);
            boolean hasSearch = !driver.findElements(search).isEmpty();
            Set<String> options = new LinkedHashSet<>(overlayOptions());
            for (int i = 0; i < 10; i++) {
                int before = options.size();
                overlayScroll();
                waitChange(1);
                options.addAll(overlayOptions());
                if (options.size() == before) break;
            }
            System.out.println("[HR] searchrule " + source + ": search=" + hasSearch + " options=" + options.size() + " " + options);
            dismissOverlay();
        }
        leaveToList();
    }

    /**
     * run162, "Removing every user of a Manual record in Edit is refused…": after the refused Save and "Yes, Exit",
     * View read the record's users as []. Either removing a card in Edit is saved at once (app defect), or the
     * read-back missed the cards. Opens every Manual record on -Dmachine in View and prints its user cards. Read-only.
     */
    private void manualUsers() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        Set<String> manual = new LinkedHashSet<>();
        String before = "";
        for (int step = 0; step < 12; step++) {
            for (var row : hp.renderedRows()) if (row.dataSource().equals("Manual")) manual.add(row.name());
            String now = hp.renderedRows().toString();
            if (now.equals(before)) break;
            before = now;
            driver.executeScript("mobile: dragGesture", Map.of("startX", 360, "startY", 1200, "endX", 360, "endY", 650, "speed", 1500));
            waitChange(1);
        }
        System.out.println("[HR] manualusers: " + manual.size() + " Manual records " + manual);
        for (String name : manual) {
            hp.openView(name);
            System.out.println("[HR] manualusers " + name + " cards=" + hp.listedUserCards() + " summary=" + hp.fieldText("Set Reminder"));
            hp.clickFormBack();
            waitFor(LIST_HEADER, 10);
        }
    }

    /**
     * The reminder popup reopens with the last reminder SUBMITTED on the account (probed 2026-10-19), and the
     * hrsdefault probe left Hrs at 1. Puts the account back on the defaults the user gave (Mon, User Notification
     * 05, Hrs 12, Trigger to HMI 05): submits one reminder with Hrs 12 into an unsaved form, leaves it, and checks
     * the next popup. Saves no record.
     */
    private void resetWheels() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        String hrs = "Manual Health Reminder (Hrs)";
        openManualReminder(hp);
        System.out.println("[HR] resetwheels before: " + wheels(hp));
        if (!hp.valueBeside(hrs).equals("12")) {
            hp.turnReminderWheelToEnd(hrs, true);
            if (!hp.valueBeside(hrs).equals("12")) hp.turnReminderWheelToEnd(hrs, false);
        }
        System.out.println("[HR] resetwheels set: " + wheels(hp));
        hp.openSlotPopup();
        hp.saveSlot();
        hp.submitReminderAndWait();
        leaveToList();
        openManualReminder(hp);
        System.out.println("[HR] resetwheels next popup: " + wheels(hp));
        hp.closeReminder();
        leaveToList();
    }

    /**
     * run172: after "Every editable field of a Digital Counter record" saved a rename, searching the new name
     * (Health_707600) listed nothing. Lists every row on -Dmachine with its Data Source, and searches the name
     * given by -Dname, to tell a lost rename from a search that lagged behind the update. Read-only.
     */
    private void listRows() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        System.out.println("[HR] listrows header: " + hp.headerText().replace("\n", " / "));
        Set<String> rows = new LinkedHashSet<>();
        String before = "";
        for (int step = 0; step < 12; step++) {
            for (var row : hp.renderedRows()) rows.add(row.id() + " " + row.name() + " [" + row.dataSource() + "]");
            String now = hp.renderedRows().toString();
            if (now.equals(before)) break;
            before = now;
            driver.executeScript("mobile: dragGesture", Map.of("startX", 360, "startY", 1200, "endX", 360, "endY", 650, "speed", 1500));
            waitChange(1);
        }
        System.out.println("[HR] listrows " + rows.size() + " rows:");
        for (String row : rows) System.out.println("[HR]    " + row);
        String name = System.getProperty("name", "");
        if (!name.isEmpty()) {
            System.out.println("[HR] listrows '" + name + "' listed while scrolling: " + rows.stream().anyMatch(r -> r.contains(" " + name + " ")));
        }
    }

    /** Turns the wheel beside {@code label} to whichever end it is not at, and returns the value it shows there. */
    private String turnTo(pageObject.configurations.healthparameters.HealthParameterCreatePage hp, String label, String from) {
        hp.turnReminderWheelToEnd(label, true);
        String end = hp.valueBeside(label);
        if (end.equals(from)) {
            hp.turnReminderWheelToEnd(label, false);
            end = hp.valueBeside(label);
        }
        return end;
    }

    private void gaps9() throws Exception {
        pageObject.configurations.healthparameters.HealthParameterCreatePage hp =
                new pageObject.configurations.healthparameters.HealthParameterCreatePage(driver);
        hp.clickAdd();
        hp.typeField("Health Name", "HealthProbe_U" + utilities.DataGenerator.randomHealthName().replace("Health_", ""));
        hp.select("Data Source", "Manual");
        hp.selectParameterWithUom();
        hp.openReminder();
        hp.openSlotPopup();
        hp.saveSlot();
        hp.submitReminderAndWait();
        hp.typeField("Safe Min", "10");
        hp.typeField("Safe Max", "20");
        hp.typeField("Critical Min", "5");
        hp.typeField("Critical Max", "25");
        hp.uploadPdf("health-doc-1.pdf");
        hp.uploadImage("health-img-1.jpg");
        hp.clickSubmit();
        for (int i = 0; i < 8; i++) {
            System.out.println("[HR] no-users +" + i + " msgs=" + messages() + " screen=" + (present(ADD_SCREEN) ? "form" : present(LIST_HEADER) ? "list" : "other"));
            waitChange(1);
        }
        leaveToList();

        String meter = null;
        for (var row : hp.renderedRows()) if (row.name().startsWith("HealthProbe_T")) meter = row.name();
        if (meter == null) return;
        hp.openView(meter);
        By pdf = Locators.idMatching("addHealth_savedPdfFile_.*");
        form.scrollTo(pdf);
        tap(pdf, "saved PDF");
        waitFor(AppiumBy.accessibilityId("PDF Preview"), 8);
        tap(Locators.id("pdfViewer_downloadBtn"), "PDF Download");
        waitFor(Locators.id("android:id/button1"), 8);
        System.out.println("[HR] save-as name: " + attr(Locators.id("android:id/title"), "text"));
        tap(Locators.id("android:id/button1"), "SAVE");
        for (int i = 0; i < 6; i++) {
            System.out.println("[HR] after SAVE +" + i + ": pkg=" + driver.getCurrentPackage() + " msgs=" + messages() + " " + hp.labelsOnScreen());
            waitChange(1);
        }
        System.out.println("[HR] downloads now: " + driver.executeScript("mobile: shell", Map.of("command", "ls", "args", List.of("-la", "/sdcard/Download"))));
        if (present(AppiumBy.accessibilityId("PDF Preview"))) {
            tap(Locators.id("pdfViewer_shareBtn"), "PDF Share");
            for (int i = 0; i < 4; i++) {
                List<String> texts = new ArrayList<>();
                for (WebElement e : driver.findElements(By.xpath("//android.widget.TextView"))) texts.add(safeAttr(e, "text"));
                System.out.println("[HR] after Share +" + i + ": pkg=" + driver.getCurrentPackage() + " texts=" + texts);
                waitChange(1);
            }
            sweep("72-after-pdf-share");
        }
        leaveToList();
    }

    private void camera() throws Exception {
        openAdd();
        form.scrollTo(IMAGE_ADD);
        tap(IMAGE_ADD, "Add Image");
        waitFor(Locators.id("imagePickerOptions_takePhotoBtn"), 5);
        tap(Locators.id("imagePickerOptions_takePhotoBtn"), "Take a Photo");
        for (int i = 0; i < 6; i++) {
            waitChange(2);
            printPackages();
        }
        System.out.println("[HR] current package=" + driver.getCurrentPackage() + " activity=" + driver.currentActivity());
        printLabelled("after Take a Photo");
        dump("61-camera");
        for (String id : List.of("com.android.permissioncontroller:id/permission_allow_foreground_only_button",
                "com.android.permissioncontroller:id/permission_allow_button",
                "com.android.packageinstaller:id/permission_allow_button")) {
            List<WebElement> allow = driver.findElements(AppiumBy.id(id));
            if (!allow.isEmpty()) { allow.get(0).click(); waitChange(3); System.out.println("[HR] allowed via " + id); }
        }
        printLabelled("camera after permission");
        WebElement shutter = first(AppiumBy.id("com.android.camera2:id/shutter_button"), AppiumBy.accessibilityId("Shutter"),
                Locators.descriptionContaining("Shutter"));
        System.out.println("[HR] shutter: " + describeEl(shutter));
        if (shutter != null) {
            shutter.click();
            for (int i = 0; i < 4; i++) waitChange(2);
            printLabelled("after shutter");
            dump("62-after-shutter");
            WebElement done = first(AppiumBy.id("com.android.camera2:id/done_button"), AppiumBy.accessibilityId("Done"),
                    Locators.descriptionContaining("Done"));
            System.out.println("[HR] done: " + describeEl(done));
            if (done != null) {
                done.click();
                for (int i = 0; i < 4; i++) waitChange(2);
                printPackages();
                printLabelled("after camera done");
                dump("63-after-camera-done");
                if (present(AppiumBy.accessibilityId("Crop"))) {
                    confirmEditor();
                    waitFor(ADD_SCREEN, 10);
                    printNear(Locators.descriptionContaining("Upload Image"), "images after camera");
                }
            }
        }
        if (!String.valueOf(driver.getCurrentPackage()).equals(testBase.BaseClass.APP_PACKAGE)) driver.activateApp(testBase.BaseClass.APP_PACKAGE);
    }

    private void wheels() throws Exception {
        openAdd();
        choose(DATA_SOURCE, "Manual");
        tap(REMINDER, "Set Reminder");
        waitFor(AppiumBy.accessibilityId("Manual Health Reminder"), 6);
        tap(Locators.id("manualAlert_stopTriggerToggle"), "stop trigger on");
        waitChange(2);
        for (String label : List.of("User Notification (Mins)", "Manual Health Reminder (Hrs)", "Trigger to HMI (Mins)")) {
            WebElement anchor = first(AppiumBy.accessibilityId(label));
            if (anchor == null) { form.dragUp(); anchor = first(AppiumBy.accessibilityId(label)); }
            if (anchor == null) { System.out.println("[HR] no " + label); continue; }
            WebElement value = valueRightOf(anchor);
            System.out.println("[HR] " + label + " value node: " + describeEl(value));
            if (value == null) continue;
            List<String> up = new ArrayList<>(), down = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                Rectangle r = value.getRect();
                driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                        "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 - 200, "speed", 1500));
                waitChange(1);
                anchor = first(AppiumBy.accessibilityId(label));
                value = valueRightOf(anchor);
                String v = value == null ? "?" : value.getAttribute("content-desc");
                up.add(v);
                if (up.size() > 2 && up.get(up.size() - 1).equals(up.get(up.size() - 2)) && up.get(up.size() - 2).equals(up.get(up.size() - 3))) break;
            }
            for (int i = 0; i < 40; i++) {
                Rectangle r = value.getRect();
                driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() / 2, "startY", r.getY() + r.getHeight() / 2,
                        "endX", r.getX() + r.getWidth() / 2, "endY", r.getY() + r.getHeight() / 2 + 200, "speed", 1500));
                waitChange(1);
                anchor = first(AppiumBy.accessibilityId(label));
                value = valueRightOf(anchor);
                String v = value == null ? "?" : value.getAttribute("content-desc");
                down.add(v);
                if (down.size() > 2 && down.get(down.size() - 1).equals(down.get(down.size() - 2)) && down.get(down.size() - 2).equals(down.get(down.size() - 3))) break;
            }
            System.out.println("[HR] " + label + " up: " + up);
            System.out.println("[HR] " + label + " down: " + down);
            System.out.println("[HR] summary now: " + infoLine());
        }
    }

    private WebElement valueRightOf(WebElement anchor) {
        if (anchor == null) return null;
        Rectangle a = anchor.getRect();
        for (WebElement e : driver.findElements(Locators.descriptionMatching("[0-9]{1,2}"))) {
            Rectangle r = e.getRect();
            if (r.getX() > a.getX() + a.getWidth() && r.getY() < a.getY() + a.getHeight() + 50 && r.getY() + r.getHeight() > a.getY() - 20) return e;
        }
        return null;
    }

    private void editScroll() throws Exception {
        openRow("HealthProbeM_", true);
        Dimension s = driver.manage().window().getSize();
        printLabelled("manual edit before any drag");
        printPackages();
        System.out.println("[HR] keyboard shown=" + driver.isKeyboardShown());
        int[][] drags = {{360, 1248, 360, 720}, {360, 900, 360, 400}, {120, 1100, 120, 500}, {650, 1100, 650, 500}};
        for (int[] d : drags) {
            String before = driver.getPageSource();
            driver.executeScript("mobile: dragGesture", Map.of("startX", d[0], "startY", d[1], "endX", d[2], "endY", d[3], "speed", 2000));
            waitChangeFrom(before, 2);
            List<String> labels = new ArrayList<>();
            for (WebElement e : driver.findElements(Locators.descriptionMatching(".+"))) labels.add(oneLine(e.getAttribute("content-desc")));
            System.out.println("[HR] after drag " + Arrays.toString(d) + " changed=" + !driver.getPageSource().equals(before) + " labels=" + labels);
        }
        driver.executeScript("mobile: swipeGesture", Map.of("left", 40, "top", 400, "width", 640, "height", 900, "direction", "up", "percent", 0.7));
        waitChange(2);
        List<String> labels = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.descriptionMatching(".+"))) labels.add(oneLine(e.getAttribute("content-desc")));
        System.out.println("[HR] after swipeGesture labels=" + labels);
        dump("60-manual-edit-scroll");
    }

    private void extras6() throws Exception {
        openRow("HealthProbeM_", false);
        form.scrollTo(Locators.id("addHealth_submitBtn"));
        System.out.println("[HR] view button: " + describeEl(first(Locators.id("addHealth_submitBtn"))));
        tap(Locators.id("addHealth_submitBtn"), "Duplicate");
        waitChange(4);
        System.out.println("[HR] after Duplicate: msgs=" + messages());
        form.scrollToTop();
        sweep("55-after-duplicate");
        printIdsOnScreen("after duplicate top");
        leaveToList();
        System.out.println("[HR] header after leaving duplicate: " + oneLine(attr(LIST_HEADER, "content-desc")));
        openRow("HealthProbe_3812", true);
        By toggle = Locators.id("addHealth_statusToggle");
        tap(toggle, "status chip");
        waitFor(AppiumBy.accessibilityId("Status Update"), 5);
        tap(Locators.id("addHealth_statusChangeCloseButton"), "status X");
        waitChange(2);
        System.out.println("[HR] after status X: chip=" + describeEl(first(toggle)) + " popup=" + present(AppiumBy.accessibilityId("Status Update")));
        tap(toggle, "status chip again");
        waitFor(AppiumBy.accessibilityId("Status Update"), 5);
        tap(Locators.id("addHealth_statusChangeButton"), "Yes, Change");
        for (int i = 0; i < 6; i++) { System.out.println("[HR] after Yes, Change +" + i + " msgs=" + messages() + " chip=" + describeEl(first(toggle)) + " list=" + present(LIST_HEADER)); waitChange(1); }
        if (present(toggle)) {
            tap(toggle, "status chip third");
            waitFor(AppiumBy.accessibilityId("Status Update"), 5);
            printLabelled("status popup from the new status");
            tap(Locators.id("addHealth_statusChangeButton"), "Yes, Change back");
            for (int i = 0; i < 4; i++) { System.out.println("[HR] after change back +" + i + " msgs=" + messages() + " chip=" + describeEl(first(toggle))); waitChange(1); }
        }
        leaveToList();
        WebElement row = first(Locators.descriptionContaining("HealthProbe_3812"));
        System.out.println("[HR] row after status changes: " + (row == null ? "NONE" : oneLine(row.getAttribute("content-desc"))));
    }

    private String wheelValues() {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.descriptionMatching("[0-9]+ (hour|min|sec)"))) out.add(e.getAttribute("content-desc"));
        return out.toString();
    }

    private void dayShots(String label) {
        List<String> out = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            WebElement d = first(Locators.id("manualAlert_dayChip_" + i));
            out.add(d == null ? "-" : d.getAttribute("content-desc") + ":" + java.util.Arrays.hashCode(d.getScreenshotAs(org.openqa.selenium.OutputType.BYTES)) + ":sel=" + d.getAttribute("selected"));
        }
        System.out.println("[HR] day chips " + label + ": " + out);
    }

    private String titleOf(String start) {
        WebElement t = first(Locators.descriptionStartingWith(start));
        return t == null ? "<none>" : oneLine(t.getAttribute("content-desc"));
    }

    private static String safeAttr(WebElement e, String name) {
        try { return e.getAttribute(name); } catch (Exception unsupported) { return "<n/a>"; }
    }

    private void printReserved(String label) {
        form.scrollTo(Locators.descriptionContaining("Reserved Range"));
        System.out.println("[HR] --- reserved " + label + " ---");
        boolean on = false;
        for (String node : driver.getPageSource().split("<")) {
            String desc = attrOf(node, "content-desc");
            if (desc.startsWith("Reserved Range")) on = true;
            if (on && desc.startsWith("Health Timeout")) break;
            if (on && (!desc.isEmpty() || !attrOf(node, "text").isEmpty())) {
                System.out.println("[HR]    \"" + oneLine(desc) + "\" text=\"" + attrOf(node, "text") + "\" bounds=" + attrOf(node, "bounds"));
            }
        }
    }

    private void printNear(By anchor, String label) {
        form.scrollTo(anchor);
        WebElement a = first(anchor);
        if (a == null) { System.out.println("[HR] " + label + ": anchor absent"); return; }
        int top = a.getRect().getY() - 60, bottom = a.getRect().getY() + a.getRect().getHeight() + 400;
        System.out.println("[HR] --- near " + label + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String bounds = attrOf(node, "bounds");
            if (bounds.isEmpty() || !attrOf(node, "package").equals(testBase.BaseClass.APP_PACKAGE)) continue;
            int y = Integer.parseInt(bounds.replaceAll("^\\[\\d+,(\\d+)\\].*", "$1"));
            String line = describe(node);
            if (line != null && y >= top && y <= bottom) System.out.println("[HR]    " + line);
        }
    }

    private void printIdsOnScreen(String label) {
        System.out.println("[HR] --- ids on " + label + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attrOf(node, "resource-id");
            if (rid.isEmpty() || rid.contains(":id/")) continue;
            System.out.println("[HR]    " + rid + " desc=\"" + oneLine(attrOf(node, "content-desc")) + "\" hint=\"" + oneLine(attrOf(node, "hint"))
                    + "\" text=\"" + oneLine(attrOf(node, "text")) + "\" clickable=" + attrOf(node, "clickable") + " enabled=" + attrOf(node, "enabled") + " bounds=" + attrOf(node, "bounds"));
        }
    }

    private void printStatusRows(String label) {
        List<String> rows = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.idMatching("addHealth_statusItem_[0-9]+"))) rows.add(e.getAttribute("resource-id") + "=" + oneLine(e.getAttribute("content-desc")));
        System.out.println("[HR] " + label + ": " + rows);
    }

    private void printPdfRows(String label) {
        form.scrollTo(Locators.descriptionContaining("Upload PDF"));
        List<String> rows = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.idMatching("addHealth_pdfFile_[0-9]+"))) rows.add(e.getAttribute("resource-id") + "=" + e.getAttribute("content-desc"));
        System.out.println("[HR] " + label + ": " + rows + " msgs=" + messages());
    }

    private String infoLine() {
        WebElement info = first(Locators.descriptionContaining("Reminder notifications"));
        return info == null ? "<none>" : oneLine(info.getAttribute("content-desc"));
    }

    private WebElement byIdOrDesc(String idRegex, String desc) {
        WebElement e = first(Locators.idMatching(idRegex));
        if (e == null && desc != null) {
            List<WebElement> all = driver.findElements(AppiumBy.accessibilityId(desc));
            if (!all.isEmpty()) e = all.get(all.size() - 1);
        }
        return e;
    }

    private static String describeEl(WebElement e) {
        if (e == null) return "NONE";
        return e.getAttribute("resource-id") + " desc=\"" + oneLine(e.getAttribute("content-desc")) + "\" clickable=" + e.getAttribute("clickable")
                + " enabled=" + e.getAttribute("enabled") + " bounds=" + e.getAttribute("bounds");
    }

    private byte[][] swatches() {
        byte[][] out = new byte[4][];
        for (int i = 0; i < 4; i++) {
            WebElement s = first(Locators.id("healthData_colorSwatch_" + (i + 1)));
            out[i] = s == null ? new byte[0] : s.getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
        }
        return out;
    }

    private String keyLabels() {
        List<String> keys = new ArrayList<>();
        for (WebElement k : driver.findElements(Locators.idMatching(".*inputmethod.*key_pos_.*"))) {
            String d = k.getAttribute("content-desc");
            if (d != null && !d.isEmpty()) keys.add(d);
        }
        return keys.toString();
    }

    private boolean waitForPackage(String fragment, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(500))
                    .until(d -> String.valueOf(((AndroidDriver) d).getCurrentPackage()).contains(fragment));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void pickExact(String fileName) {
        By tile = AppiumBy.xpath("//*[@resource-id='com.google.android.documentsui:id/item_root'][.//*[@text='" + fileName + "']]"
                + " | //*[starts-with(@content-desc,'" + fileName + ",')]");
        for (int scroll = 0; scroll < 8; scroll++) {
            List<WebElement> found = driver.findElements(tile);
            if (!found.isEmpty()) {
                Rectangle r = found.get(0).getRect();
                System.out.println("[HR] picking " + fileName + " at " + r);
                form.tapAtPoint(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
                return;
            }
            Dimension s = driver.manage().window().getSize();
            driver.executeScript("mobile: dragGesture", Map.of("startX", s.getWidth() / 2, "startY", (int) (s.getHeight() * 0.75),
                    "endX", s.getWidth() / 2, "endY", (int) (s.getHeight() * 0.35), "speed", 1500));
        }
        printLabelled("picker without " + fileName);
        throw new IllegalStateException("The picker lists no " + fileName);
    }

    // ═══════════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════════

    private void start() throws Exception {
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
        form = new Form(driver);
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Machines");
        MachineCreatePage machines = new MachineCreatePage(driver);
        machines.ensureModuleListReady();
        machines.searchRecord(MACHINE);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d -> !d.findElements(Locators.descriptionContaining(MACHINE)).isEmpty());
        machines.longPressRecord(MACHINE);
        if (!machines.isActionMenusBottomSheetDisplayed()) throw new IllegalStateException("Action Menus did not open");
        tap(Locators.id("confBottomSheet_healthParameters"), "Health Parameters");
        if (!waitFor(LIST_HEADER, 15)) throw new IllegalStateException("Health list did not open");
    }

    private void leaveToList() {
        for (int i = 0; i < 5 && !present(LIST_HEADER); i++) {
            if (!String.valueOf(driver.getCurrentPackage()).equals(testBase.BaseClass.APP_PACKAGE)) {
                driver.activateApp(testBase.BaseClass.APP_PACKAGE);
                waitChange(2);
            }
            form.closeKeyboard();
            if (present(AppiumBy.accessibilityId("Crop"))) {
                tap(AppiumBy.accessibilityId("Back"), "editor Back");
            } else if (present(Locators.id("timerSelector_closeBtn"))) {
                tap(Locators.id("timerSelector_closeBtn"), "duration X");
            } else if (present(Locators.id("deletePopup_closeBtn"))) {
                tap(Locators.id("deletePopup_closeBtn"), "delete X");
            } else if (present(Locators.id("popupTitleShift_close"))) {
                tap(Locators.id("popupTitleShift_close"), "sheet X");
            } else if (present(Locators.id("popupTitle_close"))
                    && (present(AppiumBy.accessibilityId("Manual Health Reminder")) || present(AppiumBy.accessibilityId("Select Duration"))
                        || present(AppiumBy.accessibilityId("Add Time Slot")))) {
                tap(Locators.id("popupTitle_close"), "popup X");
            } else if (present(AppiumBy.accessibilityId("Confirmation Alert"))) {
                tap(Locators.id("backPop_confirmExitBtn"), "Yes, Exit");
            } else if (present(DISMISS)) {
                dismissOverlay();
            } else if (present(BACK)) {
                form.scrollTo(BACK);
                tap(BACK, "back arrow");
            } else if (present(Locators.id("common_backButton"))) {
                tap(Locators.id("common_backButton"), "common back");
            }
            waitFor(LIST_HEADER, 5);
        }
    }

    private void openAdd() {
        tap(Locators.id("healthVitals_addBtn"), "Add");
        if (!waitFor(ADD_SCREEN, 15)) throw new IllegalStateException("Add New Health did not open");
        waitFor(NAME, 5);
    }

    private void choose(By dropdown, String option) {
        form.scrollTo(dropdown);
        tap(dropdown, "dropdown for '" + option + "'");
        if (!waitFor(DISMISS, 5)) throw new IllegalStateException("Dropdown did not open for " + option);
        WebElement pick = null;
        for (int i = 0; i < 12 && pick == null; i++) {
            for (WebElement e : driver.findElements(AppiumBy.accessibilityId(option))) {
                if (e.getAttribute("resource-id") == null || e.getAttribute("resource-id").isEmpty()) pick = e;
            }
            if (pick == null) overlayScroll();
        }
        if (pick == null) throw new IllegalStateException("Option '" + option + "' not offered: " + overlayOptions());
        form.tapIt(pick);
        if (!waitGone(DISMISS, 5)) throw new IllegalStateException("Dropdown stayed open after choosing " + option);
        waitChange(1);
    }

    private List<String> options(By dropdown) {
        form.scrollTo(dropdown);
        tap(dropdown, "dropdown");
        if (!waitFor(DISMISS, 5)) {
            System.out.println("[HR] dropdown did not open");
            return List.of();
        }
        Set<String> all = new LinkedHashSet<>(overlayOptions());
        for (int i = 0; i < 15; i++) {
            int before = all.size();
            overlayScroll();
            all.addAll(overlayOptions());
            if (all.size() == before) break;
        }
        dismissOverlay();
        return new ArrayList<>(all);
    }

    private List<String> overlayOptions() {
        List<String> out = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String desc = attrOf(node, "content-desc");
            if (desc.isEmpty() || !attrOf(node, "resource-id").isEmpty() || !"true".equals(attrOf(node, "clickable"))) continue;
            if (desc.equals("Dismiss") || desc.equals("Submit") || desc.equals("Scrim")) continue;
            out.add(oneLine(desc));
        }
        return out;
    }

    private void overlayScroll() {
        List<WebElement> opts = new ArrayList<>();
        for (WebElement e : driver.findElements(Locators.clickableOfClass("android.widget.Button"))) {
            String rid = e.getAttribute("resource-id");
            if (rid == null || rid.isEmpty()) opts.add(e);
        }
        if (opts.size() < 2) return;
        Rectangle top = opts.get(0).getRect();
        Rectangle bottom = opts.get(opts.size() - 1).getRect();
        String before = driver.getPageSource();
        driver.executeScript("mobile: dragGesture", Map.of("startX", bottom.getX() + bottom.getWidth() / 2, "startY", bottom.getY() + bottom.getHeight() / 2,
                "endX", top.getX() + top.getWidth() / 2, "endY", top.getY() + top.getHeight() / 2, "speed", 1200));
        waitChangeFrom(before, 2);
    }

    private void dismissOverlay() {
        if (!present(DISMISS)) return;
        form.tapAtPoint(360, 200);
        waitGone(DISMISS, 3);
    }

    private void rawType(By field, String value) {
        form.scrollTo(field);
        waitFor(field, 4);
        WebElement f = first(field);
        if (f == null) throw new IllegalStateException("Field " + field + " not on screen");
        form.tapIt(f);
        f = first(field);
        form.clear(f);
        if (!value.isEmpty()) f.sendKeys(value);
        form.closeKeyboard();
    }

    private void submitAndPrintRange(String label) {
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit");
        waitChange(3);
        printRangeArea("after Submit: " + label);
    }

    private void submitAndPrint(String label) {
        form.scrollTo(SUBMIT);
        tap(SUBMIT, "Submit");
        waitChange(3);
        System.out.println("[HR] --- after Submit: " + label + " → " + messages());
        sweep(null);
        form.scrollToTop();
    }

    private void printRangeArea(String label) {
        form.scrollTo(SAFE_MAX);
        System.out.println("[HR] --- range " + label + " ---");
        for (String node : driver.getPageSource().split("<")) {
            String rid = attrOf(node, "resource-id"), desc = attrOf(node, "content-desc"), hint = attrOf(node, "hint"), text = attrOf(node, "text");
            boolean rangeField = rid.matches("addHealth_(safe|critical).*");
            boolean message = (desc + hint).toLowerCase().matches("(?s).*(must|less|greater|should|required|valid|between|than|range|lower|upper).*");
            if (rangeField || message) {
                System.out.println("[HR]    " + rid + " desc=\"" + oneLine(desc) + "\" hint=\"" + oneLine(hint) + "\" text=\"" + oneLine(text) + "\"");
            }
        }
        System.out.println("[HR]    banners: " + messages());
    }

    private void pickFromPicker(String fragment) {
        By tiles = AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\".*documentsui:id/item_root\")");
        By named = AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + fragment + "\")");
        for (int scroll = 0; scroll < 8; scroll++) {
            for (WebElement tile : driver.findElements(tiles)) {
                if (tile.findElements(named).isEmpty()) continue;
                Rectangle r = tile.getRect();
                form.tapAtPoint(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
                return;
            }
            List<WebElement> anyNamed = driver.findElements(named);
            if (!anyNamed.isEmpty()) {
                form.tapIt(anyNamed.get(0));
                return;
            }
            Dimension s = driver.manage().window().getSize();
            driver.executeScript("mobile: dragGesture", Map.of("startX", s.getWidth() / 2, "startY", (int) (s.getHeight() * 0.75),
                    "endX", s.getWidth() / 2, "endY", (int) (s.getHeight() * 0.30), "speed", 1500));
        }
        printPackages();
        printLabelled("picker without " + fragment);
        throw new IllegalStateException("The picker lists no " + fragment);
    }

    private void tap(By locator, String what) {
        WebElement e = first(locator);
        if (e == null) {
            form.scrollTo(locator);
            e = first(locator);
        }
        if (e == null) throw new IllegalStateException("No " + what + " on screen");
        form.tapIt(e);
    }

    // ═══════════════════════════════════════════════════════════
    //  READERS
    // ═══════════════════════════════════════════════════════════

    private Set<String> messages() {
        Set<String> out = new LinkedHashSet<>();
        for (String node : driver.getPageSource().split("<")) {
            String all = attrOf(node, "content-desc") + " " + attrOf(node, "text") + " " + attrOf(node, "hint");
            if (all.toLowerCase().matches("(?s).*(required|invalid|please|error|must|alert|limit|least|success|maximum|exceed|created|updated|added).*")) {
                out.add(oneLine(all.trim()));
            }
        }
        return out;
    }

    private void printMessages(String tag) {
        System.out.println("[HR] messages after " + tag + ": " + messages());
    }

    private void sweep(String screen) {
        Set<String> seen = new LinkedHashSet<>();
        String last = "";
        for (int step = 0; step < 10; step++) {
            String source = driver.getPageSource();
            if (step == 0 && screen != null) {
                try { Files.writeString(OUT.resolve("health-" + screen + ".xml"), source); } catch (Exception ignored) { }
            }
            for (String node : source.split("<")) {
                String line = describe(node);
                if (line != null && seen.add(line.replaceAll(" bounds=.*", ""))) System.out.println("[HR]    " + line);
            }
            if (source.equals(last)) break;
            last = source;
            form.dragUp();
        }
    }

    private void printLabelled(String tag) {
        System.out.println("[HR] --- nodes on " + tag + " ---");
        try {
            for (String node : driver.getPageSource().split("<")) {
                String line = describe(node);
                if (line != null) System.out.println("[HR]    " + line);
            }
        } catch (Exception e) {
            System.out.println("[HR]    <page source failed: " + e + ">");
        }
    }

    private void printPackages() {
        Set<String> packages = new LinkedHashSet<>();
        for (String node : driver.getPageSource().split("<")) {
            String p = attrOf(node, "package");
            if (!p.isEmpty()) packages.add(p);
        }
        System.out.println("[HR] packages on screen: " + packages);
    }

    private static String describe(String node) {
        String rid = attrOf(node, "resource-id"), desc = attrOf(node, "content-desc"), text = attrOf(node, "text"), hint = attrOf(node, "hint");
        if (rid.startsWith("com.android.systemui") || desc.contains("notification")) return null;
        if (rid.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) return null;
        String tag = node.indexOf(' ') < 0 ? node : node.substring(0, node.indexOf(' '));
        return tag.substring(tag.lastIndexOf('.') + 1) + " id=" + rid + " desc=\"" + oneLine(desc) + "\" text=\"" + oneLine(text)
                + "\" hint=\"" + oneLine(hint) + "\" clickable=" + attrOf(node, "clickable") + " enabled=" + attrOf(node, "enabled")
                + " checked=" + attrOf(node, "checked") + " bounds=" + attrOf(node, "bounds");
    }

    private WebElement first(By... locators) {
        for (By l : locators) {
            if (l == null) continue;
            List<WebElement> found = driver.findElements(l);
            if (!found.isEmpty()) return found.get(0);
        }
        return null;
    }

    private WebElement firstByHint(String hintStart) {
        for (WebElement e : driver.findElements(AppiumBy.xpath("//*[starts-with(@hint,'" + hintStart + "')]"))) return e;
        return null;
    }

    private String text(By locator) {
        WebElement e = first(locator);
        return e == null ? "<absent>" : String.valueOf(e.getAttribute("text"));
    }

    private String attr(By locator, String name) {
        WebElement e = first(locator);
        return e == null ? "<absent>" : String.valueOf(e.getAttribute(name));
    }

    private boolean present(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    private boolean waitFor(By locator, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300)).until(d -> !d.findElements(locator).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean waitGone(By locator, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300)).until(d -> d.findElements(locator).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void waitChange(int secs) {
        waitChangeFrom(driver.getPageSource(), secs);
    }

    private void waitChangeFrom(String before, int secs) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(secs)).pollingEvery(Duration.ofMillis(300)).until(d -> !d.getPageSource().equals(before));
        } catch (Exception settled) {
            // nothing changed within the window
        }
    }

    private void dump(String screen) throws Exception {
        Files.writeString(OUT.resolve("health-" + screen + ".xml"), driver.getPageSource());
    }

    private static String attrOf(String node, String name) {
        String open = " " + name + "=\"";
        int a = node.indexOf(open);
        if (a < 0) return "";
        int b = node.indexOf('"', a + open.length());
        return b < 0 ? "" : node.substring(a + open.length(), b);
    }

    private static String oneLine(String s) {
        return s == null ? "" : s.replace("&#10;", " / ").replace("\n", " / ").trim();
    }

    // ═══════════════════════════════════════════════════════════
    //  BASEPAGE ACCESS
    // ═══════════════════════════════════════════════════════════

    private static final class Form extends BasePage {
        Form(AndroidDriver driver) { super(driver); }
        void type(By locator, String what, String value) { typeInto(locator, what, value); }
        boolean scrollTo(By locator) { return scrollEitherWayUntilRendered(locator, 10); }
        void scrollToTop() { scrollToTopByGesture(8); }
        void dragUp() { scrollDownStep(); }
        void tapIt(WebElement e) { tapElementRealistic(e); }
        void tapAtPoint(int x, int y) { tapAtRealistic(x, y); }
        void clear(WebElement e) { keyboardUtils.clearField(e); }
        void closeKeyboard() { keyboardUtils.dismissKeyboardWithoutBack(); }
        boolean digitKeys() { return keyboardShowsDigitKeys(); }
        boolean letterKeys() { return keyboardShowsLetterKeys(); }
    }
}

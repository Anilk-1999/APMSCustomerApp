package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.ElementUtils;
import utilities.Locators;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — records the Completion flow's screens (qa.52): an Upcoming BDM's "BDM View Form", its Start screen
 * ("Breakdown Maintenance(BDM)") down to Submit, the Start Date picker, the leave-without-saving path, Completed
 * Maintenance, its Breakdown (BDM) tab and a completed BDM's view with every section open.
 *
 * Writes nothing: Submit is never tapped, the picker is cancelled, the Start screen is left with its back arrow (and
 * "Yes, Exit" if it asks). Only a card on "Quick QA APMS Production Machine" with an "AUTO BDM" Cause is opened.
 *
 *   mvn test -Dtest=InspectBdmCompletionScreens -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectBdmCompletionScreens {

    private static final Path OUT = Paths.get("target", "ids", "maintenance-complete");
    private static final String MACHINE = "Quick QA APMS Production Machine";
    private static final By CARD = Locators.descriptionMatching("(?s)# ?RQ.*");
    private static final Pattern NODE = Pattern.compile("<([\\w.$]+)\\s([^>]*?)/?>");
    private static final Pattern ATTR = Pattern.compile("([\\w:-]+)=\"([^\"]*)\"");

    private AndroidDriver driver;
    private ElementUtils wait;
    private ActionHelper action;
    private BdmCreatePage page;
    private final List<String> missed = new ArrayList<>();

    @Test
    public void captureCompletionScreens() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            Files.createDirectories(OUT);
            wait = new ElementUtils(driver);
            action = new ActionHelper(driver);
            page = new BdmCreatePage(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            if (!page.isTrackerDisplayed()) throw new IllegalStateException("tracker did not show");
            try { viewFormAndStart(); } finally { toTracker(); }
            try { completedList(); } finally { toTracker(); }
        } finally {
            base.quitDriver();
        }
        if (!missed.isEmpty()) throw new AssertionError("Screens never opened: " + missed);
    }

    private void viewFormAndStart() throws Exception {
        page.clickTrackerTile("Upcoming");
        page.openTab("Upcoming", "Breakdown (BDM)");
        wait.waitForPresence(Locators.descriptionContaining("AUTO BDM"), 10);
        WebElement card = null;
        for (WebElement e : driver.findElements(CARD)) {
            String desc = String.valueOf(e.getAttribute("content-desc"));
            List<String> lines = List.of(desc.split("\n"));
            int at = lines.indexOf(MACHINE);
            if (at >= 0 && at + 1 < lines.size() && lines.get(at + 1).startsWith("AUTO BDM") && !desc.contains("/5)")) { card = e; break; }
        }
        if (card == null) { miss("an Upcoming BDM card of " + MACHINE + " with an AUTO BDM Cause"); return; }
        System.out.println("[CC] card: " + String.valueOf(card.getAttribute("content-desc")).replace('\n', '|'));
        action.tapElementRealistic(card);
        if (!wait.waitForPresence(Locators.description("BDM View Form"), 10)) { miss("BDM View Form"); return; }
        wait.waitForPresence(Locators.descriptionContaining("Created By"), 10);
        if (!Boolean.getBoolean("cc.skipSweeps")) sweep("view-form");

        WebElement start = wait.firstOrNull(Locators.description("Start"));
        if (start == null) { miss("the View Form's Start button"); return; }
        action.tapElementRealistic(start);
        if (!wait.waitForPresence(Locators.id("scheduleTasks_startDateField"), 10)) miss("the Start screen's Start Date&Time");
        if (!Boolean.getBoolean("cc.skipSweeps")) sweep("start-screen");

        By startHint = Locators.id("scheduleTasks_startDateField");
        for (int i = 0; i < 8 && wait.firstOrNull(startHint) == null; i++) {
            driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 650, "endX", 12, "endY", 1250, "speed", 1200));
        }
        WebElement startDate = wait.firstOrNull(startHint);
        if (startDate != null) {
            action.tapElementRealistic(startDate);
            if (wait.waitForPresence(AppiumBy.accessibilityId("OK"), 6)) {
                dump("start-date-calendar");
                action.tapElementRealistic(wait.waitForFirst(AppiumBy.accessibilityId("OK"), 3));
                wait.waitForPresence(Locators.descriptionStartingWith("Select"), 4);
                dump("start-time-picker");
                action.tapElementRealistic(wait.waitForFirst(AppiumBy.accessibilityId("Cancel"), 3));
                wait.waitUntilTrue("calendar closed", 5, () -> !wait.isPresent(AppiumBy.accessibilityId("OK")));
            } else {
                miss("Start Date calendar");
            }
        }
        WebElement back = wait.firstOrNull(Locators.idMatching(".*[Bb]ack[Bb]tn|.*_backButton"));
        if (back == null) { miss("the Start screen's back arrow"); return; }
        System.out.println("[CC] start back id: " + back.getAttribute("resource-id"));
        action.tapElementRealistic(back);
        if (wait.waitForPresence(Locators.description("Confirmation Alert"), 4)) {
            dump("start-leave-confirmation");
            action.tapElementRealistic(wait.waitForFirst(Locators.id("backPop_confirmExitBtn"), 3));
        }
        wait.waitForPresence(Locators.description("BDM View Form"), 8);
        dump("after-start-back");
        WebElement viewBack = wait.firstOrNull(Locators.idMatching(".*[Bb]ack[Bb]tn|.*_backButton"));
        if (viewBack != null) {
            System.out.println("[CC] view form back id: " + viewBack.getAttribute("resource-id"));
            action.tapElementRealistic(viewBack);
        }
    }

    private void completedList() throws Exception {
        page.clickTrackerTile("Completed");
        if (!page.isListDisplayed("Completed Maintenance")) { miss("Completed Maintenance"); return; }
        dump("completed-list");
        page.openTab("Completed", "Breakdown (BDM)");
        wait.waitForPresence(Locators.descriptionContaining("AUTO BDM"), 8);
        dump("completed-bdm-tab");
        WebElement first = wait.firstOrNull(Locators.descriptionContaining("AUTO BDM"));
        if (first == null) { miss("a completed BDM card"); return; }
        action.tapElementRealistic(first);
        if (!wait.waitForPresence(Locators.description("Breakdown Maintenance"), 10)) { miss("completed view"); return; }
        wait.waitForPresence(Locators.descriptionContaining("Created By"), 10);
        dump("completed-view-top");
        for (String section : new String[] {"Activity Groups", "Service Team Info"}) {
            WebElement toggle = findScrolling(Locators.descriptionStartingWith(section));
            if (toggle == null) { miss("completed view section " + section); continue; }
            action.tapElementRealistic(toggle);
            wait.waitForPresence(Locators.descriptionContaining(section), 2);
        }
        sweep("completed-view");
        WebElement back = wait.firstOrNull(Locators.idMatching(".*[Bb]ack[Bb]tn|.*_backButton"));
        if (back != null) {
            System.out.println("[CC] completed view back id: " + back.getAttribute("resource-id"));
            action.tapElementRealistic(back);
        }
    }

    private WebElement findScrolling(By by) {
        for (int i = 0; i < 6; i++) {
            WebElement e = wait.firstOrNull(by);
            if (e != null) return e;
            dragUp();
        }
        return null;
    }

    /** Top to bottom in gutter drags (x=12: a drag starting on a field would focus it), one dump per position. */
    private void sweep(String name) throws Exception {
        String previous = "";
        for (int i = 0; i < 8; i++) {
            String xml = dump(name + "-" + i);
            if (xml.equals(previous)) break;
            previous = xml;
            dragUp();
        }
    }

    private boolean dragUp() {
        driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1250, "endX", 12, "endY", 650, "speed", 1200));
        return true;
    }

    private void toTracker() {
        for (int i = 0; i < 4 && !wait.isPresent(Locators.id("maintenanceAnalysis_addBtn")); i++) {
            if (wait.isPresent(Locators.description("Confirmation Alert"))) {
                action.tapElementRealistic(wait.waitForFirst(Locators.id("backPop_confirmExitBtn"), 3));
                continue;
            }
            WebElement back = wait.firstOrNull(Locators.idMatching(".*[Bb]ack[Bb]tn|.*_backButton"));
            if (back == null) break;
            action.tapElementRealistic(back);
            wait.waitForPresence(Locators.id("maintenanceAnalysis_addBtn"), 5);
        }
        page.isTrackerDisplayed();
    }

    private void miss(String what) {
        missed.add(what);
        System.out.println("[CC] MISSED " + what);
    }

    /** The page source, and one line per node that carries an id, a description, a text or a hint. */
    private String dump(String name) throws Exception {
        String xml = driver.getPageSource();
        Files.writeString(OUT.resolve(name + ".xml"), xml, StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder();
        Matcher n = NODE.matcher(xml);
        while (n.find()) {
            String cls = n.group(1), attrs = n.group(2);
            String id = "", desc = "", text = "", hint = "", bounds = "", clickable = "", selected = "", checked = "", enabled = "";
            Matcher a = ATTR.matcher(attrs);
            while (a.find()) {
                switch (a.group(1)) {
                    case "resource-id" -> id = a.group(2);
                    case "content-desc" -> desc = a.group(2);
                    case "text" -> text = a.group(2);
                    case "hint" -> hint = a.group(2);
                    case "bounds" -> bounds = a.group(2);
                    case "clickable" -> clickable = a.group(2);
                    case "selected" -> selected = a.group(2);
                    case "checked" -> checked = a.group(2);
                    case "enabled" -> enabled = a.group(2);
                    default -> { }
                }
            }
            if (id.contains("systemui") || id.contains("inputmethod") || desc.contains("notification")) continue;
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            out.append(cls.substring(cls.lastIndexOf('.') + 1)).append(" | id=").append(id).append(" | desc=")
                    .append(desc.replace("&#10;", " / ")).append(" | text=").append(text).append(" | hint=").append(hint)
                    .append(" | ").append(bounds).append(" click=").append(clickable).append(" sel=").append(selected)
                    .append(" chk=").append(checked).append(" en=").append(enabled).append('\n');
        }
        Files.writeString(OUT.resolve(name + ".txt"), out.toString(), StandardCharsets.UTF_8);
        System.out.println("[CC] " + name + ": " + out.toString().split("\n").length + " nodes");
        return xml;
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
        System.out.println("[CC] login ok: " + login.isLoginSuccessful());
    }
}

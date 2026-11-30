package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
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
 * Diagnostic — records the Cancel flow's screens (qa.52) so BdmCancelPage is built on confirmed ids and texts: the
 * swiped Upcoming BDM card, the Cancel Record popup (and its empty-reason error), Cancelled Maintenance, its
 * Breakdown (BDM) tab, a cancelled BDM's view, the Filters sheet, its Completion Time Type and its calendar.
 *
 * Writes nothing but one empty-reason "Yes, Cancel", and only on a card that is provably test data: machine
 * "Quick QA APMS Production Machine" and a Cause starting "AUTO BDM". Every popup and sheet is closed unsaved.
 * Fails at the end when a screen never opened, so a missing dump cannot pass for a capture.
 *
 *   mvn test -Dtest=InspectBdmCancelScreens -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectBdmCancelScreens {

    private static final Path OUT = Paths.get("target", "ids", "maintenance-cancel");
    private static final String MACHINE = "Quick QA APMS Production Machine";
    private static final Pattern NODE = Pattern.compile("<([\\w.$]+)\\s([^>]*?)/?>");
    private static final Pattern ATTR = Pattern.compile("([\\w:-]+)=\"([^\"]*)\"");

    private AndroidDriver driver;
    private ElementUtils wait;
    private ActionHelper action;
    private BdmCreatePage page;
    private final List<String> missed = new ArrayList<>();

    private void miss(String what) {
        missed.add(what);
        System.out.println("[CX] MISSED " + what);
    }

    /** Back to the tracker from wherever a section stopped (a list's back arrow), so the next section starts clean. */
    private void toTracker() {
        for (int i = 0; i < 3 && !wait.isPresent(Locators.id("maintenanceAnalysis_addBtn")); i++) {
            WebElement back = wait.firstOrNull(Locators.idMatching(".*Page_backBtn|.*_backBtn"));
            if (back == null) break;
            action.tapElementRealistic(back);
            wait.waitForPresence(Locators.id("maintenanceAnalysis_addBtn"), 5);
        }
        page.isTrackerDisplayed();
    }


    @Test
    public void captureCancelScreens() throws Exception {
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

            if (!Boolean.getBoolean("cx.skipCancelPopup")) upcomingCard();
            if (!Boolean.getBoolean("cx.skipReschedulePopup")) { try { reschedulePopup(); } finally { toTracker(); } }
            if (!Boolean.getBoolean("cx.skipCancelled")) { try { cancelledList(); } finally { toTracker(); } }
            if (!Boolean.getBoolean("cx.skipRescheduled")) { try { rescheduledList(); } finally { toTracker(); } }
        } finally {
            base.quitDriver();
        }
        if (!missed.isEmpty()) throw new AssertionError("Screens never opened: " + missed);
    }

    private void upcomingCard() throws Exception {
        page.clickTrackerTile("Upcoming");
        page.openTab("Upcoming", "Breakdown (BDM)");
        wait.waitForPresence(Locators.descriptionMatching("(?s)# ?RQ.*"), 10);   // the tab's cards load after it is selected
        WebElement card = null;
        for (WebElement e : driver.findElements(Locators.descriptionMatching("(?s)# ?RQ.*"))) {
            List<String> lines = List.of(String.valueOf(e.getAttribute("content-desc")).split("\n"));
            int at = lines.indexOf(MACHINE);
            if (at >= 0 && at + 1 < lines.size() && lines.get(at + 1).startsWith("AUTO BDM")) { card = e; break; }
        }
        if (card == null) { miss("an Upcoming BDM card of " + MACHINE + " with an AUTO BDM Cause"); return; }
        System.out.println("[CX] test-data card: " + String.valueOf(card.getAttribute("content-desc")).replace('\n', '|'));
        dump("upcoming-bdm-before-swipe");

        Rectangle r = card.getRect();
        int y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() - 12, "startY", y,
                "endX", r.getX() + 40, "endY", y, "speed", 1500));
        wait.waitForPresence(Locators.description("Cancel"), 4);
        dump("upcoming-bdm-swiped");

        WebElement cancel = wait.waitForFirst(Locators.description("Cancel"), 4);
        if (cancel == null) { miss("the swiped card's Cancel action"); return; }
        action.tapElementRealistic(cancel);
        if (!wait.waitForPresence(Locators.description("Cancel Record"), 8)) { miss("Cancel Record popup"); return; }
        dump("cancel-record-popup");

        WebElement yes = wait.waitForFirst(Locators.description("Yes, Cancel"), 4);
        if (yes != null) {
            action.tapElementRealistic(yes);
            wait.waitUntilTrue("error or close", 4, () -> !wait.isPresent(Locators.description("Cancel Record")));
            dump("cancel-record-empty-submit");
        }
        if (wait.isPresent(Locators.description("Cancel Record"))) {
            WebElement x = wait.firstOrNull(Locators.idMatching(".*(close|Close).*"));
            if (x != null) {
                System.out.println("[CX] popup X id: " + x.getAttribute("resource-id"));
                action.tapElementRealistic(x);
            }
            wait.waitUntilTrue("popup closed", 5, () -> !wait.isPresent(Locators.description("Cancel Record")));
        } else {
            System.out.println("[CX] WARNING: the empty-reason Yes, Cancel CLOSED the popup - check whether the record was cancelled");
        }
        dump("upcoming-after-popup-close");

        driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + 60, "startY", y,
                "endX", r.getX() + r.getWidth() - 12, "endY", y, "speed", 1500));
        wait.waitUntilTrue("actions hidden", 3, () -> !wait.isPresent(Locators.description("Reschedule")));
        dump("upcoming-bdm-swiped-back");
        page.clickListBack();
        page.isTrackerDisplayed();
    }

    /** Upcoming > BDM > test-data card > Reschedule: the popup, its calendar, the empty-Update errors, its X. Nothing is updated. */
    private void reschedulePopup() throws Exception {
        page.clickTrackerTile("Upcoming");
        page.openTab("Upcoming", "Breakdown (BDM)");
        wait.waitForPresence(Locators.descriptionContaining("AUTO BDM"), 10);
        WebElement card = null;
        for (WebElement e : driver.findElements(Locators.descriptionMatching("(?s)# ?RQ.*"))) {
            List<String> lines = List.of(String.valueOf(e.getAttribute("content-desc")).split("\n"));
            int at = lines.indexOf(MACHINE);
            if (at >= 0 && at + 1 < lines.size() && lines.get(at + 1).startsWith("AUTO BDM")) { card = e; break; }
        }
        if (card == null) {
            for (WebElement e : driver.findElements(Locators.descriptionMatching("(?s)# ?RQ.*"))) {
                System.out.println("[CX] card seen: " + String.valueOf(e.getAttribute("content-desc")).replace('\n', '|'));
            }
            miss("an Upcoming BDM card for the Reschedule popup");
            return;
        }
        Rectangle r = card.getRect();
        int y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() - 12, "startY", y,
                "endX", r.getX() + 40, "endY", y, "speed", 1500));
        WebElement reschedule = wait.waitForFirst(Locators.description("Reschedule"), 4);
        if (reschedule == null) { miss("the swiped card's Reschedule action"); return; }
        action.tapElementRealistic(reschedule);
        if (!wait.waitForPresence(Locators.description("BDM Reschedule"), 8)) { miss("BDM Reschedule popup"); return; }
        if (!wait.waitForPresence(AppiumBy.className("android.widget.EditText"), 12)) miss("the BDM Reschedule fields (body never loaded)");
        dump("reschedule-popup");
        for (int i = 1; i <= 2; i++) {
            driver.executeScript("mobile: dragGesture", Map.of("startX", 60, "startY", 1150, "endX", 60, "endY", 700, "speed", 1200));
            dump("reschedule-popup-scrolled-" + i);
        }
        driver.executeScript("mobile: dragGesture", Map.of("startX", 60, "startY", 700, "endX", 60, "endY", 1200, "speed", 1200));
        driver.executeScript("mobile: dragGesture", Map.of("startX", 60, "startY", 700, "endX", 60, "endY", 1200, "speed", 1200));

        WebElement date = wait.firstOrNull(AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.EditText\").instance(0)"));
        if (date != null) {
            action.tapElementRealistic(date);
            if (wait.waitForPresence(AppiumBy.accessibilityId("OK"), 6)) {
                dump("reschedule-date-calendar");
                WebElement cancel = wait.firstOrNull(AppiumBy.accessibilityId("Cancel"));
                if (cancel != null) action.tapElementRealistic(cancel);
                wait.waitUntilTrue("calendar closed", 5, () -> !wait.isPresent(AppiumBy.accessibilityId("OK")));
            } else {
                miss("Reschedule Date calendar");
            }
        }
        WebElement update = null;
        for (int i = 0; i < 3 && (update = wait.firstOrNull(Locators.description("Update"))) == null; i++) {
            driver.executeScript("mobile: dragGesture", Map.of("startX", 60, "startY", 1150, "endX", 60, "endY", 700, "speed", 1200));
        }
        if (update != null) {
            action.tapElementRealistic(update);
            wait.waitForPresence(Locators.descriptionContaining("This field is required"), 4);
            dump("reschedule-empty-update");
        } else {
            miss("the Update button");
        }
        WebElement x = wait.firstOrNull(Locators.idMatching(".*([Rr]eschedule).*(close|Close).*|.*(close|Close)Btn"));
        if (x != null) {
            System.out.println("[CX] reschedule X id: " + x.getAttribute("resource-id"));
            action.tapElementRealistic(x);
        }
        wait.waitUntilTrue("popup closed", 5, () -> !wait.isPresent(Locators.description("BDM Reschedule")));
        dump("upcoming-after-reschedule-close");
        page.clickListBack();
        page.isTrackerDisplayed();
    }

    /** Rescheduled Maintenance: the list, its BDM tab, a rescheduled record's view, its Filters. */
    private void rescheduledList() throws Exception {
        page.isTrackerDisplayed();
        page.clickTrackerTile("Rescheduled");
        if (!page.isListDisplayed("Rescheduled Maintenance")) { miss("Rescheduled Maintenance"); return; }
        dump("rescheduled-list");
        page.openTab("Rescheduled", "Breakdown (BDM)");
        wait.waitForPresence(Locators.descriptionMatching("(?s)# ?RQ.*"), 8);
        dump("rescheduled-bdm-tab");
        WebElement first = wait.firstOrNull(Locators.descriptionMatching("(?s)# ?RQ.*"));
        if (first != null) {
            action.tapElementRealistic(first);
            wait.waitUntilTrue("view opened", 10, () -> !wait.isPresent(Locators.idMatching(".*Page_bdmTab")));
            wait.waitUntilTrue("view loaded", 10, () -> wait.isPresent(Locators.descriptionContaining("Created By"))
                    || wait.isPresent(Locators.description("Created By")));
            dump("rescheduled-view-0");
            for (int i = 1; i <= 3; i++) {
                driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1200, "endX", 12, "endY", 600, "speed", 1200));
                dump("rescheduled-view-" + i);
            }
            WebElement back = wait.firstOrNull(Locators.idMatching(".*_backBtn"));
            if (back != null) {
                System.out.println("[CX] rescheduled view back id: " + back.getAttribute("resource-id"));
                action.tapElementRealistic(back);
            }
            page.isListDisplayed("Rescheduled Maintenance");
        } else {
            miss("a rescheduled BDM card");
        }
        WebElement filter = wait.firstOrNull(Locators.idMatching("rescheduledPage_filterBtn|.*[Ff]ilter.*"));
        if (filter == null) { miss("the Rescheduled list's filter button"); return; }
        action.tapElementRealistic(filter);
        if (wait.waitForPresence(Locators.description("Filters"), 8)) {
            dump("rescheduled-filters-sheet");
            action.tapAtRealistic(360, 300);
            wait.waitUntilTrue("Filters closed", 5, () -> !wait.isPresent(Locators.description("Filters")));
        } else {
            miss("Rescheduled Filters sheet");
        }
    }

    private void cancelledList() throws Exception {
        page.isTrackerDisplayed();
        page.clickTrackerTile("Cancelled");
        if (!page.isListDisplayed("Cancelled Maintenance")) { miss("Cancelled Maintenance"); return; }
        dump("cancelled-list");
        page.openTab("Cancelled", "Breakdown (BDM)");
        dump("cancelled-bdm-tab");

        WebElement first = wait.waitForFirst(Locators.descriptionMatching("(?s)# ?RQ.*"), 8);
        if (first != null) {
            Rectangle r = first.getRect();
            int y = r.getY() + r.getHeight() / 2;
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + r.getWidth() - 12, "startY", y,
                    "endX", r.getX() + 40, "endY", y, "speed", 1500));
            wait.waitForPresence(Locators.description("Edit"), 3);
            dump("cancelled-bdm-swiped");
            driver.executeScript("mobile: dragGesture", Map.of("startX", r.getX() + 60, "startY", y,
                    "endX", r.getX() + r.getWidth() - 12, "endY", y, "speed", 1500));

            first = wait.waitForFirst(Locators.descriptionMatching("(?s)# ?RQ.*"), 5);
            action.tapElementRealistic(first);
            if (wait.waitForPresence(Locators.description("Breakdown Maintenance"), 10)) {
                wait.waitUntilTrue("view loaded", 10, () -> wait.isPresent(Locators.descriptionContaining("Created By"))
                        || wait.isPresent(Locators.description("Created By")));
                dump("cancelled-view-0");
                for (int i = 1; i <= 3; i++) {
                    driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 1200, "endX", 12, "endY", 600, "speed", 1200));
                    dump("cancelled-view-" + i);
                }
                WebElement back = wait.firstOrNull(Locators.idMatching(".*_backBtn"));
                if (back != null) {
                    System.out.println("[CX] view back id: " + back.getAttribute("resource-id"));
                    action.tapElementRealistic(back);
                }
                page.isListDisplayed("Cancelled Maintenance");
            } else {
                miss("cancelled BDM view");
            }
        } else {
            miss("a cancelled BDM card");
        }

        WebElement filter = wait.firstOrNull(Locators.idMatching("cancelledPage_filterBtn|.*[Ff]ilter.*"));
        if (filter == null) { miss("the Cancelled list's filter button"); return; }
        System.out.println("[CX] filter button id: " + filter.getAttribute("resource-id"));
        action.tapElementRealistic(filter);
        if (!wait.waitForPresence(Locators.description("Filters"), 8)) { miss("Filters sheet"); return; }
        dump("filters-sheet");

        WebElement ctt = wait.firstOrNull(Locators.descriptionStartingWith("Completion Time Type"));
        if (ctt != null) { action.tapElementRealistic(ctt); wait.waitForPresence(Locators.descriptionContaining("Completion Time Type"), 2); dump("filters-completion-time-type"); }
        else miss("Completion Time Type category");

        WebElement calendar = wait.firstOrNull(Locators.id("dateRangeTile_filterBtn"));
        if (calendar == null) calendar = wait.firstOrNull(Locators.idMatching(".*([Cc]alendar|[Dd]ate|[Rr]ange).*"));
        if (calendar != null) {
            System.out.println("[CX] calendar button id: " + calendar.getAttribute("resource-id"));
            action.tapElementRealistic(calendar);
            wait.waitForPresence(AppiumBy.accessibilityId("Cancel"), 5);
            dump("filters-calendar");
            WebElement cancel = wait.firstOrNull(AppiumBy.accessibilityId("Cancel"));
            if (cancel != null) action.tapElementRealistic(cancel);
        } else {
            miss("Filters calendar button (no id) - see filters-sheet clickables");
        }
        // leave the sheet unapplied: a tap on the dimmed list above it
        action.tapAtRealistic(360, 300);
        wait.waitUntilTrue("Filters closed", 5, () -> !wait.isPresent(Locators.description("Filters")));
        dump("after-filters-closed");
        page.clickListBack();
    }

    /** The page source, and one line per node that carries an id, a description, a text or a hint. */
    private void dump(String name) throws Exception {
        String xml = driver.getPageSource();
        Files.writeString(OUT.resolve(name + ".xml"), xml, StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder();
        Matcher n = NODE.matcher(xml);
        while (n.find()) {
            String cls = n.group(1), attrs = n.group(2);
            String id = "", desc = "", text = "", hint = "", bounds = "", clickable = "", selected = "", checked = "";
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
                    default -> { }
                }
            }
            if (id.contains("systemui") || id.contains("inputmethod") || desc.contains("notification")) continue;
            if (id.isEmpty() && desc.isEmpty() && text.isEmpty() && hint.isEmpty()) continue;
            out.append(cls.substring(cls.lastIndexOf('.') + 1)).append(" | id=").append(id).append(" | desc=")
                    .append(desc.replace("&#10;", " / ")).append(" | text=").append(text).append(" | hint=").append(hint)
                    .append(" | ").append(bounds).append(" click=").append(clickable).append(" sel=").append(selected)
                    .append(" chk=").append(checked).append('\n');
        }
        Files.writeString(OUT.resolve(name + ".txt"), out.toString(), StandardCharsets.UTF_8);
        System.out.println("[CX] " + name + ": " + out.toString().split("\n").length + " nodes");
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
        System.out.println("[CX] login ok: " + login.isLoginSuccessful());
    }
}

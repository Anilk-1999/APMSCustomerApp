package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.reasons.ReasonCreatePage;
import pageObject.configurations.reasons.ReasonCreatePage.Created;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.DeviceMetrics;
import utilities.KeyboardUtils;
import utilities.Locators;
import utilities.SearchUtils;
import utilities.SwipeHelper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeReasonSubscription -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Machine Subscription from the Reason side, on ONE Reason this probe creates (recorded in the Reason ledger) and
 * deletes at the end: what Submit says, whether the machines persist, the sheet's search, Select All and Clear,
 * removing a machine, what Review Deletion says for a subscribed Reason, and what a Delete Pending row offers.
 * Select All is never submitted; every machine it subscribes is removed again before the delete.
 */
public class ProbeReasonSubscription {

    private static final By ROWS = Locators.idMatching("reasonWidget_row_[0-9]+");
    private static final By MENU_OPTION = Locators.id("confBottomSheet_machineSubscription");
    private static final By POPUP = AppiumBy.accessibilityId("Machine Subscription");
    private static final By ADD = Locators.id("machinePopup_addBtn");
    private static final By POPUP_SUBMIT = Locators.id("machinePopup_submitBtn");
    private static final By SHEET_TITLE = Locators.descriptionStartingWith("Select Machines");
    private static final By SHEET_SEARCH = Locators.id("alarmBottomSheet_searchField");
    private static final By SHEET_SELECT_ALL = Locators.id("alarmBottomSheet_selectAllBtn");
    private static final By SHEET_SUBMIT = Locators.id("alarmBottomSheet_submitBtn");
    private static final By SHEET_ITEMS = Locators.idMatching("alarmBottomSheet_machineItem_[0-9]+");
    private static final By REMOVE = Locators.idMatching("machinePopup_removeBtn_.+");
    private static final By CLOSE = Locators.id("popupTitle_close");
    private static final By REVIEW = AppiumBy.accessibilityId("Review Deletion");

    private AndroidDriver driver;
    private ActionHelper act;
    private ReasonCreatePage page;
    private Created reason;

    @Test
    public void probeSubscription() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        page = new ReasonCreatePage(driver);
        try {
            closePopup("left open by an earlier run");
            start();
            String reuseId = System.getProperty("reason", "");
            String reuseName = System.getProperty("reasonName", "");
            if (pageObject.configurations.reasons.ReasonLedger.owns(reuseId)) {
                reason = new Created(reuseId, reuseName);
                System.out.println("[RS] REUSING " + reason.id() + " '" + reason.name() + "'");
            } else {
                reason = page.createReason(java.util.List.of("Downtime"), "Mechanical");
                System.out.println("[RS] CREATED " + reason.id() + " '" + reason.name() + "'");
            }
            String only = System.getProperty("steps", "empty,sheet2,discard,emptyAgain,rapid,delete");
            if (only.contains("empty")) step("empty popup", this::emptyPopup);
            if (only.contains("sheet2")) step("sheet search and select all", this::sheetSearchSelectAll);
            if (only.contains("discard")) step("discard", this::discard);
            if (only.contains("emptyAgain")) step("remove the last machine", this::removeLast);
            if (only.contains("rapid")) step("rapid taps", this::rapidTaps);
            if (only.contains("delete")) step("delete subscribed", this::deleteSubscribed);
        } finally {
            System.out.println("[RS] probe Reason: " + (reason == null ? "none" : reason.id() + " '" + reason.name() + "'"));
            base.quitDriver();
        }
    }

    private interface Step { void run() throws Exception; }

    private void step(String name, Step body) {
        System.out.println("[RS] ===== " + name.toUpperCase() + " =====");
        try {
            body.run();
        } catch (Exception | AssertionError e) {
            System.out.println("[RS] STEP " + name + " FAILED: " + e);
        }
    }

    private void emptyPopup() {
        openSubscription();
        watch("Machine Subscription with no machines", 3);
        submitPopup("empty, untouched");
        watch("after Submit on the empty popup", 4);
        closePopup("empty popup if still open");
    }

    private void sheetSearchSelectAll() {
        openSubscription();
        openSheet();
        watch("sheet before anything", 2);
        System.out.println("[RS] Submit enabled before a tick: " + driver.findElements(SHEET_SUBMIT).get(0).isEnabled()
                + " clickable=" + driver.findElements(SHEET_SUBMIT).get(0).getAttribute("clickable"));
        new KeyboardUtils(driver).clearAndType(waitFor(SHEET_SEARCH, 5), "PROD");
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        watch("sheet searched 'PROD'", 2);
        System.out.println("[RS] tiles for PROD: " + descs(driver.findElements(SHEET_ITEMS)));
        tap(SHEET_SELECT_ALL, "Select All after a search");
        watch("after Select All on 'PROD'", 2);
        new KeyboardUtils(driver).clearField(waitFor(SHEET_SEARCH, 5));
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        watch("search cleared after Select All", 2);
        List<WebElement> clear = driver.findElements(AppiumBy.accessibilityId("Clear"));
        if (!clear.isEmpty()) act.tapElementRealistic(clear.get(0));
        watch("after Clear", 2);
        tap(SHEET_SELECT_ALL, "Select All");
        watch("after Select All", 2);
        tap(SHEET_SELECT_ALL, "Deselect All");
        watch("after Deselect All", 2);
        dismissSheet();
        closePopup("sheet search");
    }

    private void discard() {
        openSubscription();
        openSheet();
        List<WebElement> items = driver.findElements(SHEET_ITEMS);
        for (WebElement item : items) {
            WebElement box = checkbox(item);
            System.out.println("[RS] item " + item.getAttribute("resource-id") + " '" + item.getAttribute("content-desc")
                    + "' checked=" + box.getAttribute("checked") + " itemChecked=" + item.getAttribute("checked"));
        }
        act.tapElementRealistic(checkbox(items.get(0)));
        watch("one ticked", 1);
        System.out.println("[RS] after tick: box checked=" + checkbox(driver.findElements(SHEET_ITEMS).get(0)).getAttribute("checked")
                + " Submit enabled=" + driver.findElements(SHEET_SUBMIT).get(0).isEnabled()
                + " clickable=" + driver.findElements(SHEET_SUBMIT).get(0).getAttribute("clickable"));
        tap(SHEET_SUBMIT, "sheet Submit");
        watch("popup with one unsaved machine", 2);
        tapInDialog(CLOSE, "close X with an unsaved machine", () -> !driver.findElements(Locators.id("backPop_closeBtn")).isEmpty());
        watch("Confirmation Alert", 2);
        tap(Locators.id("backPop_closeBtn"), "No on the Confirmation Alert");
        watch("after dismissing the alert", 2);
        tapInDialog(CLOSE, "close X again", () -> !driver.findElements(Locators.id("backPop_closeBtn")).isEmpty());
        tap(Locators.id("backPop_confirmExitBtn"), "Yes, Exit");
        watch("after Yes, Exit", 2);
        openSubscription();
        watch("reopened after discarding", 3);
        closePopup("reopened after discarding");
    }

    private void removeLast() {
        openSubscription();
        openSheet();
        act.tapElementRealistic(checkbox(driver.findElements(SHEET_ITEMS).get(0)));
        tap(SHEET_SUBMIT, "sheet Submit");
        submitPopup("one machine");
        watch("after saving one machine", 4);
        openSubscription();
        watch("reopened with one machine", 3);
        removeOne();
        watch("after removing the last machine", 2);
        submitPopup("no machines left");
        watch("after Submit with no machines left", 4);
        closePopup("popup if Submit was refused");
        openSubscription();
        watch("reopened after emptying", 3);
        closePopup("reopened after emptying");
    }

    private void rapidTaps() {
        openSubscription();
        List<WebElement> plus = driver.findElements(ADD);
        Rectangle box = plus.get(0).getRect();
        driver.executeScript("mobile: doubleClickGesture", java.util.Map.of("x", box.getX() + box.getWidth() / 2, "y", box.getY() + box.getHeight() / 2));
        watch("after a double tap on +", 2);
        System.out.println("[RS] sheets open: " + driver.findElements(SHEET_TITLE).size());
        if (!driver.findElements(SHEET_TITLE).isEmpty()) dismissSheet();
        closePopup("rapid taps");
    }

    private static List<String> descs(List<WebElement> elements) {
        List<String> out = new ArrayList<>();
        for (WebElement e : elements) out.add(e.getAttribute("content-desc"));
        return out;
    }

    private void firstSubscription() {
        openSubscription();
        watch("Machine Subscription, new Reason", 2);
        openSheet();
        List<WebElement> items = driver.findElements(SHEET_ITEMS);
        System.out.println("[RS] sheet machines on screen: " + items.size());
        String a = items.get(0).getAttribute("content-desc");
        String b = items.get(1).getAttribute("content-desc");
        act.tapElementRealistic(checkbox(items.get(0)));
        act.tapElementRealistic(checkbox(items.get(1)));
        watch("two ticked: '" + a + "', '" + b + "'", 2);
        tap(SHEET_SUBMIT, "sheet Submit");
        watch("popup with two machines", 2);
        submitPopup("two machines");
        watch("after popup Submit (banner)", 4);
    }

    private void reopenAndRemove() {
        openSubscription();
        watch("reopened Machine Subscription", 2);
        openSheet();
        watch("sheet over two subscribed machines", 2);
        dismissSheet();
        List<WebElement> remove = driver.findElements(REMOVE);
        System.out.println("[RS] remove buttons: " + remove.size() + " " + ids(remove));
        removeOne();
        watch("after removing one", 2);
        submitPopup("after removing one");
        watch("after Submit with one machine (banner)", 4);
        openSubscription();
        watch("reopened after removing one", 2);
        closePopup("unchanged reopen");
    }

    private void sheetTools() {
        openSubscription();
        openSheet();
        new KeyboardUtils(driver).clearAndType(waitFor(SHEET_SEARCH, 5), "prod");
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        watch("sheet searched 'prod'", 2);
        new KeyboardUtils(driver).clearAndType(waitFor(SHEET_SEARCH, 5), "zzzz");
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        watch("sheet searched 'zzzz'", 2);
        new KeyboardUtils(driver).clearField(waitFor(SHEET_SEARCH, 5));
        new KeyboardUtils(driver).dismissKeyboardWithoutBack();
        tap(SHEET_SELECT_ALL, "Select All");
        watch("after Select All", 2);
        List<WebElement> clear = driver.findElements(AppiumBy.accessibilityId("Clear"));
        if (!clear.isEmpty()) {
            act.tapElementRealistic(clear.get(0));
            watch("after Clear", 2);
        }
        dismissSheet();
        watch("popup after dismissing the sheet", 2);
        closePopup("sheet tools");
    }

    private void deleteSubscribed() {
        page.searchFor(reason.name());
        WebElement row = ownRow();
        new SwipeHelper(driver).swipeRightToLeft(row);
        act.tapElementRealistic(waitFor(Locators.idMatching("reasonWidget_row_[0-9]+_delete"), 5));
        waitFor(AppiumBy.accessibilityId("Delete Confirmation"), 5);
        act.tapElementRealistic(waitFor(Locators.id("deletePopup_deleteBtn"), 5));
        waitFor(REVIEW, 10);
        watch("Review Deletion of a subscribed Reason", 3);
        if (driver.findElements(Locators.descriptionContaining("no replacement is required")).isEmpty()) {
            System.out.println("[RS] Review Deletion wants something more; cancelling and unsubscribing first");
            act.tapElementRealistic(waitFor(Locators.id("configDeletion_cancelBtn"), 5));
            watch("after Cancel", 2);
            openSubscription();
            while (!driver.findElements(REMOVE).isEmpty()) removeOne();
            submitPopup("no machines");
            watch("after emptying the subscription", 4);
            page.searchFor(reason.name());
            new SwipeHelper(driver).swipeRightToLeft(ownRow());
            act.tapElementRealistic(waitFor(Locators.idMatching("reasonWidget_row_[0-9]+_delete"), 5));
            act.tapElementRealistic(waitFor(Locators.id("deletePopup_deleteBtn"), 5));
            waitFor(REVIEW, 10);
            watch("Review Deletion after unsubscribing", 3);
        }
        act.tapElementRealistic(waitFor(Locators.id("configDeletion_deleteBtn"), 5));
        watch("after Review Deletion's Delete", 4);
        boolean gone = page.waitForDeletionProcessed(reason.name(), reason.id(), 300);
        System.out.println("[RS] deletion processed: " + gone);
        if (gone) pageObject.configurations.reasons.ReasonLedger.forget(reason.id());
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    /** Dialog nodes report shifted bounds: tap Submit where its navy bar is painted. */
    private void submitPopup(String what) {
        org.openqa.selenium.Point painted = act.findPaintedActionBar();
        if (painted == null) throw new IllegalStateException("No painted action bar for " + what);
        act.tapAtRealistic(painted.getX(), painted.getY());
        System.out.println("[RS] tapped painted Submit (" + what + ") at " + painted);
        long end = System.currentTimeMillis() + 8000;
        while (System.currentTimeMillis() < end && !driver.findElements(POPUP).isEmpty()) { }
        System.out.println("[RS] popup " + (driver.findElements(POPUP).isEmpty() ? "closed" : "STILL OPEN") + " after Submit");
    }

    /**
     * A node inside the dialog. Its reported box is off by a per-popup gap whose sign must be measured, so try the box,
     * then the box moved against the Submit gap, then with it, and stop at the first tap that has the effect.
     */
    private void tapInDialog(By by, String what, java.util.function.BooleanSupplier effect) {
        org.openqa.selenium.Point painted = act.findPaintedActionBar();
        Rectangle submit = waitFor(POPUP_SUBMIT, 5).getRect();
        int gap = painted == null ? 0 : painted.getY() - (submit.getY() + submit.getHeight() / 2);
        System.out.println("[RS] dialog Submit gap " + gap + " (" + what + ")");
        for (int shift : new int[] {0, -gap, gap}) {
            List<WebElement> found = driver.findElements(by);
            if (found.isEmpty()) throw new IllegalStateException(what + " is not on screen");
            Rectangle box = found.get(0).getRect();
            act.tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2 + shift);
            long end = System.currentTimeMillis() + 3000;
            while (System.currentTimeMillis() < end) {
                if (effect.getAsBoolean()) {
                    System.out.println("[RS] " + what + " worked with shift " + shift);
                    return;
                }
            }
            if (gap == 0) break;
        }
        throw new IllegalStateException(what + " had no effect at any shift");
    }

    private void removeOne() {
        int before = driver.findElements(REMOVE).size();
        tapInDialog(REMOVE, "remove a machine", () -> driver.findElements(REMOVE).size() < before);
    }

    private void openSheet() {
        tapInDialog(ADD, "+", () -> !driver.findElements(SHEET_TITLE).isEmpty());
    }

    private void openSubscription() {
        page.searchFor(reason.name());
        new SwipeHelper(driver).longPress(ownRow());
        tap(MENU_OPTION, "Machine Subscription in Action Menus");
        waitFor(POPUP, 10);
    }

    private WebElement ownRow() {
        long end = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < end) {
            for (WebElement r : driver.findElements(ROWS)) {
                String d = r.getAttribute("content-desc");
                if (d != null && d.startsWith(reason.id() + "\n")) return r;
            }
        }
        throw new IllegalStateException(reason.id() + " is not listed");
    }

    private WebElement checkbox(WebElement item) {
        String id = item.getAttribute("resource-id").replace("machineItem", "machineCheckbox");
        return waitFor(Locators.id(id), 5);
    }

    private void dismissSheet() {
        Rectangle sheet = waitFor(SHEET_TITLE, 5).getRect();
        act.tapAtRealistic(DeviceMetrics.screenSize(driver).getWidth() / 2, Math.max(DeviceMetrics.statusBarHeight(driver) + 40, sheet.getY() - 120));
        watch("after tapping above the sheet", 1);
    }

    private void closePopup(String what) {
        List<WebElement> close = driver.findElements(CLOSE);
        if (close.isEmpty()) return;
        By exitBtn = Locators.id("backPop_confirmExitBtn");
        if (!driver.findElements(POPUP_SUBMIT).isEmpty()) {
            tapInDialog(CLOSE, "close X (" + what + ")",
                    () -> driver.findElements(POPUP).isEmpty() || !driver.findElements(exitBtn).isEmpty());
        } else {
            Rectangle r = close.get(0).getRect();
            int y = Math.min(Math.max(r.getY() + r.getHeight() / 2, DeviceMetrics.statusBarHeight(driver) + 12), r.getY() + r.getHeight() - 4);
            act.tapAtRealistic(r.getX() + r.getWidth() / 2, y);
        }
        watch("after closing " + what, 2);
        List<WebElement> exit = driver.findElements(Locators.id("backPop_confirmExitBtn"));
        if (!exit.isEmpty()) {
            System.out.println("[RS] closing " + what + " raised the Confirmation Alert");
            act.tapElementRealistic(exit.get(0));
        }
    }

    private static List<String> ids(List<WebElement> elements) {
        List<String> out = new ArrayList<>();
        for (WebElement e : elements) out.add(e.getAttribute("resource-id"));
        return out;
    }

    private void tap(By by, String what) {
        act.tapElementRealistic(waitFor(by, 8));
        System.out.println("[RS] tapped " + what);
    }

    private void watch(String tag, int secs) {
        System.out.println("[RS] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RS]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    System.out.println("[RS]    <stale node>");
                }
            }
        }
    }

    private WebElement waitFor(By by, int secs) {
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            List<WebElement> found = driver.findElements(by);
            if (!found.isEmpty()) return found.get(0);
        }
        throw new IllegalStateException("Not found within " + secs + " s: " + by);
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
        if (!driver.findElements(ROWS).isEmpty()) return;
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Reasons");
        waitFor(ROWS, 20);
        new SearchUtils(driver).ensureSearchClosed();
    }
}

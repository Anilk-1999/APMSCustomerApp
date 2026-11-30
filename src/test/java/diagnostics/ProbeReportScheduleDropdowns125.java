package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.reports.ReportSchedulesPage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.util.List;

/**
 * Reports > Schedules > Add on the Samsung A21s: where do the Category and Sub Category lists draw? The sanity run of
 * 26 Nov failed with "the Category dropdown has no 'Production Summary': the list shows [Unit, Machine, Product,
 * Operator]" - a Sub Category list where the Category list was expected. Opens each list, prints every node with its
 * bounds, closes it by a tap clear of the list, and closes the form with its X. Never saves a schedule.
 *
 *   mvn surefire:test -Dtest=ProbeReportScheduleDropdowns125 -Dudid=<serial> -DloginEmail=<account>
 */
public class ProbeReportScheduleDropdowns125 {

    private AndroidDriver driver;

    @Test
    public void probeDropdowns() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            ReportSchedulesPage page = new ReportSchedulesPage(driver);
            page.openFromAccountPreferences();
            page.openTab("Schedules");
            System.out.println("[RS] Schedules list shown: " + page.isListShown(10));
            page.clickAdd();
            Thread.yield();
            dump("form open");

            openAndDump("addNewSchedule_categoryDropdown", "Category list");
            Node first = firstOption();
            System.out.println("[RS] first category option: " + (first == null ? "none" : first.desc()));
            if (first != null) {
                new ActionHelper(driver).tapAtRealistic(first.midX(), first.midY());
                waitForNoDismiss();
                dump("after picking the first category");
                openAndDump("addNewSchedule_subCategoryDropdown", "Sub Category list");
                closeList();
                dump("after closing the Sub Category list");
            }
        } finally {
            try {
                Node close = byId("addNewSchedule_closeBtn");
                if (close != null) {
                    new ActionHelper(driver).tapAtRealistic(close.midX(), close.midY());
                    waitForNoDismiss();
                    Node exit = byId("backPop_confirmExitBtn");
                    if (exit != null) new ActionHelper(driver).tapAtRealistic(exit.midX(), exit.midY());
                }
                dump("after closing the form");
            } finally {
                base.quitDriver();
            }
        }
    }

    private void openAndDump(String fieldId, String what) {
        Node field = byId(fieldId);
        if (field == null) {
            System.out.println("[RS] no " + fieldId + " on screen");
            return;
        }
        new ActionHelper(driver).tapAtRealistic(field.midX(), field.midY());
        long end = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < end && byDesc("Dismiss") == null) { /* poll */ }
        dump(what + " open (field [" + field.left() + "," + field.top() + "][" + field.right() + "," + field.bottom() + "], tapped at y " + field.midY() + ")");
    }

    /** The topmost option button of the open list. */
    private Node firstOption() {
        Node best = null;
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.cls().endsWith("Button") && !n.desc().isBlank() && n.id().isEmpty() && (best == null || n.top() < best.top())) best = n;
        }
        return best;
    }

    /** Closes an open list with a tap on the scrim clear of it: above the list, or below it when it starts high. */
    private void closeList() {
        int top = Integer.MAX_VALUE, bottom = 0;
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.cls().endsWith("Button") && !n.desc().isBlank() && n.id().isEmpty()) {
                top = Math.min(top, n.top());
                bottom = Math.max(bottom, n.bottom());
            }
        }
        int y = top > 260 ? top - 80 : bottom + 80;
        System.out.println("[RS] closing the list with a tap at y " + y + " (list " + top + ".." + bottom + ")");
        new ActionHelper(driver).tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, y);
        waitForNoDismiss();
    }

    private void waitForNoDismiss() {
        long end = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < end && byDesc("Dismiss") != null) { /* poll */ }
    }

    private Node byId(String id) {
        for (Node n : ScreenSnapshot.read(driver)) if (id.equals(n.id())) return n;
        return null;
    }

    private Node byDesc(String desc) {
        for (Node n : ScreenSnapshot.read(driver)) if (desc.equals(n.desc())) return n;
        return null;
    }

    private void dump(String tag) {
        System.out.println("[RS] --- " + tag + " ---");
        List<Node> nodes = ScreenSnapshot.read(driver);
        for (Node n : nodes) {
            if (n.id().startsWith("com.android") || n.id().startsWith("android:") || n.desc().contains("notification")) continue;
            if (n.id().isEmpty() && n.desc().isBlank() && n.text().isBlank()) continue;
            System.out.println("[RS]    " + n.cls().substring(n.cls().lastIndexOf('.') + 1) + " id=" + n.id() + " desc=\""
                    + n.desc().replace("\n", " / ") + "\" text=\"" + n.text() + "\" [" + n.left() + "," + n.top() + "][" + n.right() + "," + n.bottom() + "]");
        }
    }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.prepareLoginForm();
        login.enterEmail(hooks.AppHooks.LOGIN_EMAIL);
        login.enterPassword(System.getProperty("loginPassword", "1234"));
        login.clickLogin();
        System.out.println("[RS] login: " + login.isLoginSuccessful());
    }
}

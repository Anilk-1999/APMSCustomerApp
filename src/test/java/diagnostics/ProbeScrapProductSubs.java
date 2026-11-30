package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

/**
 * The other direction of the subscription: long-press a Scrap, open Product Subscription, and see
 * what the popup and its Select Products sheet are actually made of — ids, header, counts, and
 * whether already-subscribed products are hidden from the sheet the way scraps are in the
 * Product -> Scrap popup.
 *
 *   mvn -o test -Dtest=ProbeScrapProductSubs -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapProductSubs {

    private AndroidDriver driver;
    private ActionHelper act;

    @Test
    public void subscriptionScreens() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");

            WebElement row = firstRow();
            say("long-pressing " + quote(row.getAttribute("content-desc")));
            longPress(row);
            dump("probe-scrapsubs-01-action-menus");
            say("action menus: " + shortDescs());
            say("action menu ids: " + idsMatching("mainBottomSheet_.*"));

            step("open Product Subscription", () -> {
                tapFirstIdMatching("confBottomSheet_productSubscription");
                awaitBody(40);
                dump("probe-scrapsubs-02-popup");
                say("popup: " + shortDescs());
                say("popup ids: " + idsMatching(".*"));
            });

            step("open the Select Products sheet", () -> {
                tapFirstIdMatching(".*[aA]dd.*Btn.*");
                awaitBody(30);
                dump("probe-scrapsubs-03-sheet");
                say("sheet: " + shortDescs());
                say("sheet ids: " + idsMatching(".*[sS]heet.*"));
            });

            step("tick one product and submit the sheet", () -> {
                List<WebElement> tiles = driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceIdMatches(\".*productTile_.*\")"));
                say("tiles on the sheet: " + tiles.size());
                if (tiles.isEmpty()) throw new IllegalStateException("no tiles to tick");
                String chosen = tiles.get(0).getAttribute("content-desc");
                say("ticking " + quote(chosen));
                act.tapElementRealistic(tiles.get(0));
                dump("probe-scrapsubs-04-one-ticked");
                say("sheet title now: " + titleOf("Select Products"));
                say("after ticking: " + shortDescs());
                tapFirstIdMatching("scrapProductSheet_submitBtn");
                awaitBody(30);
                dump("probe-scrapsubs-05-popup-with-row");
                say("popup now: " + shortDescs());
                say("EVERY id on screen: " + idsMatching(".*"));
            });

            step("close the popup while it holds an unsaved product", () -> {
                tapFirstIdMatching("popupTitle_close");
                dump("probe-scrapsubs-06-close-unsaved");
                say("after the close X: " + shortDescs());
            });

        } finally {
            base.quitDriver();
        }
    }

    private void longPress(WebElement element) {
        Rectangle box = element.getRect();
        int x = box.getX() + box.getWidth() / 2;
        int y = box.getY() + box.getHeight() / 2;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence press = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(Duration.ofMillis(1200), PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(java.util.Collections.singletonList(press));
    }

    private void step(String what, Runnable body) {
        say("---- " + what + " ----");
        try {
            body.run();
        } catch (RuntimeException e) {
            String m = e.getMessage();
            say("!! " + what + " stopped: " + e.getClass().getSimpleName()
                    + " " + (m == null ? "" : m.split("\n")[0]));
        }
    }

    private WebElement firstRow() {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"scrapCard_item_.*\")"));
    }

    private String idsMatching(String pattern) {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + pattern + "\")"))) {
            String id = e.getAttribute("resource-id");
            String desc = e.getAttribute("content-desc");
            out.add(id + (desc == null || desc.isEmpty() ? "" : "=" + quote(desc)));
        }
        return out.isEmpty() ? "(none)" : String.join(" | ", out);
    }

    private void tapFirstIdMatching(String pattern) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + pattern + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("No id matches " + pattern);
        }
        say("tapping " + found.get(0).getAttribute("resource-id"));
        act.tapElementRealistic(found.get(0));
    }

    private void awaitAnyText(String needle, int seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (driver.getPageSource().contains(needle)) return;
        }
        throw new IllegalStateException("\"" + needle + "\" never appeared.");
    }

    /** The popup paints its title first, so wait until something inside it exists. */
    private void awaitBody(int seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        long nextReport = System.currentTimeMillis();
        while (System.currentTimeMillis() < deadline) {
            int inside = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\".+\")")).size();
            if (inside > 1) {
                say("the body arrived with " + inside + " identified nodes");
                return;
            }
            if (System.currentTimeMillis() > nextReport) {
                say("still only the title; identified nodes = " + inside);
                nextReport = System.currentTimeMillis() + 5000;
            }
        }
        say("the body never arrived within " + seconds + "s; screen reads: " + shortDescs());
    }

    private String shortDescs() {
        List<String> seen = new ArrayList<>();
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.isEmpty() || desc.length() > 90) continue;
            if (desc.startsWith("Appium") || desc.startsWith("Android System")) continue;
            String flat = desc.replace("\n", " ~ ");
            if (!seen.contains(flat)) seen.add(flat);
        }
        return String.join(" | ", seen);
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private String quote(String v) {
        return v == null ? "(null)" : "\"" + v.replace("\n", " ~ ") + "\"";
    }

    private void tapStartsWith(String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + desc + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("Nothing on screen starts with \"" + desc + "\".");
        }
        act.tapElementRealistic(found.get(0));
        say("tapped " + quote(desc));
    }

    private void dump(String name) {
        try {
            Files.createDirectories(Paths.get("target", "ids"));
            try (PrintWriter out = new PrintWriter(
                    Paths.get("target", "ids", name + ".xml").toFile(), "UTF-8")) {
                out.print(driver.getPageSource());
            }
        } catch (Exception e) {
            say("could not write " + name + ": " + e);
        }
    }


    private String titleOf(String startsWith) {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.startsWith(startsWith)) return quote(desc);
        }
        return "(absent)";
    }

    private void say(String line) { System.out.println("[Subs] " + line); }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            say("already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        say("login: " + login.isLoginSuccessful());
    }
}

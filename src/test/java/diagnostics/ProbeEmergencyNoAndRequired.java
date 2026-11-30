package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Two facts the Add New User failures turn on, neither of which any stored dump holds.
 *
 *   1. WHERE the Emergency No value lands. The field is found, enabled and on screen, and reads
 *      back empty after typing — and the user reports the control carries a "+91" prefix like
 *      Phone No, so the node holding hint="Emergency No" is probably not the node that holds the
 *      digits. Four guesses have been spent on this; this one reads the tree instead.
 *
 *   2. The EXACT wording the app puts on an empty mandatory field. The suite asserts
 *      "Email ID is required"; the only evidence so far came from a screen scrolled past those
 *      fields, so "not displayed" could equally mean "not scrolled to".
 *
 * Every page source is written whole to target/ids/, because deciding in advance which attribute
 * matters is how the earlier guesses went wrong.
 *
 *   mvn -o test -Dtest=ProbeEmergencyNoAndRequired -DdevicePin=1234
 */
public class ProbeEmergencyNoAndRequired {

    private AndroidDriver driver;
    private ActionHelper act;
    private Form form;

    /** Exposes the scrolling UserCreatePage already owns, so the probe scrolls the same way. */
    private static class Form extends UserCreatePage {
        Form(AndroidDriver d) { super(d); }
        void toHint(String hint)   { scrollToHint(hint); }
        void toTop(int steps)      { scrollToTopByGesture(steps); }
        void stepDown()            { scrollDownStep(); }
        void stepInsideScrollable() { scrollInsideScrollableStep(); }
        By emergencyNo()           { return EMERGENCY_NO_INPUT; }
        By phoneNo()               { return PHONE_INPUT; }
    }

    @Test
    public void emergencyNoAndRequiredWording() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        act = new ActionHelper(driver);
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            form = new Form(driver);
            form.clickOnProfileIcon();
            form.clickOnSectionHeader("Configurations");
            form.clickOnFeature("Users");
            form.clickAddButton();

            emergencyNoLandingSite();
            typeIntoStepByStep();
            requiredWording();

            say("=========== all dumps written to target/ids ===========");
        } finally {
            base.quitDriver();
        }
    }

    // ───────────────── 1. where the Emergency No digits land ─────────────────

    private void emergencyNoLandingSite() {
        form.toHint("Phone No");
        describeBandAround(form.phoneNo(), "PHONE NO (this one works)");
        dump("emg-0-phone-row");

        form.toHint("Emergency No");
        describeBandAround(form.emergencyNo(), "EMERGENCY NO before typing");
        dump("emg-1-before");

        WebElement field = first(form.emergencyNo());
        if (field == null) {
            say("!! no Emergency No field after scrolling to it — nothing more to learn here");
            return;
        }
        act.tapElementRealistic(field);
        say("after realistic tap: focused=" + attr(field, "focused"));

        field = first(form.emergencyNo());
        if (field != null) {
            try { field.sendKeys("9876543210"); }
            catch (Exception rejected) {
                say("sendKeys threw " + rejected.getClass().getSimpleName()
                        + ": " + firstLine(rejected.getMessage()));
            }
        }
        describeBandAround(form.emergencyNo(), "EMERGENCY NO straight after sendKeys (keyboard up)");
        dump("emg-2-after-sendkeys-keyboard-up");

        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
        describeBandAround(form.emergencyNo(), "EMERGENCY NO after the keyboard closed");
        dump("emg-3-after-keyboard-closed");
    }

    /**
     * Every node sharing the field's horizontal band, not just the field itself. A value that
     * went somewhere else on the same row shows up here and nowhere else.
     */
    private void describeBandAround(By locator, String title) {
        say("──────── " + title + " ────────");
        WebElement anchor = first(locator);
        if (anchor == null) {
            say("  the anchor field is not in the tree at all");
            return;
        }
        int top = anchor.getLocation().getY() - 40;
        int bottom = top + anchor.getSize().getHeight() + 80;
        say("  band y=" + top + ".." + bottom);
        for (WebElement node : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                int y = node.getLocation().getY();
                if (y < top || y > bottom) continue;
                say("  " + node.getAttribute("class")
                        + " id=" + attr(node, "resource-id")
                        + " hint=\"" + attr(node, "hint") + "\""
                        + " text=\"" + attr(node, "text") + "\""
                        + " desc=\"" + attr(node, "content-desc") + "\""
                        + " y=" + y + " h=" + node.getSize().getHeight());
            } catch (Exception gone) { /* the tree moved under us; the dump still has it */ }
        }
    }

    /**
     * The probe above proves Emergency No takes a value from a realistic tap followed by sendKeys.
     * typeInto does the same thing and gets an empty field, so the difference is in the two calls
     * it makes that the probe does not: clearField (which focuses with WebElement.click()) and the
     * re-fetch of the element between them. This replays typeInto's own sequence, reporting the
     * field and its focus after EVERY sub-step, so the step that loses the text names itself
     * instead of being guessed at a fifth time.
     */
    private void typeIntoStepByStep() {
        say("──────── replaying typeInto attempt 1: click → clear → sendKeys ────────");
        resetEmergencyNo();
        WebElement field = first(form.emergencyNo());
        if (field == null) { say("  field gone before attempt 1"); return; }

        try { field.click(); say("  after field.click(): focused=" + attr(field, "focused")); }
        catch (Exception e) { say("  field.click() threw " + e.getClass().getSimpleName()); }

        try { field.clear(); say("  after field.clear(): text=\"" + attr(field, "text") + "\""); }
        catch (Exception e) { say("  field.clear() threw " + e.getClass().getSimpleName()); }

        try { field.sendKeys("1111111111"); }
        catch (Exception e) { say("  sendKeys threw " + e.getClass().getSimpleName()); }
        say("  ATTEMPT 1 RESULT: text=\"" + readEmergencyNo() + "\"");

        say("──────── replaying typeInto attempt 2: realistic tap → re-fetch → click → clear → sendKeys ────────");
        resetEmergencyNo();
        field = first(form.emergencyNo());
        if (field == null) { say("  field gone before attempt 2"); return; }
        act.tapElementRealistic(field);
        say("  after realistic tap: focused=" + attr(field, "focused")
                + " keyboardUp=" + new utilities.KeyboardUtils(driver).isKeyboardVisible());

        WebElement refetched = first(form.emergencyNo());
        say("  re-fetch by locator returned " + (refetched == null ? "NULL" : "a node")
                + "  (typeInto gives up and throws when this is null)");
        if (refetched != null) field = refetched;

        try { field.click(); say("  after field.click(): focused=" + attr(field, "focused")); }
        catch (Exception e) { say("  field.click() threw " + e.getClass().getSimpleName()); }

        try { field.clear(); say("  after field.clear(): text=\"" + attr(field, "text") + "\""); }
        catch (Exception e) { say("  field.clear() threw " + e.getClass().getSimpleName()); }

        try { field.sendKeys("2222222222"); }
        catch (Exception e) { say("  sendKeys threw " + e.getClass().getSimpleName()); }
        say("  ATTEMPT 2 RESULT: text=\"" + readEmergencyNo() + "\"");

        say("──────── replaying typeInto WITH bringAboveKeyboard in front ────────");
        resetEmergencyNo();
        field = first(form.emergencyNo());
        if (field == null) { say("  field gone before attempt 3"); return; }

        // bringAboveKeyboard's own body: dismiss, then scroll while the field sits below 55% of
        // the screen. Emergency No at y=887 on a 1600-high screen is the ONLY field on this form
        // past that line, which is why it is the only field that fails.
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
        int comfortable = (int) (driver.manage().window().getSize().getHeight() * 0.55);
        say("  comfortable line = y" + comfortable + ", field at y=" + field.getLocation().getY());
        for (int i = 0; i < 4 && field.getLocation().getY() > comfortable; i++) {
            form.stepInsideScrollable();
            WebElement again = first(form.emergencyNo());
            say("  after scroll " + (i + 1) + ": re-fetch " + (again == null ? "NULL" : "y=" + again.getLocation().getY()));
            if (again == null) break;
            field = again;
        }

        act.tapElementRealistic(field);
        say("  after realistic tap: focused=" + attr(field, "focused"));
        WebElement after = first(form.emergencyNo());
        if (after != null) field = after;
        try { field.click(); } catch (Exception e) { say("  click threw " + e.getClass().getSimpleName()); }
        try { field.clear(); } catch (Exception e) { say("  clear threw " + e.getClass().getSimpleName()); }
        try { field.sendKeys("3333333333"); }
        catch (Exception e) { say("  sendKeys threw " + e.getClass().getSimpleName()); }
        say("  ATTEMPT 3 RESULT (with the scroll): text=\"" + readEmergencyNo() + "\"");

        resetEmergencyNo();
    }

    /** Empties the field the way the probe proved works, so each replay starts from the same state. */
    private void resetEmergencyNo() {
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
        form.toHint("Emergency No");
        WebElement field = first(form.emergencyNo());
        if (field == null) return;
        act.tapElementRealistic(field);
        field = first(form.emergencyNo());
        if (field == null) return;
        try { field.clear(); } catch (Exception ignored) { /* the read below reports it */ }
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
        say("  (reset) Emergency No now reads \"" + readEmergencyNo() + "\"");
    }

    private String readEmergencyNo() {
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
        WebElement field = first(form.emergencyNo());
        return field == null ? "<not in the tree>" : attr(field, "text");
    }

    // ───────────────── 2. what an empty mandatory field says ─────────────────

    private void requiredWording() {
        say("──────── submitting with User Name / Email ID / Phone No empty ────────");
        form.clickSubmitButton();

        form.toTop(10);
        for (int screen = 0; screen < 6; screen++) {
            dump("req-" + screen);
            for (WebElement node : driver.findElements(AppiumBy.xpath(
                    "//*[contains(@hint,'equired') or contains(@content-desc,'equired')"
                    + " or contains(@text,'equired')]"))) {
                try {
                    say("  REQUIRED-TEXT " + node.getAttribute("class")
                            + " hint=\"" + attr(node, "hint") + "\""
                            + " text=\"" + attr(node, "text") + "\""
                            + " desc=\"" + attr(node, "content-desc") + "\""
                            + " y=" + node.getLocation().getY());
                } catch (Exception gone) { /* the dump still has it */ }
            }
            form.stepDown();
        }
    }

    // ───────────────────────────── plumbing ─────────────────────────────

    private WebElement first(By locator) {
        List<WebElement> found = driver.findElements(locator);
        return found.isEmpty() ? null : found.get(0);
    }

    /** Appium hands back the STRING "null" for an attribute a node does not carry. */
    private String attr(WebElement node, String name) {
        try {
            String v = node.getAttribute(name);
            return v == null || v.equals("null") ? "" : v;
        } catch (Exception gone) {
            return "<gone>";
        }
    }

    private String firstLine(String s) {
        if (s == null) return "";
        int nl = s.indexOf('\n');
        return nl < 0 ? s : s.substring(0, nl);
    }

    private void dump(String name) {
        try {
            Files.createDirectories(Paths.get("target", "ids"));
            try (PrintWriter out = new PrintWriter(
                    Paths.get("target", "ids", name + ".xml").toFile(), "UTF-8")) {
                out.print(driver.getPageSource());
            }
        } catch (Exception e) {
            say("could not write " + name);
        }
    }

    private void say(String line) { System.out.println("[Emg] " + line); }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) { say("already logged in"); return; }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        say("login: " + login.isLoginSuccessful());
    }
}

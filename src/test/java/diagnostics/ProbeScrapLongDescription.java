package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.util.List;

/**
 * A Scrap saved with a 250-character Description shows an EMPTY Description on the View popup.
 * Does the value fail to save, or does the View popup fail to show it?
 *
 * Reads the field at each stage: as typed on the Add form, on the Edit form after saving, and on
 * the View popup — so a lost value can be pinned to the save or to the one screen.
 *
 *   mvn -o test -Dtest=ProbeScrapLongDescription -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeScrapLongDescription {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private AndroidDriver driver;
    private ScrapCreatePage page;

    @Test
    public void whereDoesTheLongDescriptionGo() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Scraps");
            page = new ScrapCreatePage(driver);

            probe(10, 250);
            probe(50, 250);
        } finally {
            base.quitDriver();
        }
    }

    private void probe(int nameLength, int descLength) {
        String name = padTo("DescProbe" + (System.nanoTime() % 1000), nameLength);
        say("================ name " + nameLength + " / description " + descLength + " ================");
        page.closeSearch();
        page.clickAdd();
        page.enterName(name);
        say("after typing the name, Name holds " + page.nameValue().length());
        page.enterDescription(textOf(descLength));
        page.selectOption(ScrapCreatePage.SCRAP_TYPE, "Process");
        page.selectOption(ScrapCreatePage.MATRICS, "Length");
        say("on the ADD form, Description holds " + page.descriptionValue().length());
        dumpField("ADD");
        page.clickSubmit();
        say("saved: " + page.waitForCreateSaved());

        page.searchRecord(name);
        settle(name);

        page.openRecord(name);
        say("on the VIEW popup, Description holds " + page.descriptionValue().length());
        dumpField("VIEW");
        page.clickClose();
        page.isViewPopupClosed();

        page.swipeRowOpen(name);
        page.clickRowEdit();
        say("on the EDIT form, Description holds " + page.descriptionValue().length());
        dumpField("EDIT");
        page.clickClose();
        if (!driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"Yes, Exit\")")).isEmpty()) {
            page.clickYesExit();
        }
        page.closeSearch();
    }

    private void dumpField(String where) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"scrapForm_descriptionField\")"));
        if (found.isEmpty()) {
            say("  " + where + ": no description field on screen");
            return;
        }
        WebElement field = found.get(0);
        String text = String.valueOf(field.getAttribute("text"));
        String desc = String.valueOf(field.getAttribute("content-desc"));
        say("  " + where + ": class=" + field.getAttribute("class")
                + " enabled=" + field.getAttribute("enabled")
                + " text(" + lengthOf(text) + ") contentDesc(" + lengthOf(desc) + ")"
                + " bounds=" + field.getRect());
        say("  " + where + ": text starts \"" + snippet(text) + "\"");
    }

    private int lengthOf(String v) { return v == null || v.equals("null") ? 0 : v.length(); }

    private String snippet(String v) {
        if (v == null || v.equals("null")) return "";
        return v.length() <= 40 ? v : v.substring(0, 40) + "...";
    }

    private void settle(String name) {
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            if (page.rowDescriptionNamed(name) != null) return;
        }
    }

    private String padTo(String base, int length) {
        if (base.length() >= length) return base.substring(0, length);
        StringBuilder out = new StringBuilder(base);
        while (out.length() < length) out.append('x');
        return out.toString();
    }

    private String textOf(int length) {
        StringBuilder text = new StringBuilder(length);
        while (text.length() < length) {
            text.append(ALPHABET, 0, Math.min(ALPHABET.length(), length - text.length()));
        }
        return text.toString();
    }

    private void say(String line) { System.out.println("[Desc] " + line); }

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

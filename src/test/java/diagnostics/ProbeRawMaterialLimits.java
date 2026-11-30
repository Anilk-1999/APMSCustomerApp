package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.List;

/**
 * The facts a feature file cannot be written without, and that no screenshot shows:
 *
 *  1. how many characters Name and Description actually keep;
 *  2. whether a duplicate Raw Material name is refused or accepted — Product Setup Types allows
 *     duplicates by design, so this must be asked of each module rather than assumed;
 *  3. what the app does on a submit with a name but no UOM.
 *
 *   mvn -o test -Dtest=ProbeRawMaterialLimits -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRawMaterialLimits {

    private static final String LONG_TEXT =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
          + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    @Test
    public void capsAndDuplicates() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Raw Materials");

            String existing = firstRecordName(driver);
            System.out.println("[Lim] an existing record is named: \"" + existing + "\"");

            openAdd(driver);

            type(driver, "rawMaterialForm_nameField", LONG_TEXT);
            System.out.println("[Lim] Name kept " + read(driver, "rawMaterialForm_nameField").length()
                    + " of " + LONG_TEXT.length() + " characters");

            type(driver, "rawMaterialForm_descriptionField", LONG_TEXT);
            System.out.println("[Lim] Description kept "
                    + read(driver, "rawMaterialForm_descriptionField").length()
                    + " of " + LONG_TEXT.length() + " characters");

            // ---- submit with a name but no UOM ----
            clear(driver, "rawMaterialForm_nameField");
            clear(driver, "rawMaterialForm_descriptionField");
            type(driver, "rawMaterialForm_nameField", existing);
            tapDesc(driver, "Submit");
            System.out.println("[Lim] name but no UOM -> on screen: " + messages(driver));

            // ---- now pick a UOM and submit a DUPLICATE name ----
            tapDesc(driver, "UOM *");
            tapDesc(driver, "Kilo grams");
            System.out.println("[Lim] UOM button now reads: " + quote(uomLabel(driver)));
            tapDesc(driver, "Submit");
            System.out.println("[Lim] duplicate name submitted -> on screen: " + messages(driver));
            System.out.println("[Lim] form still open: "
                    + driver.getPageSource().contains("Add New Raw Material"));
            System.out.println("[Lim] list count line: " + countLine(driver));
        } finally {
            base.quitDriver();
        }
    }

    private String firstRecordName(AndroidDriver driver) {
        WebElement row = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"rawMaterialCard_item_.*\")"));
        String[] lines = row.getAttribute("content-desc").split("\n");
        String withUom = lines.length > 1 ? lines[1] : "";
        return withUom.contains(" (") ? withUom.substring(0, withUom.lastIndexOf(" (")) : withUom;
    }

    private void openAdd(AndroidDriver driver) {
        tapId(driver, "rawMaterialPage_addBtn");
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            if (driver.getPageSource().contains("Add New Raw Material")) {
                System.out.println("[Lim] Add form open");
                return;
            }
        }
        throw new IllegalStateException("The Add form never opened.");
    }

    private String uomLabel(AndroidDriver driver) {
        for (WebElement button : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"UOM\")"))) {
            return button.getAttribute("content-desc");
        }
        return "(no UOM control on screen)";
    }

    /** Every short message on screen, which is where a validation error shows up. */
    private String messages(AndroidDriver driver) {
        StringBuilder out = new StringBuilder();
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.isEmpty() || desc.length() > 60 || desc.startsWith("Appium") || desc.startsWith("Android System")) {
                continue;
            }
            out.append(" | ").append(desc.replace("\n", " / "));
        }
        return out.toString();
    }

    private String countLine(AndroidDriver driver) {
        for (String node : driver.getPageSource().split("<")) {
            String desc = between(node, "content-desc=\"", "\"");
            if (desc.contains("All Raw Materials In The Unit")) {
                return desc.replace("\n", " / ");
            }
        }
        return "(not on the list screen)";
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private String quote(String v) { return "\"" + v.replace("\n", " / ") + "\""; }

    private WebElement byId(AndroidDriver driver, String id) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"" + id + "\")"));
    }

    private void type(AndroidDriver driver, String id, String value) {
        WebElement field = byId(driver, id);
        new ActionHelper(driver).tapElementRealistic(field);
        field.sendKeys(value);
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private void clear(AndroidDriver driver, String id) {
        WebElement field = byId(driver, id);
        new ActionHelper(driver).tapElementRealistic(field);
        field.clear();
        new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
    }

    private String read(AndroidDriver driver, String id) {
        String text = byId(driver, id).getAttribute("text");
        return text == null || text.equals("null") ? "" : text;
    }

    private void tapId(AndroidDriver driver, String id) {
        new ActionHelper(driver).tapElementRealistic(byId(driver, id));
    }

    private void tapDesc(AndroidDriver driver, String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + desc + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("Nothing on screen reads \"" + desc + "\".");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[Lim] tapped " + quote(desc));
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Lim] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Lim] login: " + login.isLoginSuccessful());
    }
}

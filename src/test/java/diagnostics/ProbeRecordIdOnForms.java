package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.productsetuptypes.ProductSetupTypeCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.SwipeHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Does the Edit form — and the View popup — really show the record id?
 *
 * "Product Setup Type ID should be visible in Edit popup" failed in the full suite although the
 * same step passes when the Update feature runs on its own. The id is matched by
 * descriptionStartingWith("#STA"), and a LIST ROW's description starts with "#STA0029\n..." too,
 * so a pass may only ever have meant "a row is still in the tree behind the popup".
 *
 * This prints every #STA node on each screen with the node that holds it, so the id can be told
 * apart from the rows behind it.
 *
 *   mvn -o test -Dtest=ProbeRecordIdOnForms -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRecordIdOnForms {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whereDoesTheRecordIdLive() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Product Setup Types");

            ProductSetupTypeCreatePage page = new ProductSetupTypeCreatePage(driver);
            report(driver, "01-plain-list");

            WebElement card = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"productSetupWidget_card_.*\")"));
            String name = secondLine(card.getAttribute("content-desc"));
            System.out.println("[Id] working on record: " + name);

            new SwipeHelper(driver).swipeRightToLeft(card);
            report(driver, "02-row-swiped-open");

            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"productSetupWidget_card__edit\")")).click();
            report(driver, "03-edit-popup");
            System.out.println("[Id] page object sees an id on Edit: " + page.isRecordIdVisible());

            page.clickClose();
            report(driver, "04-after-close");

            page.clickRecord(name);
            report(driver, "05-view-popup");
            System.out.println("[Id] page object sees an id on View: " + page.isRecordIdVisible());
            page.clickClose();
        } finally {
            base.quitDriver();
        }
    }

    /** Every #STA node on screen, with the class and id of the node that carries it. */
    private void report(AndroidDriver driver, String screen) throws Exception {
        String source = driver.getPageSource();
        Path file = OUT_DIR.resolve("recordid-" + screen + ".xml");
        Files.writeString(file, source);
        System.out.println("[Id] " + screen + ": the page source mentions STA "
                + (source.split("STA", -1).length - 1) + " time(s)");
        for (String node : source.split("<")) {
            if (node.contains("STA")) {
                System.out.println("[Id]     raw: " + node.trim());
            }
        }
        List<WebElement> withId = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"#STA\")"));
        System.out.println("[Id] " + screen + ": " + withId.size() + " node(s) starting #STA");
        for (WebElement node : withId) {
            System.out.println("[Id]     " + node.getAttribute("class")
                    + " id=" + node.getAttribute("resource-id")
                    + " bounds=" + node.getAttribute("bounds")
                    + " desc=" + node.getAttribute("content-desc").replace("\n", " | "));
        }
    }

    private String secondLine(String desc) {
        String[] lines = desc.split("\n");
        return lines.length > 1 ? lines[1] : desc;
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Id] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Id] login: " + login.isLoginSuccessful());
    }
}

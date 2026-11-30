package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.SwipeHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Does a Raw Material row hold anything behind a LONG PRESS?
 *
 * Tapping a row opens View and swiping reveals Edit and Delete, but Product Setup Types also
 * carries a long-press "Action Menus" sheet with a whole subscription flow behind it. If Raw
 * Materials has one, it is a flow the feature files do not cover at all.
 *
 *   mvn -o test -Dtest=ProbeRawMaterialLongPress -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeRawMaterialLongPress {

    @Test
    public void whatIsBehindALongPress() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Raw Materials");

            String before = driver.getPageSource();
            WebElement row = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"rawMaterialCard_item_.*\")"));
            System.out.println("[LP] long-pressing: " + row.getAttribute("content-desc").replace("\n", " | "));
            new SwipeHelper(driver).longPress(row);

            String after = driver.getPageSource();
            Path file = Paths.get("target", "ids", "rawmat-03-long-press.xml");
            Files.createDirectories(file.getParent());
            Files.writeString(file, after);
            System.out.println("[LP] wrote " + file.getFileName());

            if (after.equals(before)) {
                System.out.println("[LP] VERDICT: the screen did not change — a long press does nothing here");
                return;
            }
            System.out.println("[LP] the screen CHANGED. What is on it now:");
            for (String node : after.split("<")) {
                String desc = between(node, "content-desc=\"", "\"");
                String rid  = between(node, "resource-id=\"", "\"");
                if (desc.isEmpty() && rid.isEmpty()) {
                    continue;
                }
                if (before.contains("content-desc=\"" + desc + "\"") && !desc.isEmpty() && !rid.isEmpty()) {
                    continue;
                }
                System.out.println("[LP]     id=" + rid.replaceAll(".*/", "")
                        + " desc=\"" + desc.replace("\n", " | ") + "\""
                        + " bounds=" + between(node, "bounds=\"", "\""));
            }
        } finally {
            base.quitDriver();
        }
    }

    private String between(String s, String open, String close) {
        int a = s.indexOf(open);
        if (a < 0) return "";
        int b = s.indexOf(close, a + open.length());
        return b < 0 ? "" : s.substring(a + open.length(), b);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[LP] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[LP] login: " + login.isLoginSuccessful());
    }
}

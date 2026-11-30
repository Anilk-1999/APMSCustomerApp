package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operators.OperatorCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.util.List;

/**
 * Why the Operator DOB picker never reaches its target year.
 *
 * Operator asks for "May 1990" — 36 years back — while the User flows ask for a date generated
 * from today. The shared picker code scrolls the year list a fixed number of steps, so the
 * question this answers is how many YEARS one scroll step actually moves, and whether the list
 * can be driven that far at all.
 *
 * It reports, it does not assert: the point is to measure before changing the picker.
 *
 *   mvn -o test -Dtest=ProbeOperatorDatePicker -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeOperatorDatePicker {

    @Test
    public void howFarDoesTheYearListScroll() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operators");

            OperatorCreatePage page = new OperatorCreatePage(driver);
            page.clickAddButton();
            System.out.println("[DP] Add New Operator open: " + page.isAddNewOperatorScreenDisplayed());

            page.clickDOBField();
            System.out.println("[DP] picker open: " + page.isDatePickerVisible());
            System.out.println("[DP] header now: " + header(driver));

            // Open the year list.
            List<WebElement> head = driver.findElements(AppiumBy.xpath(
                    "//android.widget.Button[starts-with(@content-desc,'Select year')]"));
            if (head.isEmpty()) {
                System.out.println("[DP] NO picker header — nothing more can be measured");
                return;
            }
            new ActionHelper(driver).tapElementRealistic(head.get(0));
            System.out.println("[DP] year list opened");

            System.out.println("[DP] years visible BEFORE any scroll: " + yearsOnScreen(driver));

            for (int step = 1; step <= 20; step++) {
                List<String> before = yearsOnScreen(driver);
                page.scrollYearListOneStep();
                List<String> after = yearsOnScreen(driver);
                System.out.println("[DP] step " + step + ": " + first(before) + ".." + last(before)
                        + "  ->  " + first(after) + ".." + last(after)
                        + "   (1990 present: " + after.contains("1990") + ")");
                if (after.equals(before)) {
                    System.out.println("[DP] list stopped moving at step " + step);
                    break;
                }
                if (after.contains("1990")) {
                    System.out.println("[DP] REACHED 1990 after " + step + " step(s)");
                    break;
                }
            }
        } finally {
            base.quitDriver();
        }
    }

    private String header(AndroidDriver driver) {
        List<WebElement> h = driver.findElements(AppiumBy.xpath(
                "//android.widget.Button[starts-with(@content-desc,'Select year')]"));
        return h.isEmpty() ? "<none>" : String.valueOf(h.get(0).getAttribute("content-desc"))
                .replace('\n', '/');
    }

    private List<String> yearsOnScreen(AndroidDriver driver) {
        List<String> years = new java.util.ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.Button\")"))) {
            String d = String.valueOf(e.getAttribute("content-desc")).trim();
            if (d.matches("(19|20)\\d{2}")) years.add(d);
        }
        return years;
    }

    private String first(List<String> l) { return l.isEmpty() ? "-" : l.get(0); }
    private String last(List<String> l)  { return l.isEmpty() ? "-" : l.get(l.size() - 1); }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[DP] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[DP] login: " + login.isLoginSuccessful());
    }
}

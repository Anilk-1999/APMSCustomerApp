package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operators.OperatorCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Can the DOB picker's year list be scrolled at all, and how far back does it go?
 *
 * Measured already: the picker opens at October 2008 and offers 1993..2008, and the generic
 * scrollDownStep moves it by nothing. Either the gesture is landing outside the year grid, or the
 * app simply does not offer a year before 1993. Those two have very different consequences — one
 * is our bug, the other means the Operator test data asks for an impossible date — so this
 * measures which it is by dragging INSIDE the grid's own bounds.
 *
 *   mvn -o test -Dtest=ProbeYearListScrollable -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeYearListScrollable {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void canTheYearListScroll() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operators");

            OperatorCreatePage page = new OperatorCreatePage(driver);
            page.clickAddButton();
            page.clickDOBField();

            List<WebElement> head = driver.findElements(AppiumBy.xpath(
                    "//android.widget.Button[starts-with(@content-desc,'Select year')]"));
            new ActionHelper(driver).tapElementRealistic(head.get(0));

            Files.writeString(OUT_DIR.resolve("operators-year-list.xml"), driver.getPageSource());
            System.out.println("[YL] wrote operators-year-list.xml");

            System.out.println("[YL] scrollable nodes on screen:");
            for (WebElement e : driver.findElements(
                    AppiumBy.xpath("//*[@scrollable='true']"))) {
                System.out.println("[YL]     class=" + e.getAttribute("class")
                        + " bounds=" + e.getRect()
                        + " id=" + e.getAttribute("resource-id"));
            }

            List<String> years = years(driver);
            System.out.println("[YL] years in the tree: " + years.size() + " -> " + years);
            if (years.isEmpty()) return;

            // Drag INSIDE the year grid itself, from the bottom-most year up to the top-most.
            Rectangle top = yearRect(driver, years.get(0));
            Rectangle bottom = yearRect(driver, years.get(years.size() - 1));
            if (top == null || bottom == null) {
                System.out.println("[YL] could not locate the grid's own bounds");
                return;
            }
            int x = top.getX() + top.getWidth() / 2;
            System.out.println("[YL] dragging inside the grid from y=" + bottom.getY()
                    + " to y=" + top.getY());

            for (int step = 1; step <= 10; step++) {
                List<String> before = years(driver);
                new ActionHelper(driver).dragFromTo(x, bottom.getY(), x, top.getY());
                List<String> after = years(driver);
                System.out.println("[YL] drag " + step + ": " + edge(before) + " -> " + edge(after));
                if (after.equals(before)) {
                    System.out.println("[YL] the grid did NOT move — this list does not scroll,"
                            + " so " + edge(after) + " is everything the app offers");
                    break;
                }
                if (after.contains("1990")) {
                    System.out.println("[YL] 1990 reached after " + step + " drag(s)");
                    break;
                }
            }
        } finally {
            base.quitDriver();
        }
    }

    private List<String> years(AndroidDriver driver) {
        List<String> out = new java.util.ArrayList<>();
        for (WebElement e : driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.Button\")"))) {
            String d = String.valueOf(e.getAttribute("content-desc")).trim();
            if (d.matches("(19|20)\\d{2}")) out.add(d);
        }
        return out;
    }

    private Rectangle yearRect(AndroidDriver driver, String year) {
        List<WebElement> e = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.Button\").description(\"" + year + "\")"));
        return e.isEmpty() ? null : e.get(0).getRect();
    }

    private String edge(List<String> l) {
        return l.isEmpty() ? "<none>" : l.get(0) + ".." + l.get(l.size() - 1);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[YL] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[YL] login: " + login.isLoginSuccessful());
    }
}

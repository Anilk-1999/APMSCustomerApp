package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — read-only. (1) How the machine view scrolls to the Production Plan section while a shift runs: prints
 * where the section is after drags started at different points. (2) The rejection reason and scrap counts of 10*10
 * Products in Machine > Product & PPP. (3) The counts a new plan's Control Plan starts with for 10*10 Products and for
 * the first unsubscribed product. The plan form is left without Submit.
 *
 *   mvn test -Dtest=ProbePlanReasonsAndScroll -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePlanReasonsAndScroll {

    private static final Pattern NODE = Pattern.compile("<[^>]*content-desc=\"(Production Plan&#10;[^\"]*|Machine Health Vitals[^\"]*)\"[^>]*bounds=\"([^\"]*)\"");

    @Test
    public void reasonsAndScroll() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            InsightsNavigationPage nav = new InsightsNavigationPage(driver);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            ProductionPlanCreatePage form = new ProductionPlanCreatePage(driver);
            ProductionPlanControlPlanPage plan = new ProductionPlanControlPlanPage(driver);
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);

            where(driver, "machine view opened");
            int[][] drags = {{12, 1360, 320}, {12, 1360, 320}, {360, 1100, 500}, {12, 1100, 400}, {12, 1100, 400}};
            for (int[] d : drags) {
                driver.executeScript("mobile: dragGesture", Map.of("startX", d[0], "startY", d[1], "endX", d[0], "endY", d[2], "speed", 1200));
                where(driver, "after drag x=" + d[0] + " " + d[1] + "->" + d[2]);
            }
            try {
                view.scrollToSection();
                System.out.println("[PR] scrollToSection reached the section");
            } catch (IllegalStateException e) {
                System.out.println("[PR] scrollToSection failed: " + e.getMessage().substring(0, Math.min(150, e.getMessage().length())));
            }

            plan.openProductPppControlPlan("10*10 Products");
            for (String check : new String[] {"Rejection Entry", "Scrap Entry"}) {
                plan.expand(check);
                java.nio.file.Path out = java.nio.file.Path.of("target", "ids", "production-plan", "ppp-" + check.replace(' ', '-') + "-expanded.xml");
                String source = driver.getPageSource();
                java.nio.file.Files.writeString(out, source);
                Matcher m = Pattern.compile("content-desc=\"([^\"]*(Reason|Scrap|#RJ|#SC)[^\"]*)\"").matcher(source);
                while (m.find()) System.out.println("[PR] PPP 10*10 " + check + ": " + m.group(1).replace("&#10;", "/"));
            }
            plan.leaveToDashboard();

            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.ensureBelowLimit();
            view.clickSectionAdd();
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            String unsubscribed = form.tickFirstProductOf("Unsubscribed");
            form.submitProductSheet();
            for (String product : new String[] {"10*10 Products", unsubscribed}) {
                plan.open(product);
                for (String check : new String[] {"Rejection Entry", "Scrap Entry"}) {
                    plan.expand(check);
                    System.out.println("[PR] new plan " + product + " " + check + " count " + plan.reasonsCount(check));
                }
                plan.clickBack();
                plan.confirmLeaveIfAsked();
            }
        } finally {
            base.quitDriver();
        }
    }

    private static void where(AndroidDriver driver, String moment) {
        Matcher m = NODE.matcher(driver.getPageSource());
        StringBuilder found = new StringBuilder();
        while (m.find()) found.append(" | ").append(m.group(1).replace("&#10;", "/"), 0, Math.min(40, m.group(1).length())).append(' ').append(m.group(2));
        System.out.println("[PR] " + moment + ":" + (found.length() == 0 ? " no Production Plan / Health Vitals node" : found));
    }
}

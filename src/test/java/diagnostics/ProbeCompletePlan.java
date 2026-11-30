package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanLedger;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;
import utilities.ScreenSnapshot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Diagnostic for the HMI journey's job sheet completion (user, 2026-11-17): what the customer app shows after the
 * "Completed" swipe action of an On Hold plan, and how the Completed list and its card read. Works only on a plan the
 * automation created (it must be in target/production-plan-ledger.txt). Without -Dconfirm=true it stops at what the
 * Completed action opens; with it, it confirms, then reads the Completed list and opens the plan's card there.
 *
 *   mvn -o surefire:test -Dtest=ProbeCompletePlan -Dplan=#JS26A0289 -Dudid=emulator-5554 -DdevicePin=1234 [-Dconfirm=true]
 */
public class ProbeCompletePlan {

    private static final Path OUT = Paths.get("target", "probe-complete-plan");

    @Test
    public void complete() throws Exception {
        String plan = System.getProperty("plan", "");
        boolean confirm = Boolean.parseBoolean(System.getProperty("confirm", "false"));
        if (!ProductionPlanLedger.contains(plan)) {
            throw new IllegalStateException(plan + " is not in the automation ledger: this probe completes only plans the automation created");
        }
        Files.createDirectories(OUT);
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            By loggedIn = Locators.descriptionStartingWith("Talk & Go");
            ElementUtils wait = new ElementUtils(driver);
            if (!wait.waitUntilTrue("app ready", 30, () -> login.isLoginScreenVisible() || !driver.findElements(loggedIn).isEmpty())) {
                throw new IllegalStateException("Neither Login nor a logged-in screen appeared");
            }
            if (driver.findElements(loggedIn).isEmpty()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            System.out.println("[CP] status of " + plan + ": " + view.planStatus(plan.replaceFirst("^#", "")));
            view.clickCell("On Hold");
            view.swipeCard(plan);
            dump(driver, "1-swiped");
            WebElement completed = driver.findElement(Locators.idMatching("m2PlanWidget_completedBtn_\\d+"));
            completed.click();
            wait.waitForPresence(Locators.id("completedJob_confirmProceedBtn"), 10);
            // the popup's content loads after its title and button: wait until its node count stops changing
            int[] last = {-1};
            wait.waitUntilTrue("the Complete Record content loaded", 20, () -> {
                int now = ScreenSnapshot.read(driver).size();
                boolean same = now == last[0];
                last[0] = now;
                return same;
            });
            dump(driver, "2-after-completed-tap");
            if (!confirm) return;
            if (!wait.waitForPresence(Locators.id("completedJob_reasonField"), 20)) throw new IllegalStateException("Complete Record: no reason field after 20 s");
            dump(driver, "2b-loaded");
            WebElement reason = driver.findElement(Locators.id("completedJob_reasonField"));
            reason.click();
            reason.sendKeys("Completed by automation probe");
            new utilities.KeyboardUtils(driver).dismissKeyboardWithoutBack();
            dump(driver, "2c-reason-typed");
            WebElement yes = driver.findElement(Locators.id("completedJob_confirmProceedBtn"));
            System.out.println("[CP] confirming with \"" + yes.getAttribute("content-desc") + "\"");
            yes.click();
            dump(driver, "3-after-confirm");
            wait.waitUntilTrue("the confirm popup gone", 15, () -> driver.findElements(Locators.id("completedJob_confirmProceedBtn")).isEmpty());
            dump(driver, "4-settled");
            view.clickListBack();
            System.out.println("[CP] status of " + plan + " after completing: \"" + view.planStatus(plan.replaceFirst("^#", "")) + "\"");
            view.clickCell("Completed");
            wait.waitForPresence(Locators.descriptionMatching("(?s)(#JS.*|End Of List)"), 20);
            dump(driver, "5-completed-list");
            for (WebElement e : driver.findElements(Locators.descriptionStartingWith(plan + "\n"))) {
                System.out.println("[CP] completed card: " + e.getAttribute("content-desc").replace('\n', '|'));
                e.click();
                wait.waitUntilTrue("the card opens", 10, () -> driver.findElements(Locators.descriptionStartingWith(plan + "\n")).isEmpty()
                        || !driver.findElements(Locators.description("View Production Plan")).isEmpty());
                dump(driver, "6-completed-card-opened");
                break;
            }
        } finally {
            base.quitDriver();
        }
    }

    private static void dump(AndroidDriver driver, String name) throws Exception {
        StringBuilder text = new StringBuilder();
        for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
            if (n.desc().isBlank() && n.text().isBlank() && n.id().isBlank()) continue;
            text.append(n.id()).append(" | ").append(n.desc().replace('\n', '/')).append(" | ").append(n.text()).append(" | ").append(n.box()).append('\n');
        }
        Files.writeString(OUT.resolve(name + ".txt"), text);
        Files.write(OUT.resolve(name + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        System.out.println("[CP] " + name + ":\n" + text);
    }
}

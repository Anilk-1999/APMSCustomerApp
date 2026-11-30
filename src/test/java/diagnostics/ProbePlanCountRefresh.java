package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanLedger;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import testBase.BaseClass;

import java.time.LocalDateTime;

/**
 * Diagnostic — does the machine view's New count follow a saved production plan without a refresh? Notes the count on
 * a freshly opened machine view, saves one plan (automation instruction, recorded in the ledger), then reads the count
 * every 10 s for 2 minutes, then after leaving and reopening the machine view.
 *
 *   mvn test -Dtest=ProbePlanCountRefresh -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePlanCountRefresh {

    @Test
    public void newCountAfterSave() throws Exception {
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
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.roomForNewPlan();
            nav.clickMachineViewBack();
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.scrollToSection();
            int before = view.cellCount("New");
            System.out.println("[PC] fresh machine view: New = " + before);

            view.clickSectionAdd();
            LocalDateTime start = LocalDateTime.now().plusDays(3).withHour(7).withMinute(0);
            form.pickDateTime("Schedule Start Date *", start);
            form.pickDateTime("Schedule End Date *", start.plusHours(1));
            String instruction = ProductionPlanTestData.newInstruction();
            form.typeField("Instruction", instruction);
            form.openProductSheet();
            form.tickProduct("10*10 Products");
            form.submitProductSheet();
            form.submit();
            System.out.println("[PC] after Submit: form closed = " + form.isFormClosed(10) + ", messages = " + form.lastMessages());

            long savedAt = System.currentTimeMillis();
            view.scrollToSection();
            for (int i = 0; i <= 12; i++) {
                System.out.println("[PC] +" + (System.currentTimeMillis() - savedAt) / 1000 + " s: New = " + view.cellCount("New"));
                long next = savedAt + (i + 1) * 10_000L;
                while (System.currentTimeMillis() < next) view.cellCount("New");
            }
            view.clickCell("New");
            java.util.List<ProductionPlanViewPage.Card> cards = view.cards();
            long newCards = cards.stream().filter(c -> c.status().equals("New")).count();
            System.out.println("[PC] New list: " + newCards + " New cards, header " + view.listHeaderCount());
            for (ProductionPlanViewPage.Card c : cards) {
                if (c.status().equals("New") && c.schedule().equals(ProductionPlanTestData.cardValue(start))) {
                    ProductionPlanLedger.record(c.number(), instruction);
                    System.out.println("[PC] recorded " + c.number());
                }
            }
            view.clickListBack();
            view.scrollToSection();
            System.out.println("[PC] after the list and back: New = " + view.cellCount("New"));
            nav.clickMachineViewBack();
            nav.openMachineCard(ProductionPlanTestData.MACHINE);
            view.scrollToSection();
            System.out.println("[PC] machine view reopened: New = " + view.cellCount("New"));
        } finally {
            base.quitDriver();
        }
    }
}

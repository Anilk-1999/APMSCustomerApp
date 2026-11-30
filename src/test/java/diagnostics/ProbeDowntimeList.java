package diagnostics;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.Test;

import io.appium.java_client.android.AndroidDriver;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.DowntimeSessions.Session;
import pageObject.insights.machines.DowntimeSummaryPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;

/**
 * Diagnostic - read-only: the automation machine's Downtime Summary as DowntimeSummaryPage reads it - the status tiles
 * (selected or not), the legend, every session card from the top of the list to its bottom, and the sheet of the
 * newest one. Nothing is changed in the app. Needs a customer app that is logged in.
 *
 *   mvn test -o -Dtest=ProbeDowntimeList -Dudid=emulator-5554 [-Dday=yesterday] [-DdowntimeTrace=true]
 */
public class ProbeDowntimeList {

    @Test
    public void readTheList() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            driver.activateApp(BaseClass.APP_PACKAGE);
            new utilities.AuthGate(driver).clearIfShowing(60);
            pageObject.configurations.login.LoginPage login = new pageObject.configurations.login.LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToRunEnvironmentIfNeeded();
                login.enterEmail(hooks.AppHooks.LOGIN_EMAIL);
                login.enterPassword("1234");
                login.clickLogin();
            }
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            DowntimeSummaryPage page = new DowntimeSummaryPage(driver);
            page.openFromMachineView();
            if ("yesterday".equals(System.getProperty("day"))) page.pickDate(java.time.LocalDate.now().minusDays(1));
            System.out.println("[DT] range " + page.range() + ", shifts " + page.shiftChips() + ", chart " + page.hasHourChart());
            System.out.println("[DT] tiles on opening: " + page.tiles().values());
            for (String status : List.of("Running", "Stopped")) {
                if (page.tiles().containsKey(status) && page.tiles().get(status).selected()) page.toggle(status);
            }
            System.out.println("[DT] tiles after unselecting: " + page.tiles().values());
            List<Session> all = page.allSessions();
            System.out.println("[DT] legend: " + page.legendIcons().keySet());
            Map<String, Integer> byStatus = new TreeMap<>();
            for (Session s : all) byStatus.merge(s.status(), 1, Integer::sum);
            System.out.println("[DT] " + all.size() + " sessions " + byStatus);
            for (Session s : all.subList(Math.max(0, all.size() - 12), all.size())) {
                System.out.println("[DT]   " + s.label() + " | " + s.product() + " | " + s.reasonLabel() + ": " + s.reason() + " | icons " + s.icons());
            }
            if (!all.isEmpty()) {
                Session newest = all.get(all.size() - 1);
                page.openDetails(newest);
                System.out.println("[DT] sheet of " + newest.label() + ": " + page.details());
                page.closeDetails();
            }
        } finally {
            base.quitDriver();
        }
    }
}

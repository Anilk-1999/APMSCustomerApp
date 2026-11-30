package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.scraps.ScrapCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.SearchUtils;

import java.util.ArrayList;
import java.util.List;

/**
 *   mvn -o test -Dtest=ProbeScrapTypeSwitch -Dudid=emulator-5554 -DdevicePin=1234 [-Drepeats=5]
 *
 * Does switching Scrap Type Process -> Damage -> Rejected before Submit save Rejected? Creates new Scraps named
 * Scrap_ProbeSw… only, and reads each saved row's type. Two controls pick Rejected once.
 */
public class ProbeScrapTypeSwitch {

    private static final int REPEATS = Integer.getInteger("repeats", 5);

    @Test
    public void probeScrapTypeSwitch() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        List<String> results = new ArrayList<>();
        try {
            start(driver);
            ScrapCreatePage page = new ScrapCreatePage(driver);
            long run = System.currentTimeMillis() % 10000;
            for (int i = 1; i <= REPEATS + 2; i++) {
                boolean control = i > REPEATS;
                String name = "Scrap_ProbeSw" + run + "_" + i;
                List<String> sequence = control ? List.of("Rejected") : List.of("Process", "Damage", "Rejected");
                page.clickAdd();
                page.enterName(name);
                for (String type : sequence) page.selectOption(ScrapCreatePage.SCRAP_TYPE, type);
                String shownAtSubmit = page.dropdownSelection(ScrapCreatePage.SCRAP_TYPE);
                page.selectOption(ScrapCreatePage.MATRICS, "Length");
                String shownAfterMatrics = page.dropdownSelection(ScrapCreatePage.SCRAP_TYPE);
                page.clickSubmit();
                boolean saved = page.waitForCreateSaved();
                new SearchUtils(driver).searchRecord(name);
                WebElement row = page.requireRow(name, "read back");
                String savedType = page.typeOf(row.getAttribute("content-desc"));
                String line = String.format("%s %s: picked %s, form showed %s (after Matrics %s), saved=%s, row type %s%s",
                        control ? "CONTROL" : "SWITCH ", name, sequence, shownAtSubmit, shownAfterMatrics, saved, savedType,
                        "Rejected".equals(savedType) ? "" : "   <-- MISMATCH");
                System.out.println("[SW] " + line);
                results.add(line);
                new SearchUtils(driver).ensureSearchClosed();
            }
        } finally {
            System.out.println("[SW] ===== SUMMARY =====");
            results.forEach(r -> System.out.println("[SW] " + r));
            base.quitDriver();
        }
    }

    private void start(AndroidDriver driver) {
        new utilities.AuthGate(driver).clearIfShowing(60);
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (login.isLoginScreenVisible()) {
            login.switchToTestEnvIfNeeded();
            login.enterEmail("anilkumar.m@apms.ai");
            login.enterPassword("1234");
            login.clickLogin();
        }
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Scraps");
    }
}

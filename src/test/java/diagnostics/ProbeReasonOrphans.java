package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.reasons.ReasonCreatePage;
import pageObject.configurations.reasons.ReasonCreatePage.Dropdown;
import pageObject.configurations.reasons.ReasonCreatePage.ReasonRow;
import pageObject.configurations.reasons.ReasonLedger;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.Locators;
import utilities.SearchUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *   mvn test -Dtest=ProbeReasonOrphans -Dpool=<file> -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Finds Reasons a run created but never recorded in the Reason ledger. The pool file holds the Reason Names that were
 * free when that run started (comma separated), so a Reason now listed under one of them was created by the run. Each
 * such name not in the ledger is claimed, and the next suite run's Background sweep deletes it. Deletes nothing itself.
 */
public class ProbeReasonOrphans {

    @Test
    public void claimOrphans() throws Exception {
        List<String> pool = new ArrayList<>();
        for (String name : Files.readString(Paths.get(System.getProperty("pool")), StandardCharsets.UTF_8).split(",")) {
            if (!name.trim().isEmpty()) pool.add(name.trim());
        }
        System.out.println("[RO] pool at the run's start: " + pool.size() + " names");
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        ReasonCreatePage page = new ReasonCreatePage(driver);
        try {
            start(driver);
            page.clickAddButton();
            page.openDropdown(Dropdown.NAME);
            List<String> free = page.allMenuOptions();
            page.dismissMenu();
            page.clickCloseButton();
            System.out.println("[RO] free now: " + free.size());
            List<String> used = new ArrayList<>(pool);
            used.removeAll(free);
            System.out.println("[RO] used since: " + used);
            for (String name : used) {
                if (ReasonLedger.entries().containsValue(name)) {
                    System.out.println("[RO] '" + name + "' is in the ledger already");
                    continue;
                }
                page.searchFor(name);
                List<ReasonRow> rows = page.waitForRows(r -> r.stream().anyMatch(x -> x.name().equals(name)), 8);
                for (ReasonRow row : rows) {
                    if (row.name().equals(name)) System.out.println("[RO] listed: " + row);
                }
                if (rows.stream().anyMatch(x -> x.name().equals(name))) {
                    ReasonLedger.claim(name);
                    System.out.println("[RO] CLAIMED '" + name + "'");
                }
                page.closeSearch();
            }
        } finally {
            System.out.println("[RO] ledger: " + ReasonLedger.entries() + " claims: " + ReasonLedger.claims());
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
        if (driver.findElements(Locators.idMatching("reasonWidget_row_[0-9]+")).isEmpty()) {
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Reasons");
        }
        new SearchUtils(driver).ensureSearchClosed();
    }
}

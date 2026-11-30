package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.reasons.ReasonCreatePage;
import pageObject.configurations.reasons.ReasonCreatePage.Dropdown;
import pageObject.configurations.reasons.ReasonLedger;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.Locators;
import utilities.SearchUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeReasonCreateBanner -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Creates ONE Reason (recorded in the Reason ledger), prints every label that appears in the 8 s after Submit, then
 * deletes that Reason again. Also waits for the ledger's Delete Pending Reasons to be processed and forgets them.
 */
public class ProbeReasonCreateBanner {

    private static final By ROWS = Locators.idMatching("reasonWidget_row_[0-9]+");

    private AndroidDriver driver;

    @Test
    public void probeCreateBanner() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        ReasonCreatePage page = new ReasonCreatePage(driver);
        try {
            start();
            page.clickAddButton();
            page.openDropdown(Dropdown.NAME);
            String name = page.firstPlainFreeName();
            page.chooseOption(Dropdown.NAME, name);
            page.setReasonTypes(java.util.List.of("Downtime"));
            page.chooseOption(Dropdown.GROUP, "Mechanical");
            System.out.println("[RB] submitting '" + name + "'");
            page.clickSubmitButton();
            watch("after Submit", 8);
            page.searchFor(name);
            String id = page.waitForRows(r -> r.stream().anyMatch(x -> name.equals(x.name())), 15).stream()
                    .filter(x -> name.equals(x.name())).map(ReasonCreatePage.ReasonRow::id).findFirst().orElse(null);
            System.out.println("[RB] CREATED " + id + " '" + name + "'");
            if (id == null) return;
            ReasonLedger.record(id, name);
            page.closeSearch();
            System.out.println("[RB] deleted: " + page.deleteOwnReason(id, name));
            for (java.util.Map.Entry<String, String> entry : ReasonLedger.entries().entrySet()) {
                boolean gone = page.waitForDeletionProcessed(entry.getValue(), entry.getKey(), 300);
                System.out.println("[RB] " + entry.getKey() + " '" + entry.getValue() + "' processed: " + gone);
                if (gone) ReasonLedger.forget(entry.getKey());
            }
            page.closeSearch();
        } finally {
            System.out.println("[RB] ledger now: " + ReasonLedger.entries().size() + " entries");
            base.quitDriver();
        }
    }

    private void watch(String tag, int secs) {
        System.out.println("[RB] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RB]    +" + (secs * 1000L - (end - System.currentTimeMillis())) + "ms \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) {
                    // rebuilt between the find and the read
                }
            }
        }
    }

    private void start() {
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
        if (driver.findElements(ROWS).isEmpty()) {
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Reasons");
            long end = System.currentTimeMillis() + 20_000;
            List<WebElement> rows = driver.findElements(ROWS);
            while (rows.isEmpty() && System.currentTimeMillis() < end) rows = driver.findElements(ROWS);
        }
        new SearchUtils(driver).ensureSearchClosed();
    }
}

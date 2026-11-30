package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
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
 *   mvn test -Dtest=ProbeReasonTimedDelete -Dudid=emulator-5554 -DdevicePin=1234
 *
 * Creates ONE Reason with Timeout on and a one-minute Stop Trigger (recorded in the Reason ledger), deletes it through
 * both dialogs, and prints every label that appears in the 8 s after Review Deletion's Delete.
 */
public class ProbeReasonTimedDelete {

    private AndroidDriver driver;

    @Test
    public void probeTimedDelete() throws Exception {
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
            page.setTimeout(true);
            page.openDuration();
            page.setDuration("00:01:00");
            page.saveDuration();
            ReasonLedger.claim(name);
            page.clickSubmitButton();
            if (!page.waitForCreateSuccess(30)) throw new IllegalStateException("not created");
            page.searchFor(name);
            String id = page.waitForRows(r -> r.stream().anyMatch(x -> name.equals(x.name())), 15).stream()
                    .filter(x -> name.equals(x.name())).map(ReasonCreatePage.ReasonRow::id).findFirst().orElseThrow();
            ReasonLedger.record(id, name);
            System.out.println("[RT] CREATED " + id + " '" + name + "' with a 1m Stop Trigger");
            page.swipeRecord(name, id);
            page.clickRowDelete();
            page.confirmDelete();
            System.out.println("[RT] review note: " + page.reviewDeletionNote().replace("\n", " / "));
            page.confirmReviewDeletion();
            watch("after Review Deletion's Delete", 8);
            ReasonLedger.deleteQueued(id, name);
            page.closeSearch();
        } finally {
            base.quitDriver();
        }
    }

    private void watch(String tag, int secs) {
        System.out.println("[RT] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*")) continue;
                    if (seen.add(d)) System.out.println("[RT]    +" + (secs * 1000L - (end - System.currentTimeMillis())) + "ms \"" + d.replace("\n", " / ") + "\"");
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
        List<WebElement> rows = driver.findElements(Locators.idMatching("reasonWidget_row_[0-9]+"));
        if (rows.isEmpty()) {
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Reasons");
        }
        new SearchUtils(driver).ensureSearchClosed();
    }
}

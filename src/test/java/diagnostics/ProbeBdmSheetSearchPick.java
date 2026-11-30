package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;
import utilities.ScreenSnapshot;

import java.util.Map;

/**
 * Diagnostic - does an item ticked in a SEARCHED BDM sheet reach the form? Rerun 5b of 2026-11-07: "act grp 123" was not
 * on the Select Activity Group sheet's first screen, so tickInSheet searched for it, ticked it and submitted - and the
 * form never listed it (rerun 4, which scrolled to it instead, did); a NEW activity found by the same search but already
 * auto-selected did reach the form. Control first: tick the first checkbox of the first screen (no search), submit,
 * is it listed? Then: search, tick, submit - is the group listed, and is the control still there? Prints the sheet's
 * checkboxes at each stage and every form node mentioning a group. Leaves with "Yes, Exit": nothing is saved.
 *
 *   mvn test -Dtest=ProbeBdmSheetSearchPick -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmSheetSearchPick {

    private static final String GROUP = "act grp 123";
    private static final By CHECKBOXES = By.className("android.widget.CheckBox");

    @Test
    public void doesASearchedTickReachTheForm() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            BdmCreatePage page = new BdmCreatePage(driver);
            ElementUtils wait = new ElementUtils(driver);
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) {
                login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton();
            }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
                login.isLoginSuccessful();
            }
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
            page.clickInsightsTile("Maintenance");
            page.isTrackerDisplayed();
            page.clickTrackerAdd();
            page.chooseRequestForm("Breakdown (BDM)");
            page.isBdmFormDisplayed();

            // Control: a tick on the sheet's first screen, no search.
            page.openActivityGroupsSheet();
            boxes(driver, "control, first screen");
            WebElement first = wait.waitForFirst(CHECKBOXES, 5);
            String control = first == null ? "" : String.valueOf(first.getAttribute("content-desc")).trim();
            if (first != null && !"true".equals(first.getAttribute("checked"))) {
                driver.executeScript("mobile: clickGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) first).getId()));
            }
            boxes(driver, "control, after the tick");
            page.submitSheet();
            System.out.println("[SSP] control: form lists '" + control + "': " + page.isListedOnForm(control));

            // Experiment: search, tick, submit.
            page.openActivityGroupsSheet();
            boxes(driver, "first screen");
            page.searchSheet(GROUP);
            boxes(driver, "after the search");
            WebElement box = wait.waitForFirst(Locators.classWithDescription("android.widget.CheckBox", GROUP), 5);
            System.out.println("[SSP] item found after the search: " + (box != null) + (box == null ? "" : " checked=" + box.getAttribute("checked")));
            if (box != null && !"true".equals(box.getAttribute("checked"))) {
                driver.executeScript("mobile: clickGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) box).getId()));
                wait.waitUntilTrue("ticked", 5, () -> "true".equals(wait.waitForFirst(Locators.classWithDescription("android.widget.CheckBox", GROUP), 2).getAttribute("checked")));
            }
            boxes(driver, "after the tick");
            for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
                if (n.desc().startsWith("Select Activity Group")) System.out.println("[SSP] sheet title: '" + n.desc().replace('\n', '/') + "'");
            }
            page.submitSheet();
            System.out.println("[SSP] sheet closed: " + !wait.isPresent(Locators.id("addFormsNActivities_submitBtn")));
            System.out.println("[SSP] form lists '" + GROUP + "': " + page.isListedOnForm(GROUP));
            System.out.println("[SSP] form still lists the control '" + control + "': " + page.isListedOnForm(control));
            for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
                if (n.pkg().startsWith("com.apms") && (n.desc().toLowerCase().contains("grp") || n.desc().toLowerCase().contains("group") || n.id().contains("ActivityGroup"))) {
                    System.out.println("[SSP] form: " + n.cls() + " id=" + n.id() + " desc='" + n.desc().replace('\n', '/') + "' top=" + n.top());
                }
            }

            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            System.out.println("[SSP] tracker after leaving: " + page.isTrackerDisplayed());
        } finally {
            base.quitDriver();
        }
    }

    private static void boxes(AndroidDriver driver, String stage) {
        StringBuilder line = new StringBuilder();
        for (WebElement b : driver.findElements(CHECKBOXES)) {
            line.append(" | ").append(String.valueOf(b.getAttribute("content-desc")).replace('\n', '/'))
                    .append("=").append(b.getAttribute("checked"));
        }
        System.out.println("[SSP] " + stage + ":" + line);
    }
}

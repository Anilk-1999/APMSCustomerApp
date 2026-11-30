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
 * Diagnostic - how is an added image removed on qa.61? Rerun 5b of 2026-11-07: a tap on the form's image thumbnail now
 * opens a full-screen "Preview" (multiImageView_saveBtn / _shareBtn, "1/1") instead of the options with Delete
 * (imagePickerOptions_deleteBtn, which qa.61 still ships). Adds one photo, prints every node of the image row, then
 * tries a long press on the thumbnail and prints what opened. Leaves with "Yes, Exit": nothing is saved.
 *
 *   mvn test -Dtest=ProbeBdmImageRemove -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmImageRemove {

    private static final By THUMB = Locators.idMatching("newRequestForm_scheduleImage_.+");
    private static final By DELETE = Locators.id("imagePickerOptions_deleteBtn");
    private static final By COUNTER = Locators.descriptionContaining("Uploaded)");

    @Test
    public void howIsAnImageRemoved() throws Exception {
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

            page.addPhotoFromGallery(1);
            WebElement counter = wait.waitForFirst(COUNTER, 5);
            System.out.println("[IMG] counter: " + (counter == null ? "none" : counter.getAttribute("content-desc")));
            dump(driver, "image row");

            WebElement thumb = wait.waitForFirst(THUMB, 5);
            System.out.println("[IMG] thumbnail found: " + (thumb != null));
            if (thumb != null) {
                driver.executeScript("mobile: longClickGesture", Map.of("elementId", ((org.openqa.selenium.remote.RemoteWebElement) thumb).getId(), "duration", 1200));
                wait.waitUntilTrue("something opened", 4, () -> wait.isPresent(DELETE) || wait.isPresent(Locators.description("Preview")));
                System.out.println("[IMG] after a long press: delete=" + wait.isPresent(DELETE) + " preview=" + wait.isPresent(Locators.description("Preview")));
                dump(driver, "after long press");
                if (wait.isPresent(Locators.description("Preview"))) {
                    driver.findElement(Locators.id("common_backButton")).click();
                    wait.waitForPresence(COUNTER, 5);
                }
                if (wait.isPresent(DELETE)) {
                    driver.findElement(DELETE).click();
                    wait.waitForPresence(Locators.id("imagePickerOptions_deleteConfirmRemoveBtn"), 5);
                    driver.findElement(Locators.id("imagePickerOptions_deleteConfirmRemoveBtn")).click();
                    wait.waitUntilTrue("thumbnail gone", 6, () -> !wait.isPresent(THUMB));
                    counter = wait.waitForFirst(COUNTER, 5);
                    System.out.println("[IMG] counter after Delete + Remove: " + (counter == null ? "none" : counter.getAttribute("content-desc")));
                }
            }

            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            System.out.println("[IMG] tracker after leaving: " + page.isTrackerDisplayed());
        } finally {
            base.quitDriver();
        }
    }

    private static void dump(AndroidDriver driver, String stage) {
        for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
            boolean imageNode = n.id().toLowerCase().contains("image") || n.desc().contains("Uploaded") || n.desc().contains("Image");
            boolean overlay = n.pkg().startsWith("com.apms") && n.clickable() && !n.id().startsWith("newRequestForm_schedule");
            if (imageNode || (stage.startsWith("after") && overlay)) {
                System.out.println("[IMG] " + stage + ": " + n.cls() + " id=" + n.id() + " desc='" + n.desc().replace('\n', '/') + "' click="
                        + n.clickable() + " box=" + n.left() + "," + n.top() + "-" + n.right() + "," + n.bottom());
            }
        }
    }
}

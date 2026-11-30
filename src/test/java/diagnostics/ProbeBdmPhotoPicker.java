package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.maintenance.BdmCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;
import utilities.ScreenSnapshot;

import java.util.List;
import java.util.Map;

/**
 * Diagnostic - how does the qa.61 "Choose from Gallery" picker behave? Rerun 4 of 2026-11-07: a photo tap opened the
 * Android 15 photo picker's preview ("Navigate up | More options") instead of returning to the form. Walks the picker
 * by hand with plain click gestures and prints every picker node after each stage. First finding (06:07): a tap selects,
 * the picker's Add reads "Add (1)", and Add opens the app's own image editor (Crop | Brush | Text | Link | Flip | Rotate)
 * - so it also dumps the editor (every app node, page source to %TEMP%\bdm-image-editor.xml), taps the right-most
 * clickable of its top bar and reports whether the form came back with the counter. Leaves with "Yes, Exit": nothing
 * is saved.
 *
 *   mvn test -Dtest=ProbeBdmPhotoPicker -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeBdmPhotoPicker {

    private static final String PICKER = "com.google.android.providers.media.module";
    private static final By PHOTO = AppiumBy.androidUIAutomator("new UiSelector().packageName(\"" + PICKER + "\").descriptionStartsWith(\"Photo taken on\")");
    private static final By ADD = AppiumBy.androidUIAutomator("new UiSelector().packageName(\"" + PICKER + "\").className(\"android.widget.Button\").textMatches(\"(Add|Done).*\")");
    private static final By SELECT = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + PICKER + ":id/preview_add_or_select_button\")");
    private static final By FORM_TITLE = Locators.description("BDM Request Form");
    private static final By COUNTER = Locators.descriptionContaining("Uploaded)");
    private static final By EDITOR_CROP = Locators.description("Crop");

    @Test
    public void howDoesTheGalleryPickerBehave() throws Exception {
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

            // Part 1 - by hand, one stage at a time.
            page.clickAddImage();
            driver.findElement(Locators.id("imagePickerOptions_galleryBtn")).click();
            List<WebElement> photos = wait.waitForAll(PHOTO, 10);
            System.out.println("[PIC] photos in the grid: " + photos.size());
            dump(driver, "grid");
            driver.executeScript("mobile: clickGesture", Map.of("elementId", ((RemoteWebElement) photos.get(0)).getId()));
            wait.waitUntilTrue("picker reacted", 6, () -> wait.isPresent(FORM_TITLE) || wait.isPresent(ADD) || wait.isPresent(SELECT));
            System.out.println("[PIC] after the photo tap: form=" + wait.isPresent(FORM_TITLE) + " add=" + wait.isPresent(ADD) + " select=" + wait.isPresent(SELECT));
            dump(driver, "after tap");
            WebElement add = wait.waitForFirst(ADD, 2);
            if (add != null) {
                System.out.println("[PIC] Add button text='" + add.getText() + "'");
                driver.executeScript("mobile: clickGesture", Map.of("elementId", ((RemoteWebElement) add).getId()));
            }
            // qa.61 opens an image editor (Crop | Brush | Text | Link | Flip | Rotate left | Rotate right) after Add.
            boolean editor = wait.waitForPresence(EDITOR_CROP, 10);
            System.out.println("[PIC] editor open: " + editor + ", form: " + wait.isPresent(FORM_TITLE));
            String source = driver.getPageSource();
            java.nio.file.Files.writeString(java.nio.file.Path.of(System.getProperty("java.io.tmpdir"), "bdm-image-editor.xml"), source);
            for (ScreenSnapshot.Node n : ScreenSnapshot.parse(source)) {
                if (!n.pkg().startsWith("com.apms")) continue;
                if (n.desc().isEmpty() && n.text().isEmpty() && n.id().isEmpty() && !n.clickable()) continue;
                System.out.println("[PIC] editor: " + n.cls() + " id=" + n.id() + " desc='" + n.desc().replace('\n', '/') + "' text='"
                        + n.text() + "' click=" + n.clickable() + " box=" + n.left() + "," + n.top() + "-" + n.right() + "," + n.bottom());
            }
            // The confirm control: the right-most clickable in the top bar.
            ScreenSnapshot.Node done = null;
            for (ScreenSnapshot.Node n : ScreenSnapshot.parse(source)) {
                if (!n.pkg().startsWith("com.apms") || !n.clickable() || n.top() > 260) continue;
                if (done == null || n.right() > done.right()) done = n;
            }
            System.out.println("[PIC] top-bar right-most clickable: " + (done == null ? "none"
                    : done.cls() + " desc='" + done.desc() + "' box=" + done.left() + "," + done.top() + "-" + done.right() + "," + done.bottom()));
            if (done != null) {
                driver.executeScript("mobile: clickGesture", Map.of("x", done.midX(), "y", done.midY()));
                System.out.println("[PIC] back on the form after it: " + wait.waitForPresence(FORM_TITLE, 10));
                WebElement counter = wait.waitForFirst(COUNTER, 5);
                System.out.println("[PIC] counter: " + (counter == null ? "none" : counter.getAttribute("content-desc")));
                if (counter == null) {
                    for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
                        if (n.pkg().startsWith("com.apms") && (!n.desc().isEmpty() || n.clickable())) {
                            System.out.println("[PIC] after confirm: " + n.cls() + " desc='" + n.desc().replace('\n', '/') + "' click=" + n.clickable()
                                    + " box=" + n.left() + "," + n.top() + "-" + n.right() + "," + n.bottom());
                        }
                    }
                }
            }

            page.clickFormBack();
            if (page.isConfirmationDisplayed()) page.confirmYesExit();
            System.out.println("[PIC] tracker after leaving: " + page.isTrackerDisplayed());
        } finally {
            base.quitDriver();
        }
    }

    private static void dump(AndroidDriver driver, String stage) {
        for (ScreenSnapshot.Node n : ScreenSnapshot.read(driver)) {
            if (!PICKER.equals(n.pkg())) continue;
            if (n.desc().isEmpty() && n.text().isEmpty() && n.id().isEmpty()) continue;
            if (n.desc().startsWith("Photo taken on") && !stage.equals("grid")) continue;
            System.out.println("[PIC] " + stage + ": " + n.cls() + " id=" + n.id() + " desc='" + n.desc().replace('\n', '/')
                    + "' text='" + n.text() + "'");
        }
    }
}

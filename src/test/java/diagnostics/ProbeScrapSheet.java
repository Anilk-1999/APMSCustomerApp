package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductScrapSubscriptionPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Diagnostic (not a test) — settles the four questions the Scrap Subscription suite could only
 * guess at, in one pass:
 *
 *   1. Where is the "N selected" counter? Neither a text match nor a content-desc match found it.
 *   2. Is a scrap the user has just removed (not yet submitted) offered by the sheet again?
 *   3. Does a removal survive Submit and reopen? The suite saw the removed scrap come back.
 *   4. Why does the popup's close X work on an empty popup but not on one carrying a row?
 *
 *   mvn -o test -Dtest=ProbeScrapSheet -Dudid=emulator-5554
 */
public class ProbeScrapSheet {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void probeScrapSheet() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");

            ProductScrapSubscriptionPage page = new ProductScrapSubscriptionPage(driver);
            String name = page.createProductWithEveryField().get("Product Name");
            System.out.println("[Probe] product " + name);

            // This unit carries only a handful of scraps, so the setup takes two and the probe
            // ticks one — asking for more left the sheet with nothing to tick.
            List<String> subscribed = page.ensureScrapSubscription(name, 2);
            System.out.println("[Probe] Q0 subscribed after setup: " + subscribed);

            // ── Q1: the "N selected" counter ──
            page.openScrapSubscriptionFor(name);
            page.clickAddScrapsPlus();
            page.isSelectScrapsBottomSheetDisplayed();
            System.out.println("[Probe] Q1 tiles offered: " + page.scrapTileDescriptions());
            page.selectScraps(1);
            System.out.println("[Probe] Q1 ticked: " + page.tickedScrapCodes());
            System.out.println("[Probe] Q1 reportedSelectedCount(): " + page.reportedSelectedCount());
            dumpVisibleNodes(driver, "Q1 sheet with 2 ticked");
            capture(driver, "scrap-q1-two-ticked");

            page.dismissSelectScrapsSheet();

            // ── Q2 + Q3: remove a scrap, look for it on the sheet, then save and reopen ──
            List<String> beforeDelete = page.subscribedScrapCodes();
            System.out.println("[Probe] Q2 rows before delete: " + beforeDelete);
            page.deleteOneScrapFromSubscription();
            page.waitForSubscribedCountToSettle(beforeDelete.size());
            List<String> afterDelete = page.subscribedScrapCodes();
            System.out.println("[Probe] Q2 rows after delete:  " + afterDelete);

            page.clickAddScrapsPlus();
            page.isSelectScrapsBottomSheetDisplayed();
            System.out.println("[Probe] Q2 tiles offered now:   " + page.scrapTileDescriptions());
            page.dismissSelectScrapsSheet();

            page.clickScrapSubscriptionSubmit();
            System.out.println("[Probe] Q3 saved: " + page.waitForSubscriptionSaved(20));
            page.openScrapSubscriptionFor(name);
            System.out.println("[Probe] Q3 rows after save+reopen: " + page.subscribedScrapCodes());
            System.out.println("[Probe] Q3 header count:           " + page.addScrapsCount());

            // ── Q4: the close X on a popup that carries rows ──
            WebElement closeX = driver.findElements(
                    utilities.Locators.idMatching("popupTitle.*_close")).stream()
                    .findFirst().orElse(null);
            if (closeX == null) {
                System.out.println("[Probe] Q4 no close X found at all");
            } else {
                System.out.println("[Probe] Q4 close X reported at " + closeX.getLocation()
                        + " size " + closeX.getSize());
            }
            capture(driver, "scrap-q4-popup-with-rows");
        } finally {
            base.quitDriver();
        }
    }

    /** Everything on screen that carries text or a description, with where the app says it is. */
    private void dumpVisibleNodes(AndroidDriver driver, String label) {
        System.out.println("[Probe] ---- " + label + " ----");
        for (WebElement node : driver.findElements(org.openqa.selenium.By.xpath("//*"))) {
            try {
                String text = node.getAttribute("text");
                String desc = node.getAttribute("content-desc");
                if ((text == null || text.isBlank()) && (desc == null || desc.isBlank())) {
                    continue;
                }
                System.out.println("[Probe]   " + node.getAttribute("class")
                        + " | text=" + (text == null ? "" : text.replace("\n", "/"))
                        + " | desc=" + (desc == null ? "" : desc.replace("\n", "/"))
                        + " | id=" + node.getAttribute("resource-id")
                        + " | at=" + node.getLocation());
            } catch (Exception stale) {
                // the tree moved under us — the next node will do
            }
        }
    }

    private void capture(AndroidDriver driver, String step) throws Exception {
        Files.write(OUT_DIR.resolve(step + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        Files.writeString(OUT_DIR.resolve(step + ".xml"), driver.getPageSource());
        System.out.println("[Probe] captured " + step);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Probe] Login screen not visible — assuming already logged in.");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Probe] Login successful: " + login.isLoginSuccessful());
    }
}

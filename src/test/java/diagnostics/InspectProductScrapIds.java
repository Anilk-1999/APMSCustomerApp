package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.products.ProductScrapSubscriptionPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.SwipeHelper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Diagnostic (not a test) — dumps the Product scrap-subscription screens so their resource-ids can
 * be read and the XPath replaced.
 *
 * The Add New Product form turned out to publish an id for every field once the navigation reached
 * the right screen. The scrap flow is the part of the module still on XPath, including the worst
 * locator in it — a Select Scraps Submit found by {@code following-sibling::} — so the same
 * question is worth asking here: does the app name these controls too?
 *
 *   mvn -o test -Dtest=InspectProductScrapIds -Dudid=emulator-5554
 *
 * Output: target/ids/productscrap-&lt;screen&gt;.xml
 */
public class InspectProductScrapIds {

    private static final Path OUT_DIR = Paths.get("target", "ids");
    private final List<String> missed = new ArrayList<>();

    @Test
    public void dumpScrapSubscriptionScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Products");
            System.out.println("[Inspect] On the Products list");
            dump(driver, "01-list", "product_addBtn");

            System.out.println("[Inspect] Long-pressing the first product card");
            longPressFirstRecord(driver);
            dump(driver, "02-action-menus", "Action Menus");

            ProductScrapSubscriptionPage scraps = new ProductScrapSubscriptionPage(driver);
            scraps.clickScrapSubscriptionOption();
            dump(driver, "03-add-scraps-popup", "Add Scraps");

            scraps.clickAddScrapsPlus();
            dump(driver, "04-select-scraps-sheet", "Select Scraps");

            // The popup's own rows only exist once it has a scrap on it, and the row controls
            // (delete, toggle) are the ones still on XPath — so subscribe one and dump it again.
            scraps.selectOneScrap();
            scraps.clickSelectScrapsSubmit();
            dump(driver, "05-subscribed-rows", "Scrap Subscription");

            report();
        } finally {
            base.quitDriver();
        }
    }

    /**
     * Long-presses the first product card by its id.
     *
     * Not by name: the card itself carries no content-desc, and the child node that does holds an
     * ellipsised label, so no name read off this list can be matched back against a record. The id
     * is the only thing on the row that comes through whole.
     */
    private void longPressFirstRecord(AndroidDriver driver) {
        WebElement card = driver.findElement(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"productWidget_card_[0-9]+\")"));
        System.out.println("[Inspect] Card id: " + card.getAttribute("resource-id"));
        new SwipeHelper(driver).longPress(card);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Inspect] Login screen not visible — assuming already logged in.");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Inspect] Login successful: " + login.isLoginSuccessful());
    }

    /**
     * Writes the screen and proves it is the one asked for, by something only that screen shows.
     * Comparing page sources is not enough: the status bar clock differs between two dumps of the
     * same screen, so a screen that never opened would pass that check.
     */
    private void dump(AndroidDriver driver, String screen, String marker) throws IOException {
        String source = waitForMarker(driver, marker);
        Path file = OUT_DIR.resolve("productscrap-" + screen + ".xml");
        Files.writeString(file, source);
        if (source.contains(marker)) {
            System.out.println("[Inspect] Wrote " + file.getFileName());
        } else {
            missed.add(screen + " (nothing on it reads \"" + marker + "\")");
            System.out.println("[Inspect] " + screen + " NOT CAPTURED — no \"" + marker + "\"");
        }
    }

    /**
     * Polls the page source until the screen's marker shows up.
     *
     * A single read is not enough: a popup animates in, and the first dump of the Scrap
     * Subscription popup caught it as a bare title with no body — which would have been read as
     * "this screen publishes no ids" when in fact it had not drawn yet.
     */
    private String waitForMarker(AndroidDriver driver, String marker) {
        String source = "";
        long deadline = System.currentTimeMillis() + 10_000;
        do {
            source = driver.getPageSource();
            if (source.contains(marker)) {
                return source;
            }
        } while (System.currentTimeMillis() < deadline);
        return source;
    }

    private void report() {
        if (!missed.isEmpty()) {
            throw new AssertionError("These screens were never opened, so their dump must not be"
                    + " read as that screen's ids: " + missed);
        }
    }
}

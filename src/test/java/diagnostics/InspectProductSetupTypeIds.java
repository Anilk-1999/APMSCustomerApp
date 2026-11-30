package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;
import utilities.Locators;
import utilities.SwipeHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Diagnostic (not a test) — dumps every Product Setup Type screen the generic InspectModuleIds
 * could not reach, so the module's locators can be moved onto the ids the app really publishes.
 *
 * The generic tool stops at the Add popup because this module's close X is productSetupTitle_close,
 * not popupTitleMain_close, so it never gets back to the list.
 *
 *   mvn -o test -Dtest=InspectProductSetupTypeIds -Dudid=emulator-5554 -DdevicePin=1234
 */
public class InspectProductSetupTypeIds {

    private static final Path OUT_DIR = Paths.get("target", "ids");
    private static final String PREFIX = "pstype-";

    // Every control on this form is reached by its own id and tapped where it is painted: the
    // fields and the close X report clickable=false and carry no tappable child, because the
    // whole popup body is one clickable View.
    private static final By CLOSE_X      = Locators.id("productSetupTitle_close");
    private static final By ADD_BTN      = Locators.id("productSetup_addBtn");
    private static final By SUBMIT_BTN   = Locators.id("addProductSetup_submitBtn");
    private static final By NAME_FIELD   = Locators.id("addProductSetup_nameField");
    private static final By MC_TIMER     = Locators.id("addProductSetup_mcOutputTimeField");
    private static final By IMAGE_PENCIL = Locators.id("addProductSetup_editProfileImageBtn");
    private static final By ROWS         = Locators.id("productSetupWidget_card_");

    private final List<String> captured = new ArrayList<>();

    @Test
    public void dumpProductSetupTypeScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Product Setup Types");
            capture(driver, "01-list");

            if ("true".equals(System.getProperty("subscriptionOnly", "false"))) {
                machineSubscription(driver);
                System.out.println("[PSType] captured: " + captured);
                return;
            }
            if (!"true".equals(System.getProperty("skipRead", "false"))) {
                viewPopup(driver);
                swipedRowAndEdit(driver);
            }
            durationPickerAndAlert(driver);
            validationErrors(driver);
            confirmationAlert(driver);
            imagePickerSheet(driver);

            System.out.println("[PSType] captured: " + captured);
        } finally {
            base.quitDriver();
        }
    }

    /**
     * Long press -> Action Menus -> Machine Subscription, then its "+" sheet.
     *
     * The "Select <X>" sheet is shared across the app and already publishes machineSubsList_*
     * ids; what is unknown is the subscription POPUP's own ids, so both are dumped.
     */
    private void machineSubscription(AndroidDriver driver) {
        step(driver, "11-action-menus", () -> {
            WebElement row = driver.findElements(ROWS).stream().findFirst().orElse(null);
            if (row == null) {
                throw new IllegalStateException("the list shows no rows");
            }
            new SwipeHelper(driver).longPress(row);
            waitFor(driver, Locators.descriptionContaining("Action Menus"));
        });
        step(driver, "12-machine-subscription-popup", () -> {
            tap(driver, Locators.descriptionContaining("Machine Subscription"));
            waitFor(driver, Locators.descriptionContaining("Add Machines"));
        });
        step(driver, "13-select-machines-sheet", () -> {
            WebElement plus = driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\".*[aA]ddBtn\")"))
                    .stream().findFirst().orElse(null);
            if (plus == null) {
                throw new IllegalStateException("no add button with an id on the subscription popup");
            }
            tapElement(driver, plus);
            waitFor(driver, Locators.descriptionContaining("Select Machines"));
        });
    }

    /** Tapping a row opens the read-only View popup. */
    private void viewPopup(AndroidDriver driver) {
        step(driver, "02-view-popup", () -> {
            tapFirstRow(driver);
            waitFor(driver, Locators.descriptionContaining("View Product Setup Type"));
        });
        closeTopPopup(driver);
    }

    /** A right-to-left swipe reveals Edit and Delete; Edit opens the form with its values. */
    private void swipedRowAndEdit(AndroidDriver driver) {
        step(driver, "03-row-swiped", () -> {
            WebElement row = driver.findElements(ROWS).stream().findFirst().orElse(null);
            if (row == null) {
                throw new IllegalStateException("no row to swipe");
            }
            new SwipeHelper(driver).swipeRightToLeft(row);
            waitFor(driver, AppiumBy.accessibilityId("Edit"));
        });
        step(driver, "04-edit-popup", () -> {
            driver.findElement(AppiumBy.accessibilityId("Edit")).click();
            waitFor(driver, Locators.descriptionContaining("Edit Product Setup Type"));
        });
        closeTopPopup(driver);
        closeTopPopup(driver);   // the unsaved-changes alert, if the form raises one
    }

    /** The timer fields open a Select Duration popup; saving under a minute raises an alert. */
    private void durationPickerAndAlert(AndroidDriver driver) {
        step(driver, "05-add-popup", () -> {
            tap(driver, ADD_BTN);
            waitFor(driver, Locators.descriptionContaining("Add Product Setup Type"));
        });
        step(driver, "06-duration-picker", () -> {
            tap(driver, MC_TIMER);
            waitFor(driver, Locators.descriptionContaining("Select Duration"));
        });
        step(driver, "07-duration-min-alert", () -> {
            tap(driver, AppiumBy.accessibilityId("Save"));
            waitFor(driver, Locators.descriptionContaining("Duration should be at least"));
        });
        // The wheels are the one thing a page object cannot be written against without seeing
        // how the app exposes them, so their nodes are listed rather than only dumped.
        describeDurationPicker(driver);
    }

    /** Prints every node of the open duration picker, with its class, id, text and bounds. */
    private void describeDurationPicker(AndroidDriver driver) {
        System.out.println("[PSType] ---- duration picker nodes ----");
        for (WebElement node : driver.findElements(AppiumBy.xpath("//*"))) {
            try {
                String text = node.getAttribute("text");
                String desc = node.getAttribute("content-desc");
                if ((text == null || text.isBlank()) && (desc == null || desc.isBlank())) {
                    continue;
                }
                System.out.println("[PSType]   " + node.getAttribute("class")
                        + " | id=" + node.getAttribute("resource-id")
                        + " | text=" + text
                        + " | desc=" + (desc == null ? "" : desc.replace("\n", "/"))
                        + " | clickable=" + node.getAttribute("clickable")
                        + " | scrollable=" + node.getAttribute("scrollable")
                        + " | at=" + node.getLocation() + " " + node.getSize());
            } catch (Exception moved) {
                // the tree shifted under us; the rest of the list is still worth having
            }
        }
    }

    /** Submitting an empty form puts "This field is required" under each mandatory field. */
    private void validationErrors(AndroidDriver driver) {
        closeTopPopup(driver);
        step(driver, "08-validation-errors", () -> {
            tap(driver, SUBMIT_BTN);
            waitFor(driver, Locators.descriptionContaining("This field is required"));
        });
    }

    /** Closing a form that holds unsaved input raises the Confirmation Alert. */
    private void confirmationAlert(AndroidDriver driver) {
        step(driver, "09-confirmation-alert", () -> {
            WebElement name = driver.findElement(NAME_FIELD);
            name.click();
            name.sendKeys("PSType probe");
            tap(driver, CLOSE_X);
            waitFor(driver, Locators.descriptionContaining("Confirmation Alert"));
        });
    }

    /** The avatar pencil opens the app's own Take a Photo / Choose from Gallery sheet. */
    private void imagePickerSheet(AndroidDriver driver) {
        step(driver, "10-image-picker-sheet", () -> {
            tap(driver, AppiumBy.accessibilityId("Yes, Exit"));
            tap(driver, ADD_BTN);
            waitFor(driver, Locators.descriptionContaining("Add Product Setup Type"));
            tap(driver, IMAGE_PENCIL);
            waitFor(driver, Locators.descriptionContaining("Take a Photo"));
        });
    }

    // ---------------------------------------------------------------- helpers

    /** Runs one capture; a screen that cannot be reached is reported, not fatal to the rest. */
    private void step(AndroidDriver driver, String name, Runnable reach) {
        try {
            reach.run();
            capture(driver, name);
        } catch (Exception notReached) {
            System.out.println("[PSType] " + name + " NOT reached: " + notReached.getMessage());
            try {
                capture(driver, name + "-FAILED");
            } catch (Exception ignored) {
                // the screen is gone; the message above is the record
            }
        }
    }

    private void tapFirstRow(AndroidDriver driver) {
        WebElement row = driver.findElements(ROWS).stream().findFirst().orElse(null);
        if (row == null) {
            throw new IllegalStateException("the list shows no rows");
        }
        tapElement(driver, row);
    }

    private void tap(AndroidDriver driver, By locator) {
        WebElement target = waitFor(driver, locator);
        tapElement(driver, target);
    }

    private void tapElement(AndroidDriver driver, WebElement target) {
        org.openqa.selenium.Point at = target.getLocation();
        org.openqa.selenium.Dimension box = target.getSize();
        new ActionHelper(driver).tapAtRealistic(
                at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
    }

    private WebElement waitFor(AndroidDriver driver, By locator) {
        return new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(Exception.class)
                .until(d -> {
                    List<WebElement> hits = d.findElements(locator);
                    return hits.isEmpty() ? null : hits.get(0);
                });
    }

    private void closeTopPopup(AndroidDriver driver) {
        try {
            tap(driver, CLOSE_X);
        } catch (Exception nothingToClose) {
            // already closed, or this screen has no X — the next step says what it found
        }
    }

    private void capture(AndroidDriver driver, String name) throws Exception {
        Files.writeString(OUT_DIR.resolve(PREFIX + name + ".xml"), driver.getPageSource());
        Files.write(OUT_DIR.resolve(PREFIX + name + ".png"), driver.getScreenshotAs(OutputType.BYTES));
        captured.add(name);
        System.out.println("[PSType] wrote " + PREFIX + name);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[PSType] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[PSType] login successful: " + login.isLoginSuccessful());
    }
}

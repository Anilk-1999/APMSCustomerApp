package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.PopupUtils;
import utilities.SwipeHelper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic tool (not a test) — dumps a module's screens so the resource-ids the app really
 * exposes can be read off and migrated into that module's page object.
 *
 * Everything that differs per module is a property, because the earlier version was hard-wired to
 * the Activity screens: run it for Users and it could not open View or Edit, said nothing about
 * that, and wrote the Add popup three times under three names. So this version refuses to report a
 * screen it did not reach — a dump identical to one already written counts as NOT captured, and the
 * run ends with an AssertionError naming every screen that was missed.
 *
 * Run it like this:
 *   mvn test -Dtest=InspectModuleIds -Dmodule=Users -DrowDesc="#USA"
 *            -DaddTitle="Add New User" -DviewTitle="User Details" -DeditTitle="Edit User"
 *
 * Output: target/ids/[module]-[screen].xml
 */
public class InspectModuleIds {

    private static final String MODULE = System.getProperty("module", "Users");
    /** Row resource-id, for modules whose list rows carry one (e.g. activityWidget_item_0). */
    private static final String ROW_ID = System.getProperty("rowId", "");
    /** For modules whose rows carry no id: what the first row's content-desc starts with. */
    private static final String ROW_DESC = System.getProperty("rowDesc", "");
    private static final String ADD_TITLE = System.getProperty("addTitle", "Add New " + singular());
    private static final String VIEW_TITLE = System.getProperty("viewTitle", singular() + " Details");
    private static final String EDIT_TITLE = System.getProperty("editTitle", "Edit " + singular());

    /** The popup close button's id; the full-screen forms have none, see closePopup. */
    private static final String CLOSE_ID = System.getProperty("closeId", "popupTitleMain_close");

    private static final Path OUT_DIR = Paths.get("target", "ids");

    private final Map<String, String> dumped = new LinkedHashMap<>();   // screen -> page-source hash
    private final List<String> missed = new ArrayList<>();

    private static String singular() {
        String module = System.getProperty("module", "Users");
        return module.endsWith("s") ? module.substring(0, module.length() - 1) : module;
    }

    @Test
    public void dumpModuleScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);
            navigateToModule(driver);

            dump(driver, "01-list");
            openAddPopup(driver);
            dumpForm(driver, "02-add-popup");
            closePopup(driver, ADD_TITLE);

            openViewPopup(driver);
            dump(driver, "03-view-popup");
            closePopup(driver, VIEW_TITLE);

            openEditPopup(driver);
            dumpForm(driver, "04-edit-popup");

            report();
        } finally {
            base.quitDriver();
        }
    }

    // ------------------------------------------------------------------ screens

    /** Opens the Add popup from the bottom bar and says whether its title really came up. */
    private void openAddPopup(AndroidDriver driver) {
        probeIdStrategies(driver, "bottomBarConf_Add");
        tap(driver, byId("bottomBarConf_Add"), "the bottom-bar Add button");
        waitForTitle(driver, ADD_TITLE);
    }

    /** Taps the first list row, which opens the read-only View popup. */
    private void openViewPopup(AndroidDriver driver) {
        WebElement row = firstRow(driver);
        if (row == null) {
            System.out.println("[Inspect] No first row found, so View was not reachable");
            return;
        }
        tapElement(driver, row, "the first list row");
        waitForTitle(driver, VIEW_TITLE);
    }

    /** Edit sits behind a right-to-left swipe on a row, which reveals that row's action buttons. */
    private void openEditPopup(AndroidDriver driver) throws IOException {
        WebElement row = firstRow(driver);
        if (row == null) {
            System.out.println("[Inspect] No first row found, so Edit was not reachable");
            return;
        }
        new SwipeHelper(driver).swipeRightToLeft(row);
        dump(driver, "03b-row-swiped");
        tap(driver, AppiumBy.accessibilityId("Edit"), "the row's Edit action");
        waitForTitle(driver, EDIT_TITLE);
    }

    /**
     * Closes whatever is on top. Popups carry a close id; the full-screen Add/Edit forms — the User
     * form among them — carry nothing with an id, and are left by the AppBar arrow in their
     * top-left corner, which then raises the "discard your changes?" alert.
     */
    /**
     * The Add/Edit form is virtualized: only the fields currently on screen are in the accessibility
     * tree, so a single dump shows six fields out of twenty. This walks the form to the bottom and
     * writes a dump per step.
     *
     * A step that changes nothing means the end of the form, not a screen that failed to open, so
     * these dumps deliberately skip the capture check that {@link #dump} applies.
     */
    private void dumpForm(AndroidDriver driver, String screen) throws IOException {
        dump(driver, screen);
        String previous = "";
        for (int step = 1; step <= 12; step++) {
            scrollDown(driver);
            String source = driver.getPageSource();
            if (source.equals(previous)) {
                System.out.println("[Inspect] " + screen + ": bottom of the form after "
                        + (step - 1) + " scroll(s)");
                return;
            }
            previous = source;
            Path file = OUT_DIR.resolve(MODULE.toLowerCase() + "-" + screen + "-scroll" + step + ".xml");
            Files.writeString(file, source);
            System.out.println("[Inspect] Wrote " + file.getFileName());
        }
        System.out.println("[Inspect] " + screen + ": still scrolling after 12 steps");
    }

    /**
     * One scroll down. The drag starts at three-quarters height, never in the status bar: a drag
     * that begins inside it pulls the notification shade down over the app.
     */
    private void scrollDown(AndroidDriver driver) {
        Dimension screen = driver.manage().window().getSize();
        driver.executeScript("mobile: dragGesture", Map.of(
                "startX", screen.getWidth() / 2, "startY", (int) (screen.getHeight() * 0.75),
                "endX", screen.getWidth() / 2, "endY", (int) (screen.getHeight() * 0.30),
                "speed", 1200));
    }

    private void closePopup(AndroidDriver driver, String title) {
        if (!tap(driver, byId(CLOSE_ID), "the popup close button")) {
            WebElement arrow = appBarBackArrow(driver);
            if (arrow == null) {
                System.out.println("[Inspect] Nothing on screen closes \"" + title + "\"");
                return;
            }
            tapElement(driver, arrow, "the AppBar back arrow");
            new PopupUtils(driver).confirmExitIfAlertShows(4);
        }
        boolean gone = new ElementUtils(driver).waitForAbsence(descContains(title), 10);
        System.out.println("[Inspect] \"" + title + "\" closed: " + gone);
    }

    /** The AppBar arrow: the first button sitting in the top-left corner of the screen. */
    private WebElement appBarBackArrow(AndroidDriver driver) {
        Dimension screen = driver.manage().window().getSize();
        for (WebElement button : driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.Button\")"))) {
            Rectangle box = button.getRect();
            if (box.getX() < screen.getWidth() / 4 && box.getY() < screen.getHeight() / 4) {
                return button;
            }
        }
        return null;
    }

    /**
     * The first list row. Modules whose rows carry an id pass -DrowId; the rest — Users among them —
     * expose a row only as a view whose content-desc starts with the record code.
     */
    private WebElement firstRow(AndroidDriver driver) {
        ElementUtils elements = new ElementUtils(driver);
        if (!ROW_ID.isEmpty()) {
            return elements.waitForFirst(byId(ROW_ID), 15);
        }
        if (!ROW_DESC.isEmpty()) {
            return elements.waitForFirst(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionStartsWith(\"" + ROW_DESC + "\")"), 15);
        }
        System.out.println("[Inspect] Neither -DrowId nor -DrowDesc was given, so no row can be opened");
        return null;
    }

    // ------------------------------------------------------------------ plumbing

    private static By byId(String id) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
    }

    private static By descContains(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().descriptionContains(\"" + text + "\")");
    }

    private boolean tap(AndroidDriver driver, By locator, String what) {
        WebElement element = new ElementUtils(driver).waitForFirst(locator, 10);
        if (element == null) {
            System.out.println("[Inspect] Could not find " + what);
            return false;
        }
        return tapElement(driver, element, what);
    }

    /** Flutter drops a plain click() without complaining, so fall back to a real tap. */
    private boolean tapElement(AndroidDriver driver, WebElement element, String what) {
        try {
            element.click();
            return true;
        } catch (Exception dropped) {
            try {
                Rectangle box = element.getRect();
                driver.executeScript("mobile: clickGesture", Map.of(
                        "x", box.getX() + box.getWidth() / 2,
                        "y", box.getY() + box.getHeight() / 2));
                return true;
            } catch (Exception tapFailed) {
                System.out.println("[Inspect] Could not tap " + what + ": " + tapFailed.getMessage());
                return false;
            }
        }
    }

    private void waitForTitle(AndroidDriver driver, String title) {
        boolean shown = new ElementUtils(driver).waitForPresence(descContains(title), 10);
        System.out.println("[Inspect] \"" + title + "\" on screen: " + shown);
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

    private void navigateToModule(AndroidDriver driver) throws IOException {
        UserCreatePage nav = new UserCreatePage(driver);
        dump(driver, "00a-dashboard");
        nav.clickOnProfileIcon();
        dump(driver, "00b-account-preferences");
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature(MODULE);
        System.out.println("[Inspect] Navigated to '" + MODULE + "' list: " + nav.getListPageTitle());
    }

    /**
     * Probes which locator strategy resolves the app's ids — Flutter exposes them as bare
     * resource-id values, which AppiumBy.id() does not match.
     */
    private void probeIdStrategies(AndroidDriver driver, String id) {
        Map<String, By> strategies = new LinkedHashMap<>();
        strategies.put("AppiumBy.id", AppiumBy.id(id));
        strategies.put("AppiumBy.id(pkg-qualified)", AppiumBy.id(testBase.BaseClass.APP_PACKAGE + ":id/" + id));
        strategies.put("UiSelector().resourceId", byId(id));
        strategies.put("xpath @resource-id", AppiumBy.xpath("//*[@resource-id=" + quoted(id) + "]"));
        strategies.forEach((name, by) -> {
            try {
                System.out.println("[Probe] " + name + " -> " + driver.findElements(by).size() + " match(es)");
            } catch (Exception failed) {
                System.out.println("[Probe] " + name + " -> ERROR " + failed.getClass().getSimpleName());
            }
        });
    }

    private static String quoted(String value) {
        return "'" + value + "'";
    }

    /**
     * Writes the screen, and records whether it really is a new screen. An identical page source
     * means the screen never opened and the previous one was written again under a new name.
     */
    private void dump(AndroidDriver driver, String screen) throws IOException {
        String source = driver.getPageSource();
        String hash = Integer.toHexString(source.hashCode());
        String sameAs = dumped.entrySet().stream()
                .filter(entry -> entry.getValue().equals(hash))
                .map(Map.Entry::getKey)
                .findFirst().orElse(null);

        Path file = OUT_DIR.resolve(MODULE.toLowerCase() + "-" + screen + ".xml");
        Files.writeString(file, source);
        dumped.put(screen, hash);

        if (sameAs != null) {
            missed.add(screen + " (identical to " + sameAs + ")");
            System.out.println("[Inspect] " + screen + " NOT CAPTURED — it is the same screen as " + sameAs);
        } else {
            System.out.println("[Inspect] Wrote " + file.toAbsolutePath());
        }
    }

    /**
     * Fails the run if a screen was never reached, so a partial dump can never be mistaken for a
     * complete one and read as "this screen has no ids".
     */
    private void report() {
        System.out.println("[Inspect] " + dumped.size() + " screens dumped for " + MODULE);
        if (!missed.isEmpty()) {
            throw new AssertionError("These " + MODULE + " screens were never opened, so each dump "
                    + "repeats an earlier screen and must not be read as that screen's ids: " + missed);
        }
    }
}

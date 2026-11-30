package StepDefinitions.common;

import utilities.Locators;

import hooks.AppHooks;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.users.UserCreatePage;
import utilities.ElementUtils;
import utilities.SearchUtils;

/**
 * Reusable Background navigation steps shared across ALL configuration modules.
 *
 * If the driver is already on a list screen (Search icon visible), every Background
 * step is skipped — no need to navigate back to Dashboard and re-enter.
 */
public class CommonNavigationSteps {

    private final AndroidDriver driver;
    private final ElementUtils elementUtils;
    private UserCreatePage           usersPage;

    @SuppressWarnings("unused")
    public CommonNavigationSteps(AppHooks hooks) {
        this.driver = AppHooks.getDriver();
        this.elementUtils = new ElementUtils(driver);
        // Build it here, not lazily inside the profile-icon step: that step returns early when it
        // believes it is already on a list screen, leaving the field null for every later step.
        this.usersPage = (driver == null) ? null : new UserCreatePage(driver);
    }

    /**
     * Returns true if already on a module list screen, in normal OR search mode.
     *   Normal:      Search button OR FAB visible
     *   Search mode: Filter/Sort visible (keyboard down) OR EditText + no popup (keyboard up)
     */
    /** The settle a check is worth paying when the screen may still be changing. */
    private static final int LIST_SETTLE_SECS = 5;


    private boolean alreadyOnListScreen() {
        // Always the full settle. Skipping it on later checks in a scenario was MEASURED to make
        // things WORSE, not better: "Navigate to Users list screen" went 24.1 s -> 78.5 s. A
        // zero-second check answers "not on the list" while the list is still rendering, and the
        // step then does the whole navigation it should have skipped. The 5 s is not waste - it
        // is what stops a half-drawn list being mistaken for a different screen.
        return alreadyOnListScreen(LIST_SETTLE_SECS);
    }

    private boolean alreadyOnListScreen(int settleSecs) {
        if (driver == null) return false;
        // The settle exists because this can run while the previous scenario's popup is still
        // clearing. It still returns the instant a list marker appears.
        String screen = elementUtils.waitUntil("list screen", settleSecs, d -> {
            try {
                // Guard: the LOGIN screen also has EditTexts and no Submit/Save, so a
                // toolbar-shaped match could accept it after an intermittent logout.
                if (!d.findElements(AppiumBy.accessibilityId("Login to your account")).isEmpty()) return null;
                // Nor the notification shade: pulled down over the app it contributes its
                // own "Search", which a label fallback would accept.
                if (!d.findElements(AppiumBy.id("com.android.systemui:id/notification_stack_scroller")).isEmpty()) return null;
                // ONE query for the whole config toolbar. It used to be nine separate
                // findElements calls (with Search asked for twice), each a round trip and
                // a full accessibility-tree walk — about a hundred of them per timeout on
                // the screens where the answer is "no". The toolbar's own ids are
                // definitive: present on every module list screen, search mode included,
                // and absent on the Dashboard.
                if (!d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().resourceIdMatches(\"bottomBarConf_(Add|Search|Filter|Sort)\")"))
                        .isEmpty()) return "list";
                if (!d.findElements(Locators.DASHBOARD_NAV_OVERVIEW).isEmpty()
                        || !d.findElements(Locators.ACCOUNT_PREFERENCES_HEADER).isEmpty()) return "elsewhere";
                return null;
            } catch (Exception notYet) {
                return null;
            }
        });
        if (!"list".equals(screen)) return false;
        System.out.println("[CommonNav] Already on list screen — skipping Background navigation");
        return true;
    }

    /**
     * Puts the app on a module's list screen, navigating only if it is not already there.
     *
     * This is what a Background should do. Spelling the four navigation steps out in the
     * Background instead sent every scenario back through the dashboard and Account Preferences,
     * which is a path worth exercising ONCE — the first scenario of each feature does that
     * explicitly — not forty-five times.
     */
    @Given("User is on the {string} list screen")
    public void userIsOnTheListScreen(String feature) {
        if (alreadyOnListScreen()) {
            return;
        }
        userClicksOnProfileIcon();
        userClicksOnSection("Configurations");
        userClicksOnFeature(feature);
        if (!alreadyOnListScreen(LIST_SETTLE_SECS)) {
            throw new IllegalStateException(
                    "Could not reach the " + feature + " list screen to start the scenario.");
        }
    }

    // ── Profile Icon ──────────────────────────────────────────────────────────

    @When("User clicks on profile icon")
    public void userClicksOnProfileIcon() {
        if (driver == null) throw new IllegalStateException("Driver is null — Appium session restart failed (ADB unauthorized). Reconnect device and re-run.");
        if (alreadyOnListScreen()) return;
        usersPage.clickOnProfileIcon();
    }

    // ── Account Preferences header ────────────────────────────────────────────

    @Then("verify that the {string} screen is displayed")
    public void verifyScreenIsDisplayed(String expectedHeader) {
        if (alreadyOnListScreen()) return;
        Assert.assertEquals(usersPage.getAccountPreferenceHeader(), expectedHeader,
                "Screen header mismatch");
    }

    // ── Section header click ──────────────────────────────────────────────────

    @When("User clicks on {string} section")
    public void userClicksOnSection(String sectionName) {
        if (alreadyOnListScreen()) return;
        usersPage.clickOnSectionHeader(sectionName);
    }

    // ── Section header verification ───────────────────────────────────────────

    @Then("verify the {string} section is displayed")
    public void verifySectionIsDisplayed(String sectionName) {
        if (alreadyOnListScreen()) return;
        Assert.assertEquals(usersPage.getSectionHeaderText(sectionName), sectionName,
                "Section header mismatch");
    }

    // ── Feature click ─────────────────────────────────────────────────────────

    @When("User clicks on {string} feature")
    public void userClicksOnFeature(String featureName) {
        if (alreadyOnListScreen()) return;
        usersPage.clickOnFeature(featureName);
    }

    // ── List screen navigation verification ───────────────────────────────────

    @Then("verify user navigates to {string} list screen")
    public void verifyUserNavigatesToListScreen(String expectedTitle) {
        // Straight after the feature was tapped, so the list may still be rendering.
        if (alreadyOnListScreen(LIST_SETTLE_SECS)) {
            // Close search bar via X button if open so the list is in normal state
            new SearchUtils(driver).ensureSearchClosed();
            return;
        }
        Assert.assertEquals(usersPage.getListPageTitle(expectedTitle), expectedTitle,
                "List screen title mismatch");
    }
}

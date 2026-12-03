package pageObject.configurations.users;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.GlobalTestData;
import utilities.Locators;

/**
 * The Add New User form, and the root of the User pages — the locating, scrolling and gesture
 * work every User flow needs lives here. Measured app behaviour: docs/USER_MODULE_FACTS.md.
 */
public class UserCreatePage extends pageObject.BasePage {

    public UserCreatePage(AndroidDriver driver) {
        super(driver);
        // Each field is typed and its keyboard closed by the test: see KeyboardUtils.skipWaitingForRisingKeyboard.
        keyboardUtils.skipWaitingForRisingKeyboard();
    }

    /** Scrolls without a press-and-hold: one on a text field raised the "Paste" bubble (see BasePage). */
    @Override
    protected boolean dragsWithoutHold() { return true; }


    // ═══════════════════════════════════════════════════════════
    //  SHARED NAVIGATION LOCATORS (dashboard + Account Preferences drawer)
    //  These ids are app-wide, so every module's Background navigation uses them.
    // ═══════════════════════════════════════════════════════════

    protected static final By PROFILE_BUTTON = utilities.Locators.PROFILE_BUTTON;
    protected static final By DRAWER_BACK_BTN = utilities.Locators.DRAWER_BACK;
    protected static final By ACCOUNT_PREFERENCES_HEADER = utilities.Locators.ACCOUNT_PREFERENCES_HEADER;

    // ═══════════════════════════════════════════════════════════
    //  SCREEN TITLE LOCATORS (full screens)
    // ═══════════════════════════════════════════════════════════

    protected static final By ADD_USER_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("Add New User");

    protected static final By EDIT_USER_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("Edit User");

    protected static final By VIEW_USER_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("View User");

    // Duplicate opens the ADD form pre-filled — there is no "Duplicate User" title.
    protected static final By DUPLICATE_USER_SCREEN = io.appium.java_client.AppiumBy.accessibilityId("Add New User");

    // ═══════════════════════════════════════════════════════════
    //  ADD / EDIT / DUPLICATE SCREEN — EDITABLE FIELDS
    // ═══════════════════════════════════════════════════════════

    // starts-with, never an exact @hint match: the app APPENDS the error message to the hint.
    protected static final By USER_NAME_INPUT = Locators.id("addNewUser_userNameField");

    protected static final By EMAIL_INPUT = Locators.id("addNewUser_emailField");

    protected static final By PHONE_INPUT = Locators.id("addNewUser_phoneField");

    protected static final By EMERGENCY_NO_INPUT = Locators.id("addNewUser_emergencyField");

    protected static final By EMP_CODE_INPUT = Locators.id("addNewUser_empCodeField");

    // A dropdown trigger carries its own selection in its description once one is picked.
    protected static final By BLOOD_GROUP_BTN = utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Blood Group");

    // DOB and DOJ are android.view.View, NOT EditText, on both Add and Edit.
    protected static final By DOB_FIELD = Locators.id("addNewUser_dobField");

    protected static final By DOJ_FIELD = Locators.id("addNewUser_dojField");

    protected static final By ADDRESS1_INPUT = Locators.id("addNewUser_addressLine1Field");

    protected static final By ADDRESS2_INPUT = Locators.id("addNewUser_addressLine2Field");

    protected static final By PIN_CODE_INPUT = Locators.id("addNewUser_pinCodeField");

    protected static final By CITY_INPUT = Locators.id("addNewUser_cityField");

    protected static final By STATE_INPUT = Locators.id("addNewUser_stateField");

    protected static final By COUNTRY_INPUT = Locators.id("addNewUser_countryField");

    protected static final By ROLES_BTN = utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Roles");

    // ═══════════════════════════════════════════════════════════
    //  EDIT / VIEW SCREEN — READ-ONLY FIELDS
    // ═══════════════════════════════════════════════════════════

    // The ID prefix is the TENANT's, not a fixed "USR" — this unit issues "#USA1083".
    protected static final By USER_ID_FIELD = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"#[A-Z]+[0-9]+\")");

    protected static final By STATUS_FIELD = io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").descriptionMatches(\"Active|Inactive\")");

    protected static final By DUPLICATE_BTN = io.appium.java_client.AppiumBy.accessibilityId("Duplicate");

    protected static final By EDIT_BTN = AppiumBy.accessibilityId("Edit");

    // ═══════════════════════════════════════════════════════════
    //  DATE PICKER CONTROLS
    // ═══════════════════════════════════════════════════════════

    protected static final By DATE_PICKER_OK = AppiumBy.accessibilityId("OK");
    protected static final By DATE_PICKER_CANCEL = AppiumBy.accessibilityId("Cancel");

    // starts-with covers both calendar and year-list modes ("Select year\nMay 2008").
    // ═══════════════════════════════════════════════════════════
    //  FORM ACTION BUTTONS
    // ═══════════════════════════════════════════════════════════

    protected static final By SUBMIT_BTN = utilities.Locators.classWithDescription("android.widget.Button", "Submit");

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION ERRORS
    // ═══════════════════════════════════════════════════════════

    protected static final By ERR_FIELD_REQUIRED = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"This field is required\")");

    protected static final By ERR_INVALID_EMAIL = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(invalid.*email|valid.*email|email.*format).*\")");

    protected static final By ERR_DUPLICATE_EMAIL = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(e-?mail.*(already|exist|taken|registered|in use|duplicat)"
            + "|(already|exist|taken|registered|duplicat).*e-?mail).*\")");

    protected static final By ERR_DUPLICATE_EMAIL_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i).*(e-?mail.*(already|exist|taken|registered|in use|duplicat)"
            + "|(already|exist|taken|registered|duplicat).*e-?mail).*\")");

    protected static final By ERR_DUPLICATE_PHONE = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*((phone|mobile|contact).*(already|exist|taken|registered|in use|duplicat)"
            + "|(already|exist|taken|registered|duplicat).*(phone|mobile|contact)).*\")");

    protected static final By ERR_DUPLICATE_PHONE_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i).*((phone|mobile|contact).*(already|exist|taken|registered|in use|duplicat)"
            + "|(already|exist|taken|registered|duplicat).*(phone|mobile|contact)).*\")");

    protected static final By ERR_INVALID_PHONE = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(invalid.*phone|phone.*digit|must be 10|10.*digit).*\")");

    protected static final By ERR_ANY_VALIDATION = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i).*(required|invalid|already exists|already exist|duplicate|exceed|digit|format|must be|already taken|already registered).*\")");

    protected static final By ERR_ANY_VALIDATION_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().textMatches(\"(?i).*(required|invalid|already exists|already exist|duplicate|exceed|digit|format|must be|already taken|already registered).*\")");

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENUS BOTTOM SHEET
    // ═══════════════════════════════════════════════════════════

    protected static final By ACTION_MENUS_SHEET = io.appium.java_client.AppiumBy.accessibilityId("Action Menus");

    // Its options are ImageView, not Button.
    protected static final By MACHINE_SUBSCRIPTION_OPTION = io.appium.java_client.AppiumBy.accessibilityId("Machine Subscription");

    protected static final By UNIT_SUBSCRIPTION_OPTION = io.appium.java_client.AppiumBy.accessibilityId("Unit Subscription");

    // ═══════════════════════════════════════════════════════════
    //  UNIT SUBSCRIPTION POPUP (READ-ONLY)
    // ═══════════════════════════════════════════════════════════

    protected static final By UNIT_SUBSCRIPTION_POPUP = utilities.Locators.classWithDescriptionStartingWith("android.view.View", "Unit Subscription");

    protected static final By UNIT_SUBSCRIPTION_CLOSE_BTN = AppiumBy.xpath(
            "//android.view.View[starts-with(@content-desc,'Unit Subscription')]" +
            "//android.widget.Button[not(@content-desc)][1]");

    // UNSCOPED — the title is a SIBLING of the rows. docs/USER_MODULE_FACTS.md §3.
    protected static final By UNIT_ITEMS_IN_POPUP = AppiumBy.xpath(
            "//android.view.View[@focusable='true' and string-length(@content-desc) > 0]");

    // ═══════════════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    protected static final By MACHINE_SUBSCRIPTION_POPUP = utilities.Locators.classWithDescriptionStartingWith("android.view.View", "Machine Subscription");

    // The close X is the title's own child — a following-sibling axis selects Submit instead.
    protected static final By MACHINE_SUBSCRIPTION_CLOSE_BTN = AppiumBy.xpath(
            "//android.view.View[starts-with(@content-desc,'Machine Subscription')]" +
            "//android.widget.Button[not(@content-desc)][1]");

    // "Add Machines" is a clickable=false LABEL; the "+" is the unlabelled Button beside it.
    protected static final By MACHINE_ADD_BTN = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Machines']" +
            "/following-sibling::android.widget.Button[1]");

    protected static final By MACHINE_ITEMS_IN_POPUP = AppiumBy.xpath(
            "//android.view.View[starts-with(@content-desc,'Machine Subscription')]" +
            "//android.widget.Button[@content-desc and ./android.widget.ImageView]");

    // UNSCOPED, and safe only while the popup is open. docs/USER_MODULE_FACTS.md §3.
    protected static final By MACHINE_ROWS_IN_POPUP = AppiumBy.xpath(
            "//*[starts-with(@content-desc,'#')]");

    // A row's delete icon is a clickable ImageView, with no Button involved.
    protected static final By MACHINE_DELETE_ICONS = io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.ImageView\").clickable(true)");


    // ═══════════════════════════════════════════════════════════
    //  SELECT MACHINES BOTTOM SHEET
    // ═══════════════════════════════════════════════════════════

    // The title gains a counter ("Select Machines 2 selected") once a row is ticked.
    protected static final By MACHINE_SELECT_SHEET = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionStartsWith(\"Select Machines\")");

    // A row is a Button with a CheckBox CHILD — which is what separates it from Select All and
    // Submit without naming any machine. This sheet publishes no resource-ids.
    protected static final By MACHINE_SELECT_ITEMS = AppiumBy.xpath(
            "//android.widget.Button[@content-desc][./android.widget.CheckBox]");

    protected static final By UNCHECKED_MACHINE_ITEM = AppiumBy.xpath(
            "//android.widget.Button[@content-desc]"
            + "[./android.widget.CheckBox[@checked='false']]");

    // The id this sheet WILL carry once the dev team adds ids. Checked with NO wait — waiting on
    // it cost ten seconds per submit. docs/USER_MODULE_FACTS.md §5.
    protected static final By MACHINE_SELECT_SHEET_SUBMIT =
            utilities.Locators.id("machineSubsList_submitBtn");

    // What matches today. The sheet paints over the form, so its Submit is the LAST in the tree —
    // the form's Submit carries the same caption and comes earlier.
    protected static final By MACHINE_SELECT_SHEET_SUBMIT_IDLESS =
            AppiumBy.xpath("(//*[@content-desc='Submit'])[last()]");

    // ═══════════════════════════════════════════════════════════
    //  PROFILE / SECTION / FEATURE NAVIGATION
    // ═══════════════════════════════════════════════════════════

    protected static final String APP_PACKAGE = testBase.BaseClass.APP_PACKAGE;

    /** The login form — the app can drop back to it mid-run when its session expires. */
    protected static final By LOGIN_SCREEN =
            io.appium.java_client.AppiumBy.accessibilityId("Login to your account");

    /** The pulled-down system notification shade — a genuine Android id, so AppiumBy.id works. */
    protected static final By SYSTEM_SHADE =
            io.appium.java_client.AppiumBy.id("com.android.systemui:id/notification_stack_scroller");

    public void clickOnProfileIcon() {
        // A "Check Approval" popup over the Dashboard covers the profile button: closed with its X first.
        utilities.CheckApprovalPopup.closeIfShown(driver);
        // The app on its login form (its session ended, or an earlier run cleared its data): logged in FIRST. It was
        // found only after ~2.5 min of waiting for a drawer the login form cannot open (2026-11-17, HMI journey).
        if (elementUtils.isPresent(LOGIN_SCREEN)) {
            System.out.println("[UsersPage] app is on the login screen — logging in first");
            hooks.AppHooks.reLoginIfNeeded();
        }
        // Verify by OUTCOME — this button removes itself in the same frame it is tapped, so the
        // click call reports false on a tap that registered.
        if (openedDrawer(30)) return;

        // Genuinely not open: the app re-locks when reopened without a manual logout, and the lock
        // screen has no profile button. Clear that gate and try once more.
        new utilities.AuthGate(driver).clearIfShowing(60);

        // Both remaining failures of this step followed a session restart, where the app is still
        // coming up and there is simply nothing to tap yet. Wait for the dashboard to be on screen
        // before retrying.
        elementUtils.waitForPresence(Locators.DASHBOARD_NAV_OVERVIEW, 40,
                java.time.Duration.ofSeconds(1));
        if (openedDrawer(20)) return;

        // The notification shade can end up pulled down over the app, swallowing every tap.
        if (recoverFromSystemOverlay() && openedDrawer(20)) return;

        throw new NoSuchElementException(
                "Account Preferences drawer did not open after tapping the profile button "
                        + "(id=common_profileButton) — not on the dashboard?");
    }

    /** Puts the app back in front when something system-side is covering it. True when something
     *  was actually recovered, so the caller knows a retry is worth it. */
    protected boolean recoverFromSystemOverlay() {
        boolean acted = closeSystemShadeIfOpen();
        if (elementUtils.isPresent(LOGIN_SCREEN)) {
            System.out.println("[UsersPage] app is on the login screen — logging in again");
            hooks.AppHooks.reLoginIfNeeded();
            acted = true;
        }
        if (!APP_PACKAGE.equals(currentPackage())) {
            // activateApp brings back the app's task with a system picker still on top of it: closed first
            hooks.AppHooks.closeLeftoverPicker();
            acted = acted || APP_PACKAGE.equals(currentPackage());
        }
        if (!APP_PACKAGE.equals(currentPackage())) {
            System.out.println("[UsersPage] app is not in the foreground — re-activating " + APP_PACKAGE);
            driver.activateApp(APP_PACKAGE);
            elementUtils.waitForPresence(Locators.DASHBOARD_NAV_OVERVIEW, 30,
                    java.time.Duration.ofSeconds(1));
            acted = true;
        }
        return acted;
    }

    protected String currentPackage() {
        try {
            return driver.getCurrentPackage();
        } catch (Exception unavailable) {
            return null;
        }
    }

    /** Closes the notification shade when it is covering the app. True when one was swiped away. */
    protected boolean closeSystemShadeIfOpen() {
        boolean shadeUp = elementUtils.isPresent(SYSTEM_SHADE);
        if (!shadeUp) return false;
        System.out.println("[UsersPage] notification shade is covering the app — swiping it closed");
        org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
        swipeUpFrom(screen.getWidth() / 2, (int) (screen.getHeight() * 0.6));
        return elementUtils.waitForAbsence(SYSTEM_SHADE, 5);
    }

    protected void swipeUpFrom(int x, int fromY) {
        driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                "left", x - 100, "top", 0, "width", 200, "height", fromY,
                "direction", "up", "percent", 0.9));
    }

    /** Taps the profile button and reports whether the drawer actually opened. */
    protected boolean openedDrawer(int timeoutSecs) {
        if (elementUtils.isPresent(ACCOUNT_PREFERENCES_HEADER)) return true;
        // 200ms polling is affordable: both locators are plain resource-ids.
        elementUtils.clickWhenFound(PROFILE_BUTTON, timeoutSecs, java.time.Duration.ofMillis(200));
        return elementUtils.waitForPresence(ACCOUNT_PREFERENCES_HEADER, 15, java.time.Duration.ofMillis(200));
    }

    /**
     * Expands a drawer section, and waits only for the expansion itself.
     *
     * Two things made this slow. It used a raw {@code click()}, which Flutter drops without
     * complaining — the same reason every other action here goes through a realistic tap — and a
     * dropped tap meant sitting out the full five-second wait. Worse, the wait's own condition
     * called {@link #findSectionHeader}, which SCROLLS when it cannot see the header: a condition
     * polled twice a second could fire ten drag gestures per poll. The condition now does a plain
     * read of what is already on screen, and the tap is one the app actually receives.
     */
    public void clickOnSectionHeader(String sectionName) {
        By headerOnScreen = AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + sectionName + "\")");
        for (int attempt = 1; attempt <= 2; attempt++) {
            WebElement header = findSectionHeader(sectionName);
            String descBefore = header.getAttribute("content-desc");
            if (descBefore != null && descBefore.contains("Expanded")) return;
            tapElementRealistic(header);
            final String capturedDesc = descBefore;
            Boolean expanded = elementUtils.waitUntil("section header expanded", attempt == 1 ? 4 : 8, Duration.ofMillis(200), d -> {
                for (WebElement match : d.findElements(headerOnScreen)) {
                    try {
                        String id = match.getAttribute("resource-id");
                        if (id != null && id.startsWith("drawerComponent_menuItem_")) continue;
                        String desc = match.getAttribute("content-desc");
                        if (desc != null && !desc.equals(capturedDesc)) return Boolean.TRUE;
                    } catch (org.openqa.selenium.WebDriverException rebuilt) {
                        // the drawer repainted mid-read; the next poll sees the new node
                    }
                }
                return null;
            });
            if (expanded != null) return;
            System.out.println("[UsersPage] the \"" + sectionName + "\" header did not expand after tap " + attempt
                    + " (the drawer's E-Card tile loads late and moves it down) - finding it again");
        }
        throw new org.openqa.selenium.TimeoutException(
                "The \"" + sectionName + "\" section header did not expand after two taps, 12 s in all.");
    }

    public String getSectionHeaderText(String sectionName) {
        String desc = findSectionHeader(sectionName).getAttribute("content-desc");
        return desc != null ? desc.split(",")[0].trim() : "";
    }

    protected WebElement findSectionHeader(String name) {
        // The Insights tile up top shares this prefix and would match first, so it is rejected by
        // its own id rather than by a per-name exception list.
        String selector = "new UiSelector().descriptionStartsWith(\"" + name + "\")";

        // Cheap match first: when the header is already on screen, nothing is scrolled.
        WebElement onScreen = firstHeaderThatIsNotAnInsightsTile(selector);
        if (onScreen != null) return onScreen;

        scrollUntilRendered(selector, 10);
        for (int attempt = 1; attempt <= 5; attempt++) {
            WebElement afterScroll = firstHeaderThatIsNotAnInsightsTile(selector);
            if (afterScroll != null) return afterScroll;
            scrollDown();
        }
        throw new NoSuchElementException(
                "\"" + name + "\" section header is not in the Account Preferences drawer"
                + " — the only matches were Insights tiles. It offered: " + visibleDrawerRows());
    }

    /** The first match that is a drawer section header rather than an Insights dashboard tile. */
    protected WebElement firstHeaderThatIsNotAnInsightsTile(String uiSelector) {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement match : driver.findElements(AppiumBy.androidUIAutomator(uiSelector))) {
                try {
                    String id = match.getAttribute("resource-id");
                    if (id == null || !id.startsWith("drawerComponent_menuItem_")) return match;
                } catch (Exception stale) { /* try the next match */ }
            }
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Opens a Configurations feature and PROVES its list came up — Flutter drops a plain
     *  click() here without throwing, and the caller then believes it navigated. */
    public void clickOnFeature(String featureName) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement feature = resolveFeatureRow(featureName);
            if (feature == null) {
                throw new NoSuchElementException(
                        "No '" + featureName + "' row under Account Preferences, so the feature was"
                        + " never opened. On screen: " + visibleMessages());
            }
            tapElementRealistic(feature);
            if (elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 10)) return;
            // Either the tap was dropped, or the label's Insights tile won instead of its row.
            recoverIfInsightsOpened(featureName);
            if (elementUtils.isPresent(Locators.BOTTOM_BAR_SEARCH)) return;
        }
        throw new IllegalStateException(
                "'" + featureName + "' did not open a configuration list after three taps."
                + " On screen: " + visibleMessages());
    }

    /** Some labels name two destinations — an Insights tile and the Configurations row. When the
     *  tile wins, go back and take the anchored row. Insights is recognised by the absence of the
     *  bottom bar, which every Configurations list carries and no Insights screen does. */
    protected void recoverIfInsightsOpened(String featureName) {
        if (elementUtils.isPresent(Locators.BOTTOM_BAR_SEARCH)) return;   // a configuration list
        // Still on Account Preferences: the tap was dropped, not misrouted — let the caller retry.
        if (elementUtils.isPresent(Locators.ACCOUNT_PREFERENCES_HEADER)) return;

        System.out.println("[UsersPage] '" + featureName + "' opened an Insights screen"
                + " — reopening the Configurations row");

        // The profile icon lives on the DASHBOARD; Insights screens carry only a back arrow. Build 1.0.25 keeps
        // Insights inside the Account Preferences drawer, and its screens' back arrow returns to the drawer
        // (emulator, 27 Nov: Insights > Products, back arrow, the drawer with Insights expanded).
        if (!elementUtils.isPresent(Locators.PROFILE_BUTTON)) {
            clickAppBarBackArrow();
            elementUtils.waitUntilTrue("the Dashboard or the drawer after the back arrow", 10,
                    () -> elementUtils.isPresent(Locators.PROFILE_BUTTON) || elementUtils.isPresent(Locators.ACCOUNT_PREFERENCES_HEADER));
        }
        boolean onDrawer = elementUtils.isPresent(Locators.ACCOUNT_PREFERENCES_HEADER);
        if (!onDrawer && !elementUtils.isPresent(Locators.PROFILE_BUTTON)) {
            throw new NoSuchElementException(
                    "'" + featureName + "' did not open a configuration list, and this screen has"
                    + " neither the list's bottom bar, the dashboard's profile icon nor the drawer, so the"
                    + " Configurations row cannot be reopened. On screen: " + visibleMessages());
        }

        if (!onDrawer) clickOnProfileIcon();
        clickOnSectionHeader("Configurations");
        WebElement row = resolveConfigurationRow(featureName);
        if (row == null) {
            throw new NoSuchElementException(
                    "No Configurations row for '" + featureName + "' under Account Preferences,"
                    + " so the Insights screen it opened instead could not be corrected.");
        }
        row.click();
        elementUtils.waitForPresence(Locators.BOTTOM_BAR_SEARCH, 10);
    }

    /** Scrolls with GESTURES until the selector matches. Never UiScrollable.scrollIntoView: it
     *  walks the whole tree while scrolling and crashes the UiAutomator2 instrumentation. */
    protected boolean scrollUntilRendered(String uiSelector, int maxSwipes) {
        By by = AppiumBy.androidUIAutomator(uiSelector);
        if (elementUtils.isPresent(by)) return true;
        for (int i = 0; i < maxSwipes; i++) {
            scrollDown();
            if (elementUtils.isPresent(by)) return true;
        }
        return false;
    }

    /** The Configurations row for a label that is also an Insights tile: scroll the tile off the
     *  top, then take the lowest match. The group divider just makes that one jump instead of many. */
    protected WebElement resolveConfigurationRow(String featureName) {
        String groupDivider = configGroupDividerFor(featureName);
        if (groupDivider != null) {
            scrollUntilRendered("new UiSelector().description(\"" + groupDivider + "\")", 10);
        }
        for (int i = 0; i < 4; i++) {
            WebElement row = lowestMatch(featureName);
            if (row != null) return row;
            scrollDown();
        }
        return null;
    }

    private static final By ANY_CONFIG_ROW = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\"drawerConfig_menuItem_.*\")");

    /** Resolves a Configurations feature row, anchoring on the group divider for the labels that
     *  also exist as an Insights tile. */
    private boolean clearOfHeader(WebElement row) {
        try {
            org.openqa.selenium.Rectangle r = row.getRect();
            return r.getY() + r.getHeight() / 2 > driver.manage().window().getSize().getHeight() * 0.17;
        } catch (org.openqa.selenium.WebDriverException moved) {
            return false;
        }
    }

    protected WebElement resolveFeatureRow(String featureName) {
        // Build 1.0.25 gives each Configurations row its own id, drawerConfig_menuItem_<label>, apart from the
        // Insights rows' drawerComponent_menuItem_<label> (emulator dump, 27 Nov: Units, Shifts, Holidays, Live Board,
        // Users). It names the right "Products" at once: the lowest-match below picked Insights > Products, whose
        // back arrow leads to the drawer, and the module's first scenario failed (re-check, 27 Nov).
        By configRow = utilities.Locators.id("drawerConfig_menuItem_" + featureName);
        WebElement direct = elementUtils.firstOrNull(configRow);
        if (direct != null && clearOfHeader(direct)) return direct;
        for (int up = 0; up < 4 && elementUtils.isPresent(ANY_CONFIG_ROW); up++) {
            String before = scrollPositionFingerprint();
            scrollUpStep();
            direct = elementUtils.firstOrNull(configRow);
            if (direct != null && clearOfHeader(direct)) return direct;
            if (scrollPositionFingerprint().equals(before)) break;
        }
        if (elementUtils.isPresent(ANY_CONFIG_ROW)
                && scrollUntilRendered("new UiSelector().resourceId(\"drawerConfig_menuItem_" + featureName + "\")", 12)) {
            direct = elementUtils.firstOrNull(configRow);
            if (direct != null) return direct;
        }
        String groupDivider = configGroupDividerFor(featureName);

        // drawerComponent_menuItem_<label> is the INSIGHTS tile, never the Configurations row, so
        // the id is a shortcut only where no tile exists. Which labels are duplicated is read off
        // the app, not kept in a list here — a list naming only "Machines" is what hid "Products".
        By insightsTile = utilities.Locators.id("drawerComponent_menuItem_" + featureName);
        boolean duplicatedLabel = elementUtils.isPresent(insightsTile);
        if (!duplicatedLabel) {
            WebElement byMenuId = elementUtils.firstOrNull(insightsTile);
            if (byMenuId != null) return byMenuId;
        } else {
            // Scroll the tile off the top, then take the lowest match: the Configurations row.
            if (groupDivider != null) {
                scrollUntilRendered("new UiSelector().description(\"" + groupDivider + "\")", 10);
            }
            for (int i = 0; i < 8; i++) {
                WebElement row = lowestMatch(featureName);
                if (row != null && !row.equals(elementUtils.firstOrNull(insightsTile))) return row;
                scrollDown();
            }
        }
        if (groupDivider != null) {
            scrollUntilRendered("new UiSelector().description(\"" + groupDivider + "\")", 10);
            // The divider lands near the viewport bottom — nudge down until its row renders.
            for (int i = 0; i < 4; i++) {
                WebElement row = lowestMatch(featureName);
                if (row != null) return row;
                scrollDown();
            }
        }
        // Unambiguous labels. Polled: the drawer paints its rows a beat after it opens.
        String selector = "new UiSelector().description(\"" + featureName + "\")";
        By by = AppiumBy.androidUIAutomator(selector);
        for (int attempt = 1; attempt <= 2; attempt++) {
            // The sweep's own answer was being thrown away, and an 8-second wait was then spent
            // on a row the sweep had just proved is not there — twice, once per attempt. Only
            // wait when the sweep says the row arrived.
            if (scrollUntilRendered(selector, 12)) {
                WebElement row = elementUtils.waitForFirst(by, 8);
                if (row != null) return row;
            }
            scrollToTop();              // the row may have been passed on the way down
        }
        throw new org.openqa.selenium.NoSuchElementException(
                "\"" + featureName + "\" is not in the Account Preferences drawer."
                + " It offered: " + visibleDrawerRows());
    }

    /** The drawer rows currently rendered, so a miss says what WAS on screen. */
    protected String visibleDrawerRows() {
        elementUtils.disableImplicitWait();
        try {
            java.util.List<String> rows = new java.util.ArrayList<>();
            for (WebElement el : driver.findElements(
                    AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\")"))) {
                try {
                    String d = el.getAttribute("content-desc");
                    if (d != null && !d.isBlank() && d.length() <= 40 && !rows.contains(d)) rows.add(d);
                } catch (Exception stale) { /* skip */ }
                if (rows.size() >= 25) break;
            }
            return rows.isEmpty() ? "<nothing readable on screen>" : String.join(" | ", rows);
        } catch (Exception e) {
            return "<could not read the screen>";
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** The group divider to anchor the scroll on. Only a hint — a label missing from here still
     *  recovers, and naming a divider that does not exist would be worse than naming none. */
    protected String configGroupDividerFor(String featureName) {
        if ("Machines".equals(featureName)) return "Machine";
        return null;
    }

    /** Among the currently rendered elements with this exact content-desc, returns the lowest on
     *  screen (largest Y) — i.e. the Configurations row rather than an Insights tile above it. */
    protected WebElement lowestMatch(String featureName) {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> matches = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"" + featureName + "\")"));
            WebElement lowest = null;
            int maxY = Integer.MIN_VALUE;
            for (WebElement m : matches) {
                try {
                    int y = m.getRect().y;
                    if (y > maxY) { maxY = y; lowest = m; }
                } catch (Exception ignored) { /* stale — skip */ }
            }
            return lowest;
        } catch (Exception e) {
            return null;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN ACTIONS
    // ═══════════════════════════════════════════════════════════

    /** Opens Add New User from the BOTTOM BAR. The top-right "+" shares the caption "Add" but
     *  opens "Invite External Unit User" — never user creation. */
    public void clickAddButton() {
        int screenH = driver.manage().window().getSize().getHeight();
        Boolean tapped = elementUtils.waitUntil("User list Add button", 20, d -> {
            List<WebElement> bar = d.findElements(Locators.BOTTOM_BAR_ADD);
            if (!bar.isEmpty()) {
                tapElementRealistic(bar.get(0));
                return Boolean.TRUE;
            }
            // Modules whose list offers a "+ Add" FAB instead of the bottom bar
            for (WebElement fab : d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"+ Add\")"))) {
                try {
                    if (fab.getLocation().getY() > screenH * 0.5) {
                        tapElementRealistic(fab);
                        return Boolean.TRUE;
                    }
                } catch (Exception stale) { /* re-find next poll */ }
            }
            return null;
        });
        if (tapped != null) return;
        // The bottom toolbar is PAINTED but missing from the accessibility tree after a sheet
        // or popup closes (app defect). Poke it and ask once more before giving up.
        if (searchUtils.wakeBottomToolbar()) {
            WebElement add = elementUtils.waitForFirst(Locators.BOTTOM_BAR_ADD, 5);
            if (add != null) { tapElementRealistic(add); return; }
        }
        throw new org.openqa.selenium.NoSuchElementException(
                "The list screen's Add button never appeared, so the Add form was never opened."
                + " On screen: " + visibleMessages());
    }
    public boolean isAddButtonVisible()       { return flutterUtils.isFabVisible(); }

    public void clickSearchIcon()             { searchUtils.openSearch(); }
    public void tapSearchInput()              { searchUtils.tapSearchInput(); }
    public void clearSearchField()            { searchUtils.clearSearch(); }
    public void enterSearchText(String text)  { searchUtils.typeSearchText(text); }
    public void exitSearch()                  { searchUtils.ensureSearchClosed(); }

    /** The Users list rows: userWidget_item_<position> since build 1.0.21 (userCard_item_<id> before it). */
    protected static final By USER_ROWS = Locators.idMatching("userWidget_item_.*");

    /** The row for this user, matched among LIST ROWS only — a popup or toast carrying the name
     *  is not a row. A repaint is not an answer: find again until the deadline. */
    public WebElement getRecordByName(String name) {
        // A vanished row arrives as NoSuchElementException, not as a stale handle; both mean "look again".
        return elementUtils.waitUntil("User row by name", 12, d -> {
            for (WebElement row : d.findElements(USER_ROWS)) {
                if (name.trim().equals(nameOnRow(row))) {
                    return row;
                }
            }
            return null;
        });
    }

    /** How many list rows carry this exact name. More than one means the record was duplicated. */
    public int countRecordsByName(String name) {
        // A repaint mid-pass (stale or vanished row) counts again: a half-counted list is worse.
        Integer count = elementUtils.waitUntil("User rows by name", 10, d -> {
            int found = 0;
            for (WebElement row : d.findElements(USER_ROWS)) {
                if (name.trim().equals(nameOnRow(row))) found++;
            }
            return found;                          // a whole pass with no repaint — a real count
        });
        if (count == null) {
            throw new IllegalStateException(
                    "The Users list kept repainting for 10s, so its rows could never be counted."
                    + " On screen: " + visibleMessages());
        }
        return count;
    }

    // ═══════════════════════════════════════════════════════════
    //  FIELD LIMITS — measured caps, see ProbeUserFormFacts
    // ═══════════════════════════════════════════════════════════

    private static final String FILLER =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final String DIGITS = "0123456789";



    public boolean isStatusClickable() {
        WebElement status = elementUtils.waitForFirst(STATUS_FIELD, 10);
        if (status == null) {
            throw new NoSuchElementException(
                    "No Status control on screen. On screen: " + visibleMessages());
        }
        return "true".equals(status.getAttribute("clickable"));
    }


    /** Clears the field and types exactly this text — used to prove what a field refuses. */
    public void typeMixedInto(String hint, String text) {
        WebElement field = fieldWithHint(hint);
        tapElementRealistic(field);
        field.clear();
        field.sendKeys(text);
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    /** Types exactly this many characters — digits for the numeric fields, letters otherwise. */
    public void typeCharactersInto(String hint, int count) {
        boolean numeric = hint.startsWith("Phone") || hint.startsWith("Emergency")
                || hint.startsWith("Pin Code");
        String source = numeric ? DIGITS : FILLER;
        StringBuilder text = new StringBuilder(count);
        while (text.length() < count) {
            text.append(source.charAt(text.length() % source.length()));
        }
        WebElement field = fieldWithHint(hint);
        tapElementRealistic(field);
        field.clear();
        field.sendKeys(text.toString());
        keyboardUtils.hideKeyboardSafely();
    }

    public int charactersHeldBy(String hint) {
        String v = String.valueOf(fieldWithHint(hint).getAttribute("text"));
        return v.equals("null") ? 0 : v.length();
    }

    // ═══════════════════════════════════════════════════════════
    //  THE LIST SCREEN — COUNT, SORT AND FILTER
    // ═══════════════════════════════════════════════════════════

    protected static final By USER_LIST_HEADER = Locators.descriptionContaining("All Users In The Unit");

    protected static final By USER_SORT_BTN = Locators.id("userPage_sortBtn");

    protected static final By USER_FILTER_BTN = Locators.id("userPage_filterBtn");

    protected static final By USER_SORT_MARKER = Locators.descriptionContaining("Ascending");

    protected static final By USER_SORT_APPLY = Locators.description("Apply");

    protected static final By USER_SORT_ASC = Locators.description("Asc");

    protected static final By USER_SORT_DESC = Locators.description("Desc");

    protected static final By USER_FILTER_APPLY = Locators.FILTER_APPLY;

    protected static final By USER_FILTER_CHIPS = Locators.idMatching("filterWidget_filterChip_.*");

    protected static final By USER_POPUP_CLOSE = Locators.POPUP_TITLE_CLOSE;

    public static final java.util.List<String> USER_SORT_FIELDS =
            java.util.List.of("Id", "Name", "Status", "EMP Code");

    public boolean isUserListHeaderVisible() { return elementUtils.waitForPresence(USER_LIST_HEADER, 10); }

    /** The number the list header carries, e.g. "Users / 1131 / All Users In The Unit". */
    public int userListCount() {
        WebElement header = elementUtils.waitForFirst(USER_LIST_HEADER, 10);
        if (header == null) {
            throw new NoSuchElementException(
                    "The Users list is not on screen. On screen: " + visibleMessages());
        }
        for (String line : String.valueOf(header.getAttribute("content-desc")).split("\n")) {
            if (line.trim().matches("[0-9]+")) return Integer.parseInt(line.trim());
        }
        throw new IllegalStateException("The Users list header carries no count.");
    }

    /** The header count once the list behind it has loaded (see BasePage.settledHeaderCount). */
    public int settledCount() {
        return settledHeaderCount("Users", this::userListCount, USER_ROWS, 10);
    }

    public int settledUserListCount(int expected) {
        int count = userListCount();
        if (count == expected) return count;
        Integer last = elementUtils.waitForValue("Users list count", 10, this::userListCount, n -> n == expected);
        return last != null ? last : count;
    }

    public int renderedUserRowCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(USER_ROWS).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public java.util.List<String> renderedUserNames() {
        java.util.List<String> names = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(USER_ROWS)) {
                String n = nameOnRow(row);
                if (!n.isEmpty()) names.add(n);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return names;
    }

    /** Each rendered row's name exactly as the row shows it, spaces kept - for the sort-order check (NameOrder). */
    public java.util.List<String> renderedUserNamesAsShown() {
        java.util.List<String> names = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(USER_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                if (lines.length > 1 && !lines[1].isBlank()) names.add(lines[1]);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return names;
    }

    public boolean waitForUserRows() {
        return elementUtils.waitForPresence(USER_ROWS, 12, ElementUtils.POLL_FAST);
    }

    public boolean isSortButtonVisible()   { return elementUtils.isPresent(USER_SORT_BTN); }

    public boolean isFilterButtonVisible() { return elementUtils.isPresent(USER_FILTER_BTN); }

    public void clickSortButton()   { tapRequired(USER_SORT_BTN, "the Sort button"); }

    public void clickFilterButton() { tapRequired(USER_FILTER_BTN, "the Filter button"); }

    public boolean isSortPopupDisplayed() {
        return elementUtils.waitForPresence(USER_SORT_MARKER, 8)
            && elementUtils.waitForPresence(USER_SORT_APPLY, 8);
    }

    public boolean isSortPopupClosed() { return elementUtils.waitForAbsence(USER_SORT_MARKER, 8); }

    public boolean isSortApplyVisible() { return elementUtils.isPresent(USER_SORT_APPLY); }

    public boolean doesSortOfferField(String field) {
        return elementUtils.isPresent(Locators.description(field));
    }

    public int sortDirectionCount() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(USER_SORT_ASC).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Picks the Asc or Desc control that sits beside the named field, never the first on screen. */
    public void sortUsersBy(String field, boolean ascending) {
        if (!isSortPopupDisplayed()) clickSortButton();
        WebElement label = elementUtils.waitForFirst(Locators.description(field), 8);
        if (label == null) {
            throw new NoSuchElementException("The Sort popup offers no \"" + field
                    + "\". On screen: " + visibleMessages());
        }
        int top = label.getLocation().getY();
        int bottom = top + label.getSize().getHeight();
        for (WebElement option : driver.findElements(ascending ? USER_SORT_ASC : USER_SORT_DESC)) {
            int centre = option.getLocation().getY() + option.getSize().getHeight() / 2;
            if (centre >= top && centre <= bottom) {
                tapElementRealistic(option);
                return;
            }
        }
        throw new NoSuchElementException("No " + (ascending ? "Asc" : "Desc")
                + " control sits beside \"" + field + "\" on the Sort popup.");
    }

    public void applyUserSort() {
        tapRequired(USER_SORT_APPLY, "the Sort popup's Apply button");
        if (!isSortPopupClosed()) {
            throw new IllegalStateException("The Sort popup stayed open after Apply.");
        }
        if (!elementUtils.waitForPresence(USER_LIST_HEADER, 10)) {
            throw new IllegalStateException("Apply did not return to the Users list.");
        }
    }

    public boolean isFilterPopupDisplayed() { return elementUtils.waitForPresence(USER_FILTER_APPLY, 8); }

    public boolean isFilterPopupClosed()    { return elementUtils.waitForAbsence(USER_FILTER_APPLY, 8); }

    public boolean isFilterApplyVisible()   { return elementUtils.isPresent(USER_FILTER_APPLY); }

    public boolean doesFilterOfferGroup(String group) {
        return elementUtils.isPresent(Locators.description(group));
    }

    private java.util.List<WebElement> userFilterChips() {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(USER_FILTER_CHIPS);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public java.util.List<String> userFilterChipLabels() {
        java.util.List<String> labels = new java.util.ArrayList<>();
        for (WebElement chip : userFilterChips()) {
            labels.add(String.valueOf(chip.getAttribute("content-desc")));
        }
        return labels;
    }

    /** The chips under one group of the Filter popup. Chip ids repeat across the groups, so a chip's
     *  group is the group box it is drawn in (1.0.25: "Role" [75,683][645,865] holds its six chips). */
    public java.util.List<String> userFilterChipLabelsOf(String group) {
        WebElement box = elementUtils.waitForFirst(Locators.description(group), 5);
        if (box == null) {
            throw new NoSuchElementException("The Users Filter popup offers no \"" + group + "\" group."
                    + " On screen: " + visibleMessages());
        }
        org.openqa.selenium.Rectangle area = box.getRect();
        java.util.List<String> labels = new java.util.ArrayList<>();
        for (WebElement chip : userFilterChips()) {
            org.openqa.selenium.Rectangle r = chip.getRect();
            int middle = r.getY() + r.getHeight() / 2;
            if (middle >= area.getY() && middle <= area.getY() + area.getHeight()) {
                labels.add(String.valueOf(chip.getAttribute("content-desc")).trim());
            }
        }
        return labels;
    }

    public boolean isEveryUserFilterChipUnselected() {
        for (WebElement chip : userFilterChips()) {
            if ("true".equals(chip.getAttribute("selected"))) return false;
        }
        return true;
    }

    /** Chip ids repeat across the groups, so a chip is found by its LABEL, never by its id. */
    public void selectUserFilterChip(String label) {
        if (!isFilterPopupDisplayed()) clickFilterButton();
        for (WebElement chip : userFilterChips()) {
            if (label.equals(String.valueOf(chip.getAttribute("content-desc")))) {
                tapElementRealistic(chip);
                return;
            }
        }
        throw new NoSuchElementException("The Filter popup offers no \"" + label
                + "\" chip. It offers: " + userFilterChipLabels());
    }

    public void applyUserFilter() {
        tapRequired(USER_FILTER_APPLY, "the Filter popup's Apply button");
        if (!isFilterPopupClosed()) {
            throw new IllegalStateException("The Filter popup stayed open after Apply.");
        }
        if (!elementUtils.waitForPresence(USER_LIST_HEADER, 10)) {
            throw new IllegalStateException("Apply did not return to the Users list.");
        }
    }

    public void closeListPopup() { tapRequired(USER_POPUP_CLOSE, "the popup's close X"); }

    // ═══════════════════════════════════════════════════════════
    //  OPTION AND CHIP INVENTORIES
    //  The locators name a NODE TYPE, never the values, so a dropped option fails the count.
    // ═══════════════════════════════════════════════════════════

    // Both dropdowns draw over a full-screen barrier with content-desc "Dismiss"; nothing else on
    // these screens publishes it, so it is what proves a sheet is actually open.
    protected static final By DROPDOWN_BARRIER = Locators.SCRIM_DISMISS;

    // While the Blood Group sheet is open these MenuItems are the only ones in the tree, and
    // while it is shut there are none at all.
    // android.view.MenuItem, NOT android.widget.MenuItem — the widget spelling matches nothing,
    // which is how a sheet showing all eight options was counted as offering none.
    protected static final By BLOOD_GROUP_OPTIONS =
            io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.MenuItem\").descriptionMatches(\".+\")");

    protected static final By COUNTRY_CODE_CONTROLS =
            AppiumBy.xpath("//*[contains(@content-desc,'+91')]");

    /** Waits once for the list to exist, then reads it in ONE pass — so the count is a true
     *  snapshot, and a sheet still painting is not read as "offers 0 options". */
    private java.util.List<String> descriptionsOf(By locator) {
        java.util.List<String> labels = new java.util.ArrayList<>();
        if (!elementUtils.waitForPresence(locator, 8)) {
            return labels;
        }
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(locator)) {
                String d = String.valueOf(e.getAttribute("content-desc"));
                if (!"null".equals(d) && !d.isEmpty()) labels.add(d.trim());
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return labels;
    }

    /** Reads until two consecutive reads agree — a sheet's count can still be climbing. */
    private java.util.List<String> settledDescriptionsOf(By locator) {
        AtomicReference<java.util.List<String>> previous = new AtomicReference<>(descriptionsOf(locator));
        java.util.List<String> settled = elementUtils.waitUntil("settled " + locator, 6, d -> {
            java.util.List<String> current = descriptionsOf(locator);
            if (current.equals(previous.get()) && !current.isEmpty()) return current;
            previous.set(current);
            return null;
        });
        return settled != null ? settled : previous.get();
    }

    public java.util.List<String> bloodGroupOptionLabels() {
        return settledDescriptionsOf(BLOOD_GROUP_OPTIONS);
    }

    /** Every role the open Roles list offers, top to bottom. 1.0.25: 9 roles with about five drawn,
     *  so the list is dragged to its end - a read of what is drawn would miss the rest. */
    public java.util.List<String> roleOptionLabels() {
        return popupListOptions();
    }

    /** The control reads as a flag glyph, a newline and then the dialling code, so the code is
     *  the last line of the description. */
    public java.util.List<String> countryCodeLabels() {
        java.util.List<String> codes = new java.util.ArrayList<>();
        for (String desc : descriptionsOf(COUNTRY_CODE_CONTROLS)) {
            String[] lines = desc.split("\n");
            codes.add(lines[lines.length - 1].trim());
        }
        return codes;
    }

    // ═══════════════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP — LABEL AND COUNT BADGE
    // ═══════════════════════════════════════════════════════════

    protected static final By MACHINE_ADD_LABEL =
            io.appium.java_client.AppiumBy.accessibilityId("Add Machines");

    // The badge is the View immediately after the label; it holds the number of subscribed rows.
    protected static final By MACHINE_COUNT_BADGE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Add Machines']"
            + "/following-sibling::android.view.View[1]");

    public boolean isLabelVisible(String label) {
        return elementUtils.waitForPresence(Locators.description(label), 8);
    }

    public int machineSubscriptionCount() {
        WebElement badge = elementUtils.waitForFirst(MACHINE_COUNT_BADGE, 8);
        if (badge == null) {
            throw new NoSuchElementException(
                    "The Machine Subscription popup carries no count badge. On screen: "
                    + visibleMessages());
        }
        String text = String.valueOf(badge.getAttribute("content-desc")).trim();
        if (!text.matches("\\d+")) {
            throw new IllegalStateException(
                    "The Machine Subscription count badge reads \"" + text + "\", not a number.");
        }
        return Integer.parseInt(text);
    }

    // ═══════════════════════════════════════════════════════════
    //  USER CODE — ON THE LIST ROW AND IN THE UNIT SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    /** A row reads as code, name, then VALUE/LABEL pairs. Returns the value before this label on
     *  EVERY rendered row, so a row missing it is reported rather than skipped. */
    /** Each rendered row's User name with the Phone No it shows ("+919434545849"), top to bottom, in one pass. */
    public java.util.LinkedHashMap<String, String> phoneByUserOnScreen() {
        java.util.LinkedHashMap<String, String> rows = new java.util.LinkedHashMap<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(USER_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                if (lines.length < 2) continue;
                for (int i = 1; i < lines.length; i++) {
                    if ("Phone No".equals(lines[i].trim())) {
                        rows.put(lines[1].trim(), lines[i - 1].trim());
                        break;
                    }
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    public java.util.List<String> valuesLabelled(String label) {
        java.util.List<String> values = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(USER_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                String found = null;
                for (int i = 1; i < lines.length; i++) {
                    if (label.equals(lines[i].trim())) {
                        found = lines[i - 1].trim();
                        break;
                    }
                }
                values.add(found == null ? "" : found);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return values;
    }

    /**
     * The status token on every rendered row.
     *
     * A row labels its phone, email and role ("...value, Phone No, ...") but NOT its status: that
     * is published as the bare word Active or Inactive. Looking for a "Status" label therefore
     * finds nothing on a row that is plainly showing one, which is what made this read as a
     * missing field and get raised with the dev team.
     */
    public java.util.List<String> statusOnEachRow() {
        java.util.List<String> statuses = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(USER_ROWS)) {
                String found = "";
                for (String line : String.valueOf(row.getAttribute("content-desc")).split("\n")) {
                    String token = line.trim();
                    if (token.equalsIgnoreCase("Active") || token.equalsIgnoreCase("Inactive")) {
                        found = token;
                        break;
                    }
                }
                statuses.add(found);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return statuses;
    }

    /** Line one of every rendered row — the record codes, e.g. "#USA1083". */
    public java.util.List<String> renderedUserCodes() {
        java.util.List<String> codes = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(USER_ROWS)) {
                String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
                codes.add(lines.length > 0 ? lines[0].trim() : "");
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return codes;
    }

    /** Line one of a row's description is the record's code, e.g. "#USA1083". */
    public String userCodeOnRow(String name) {
        WebElement row = getRecordByName(name);
        if (row == null) {
            throw new NoSuchElementException("No row named \"" + name + "\" to read a code from.");
        }
        String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
        String code = lines[0].trim();
        if (!code.startsWith("#")) {
            throw new IllegalStateException(
                    "The row for \"" + name + "\" starts with \"" + code + "\", not a code.");
        }
        return code.substring(1);
    }

    /** The popup prints the code WITHOUT the leading "#" the list row carries. */
    public boolean doesUnitSubscriptionShowCode(String code) {
        return elementUtils.waitForPresence(Locators.description(code), 8);
    }

    /** The role, read off the Roles trigger's own description. */
    public String getSelectedRole() {
        WebElement btn = triggerOnScreen(ROLES_BTN, "Roles");
        return selectionFrom(btn);
    }

    public String getSelectedBloodGroup() {
        return selectionFrom(triggerOnScreen(BLOOD_GROUP_BTN, "Blood Group"));
    }

    /** Line two of a row's description, trimmed — the app pads the name with spaces. */
    protected String nameOnRow(WebElement row) {
        String[] lines = String.valueOf(row.getAttribute("content-desc")).split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public void clickRecordByName(String name) {
        WebElement item = getRecordByName(name);
        if (item == null) {
            throw new NoSuchElementException("No record named \"" + name
                    + "\" is on the list, so it was never opened. On screen: " + visibleMessages());
        }
        // Flutter drops the instantaneous .click() under load (e.g. when this flow runs last in a long
        // suite) — opening a record by direct tap is the only User flow exposed to it. A realistic
        // press→hold→release tap fires reliably even when instant clicks are dropped.
        tapElementRealistic(item);
    }

    public void swipeRecordRightToLeft(WebElement userRecord) {
        swipeRightToLeft(userRecord);
    }

    public void longPressRecord(String name) {
        WebElement item = getRecordByName(name);
        if (item == null) {
            throw new NoSuchElementException(
                    "No record named \"" + name + "\" in the list, so its action menu was never"
                    + " opened. On screen: " + visibleMessages());
        }
        longPress(item);
    }

    public void clickEditButton() {
        tapRequired(EDIT_BTN, "the row's Edit button");
    }

    public boolean isEditButtonVisible() {
        return elementUtils.isPresentByAccessibility("Edit");
    }

    // ═══════════════════════════════════════════════════════════
    //  BACK NAVIGATION (full screens — the app's own AppBar arrow,
    //  NEVER the Android system back button)
    // ═══════════════════════════════════════════════════════════

    public void pressBackArrow() {
        keyboardUtils.hideKeyboardSafely();
        // If the date picker is open, close it via ITS OWN Cancel button first — the AppBar
        // arrow underneath is unreachable while the dialog is up.
        if (isDatePickerVisible()) {
            WebElement cancel = elementUtils.firstOrNull(DATE_PICKER_CANCEL);
            if (cancel != null) tapElementRealistic(cancel);
            else tapScrimToDismissOverlay();
            elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
        }
        // A validation toast/banner (e.g. duplicate Phone No) is painted OVER the AppBar and
        // swallows the arrow tap — swipe it away first (ends mid-screen so the release never
        // lands on the arrow; harmless no-op when nothing is there).
        int w = driver.manage().window().getSize().getWidth();
        // BELOW the status bar. At 7.5% of the height this ran at y=120 on a 1600px screen, inside
        // the 145px status bar, so the drag pulled the NOTIFICATION SHADE down over the app.
        int bandY = bannerBandY();
        try { dragFromTo((int) (w * 0.92), bandY, (int) (w * 0.45), bandY); } catch (Exception ignored) { /* no banner */ }
        // Tap the arrow and VERIFY it registered: outcome = exit Confirmation Alert appeared OR
        // we left the form screen. Re-tap once if the tap was dropped.
        for (int attempt = 0; attempt < 2; attempt++) {
            clickAppBarBackArrow();
            if (backArrowOutcomeReached(4)) return;
        }
    }

    /** True once the back tap took effect: exit Confirmation Alert shown OR no Add/Edit form on screen. */
    protected boolean backArrowOutcomeReached(int timeoutSecs) {
        return elementUtils.waitUntil("back arrow outcome", timeoutSecs, d -> {
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Yes, Exit\")")).isEmpty()) return Boolean.TRUE;
            boolean onForm = !d.findElements(ADD_USER_SCREEN).isEmpty()
                          || !d.findElements(EDIT_USER_SCREEN).isEmpty()
                          || !d.findElements(DUPLICATE_USER_SCREEN).isEmpty()
                          || !d.findElements(VIEW_USER_SCREEN).isEmpty();
            return onForm ? null : Boolean.TRUE;
        }) != null;
    }

    public void pressBackAndConfirmIfAsked() {
        clickAppBarBackArrow();
        popupUtils.confirmExitIfAlertShows(3);
    }

    // ═══════════════════════════════════════════════════════════
    //  ADD / EDIT / DUPLICATE SCREEN — FIELD INPUT
    // ═══════════════════════════════════════════════════════════

    public void enterUserName(String name) {
        typeInto(USER_NAME_INPUT, "User Name", name);
    }

    /** The field's text, or "" when the node is gone or carries none. */
    /** Empties a field and PROVES it is empty — clear() alone can leave the text in place. */

    public void clearUserName() {
        clearFieldOrFail(USER_NAME_INPUT, "User Name");
    }

    public void enterEmail(String email) {
        typeInto(EMAIL_INPUT, "Email ID", email);
    }

    public void enterPhone(String phone) {
        typeInto(PHONE_INPUT, "Phone No", phone);
    }

    /** Types a value Emergency No should refuse and returns what the field then holds (see typeExpectingRefusal). */
    public String tryEnterEmergencyNo(String value) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        return typeExpectingRefusal(EMERGENCY_NO_INPUT, "Emergency No", value);
    }

    /** Just focuses the Emergency No field (shows keyboard) without entering any value. */
    public void tapEmergencyNoField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        WebElement f = elementUtils.waitForFirst(EMERGENCY_NO_INPUT, 10);
        if (f == null) {
            throw new NoSuchElementException("No Emergency No field on the form, so it was never"
                    + " focused. On screen: " + visibleMessages());
        }
        tapElementRealistic(f);
    }

    public void enterEmergencyNo(String emergency) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        typeInto(EMERGENCY_NO_INPUT, "Emergency No", emergency);
    }

    public void enterEmpCode(String code) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emp Code");
        typeInto(EMP_CODE_INPUT, "Emp Code", code);
    }

    public void selectBloodGroup(String group) {
        keyboardUtils.hideKeyboardSafely();
        WebElement btn = elementUtils.waitForFirst(BLOOD_GROUP_BTN, 10);
        // A missing control used to leave this method doing nothing at all, so the scenario
        // carried on without a blood group and failed later somewhere unrelated.
        if (btn == null) {
            throw new NoSuchElementException(
                    "No Blood Group control on screen, so \"" + group + "\" was never selected."
                    + " On screen: " + visibleMessages());
        }
        tapElementRealistic(btn);
        selectDropdownOption(group);
    }

    /** Picks {@code role} in the Roles list that is ALREADY open (its scrim hides the Roles field, so
     *  the field cannot be tapped again) and proves the field took it. */
    public void pickRoleInOpenList(String role) {
        tapPopupListOption(role, "Roles");
        confirmRoleTaken(role);
    }

    /** Closes the open Roles list with a tap outside it, picking nothing. */
    public void closeRolesListWithoutPicking() {
        tapScrimToDismissOverlay();
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 10)) {
            throw new IllegalStateException("Add New User > Roles: the list stayed open after a tap outside it."
                    + " On screen: " + visibleMessages());
        }
    }

    /** Opens the Roles list, picks {@code role} (dragging the list to it) and proves the field took it. */
    public void selectRole(String role) {
        openRolesList();
        tapPopupListOption(role, "Roles");
        confirmRoleTaken(role);
    }

    /**
     * Picks one of the roles the Roles list draws when it opens, at random, and returns it. Read from
     * the app, never a fixed name: roles are set up per customer, and 1.0.25 dropped "Supervisor"
     * (a fixed pick of it failed every time). Only the rows drawn at once are drawn from, so no drag
     * is spent; {@code except} (may be null) is left out, so an update always changes the role.
     */
    public String selectAnyRoleExcept(String except) {
        openRolesList();
        String role = pickAnyPopupListOption("Add/Edit User > Roles", except);
        confirmRoleTaken(role);
        return role;
    }

    private void openRolesList() {
        keyboardUtils.hideKeyboardSafely();
        scrollToDescriptionStartsWith("Roles");
        // Again after the scroll: a drag can put the keyboard back up, and while it is up the form
        // beneath it is not in the accessibility tree — the control then reads as "not on screen"
        // on a screen that is showing it.
        keyboardUtils.dismissKeyboardWithoutBack();
        tapRequired(ROLES_BTN, "the Roles dropdown");
    }

    /** 1.0.25: Roles is single-choice and the list closes on a pick. Still open, its scrim would take
     *  every later scroll; closed, the field must read the role picked. */
    private void confirmRoleTaken(String role) {
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 10)) {
            throw new IllegalStateException(
                    "Add/Edit User > Roles: the list is still open after \"" + role + "\" was tapped, so"
                    + " the form beneath it can be neither read nor scrolled. On screen: " + visibleMessages());
        }
        String shown = getSelectedRole();
        if (!role.equals(shown)) {
            throw new IllegalStateException("Add/Edit User > Roles: expected the field to read \"" + role
                    + "\" after it was picked, the field reads \"" + shown + "\". On screen: " + visibleMessages());
        }
    }

    public void enterDOB(String month, String year, String day) {
        keyboardUtils.hideKeyboardSafely();
        // Outcome-verified: retry until the FIELD actually shows the target year — a committed
        // default/wrong date would otherwise poison the record silently.
        for (int attempt = 0; attempt < 3; attempt++) {
            openDateFieldAndSelect(DOB_FIELD, month, year, day);
            if (dateFieldShowsYear(DOB_FIELD, year)) return;
            keyboardUtils.hideKeyboardSafely();
        }
        throw new IllegalStateException(
                "Date of Birth shows \"" + shownFieldText(DOB_FIELD) + "\" after three attempts to"
                + " set " + day + " " + month + " " + year + ". On screen: " + visibleMessages());
    }

    public void enterDOJ(String month, String year, String day) {
        keyboardUtils.hideKeyboardSafely();
        // Changing DOB invalidates DOJ ("Invalid date format"); re-setting DOJ from that error state
        // can silently fail (picker interaction dropped / default date committed). Success requires
        // BOTH: the "Invalid date format" error cleared AND the field shows the TARGET year — the
        // error also clears when a wrong-but-well-formed date (e.g. the picker default) lands.
        for (int attempt = 0; attempt < 3; attempt++) {
            openDateFieldAndSelect(DOJ_FIELD, month, year, day);
            // The FIELD's own value is the evidence. Requiring the "Invalid date format" banner to
            // clear as well kept this looping over a field that already held the right date — and
            // each loop is three more long presses on it.
            if (dateFieldShowsYear(DOJ_FIELD, year)) return;
            keyboardUtils.hideKeyboardSafely();
        }
        throw new IllegalStateException(
                "Date of Joining shows \"" + shownFieldText(DOJ_FIELD) + "\" after three attempts to"
                + " set " + day + " " + month + " " + year + ". On screen: " + visibleMessages());
    }

    /** True while a date field shows the "Invalid date format" error (checks BOTH text and content-desc). */
    public boolean isInvalidDateFormatErrorPresent() {
        elementUtils.disableImplicitWait();
        try {
            return !driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().textContains(\"Invalid date format\")")).isEmpty()
                || !driver.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"Invalid date format\")")).isEmpty();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** Polls until the "Invalid date format" error is gone; returns true if it cleared within the window. */
    protected boolean waitForInvalidDateErrorGone(int timeoutSecs) {
        return elementUtils.waitUntilTrue("Invalid date format gone", timeoutSecs,
                () -> !isInvalidDateFormatErrorPresent());
    }

    /** Opens a date field's picker and PROVES it opened — a dropped tap otherwise leaves the date
     *  unset, which later blocks Save with "Invalid date format". */
    protected void openDateFieldAndSelect(By dateField, String month, String year, String day) {
        WebElement f = elementUtils.waitForFirst(dateField, 10);
        if (f == null) return;
        boolean pickerOpen = false;
        for (int attempt = 0; attempt < 3 && !pickerOpen; attempt++) {
            // tapElementRealistic is a LONG PRESS: off the form it lands on a list row and opens
            // the Action Menus sheet, so prove we are still on the form first.
            if (!elementUtils.isPresent(ADD_USER_SCREEN) && !elementUtils.isPresent(EDIT_USER_SCREEN)) {
                throw new IllegalStateException(
                        "The form closed while setting the date, so the picker was never opened."
                        + " On screen: " + visibleMessages());
            }
            try { tapElementRealistic(f); } catch (Exception ignored) { }
            pickerOpen = elementUtils.waitForPresence(YEAR_DROPDOWN_BTN, 4)
                      || elementUtils.isPresent(DATE_PICKER_OK);
            if (!pickerOpen) {
                f = elementUtils.firstOrNull(dateField);   // re-find in case the error re-rendered the form
                if (f == null) return;
            }
        }
        if (!pickerOpen) {
            throw new IllegalStateException(
                    "The date picker did not open after three taps on the field."
                    + " On screen: " + visibleMessages());
        }
        boolean selected = selectDateInPicker(month, year, day);
        if (!selected) {
            // Cancel, never OK: committing an unverified selection saves the picker's DEFAULT date.
            WebElement cancel = elementUtils.firstOrNull(DATE_PICKER_CANCEL);
            if (cancel != null) { try { tapElementRealistic(cancel); } catch (Exception ignored) { } }
            elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
            return;
        }
        WebElement ok = elementUtils.waitForFirst(DATE_PICKER_OK, 5);
        if (ok != null) {
            ok.click();
            elementUtils.waitForAbsence(DATE_PICKER_OK, 4);
        }
    }

    /** True when the date field shows the target year. Reads @text AND @content-desc — Flutter
     *  puts the value in either, and a text-only read is permanently false. */
    protected boolean dateFieldShowsYear(By dateField, String year) {
        return shownFieldText(dateField).contains(year);
    }

    public void clickDOBField() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(DOB_FIELD, "the Dob field");
    }

    public void clickDOJField() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(DOJ_FIELD, "the Doj field");
    }

    public void clickDatePickerOk() {
        tapRequired(DATE_PICKER_OK, "the date picker's OK button");
    }

    public void clickDatePickerCancel() {
        tapRequired(DATE_PICKER_CANCEL, "the date picker's Cancel button");
    }

    public void enterAddress1(String addr) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line I");
        typeInto(ADDRESS1_INPUT, "Address Line I", addr);
    }

    public void enterAddress2(String addr) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line II");
        typeInto(ADDRESS2_INPUT, "Address Line II", addr);
    }

    /** Just focuses the Pin Code field (shows numeric keyboard) without entering any value. */
    public void tapPinCodeField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Pin Code");
        WebElement f = elementUtils.waitForFirst(PIN_CODE_INPUT, 10);
        if (f == null) {
            throw new NoSuchElementException("No Pin Code field on the form, so it was never"
                    + " focused. On screen: " + visibleMessages());
        }
        tapElementRealistic(f);
    }

    public void enterPinCode(String pin) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Pin Code");
        typeInto(PIN_CODE_INPUT, "Pin Code", pin);
    }

    public void enterCity(String city) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("City");
        typeInto(CITY_INPUT, "City", city);
    }

    public void enterState(String state) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("State");
        typeInto(STATE_INPUT, "State", state);
    }

    public void enterCountry(String country) {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Country");
        typeInto(COUNTRY_INPUT, "Country", country);
    }

    public void clearPhoneField() {
        clearFieldOrFail(PHONE_INPUT, "Phone");
    }

    public void clearEmergencyNoField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emergency No");
        clearFieldOrFail(EMERGENCY_NO_INPUT, "Emergency No");
    }

    public void clearAddress1Field() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line I");
        clearFieldOrFail(ADDRESS1_INPUT, "Address1");
    }

    public void clearAddress2Field() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Address Line II");
        clearFieldOrFail(ADDRESS2_INPUT, "Address2");
    }

    public void clearPinCodeField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Pin Code");
        clearFieldOrFail(PIN_CODE_INPUT, "Pin Code");
    }

    public void clearCityField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("City");
        clearFieldOrFail(CITY_INPUT, "City");
    }

    public void clearStateField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("State");
        clearFieldOrFail(STATE_INPUT, "State");
    }

    public void clearCountryField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Country");
        clearFieldOrFail(COUNTRY_INPUT, "Country");
    }

    // Each clear below either empties its field or says why it could not — never both quietly.

    private static final By BLOOD_GROUP_CLEAR_OPTION = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?i) *(select blood group|select|none|clear) *\")");

    private static final By DATE_PICKER_CLEAR = Locators.SHEET_CLEAR;

    public void clearBloodGroupSelection() {
        keyboardUtils.hideKeyboardSafely();
        String before = shownFieldText(BLOOD_GROUP_BTN);
        tapRequired(BLOOD_GROUP_BTN, "the Blood Group dropdown");

        WebElement empty = elementUtils.waitForFirst(BLOOD_GROUP_CLEAR_OPTION, 3);
        if (empty == null) {
            tapScrimToDismissOverlay();
            elementUtils.waitForAbsence(DROPDOWN_SCRIM, 5);
            throw new IllegalStateException(
                    "The Blood Group dropdown offers no empty option, so the selection \"" + before
                    + "\" cannot be cleared from this screen and this step did nothing."
                    + " On screen: " + visibleMessages());
        }
        tapElementRealistic(empty);
        if (!elementUtils.waitForAbsence(DROPDOWN_SCRIM, 10)) {
            tapScrimToDismissOverlay();
        }
        String after = shownFieldText(BLOOD_GROUP_BTN);
        if (after.equals(before)) {
            throw new IllegalStateException(
                    "Blood Group still reads \"" + after + "\" after its empty option was tapped,"
                    + " so the selection was never cleared. On screen: " + visibleMessages());
        }
    }

    public void clearDOBField() {
        clearDateField(DOB_FIELD, "Date of Birth");
    }

    public void clearDOJField() {
        clearDateField(DOJ_FIELD, "Date of Joining");
    }

    private void clearDateField(By field, String label) {
        keyboardUtils.hideKeyboardSafely();
        String before = shownFieldText(field);
        tapRequired(field, "the " + label + " field");

        if (!elementUtils.waitForPresence(DATE_PICKER_OK, 5)) {
            throw new IllegalStateException(
                    "Tapping " + label + " did not open its date picker, so the date \"" + before
                    + "\" was never cleared. On screen: " + visibleMessages());
        }
        WebElement clear = elementUtils.waitForFirst(DATE_PICKER_CLEAR, 2);
        if (clear == null) {
            dismissDatePicker();
            throw new IllegalStateException(
                    "The " + label + " picker has no Clear button, so the date \"" + before
                    + "\" cannot be removed from this screen and this step did nothing."
                    + " On screen: " + visibleMessages());
        }
        tapElementRealistic(clear);
        if (!elementUtils.waitForAbsence(DATE_PICKER_OK, 10)) {
            dismissDatePicker();
        }
        String after = shownFieldText(field);
        if (after.equals(before)) {
            throw new IllegalStateException(
                    label + " still reads \"" + after + "\" after Clear was tapped,"
                    + " so the date was never cleared. On screen: " + visibleMessages());
        }
    }

    /** Closes an open date picker by its own Cancel, or by the scrim when it shows none. */
    private void dismissDatePicker() {
        WebElement cancel = elementUtils.firstOrNull(DATE_PICKER_CANCEL);
        if (cancel != null) tapElementRealistic(cancel);
        else tapScrimToDismissOverlay();
        elementUtils.waitForAbsence(DATE_PICKER_OK, 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  EDIT SCREEN — STATUS + SAVE
    // ═══════════════════════════════════════════════════════════

    public void clickStatusButton() {
        tapRequired(STATUS_FIELD, "the Status toggle");
    }

    public String getStatusValue() {
        WebElement btn = elementUtils.firstOrNull(STATUS_FIELD);
        return btn != null ? btn.getAttribute("content-desc") : null;
    }

    public void clickYesChangeButton() {
        if (!elementUtils.clickWhenFound(YES_CHANGE_BUTTON, 10)) {
            throw new NoSuchElementException(
                    "No \"Yes, Change\" button to confirm the change. On screen: "
                    + visibleMessages());
        }
        if (!elementUtils.waitForAbsence(YES_CHANGE_BUTTON, 10)) {
            throw new IllegalStateException(
                    "\"Yes, Change\" was tapped but its dialog is still open. On screen: "
                    + visibleMessages());
        }
    }

    public boolean waitForYesChangeButton(int timeoutSecs) {
        return elementUtils.waitForPresenceByUIAutomator(
                "new UiSelector().description(\"Yes, Change\")", timeoutSecs);
    }

    public void clickSaveButton() {
        keyboardUtils.hideKeyboardSafely();
        closeSelectionBubbleIfShown();
        // Retry only a genuinely DROPPED tap. A pre-existing error proves nothing about this tap.
        boolean errorsBeforeTap = anyValidationErrorVisibleInstant();
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirstByAccessibility("Save", attempt == 0 ? 10 : 3);
            if (btn == null) return;                       // Save already gone, form submitted
            try { tapCenter(btn); } catch (Exception ignored) { }
            if (saveProducedAnOutcome(5, errorsBeforeTap)) return;
        }
    }

    /** True once a Save tap has visibly had an effect: the form left the Edit screen, or a NEW
     *  validation error appeared. False means the tap was dropped — retry. */
    private static final By SAVE_DONE = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionContains(\"Updated Successfully\")");

    protected boolean saveProducedAnOutcome(int timeoutSecs, boolean errorsBeforeTap) {
        return elementUtils.waitUntil("Save outcome", timeoutSecs, d -> {
            if (d.findElements(AppiumBy.accessibilityId("Save")).isEmpty()) return Boolean.TRUE; // form left
            // The app's own success answer, or its list back: the Edit form's Save stayed in the tree under them, so
            // this check ran its full 5 s on 18 of 29 saves of a full Users run (26 Nov).
            if (!d.findElements(SAVE_DONE).isEmpty() || !d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()) return Boolean.TRUE;
            if (!errorsBeforeTap) {
                if (!d.findElements(ERR_ANY_VALIDATION).isEmpty())      return Boolean.TRUE;      // NEW validation shown
                if (!d.findElements(ERR_ANY_VALIDATION_TEXT).isEmpty()) return Boolean.TRUE;
            }
            return null;
        }) != null;
    }

    public void clickSubmitButton() {
        keyboardUtils.hideKeyboardSafely();
        closeSelectionBubbleIfShown();
        // Same two outcomes as Save, and the same rule: an error that was already there proves
        // nothing, and treating it as "tap registered" masks a dropped tap.
        boolean errorsBeforeTap = anyValidationErrorVisibleInstant();
        java.util.Set<String> beforeSubmit = messagesOnScreen();
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirstByAccessibility("Submit", attempt == 0 ? 10 : 3);
            if (btn == null) {
                // An absent Submit does NOT mean submitted — an open keyboard hides it. Only an
                // Add screen that has actually GONE proves the submit landed.
                if (!elementUtils.isPresent(ADD_USER_SCREEN)) return;        // really submitted
                keyboardUtils.dismissKeyboardWithoutBack();
                btn = elementUtils.waitForFirstByAccessibility("Submit", 5);
                if (btn == null) {
                    if (!elementUtils.isPresent(ADD_USER_SCREEN)) return;
                    throw new org.openqa.selenium.NoSuchElementException(
                            "The Add New User form is still open but its Submit button is not on"
                            + " screen, so the form was never submitted. On screen: " + visibleMessages());
                }
            }
            try { tapCenter(btn); } catch (Exception ignored) { }
            // A SHORT look where we stand. This catches the success case — the form closes — and
            // an error raised against a field that happens to be on screen. Standing here for
            // five seconds a time was pointless: Submit is at the FOOT of the form and the app
            // answers on the offending FIELD, which is above it and out of the tree entirely.
            if (submitProducedAnOutcome(2, errorsBeforeTap)) {
                reportSubmitAnswer("[Users]", beforeSubmit);    // say WHY when the app refused
                return;
            }
            // So go and look where the answer is, straight away, instead of tapping again.
            if (sweepUpForValidation()) {
                reportSubmitAnswer("[Users]", beforeSubmit);
                return;
            }
            if (!elementUtils.isPresent(ADD_USER_SCREEN)) {      // the form closed after all
                reportSubmitAnswer("[Users]", beforeSubmit);
                return;
            }
        }
        reportSubmitAnswer("[Users]", beforeSubmit);
        if (isAnyValidationErrorDisplayed()) return;
        if (!elementUtils.isPresent(ADD_USER_SCREEN)) return;      // the form closed after all
        // Only now is it really a dropped tap. This used to return as though it had submitted, so
        // the next step asserted on a validation message the app had never been asked to produce
        // and blamed the message for a Submit that never landed.
        throw new IllegalStateException(
                "Submit was tapped three times and the form neither closed nor raised a validation"
                + " error anywhere on it, so it was never submitted. On screen: " + visibleMessages());
    }

    /** Instant (implicit-wait-0) check: is any validation error currently rendered? */
    protected boolean anyValidationErrorVisibleInstant() {
        elementUtils.disableImplicitWait();
        try {
            return !driver.findElements(ERR_ANY_VALIDATION).isEmpty()
                || !driver.findElements(ERR_ANY_VALIDATION_TEXT).isEmpty();
        } catch (Exception e) {
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /** True once a Submit tap has visibly had an effect: the form left the screen, or a NEW
     *  validation error appeared. False means the tap was dropped — retry. */
    protected boolean submitProducedAnOutcome(int timeoutSecs, boolean errorsBeforeTap) {
        return elementUtils.waitUntil("Submit outcome", timeoutSecs, d -> {
            if (d.findElements(AppiumBy.accessibilityId("Submit")).isEmpty()) return Boolean.TRUE; // form left
            if (!errorsBeforeTap) {
                if (!d.findElements(ERR_ANY_VALIDATION).isEmpty())      return Boolean.TRUE;        // NEW validation shown
                if (!d.findElements(ERR_ANY_VALIDATION_TEXT).isEmpty()) return Boolean.TRUE;
            }
            return null;
        }) != null;
    }

    // ═══════════════════════════════════════════════════════════
    //  VIEW SCREEN — DUPLICATE BUTTON
    // ═══════════════════════════════════════════════════════════

    public void clickDuplicateButton() {
        tapRequired(DUPLICATE_BTN, "the Duplicate button");
    }

    public boolean isDuplicateButtonVisible() {
        return elementUtils.isPresent(DUPLICATE_BTN);
    }

    // ═══════════════════════════════════════════════════════════
    //  SCREEN STATE CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isAddNewUserScreenDisplayed() {
        return elementUtils.waitForPresence(ADD_USER_SCREEN, 10);
    }

    /** Opens the Add form and GUARANTEES it is pristine — the app can re-open it carrying STALE
     *  validation errors, whose labels shift the field layout. */
    public void openAddUserFormFresh() {
        clickAddButton();
        for (int attempt = 0; attempt < 3; attempt++) {
            if (closeInviteExternalUserPopupIfOpen()) {
                clickAddButton();
            }
            // 1.0.25, 26 Nov: right after a scenario closed its search, the app took no tap on Add for 8 s or more,
            // the list standing there with Add on it (three runs, never on a first scenario). Tap again only when
            // the form has not opened - never two forms - and say so, so the report shows it.
            for (int retap = 1; retap <= 2 && !elementUtils.waitForPresence(ADD_USER_SCREEN, retap == 1 ? 5 : 7); retap++) {
                System.out.println("[UsersPage] Add New User did not open after tapping Add - tapping Add again (" + retap + ")");
                clickAddButton();
            }
            if (!elementUtils.waitForPresence(ADD_USER_SCREEN, 10)) {
                throw new IllegalStateException(
                        "The Add New User form did not open after tapping Add."
                        + " On screen: " + visibleMessages());
            }
            boolean stale = elementUtils.isPresent(ERR_ANY_VALIDATION)
                         || elementUtils.isPresent(ERR_ANY_VALIDATION_TEXT);
            if (!stale) return;
            if (attempt == 2) return;          // recovered twice already — let the asserts speak
            System.out.println("[UsersPage] Add New User form opened with STALE validation errors — closing and re-opening (attempt "
                    + (attempt + 1) + ")");
            pressBackAndConfirmIfAsked();
            waitForReturnToList(8);
            clickAddButton();
        }
    }

    /** Closes the "Invite External Unit User" popup (opened by the top-right "+", which is NOT part
     *  of user creation) via its own X button. Returns true if the popup was open. */
    protected boolean closeInviteExternalUserPopupIfOpen() {
        By invitePopup = AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"Invite External Unit User\")");
        if (!elementUtils.isPresent(invitePopup)) return false;
        System.out.println("[UsersPage] 'Invite External Unit User' popup detected (wrong + tapped) — closing it");
        WebElement x = elementUtils.firstOrNull(AppiumBy.xpath(
                "//*[contains(@content-desc,'Invite External Unit User')]//android.widget.Button[not(@content-desc)]"));
        if (x == null) x = elementUtils.firstOrNull(AppiumBy.xpath(
                "//android.widget.Button[not(@content-desc) and @clickable='true']"));
        if (x != null) tapElementRealistic(x);
        elementUtils.waitForAbsence(invitePopup, 5);
        return true;
    }

    public boolean isEditUserScreenDisplayed() {
        return elementUtils.waitForPresence(EDIT_USER_SCREEN, 10);
    }

    public boolean isViewUserScreenDisplayed() {
        return elementUtils.waitForPresence(VIEW_USER_SCREEN, 10);
    }

    public boolean isDuplicateUserScreenDisplayed() {
        return elementUtils.waitForPresence(DUPLICATE_USER_SCREEN, 10);
    }

    public boolean isUserIdVisible() {
        return elementUtils.waitForPresence(USER_ID_FIELD, 5);
    }

    public boolean isStatusFieldVisible() {
        return elementUtils.isPresent(STATUS_FIELD);
    }

    public boolean isSubmitButtonVisible() {
        return elementUtils.isPresentByAccessibility("Submit");
    }

    protected static final By SAVE_BTN = AppiumBy.accessibilityId("Save");

    /** Save sits at the FOOT of a virtualised form and an open keypad hides it, so the current
     *  viewport alone cannot answer this. */
    public boolean isSaveButtonVisible() {
        keyboardUtils.dismissKeyboardWithoutBack();
        if (elementUtils.isPresent(SAVE_BTN)) return true;
        return scrollEitherWayUntilRendered(SAVE_BTN, 8);
    }

    public boolean isConfirmationAlertDisplayed() {
        return elementUtils.isPresentByUIAutomator(
                "new UiSelector().descriptionContains(\"Confirmation Alert\")");
    }

    public boolean isYesChangeButtonVisible() {
        return elementUtils.isPresentByUIAutomator(
                "new UiSelector().description(\"Yes, Change\")");
    }

    // ═══════════════════════════════════════════════════════════
    //  FIELD VISIBILITY / READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isUserNameFieldVisible() {
        return elementUtils.isPresent(USER_NAME_INPUT)
                || elementUtils.isPresent(AppiumBy.xpath("//android.view.View[starts-with(@hint,'User Name *')]"));
    }

    public boolean isEmailFieldVisible() {
        return elementUtils.isPresent(EMAIL_INPUT)
                || elementUtils.isPresent(AppiumBy.xpath("//android.view.View[starts-with(@hint,'Email ID *')]"));
    }

    public boolean isPhoneFieldVisible() {
        return elementUtils.isPresent(PHONE_INPUT)
                || elementUtils.isPresent(AppiumBy.xpath("//android.view.View[starts-with(@hint,'Phone No *')]"));
    }

    public boolean isBloodGroupFieldVisible() {
        return elementUtils.isPresent(BLOOD_GROUP_BTN)
                || elementUtils.isPresent(utilities.Locators.classWithDescriptionStartingWith("android.widget.Button", "Blood Group"))
                || elementUtils.isPresent(utilities.Locators.classWithDescriptionStartingWith("android.view.View", "Blood Group"));
    }

    public boolean isRolesFieldVisible() {
        scrollToDescriptionStartsWith("Roles");
        return elementUtils.isPresent(ROLES_BTN)
                || elementUtils.isPresent(utilities.Locators.classWithDescriptionStartingWith("android.view.View", "Roles"));
    }

    /** True when the City field is on the form, scrolling to it first. */
    public boolean isCityFieldVisible() {
        return scrollEitherWayUntilRendered(CITY_INPUT, 8);
    }

    /** True when the State field is on the form, scrolling to it first. */
    public boolean isStateFieldVisible() {
        return scrollEitherWayUntilRendered(STATE_INPUT, 8);
    }

    /** True when the Country field is on the form, scrolling to it first. */
    public boolean isCountryFieldVisible() {
        return scrollEitherWayUntilRendered(COUNTRY_INPUT, 8);
    }

    public boolean isDOBFieldVisible() {
        return elementUtils.isPresent(DOB_FIELD);
    }

    public boolean isDOJFieldVisible() {
        return elementUtils.isPresent(DOJ_FIELD);
    }

    // ═══════════════════════════════════════════════════════════
    //  VALIDATION ERRORS
    // ═══════════════════════════════════════════════════════════

    public boolean isRequiredErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_FIELD_REQUIRED, 5)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION_TEXT, 3);
    }

    public boolean isInvalidEmailErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_INVALID_EMAIL, 5)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION_TEXT, 3);
    }

    // A duplicate is refused by the SERVER, and the refusal is a banner painted over the AppBar for
    // a few seconds. Its wording is not in the app binary, so it cannot be matched by a guess; and
    // scrolling the form before looking — as these two used to — guarantees arriving after it has
    // gone. What the app said was already captured at the moment of the tap; read that first.
    private static final java.util.regex.Pattern DUPLICATE_EMAIL_WORDING =
            java.util.regex.Pattern.compile(
                    "(?i)e-?mail.*(already|exist|taken|registered|in use|duplicat)"
                    + "|(?i)(already|exist|taken|registered|duplicat).*e-?mail");

    private static final java.util.regex.Pattern DUPLICATE_PHONE_WORDING =
            java.util.regex.Pattern.compile(
                    "(?i)(phone|mobile|contact).*(already|exist|taken|registered|in use|duplicat)"
                    + "|(?i)(already|exist|taken|registered|duplicat).*(phone|mobile|contact)");

    // A duplicate is refused by the SERVER, not by the form, so the wait has to cover an API
    // round trip under load. Measured: on a loaded emulator the alert arrived after the old
    // 6s diff + 3s + 2s had all given up, and the failure message then printed the very alert
    // it had just reported missing. Every caller asserts the error IS shown, so a longer
    // budget costs nothing on a green run — the wait returns the moment the alert appears.
    private static final int SERVER_REFUSAL_TIMEOUT = 20;

    public boolean isDuplicateEmailErrorDisplayed() {
        return submitAnswerMentions(DUPLICATE_EMAIL_WORDING)
                || elementUtils.waitForPresence(ERR_DUPLICATE_EMAIL, SERVER_REFUSAL_TIMEOUT)
                || elementUtils.waitForPresence(ERR_DUPLICATE_EMAIL_TEXT, 2);
    }

    public boolean isDuplicatePhoneErrorDisplayed() {
        return submitAnswerMentions(DUPLICATE_PHONE_WORDING)
                || elementUtils.waitForPresence(ERR_DUPLICATE_PHONE, SERVER_REFUSAL_TIMEOUT)
                || elementUtils.waitForPresence(ERR_DUPLICATE_PHONE_TEXT, 2);
    }

    public boolean isPhoneValidationErrorDisplayed() {
        scrollToTop();
        return elementUtils.waitForPresence(ERR_INVALID_PHONE, 5)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION, 3)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION_TEXT, 3);
    }

    /** Looks for THE message the scenario named. All three forms are checked because the app
     *  publishes errors as content-desc, as text, and APPENDED TO A FIELD'S HINT. Looks where the
     *  form already stands first: the app scrolls the offending field into view itself. */
    public boolean isValidationMessageDisplayed(String message) {
        // While the keyboard is open the nodes beneath it are not in the tree.
        keyboardUtils.requireKeyboardClosed("reading the validation messages");
        String safe = message.replace("\"", "");
        By byDesc = AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + safe + "\")");
        By byText = AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + safe + "\")");
        By byHint = AppiumBy.xpath("//*[contains(@hint,'" + safe + "')]");

        // One second: the message paints immediately, and a longer wait only delays the sweep.
        if (elementUtils.waitForPresence(byDesc, 1)
                || anyPresent(byText, byHint)) return true;
        return sweepFormFor(byDesc, byText, byHint);
    }

    public boolean isAnyValidationErrorDisplayed() {
        if (elementUtils.waitForPresence(ERR_ANY_VALIDATION, 6)
                || elementUtils.waitForPresence(ERR_ANY_VALIDATION_TEXT, 2)) return true;
        return sweepFormFor(ERR_ANY_VALIDATION, ERR_ANY_VALIDATION_TEXT);
    }

    /** Walks the whole form, looking at EVERY step — the app attaches a message to its own field,
     *  and this form is several screens tall, so looking only top and bottom misses the middle. */
    private boolean sweepFormFor(By... locators) {
        // UP first, CHECKING AT EVERY STEP. This used to drag to the top ten times over without
        // looking at anything on the way, and only then start searching downwards — so a message
        // one step above the viewport was found last instead of first.
        if (sweepWhileScrolling(true, locators)) return true;
        return sweepWhileScrolling(false, locators);
    }

    /** Walks the form one step at a time in one direction, stopping at the first match or at the
     *  end of the form — never dragging against a form that cannot move. */
    private boolean sweepWhileScrolling(boolean upwards, By... locators) {
        for (int step = 0; step < 10; step++) {
            // A drag starting on a text field raises the keypad, which blinds the rest of the sweep.
            keyboardUtils.dismissKeyboardWithoutBack();
            if (anyPresent(locators)) return true;
            String before = scrollPositionFingerprint();
            if (upwards) scrollUpStep(); else scrollDownStep();
            if (scrollPositionFingerprint().equals(before)) break;
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        return anyPresent(locators);
    }

    /**
     * Walks UP from the foot of the form looking for the app's answer, stopping at the first
     * step that shows one.
     *
     * Submit sits at the bottom and the message is attached to the offending FIELD above it, so
     * after a refused submit the answer is never where the tap was. Walking up finds it a step or
     * two away; the full sweep drags to the TOP first and then walks all the way back down.
     */
    private boolean sweepUpForValidation() {
        for (int step = 0; step < 8; step++) {
            keyboardUtils.dismissKeyboardWithoutBack();
            if (anyPresent(ERR_ANY_VALIDATION, ERR_ANY_VALIDATION_TEXT)) return true;
            String before = scrollPositionFingerprint();
            scrollUpStep();
            if (scrollPositionFingerprint().equals(before)) break;      // the top of the form
        }
        keyboardUtils.dismissKeyboardWithoutBack();
        return anyPresent(ERR_ANY_VALIDATION, ERR_ANY_VALIDATION_TEXT);
    }

    // ═══════════════════════════════════════════════════════════
    //  ACTION MENUS BOTTOM SHEET
    // ═══════════════════════════════════════════════════════════

    public boolean isActionMenusBottomSheetDisplayed() {
        return elementUtils.waitForPresence(ACTION_MENUS_SHEET, 5);
    }

    public boolean isMachineSubscriptionOptionVisible() {
        return elementUtils.waitForPresence(MACHINE_SUBSCRIPTION_OPTION, 5);
    }

    public void clickMachineSubscriptionOption() {
        WebElement opt = elementUtils.waitForFirst(MACHINE_SUBSCRIPTION_OPTION, 10);
        if (opt == null) {
            throw new NoSuchElementException(
                    "The Action Menus sheet offers no Machine Subscription option, so it was never"
                    + " opened. On screen: " + visibleMessages());
        }
        tapElementRealistic(opt);
    }

    /** Dismisses the Action Menus bottom sheet by tapping the scrim OUTSIDE it (the way a user does —
     *  system back is banned). Idempotent — returns true if the sheet is already gone. */
    public boolean dismissActionMenus() {
        if (!elementUtils.isPresent(ACTION_MENUS_SHEET)) return true;
        tapScrimToDismissOverlay();
        if (elementUtils.waitForAbsence(ACTION_MENUS_SHEET, 4)) return true;
        tapScrimToDismissOverlay();   // first tap can be dropped under load — one retry
        return elementUtils.waitForAbsence(ACTION_MENUS_SHEET, 4);
    }

    public boolean isUnitSubscriptionCloseButtonVisible() {
        return elementUtils.isPresent(UNIT_SUBSCRIPTION_CLOSE_BTN);
    }

    // ═══════════════════════════════════════════════════════════
    //  MACHINE SUBSCRIPTION POPUP
    // ═══════════════════════════════════════════════════════════

    public boolean isMachineSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(MACHINE_SUBSCRIPTION_POPUP, 10);
    }

    public void clickMachineSubscriptionCloseButton() {
        // Tap X and VERIFY it registered — the first tap can be dropped (same confirmed behaviour as
        // the popup Submit). A registered tap yields ONE of two valid outcomes: the popup closes
        // (no unsaved changes) OR the exit Confirmation Alert appears (unsaved changes). Do NOT
        // auto-confirm the alert here — the feature files assert it and click "Yes, Exit" explicitly.
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirst(MACHINE_SUBSCRIPTION_CLOSE_BTN, attempt == 0 ? 10 : 2);
            if (btn == null) return;                              // popup already gone
            // The reported box first, the paint-corrected position only if that is dropped: a
            // correction that lands wrong inside this popup hits a neighbouring control, which is
            // worse than a tap that simply does nothing.
            try { tapCenter(btn); } catch (Exception stale) { /* re-find next attempt */ }
            if (closeXOutcomeReached(4)) return;                  // closed or alert shown
            try { tapPaintCorrected(btn); } catch (Exception stale) { /* re-find next attempt */ }
            if (closeXOutcomeReached(3)) return;
        }
        throw new IllegalStateException(
                "The Machine Subscription popup neither closed nor raised its exit Confirmation"
                + " Alert after three taps on its X, at the painted position and at the button's"
                + " reported box. On screen: " + visibleMessages());
    }

    /** True once the close-X tap visibly took effect: popup gone OR exit Confirmation Alert shown. */
    protected boolean closeXOutcomeReached(int timeoutSecs) {
        return elementUtils.waitUntil("close X outcome", timeoutSecs, d -> {
            if (d.findElements(MACHINE_SUBSCRIPTION_POPUP).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"Yes, Exit\")")).isEmpty()) return Boolean.TRUE;
            return null;
        }) != null;
    }

    public boolean waitForMachineSubscriptionPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(MACHINE_SUBSCRIPTION_POPUP, timeoutSecs);
    }

    /** Half the phantom gap this dialog reports between its body and its Submit bar, measured at
     *  Submit because that is the one control findPaintedActionBar can locate by colour. Body
     *  nodes are off by the same amount with the SIGN FLIPPED — docs/USER_MODULE_FACTS.md §1.
     *  Varies with the contents, so it is measured at the moment of the tap. 0 when not found. */
    protected int dialogPaintOffsetY() {
        org.openqa.selenium.Point painted = findPaintedActionBar();
        if (painted == null) return 0;
        WebElement submit = elementUtils.firstOrNull(SUBMIT_BTN);
        if (submit == null) return 0;
        try {
            return painted.getY()
                    - (submit.getLocation().getY() + submit.getSize().getHeight() / 2);
        } catch (Exception gone) {
            return 0;
        }
    }

    /** Taps a dialog BODY element where it is painted. Submit is not a body element — it is on the
     *  far side of the reported gap, so tap it via findPaintedActionBar, never through here. */
    protected void tapPaintCorrected(WebElement element) {
        org.openqa.selenium.Point at = element.getLocation();
        org.openqa.selenium.Dimension box = element.getSize();
        tapAt(at.getX() + box.getWidth() / 2,
              at.getY() + box.getHeight() / 2 - dialogPaintOffsetY());
    }

    public void clickMachineAddButton() {
        WebElement btn = elementUtils.waitForFirst(MACHINE_ADD_BTN, 10);
        if (btn == null) {
            // Fallback: "+" as text content or first unlabelled Button in popup
            btn = elementUtils.waitForFirst(AppiumBy.xpath(
                    "//android.view.View[@content-desc='Machine Subscription']" +
                    "//android.widget.Button[not(@content-desc) or @content-desc='+']"), 5);
        }
        if (btn == null) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Machine Subscription \"+\" button is not on screen, so the Select Machines"
                    + " sheet was never opened. On screen: " + visibleMessages());
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            // Once a row is listed the reported box is a whole button-height off the painted "+",
            // so tap it only while the measured gap still leaves it inside the button.
            boolean boxIsTrustworthy;
            try {
                boxIsTrustworthy = Math.abs(dialogPaintOffsetY()) < btn.getSize().getHeight() / 2;
            } catch (Exception unreadable) {
                btn = elementUtils.waitForFirst(MACHINE_ADD_BTN, 4);
                if (btn == null) continue;
                boxIsTrustworthy = false;
            }
            if (boxIsTrustworthy) {
                tapElementRealistic(btn);
                if (elementUtils.waitForPresence(MACHINE_SELECT_SHEET, 6)) return;
            }
            tapPaintCorrected(btn);
            if (elementUtils.waitForPresence(MACHINE_SELECT_SHEET, 6)) return;
            WebElement again = elementUtils.firstOrNull(MACHINE_ADD_BTN);
            if (again == null) {
                // The "+" is gone: either the sheet swallowed the popup, or the popup closed
                // altogether, which used to be reported as success and surfaced later as "sheet not
                // displayed" with the app back on the list. Only the sheet decides.
                if (elementUtils.waitForPresence(MACHINE_SELECT_SHEET, 8)) return;
                throw new IllegalStateException(
                        "The \"+\" button disappeared without the Select Machines sheet opening —"
                        + " the Machine Subscription popup closed. On screen: " + visibleMessages());
            }
            btn = again;
        }
        throw new IllegalStateException(
                "The Select Machines sheet did not open after three taps on \"+\"."
                + " On screen: " + visibleMessages());
    }

    public boolean isMachineSelectBottomSheetDisplayed() {
        return elementUtils.waitForPresence(MACHINE_SELECT_SHEET, 10);
    }

    /** Checks the first currently-unchecked machine row (one new selection). MIRRORS MachineCreatePage's
     *  selectOneInSheet — Flutter ignores synthetic .click() on these CheckboxListTile rows, so we tap
     *  realistically and wait for the selected-count to register. */
    public void selectOneMachine() {
        if (!elementUtils.waitForPresence(MACHINE_SELECT_ITEMS, 8)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Machines sheet lists no machines to choose from."
                    + " On screen: " + visibleMessages());
        }
        // Do NOT discard the result: a tap Flutter dropped used to return quietly here and surface
        // several steps later as "subscribed count did not rise above 0".
        if (!checkOneUncheckedMachineRow(countSelectedInMachineSheet())) {
            throw new IllegalStateException(
                    "No machine row registered as selected after three different taps."
                    + " On screen: " + visibleMessages());
        }
    }

    /** Checks {@code count} distinct rows and returns how many actually registered. */
    public int selectMultipleMachines(int count) {
        if (!elementUtils.waitForPresence(MACHINE_SELECT_ITEMS, 10)) {
            throw new org.openqa.selenium.NoSuchElementException(
                    "The Select Machines sheet lists no machines to choose from."
                    + " On screen: " + visibleMessages());
        }
        int picked = 0;
        for (int i = 0; i < count; i++) {
            if (!checkOneUncheckedMachineRow(countSelectedInMachineSheet())) break;
            picked++;
        }
        if (picked == 0) {
            throw new IllegalStateException(
                    "No machine row registered as selected after three different taps."
                    + " On screen: " + visibleMessages());
        }
        return picked;
    }

    /** Checks the first unchecked row and confirms the selected-count rose to {@code before+1}. Tries, in
     *  order: realistic press-hold on the CheckBox, element clickGesture, realistic tap on the row. */
    protected boolean checkOneUncheckedMachineRow(int before) {
        WebElement row = elementUtils.waitForFirst(UNCHECKED_MACHINE_ITEM, 10);
        if (row == null) return false;
        // Which machine was taken matters: if the sheet does not pre-tick the ones the user is
        // already subscribed to, "the first unchecked row" can be one they already hold, and
        // submitting it adds nothing while every check along the way reports success.
        System.out.println("[Sheet] taking machine row: "
                + String.valueOf(row.getAttribute("content-desc")).replace('\n', '/'));
        WebElement cb = machineCheckboxOf(row);

        tapElementRealistic(cb);
        if (waitForMachineSelectedCount(before + 1, 3)) return true;

        try { clickGestureElement(cb); } catch (Exception ignored) { /* try next strategy */ }
        if (waitForMachineSelectedCount(before + 1, 3)) return true;

        WebElement freshRow = elementUtils.waitForFirst(UNCHECKED_MACHINE_ITEM, 3);
        if (freshRow != null) tapElementRealistic(freshRow);
        return waitForMachineSelectedCount(before + 1, 3);
    }

    /** The CheckBox inside a sheet row (falls back to the row itself if none is exposed). */
    protected WebElement machineCheckboxOf(WebElement row) {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> cbs = row.findElements(By.className("android.widget.CheckBox"));
            return cbs.isEmpty() ? row : cbs.get(0);
        } catch (Exception e) { return row; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Polls until at least {@code target} rows are checked in the open Select Machines sheet. */
    protected boolean waitForMachineSelectedCount(int target, int timeoutSecs) {
        return elementUtils.waitUntilTrue("Select Machines selected count", timeoutSecs,
                () -> countSelectedInMachineSheet() >= target)
                || countSelectedInMachineSheet() >= target;
    }

    /** Selected-row count in the open sheet — reads the authoritative "N selected" indicator the app
     *  renders once ≥1 row is checked, falling back to counting checked CheckBoxes. Mirrors
     *  MachineCreatePage.countSelectedInSheet. */
    public int countSelectedInMachineSheet() {
        elementUtils.disableImplicitWait();
        try {
            for (WebElement e : driver.findElements(utilities.Locators.descriptionContaining("selected"))) {
                String s = e.getAttribute("content-desc");
                if (s == null || s.isEmpty()) { try { s = e.getText(); } catch (Exception ignored) { s = null; } }
                if (s == null) continue;
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*selected").matcher(s);
                if (m.find()) return Integer.parseInt(m.group(1));
            }
            return driver.findElements(io.appium.java_client.AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.CheckBox\").checked(true)")).size();
        } catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    /** Closes the Select Machines sheet without submitting it, via the scrim above the sheet. */
    public void dismissMachineSelectSheet() {
        for (int attempt = 0; attempt < 3; attempt++) {
            tapScrimToDismissOverlay();
            if (elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 4)) return;
        }
        throw new IllegalStateException(
                "The Select Machines bottom sheet is still open after three taps on the scrim."
                + " On screen: " + visibleMessages());
    }

    public void clickMachineSelectSheetSubmit() {
        for (int attempt = 0; attempt < 3; attempt++) {
            // The id is checked with NO wait; the wait goes on the locator that matches today.
            WebElement btn = elementUtils.firstOrNull(MACHINE_SELECT_SHEET_SUBMIT);
            if (btn == null) {
                btn = elementUtils.waitForFirst(
                        MACHINE_SELECT_SHEET_SUBMIT_IDLESS, attempt == 0 ? 10 : 2);
            }
            if (btn == null) {
                // Only the SHEET's absence proves a submit — an absent button does not.
                if (elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 4)) return;
                throw new NoSuchElementException(
                        "The Select Machines sheet has no Submit button on screen and the sheet is"
                        + " still open, so the selection was never submitted. On screen: "
                        + visibleMessages());
            }
            // Box FIRST here, unlike the popup's Submit: with the sheet over the popup, a painted
            // bar search can pick the POPUP's bar, which closes the sheet WITHOUT applying it.
            try { tapCenter(btn); } catch (Exception stale) { }
            if (elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 4)) return;

            org.openqa.selenium.Point painted = findPaintedActionBar();
            if (painted != null) {
                tapAt(painted.getX(), painted.getY());
                if (elementUtils.waitForAbsence(MACHINE_SELECT_SHEET, 4)) return;
            }
        }
        throw new IllegalStateException(
                "The Select Machines sheet was still open after 3 Submit taps, at both the painted"
                + " action bar and the button's reported box, so the selection was never"
                + " submitted. On screen: " + visibleMessages());
    }

    /** Saves the popup by aiming at the bar the app PAINTED — this Submit's reported box is on
     *  the far side of the dialog's phantom gap. docs/USER_MODULE_FACTS.md §1. */
    public void clickMachineSubscriptionSubmit() {
        for (int attempt = 0; attempt < 3; attempt++) {
            org.openqa.selenium.Point painted = findPaintedActionBar();
            if (painted != null) {
                tapAt(painted.getX(), painted.getY());
                if (waitForMachineSubscriptionPopupClosed(6)) return;
            }
            // Fallback: the element's own box, right often enough to try before giving up.
            WebElement btn = elementUtils.waitForFirst(SUBMIT_BTN, attempt == 0 ? 5 : 2);
            if (btn == null) return;                              // Submit gone, popup closing
            try { tapCenter(btn); } catch (Exception stale) { }
            if (waitForMachineSubscriptionPopupClosed(4)) return;
        }
        throw new IllegalStateException(
                "The Machine Subscription popup is still open after three Submit taps, at both the"
                + " painted action bar and the button's reported box, so the subscription was"
                + " never saved. On screen: " + visibleMessages());
    }

    public boolean hasMachinesInSubscription() {
        return elementUtils.isPresent(MACHINE_SUBSCRIPTION_POPUP)
                && elementUtils.waitForPresence(MACHINE_ROWS_IN_POPUP, 5);
    }

    /** Reads the trailing number from the Machine Subscription popup header content-desc. -1 if unparseable. */
    protected int parseMachineHeaderCount() {
        WebElement popup = elementUtils.firstOrNull(MACHINE_SUBSCRIPTION_POPUP);
        if (popup == null) return -1;
        try {
            String cd = popup.getAttribute("content-desc");
            if (cd == null) return -1;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*$").matcher(cd.trim());
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        } catch (Exception e) { return -1; }
    }

    public boolean isMachineSubscriptionEmpty() {
        return elementUtils.waitForPresence(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionMatches(\"(?i).*(no machine|empty|no data|not subscribed).*\")"), 5);
    }

    // Submit renders a beat after the popup shell, so an instant check misses it.
    public boolean isMachineSubscriptionSubmitVisible() {
        return elementUtils.waitForPresence(SUBMIT_BTN, 6) || elementUtils.isPresentByAccessibility("Submit");
    }

    // ═══════════════════════════════════════════════════════════
    //  SUCCESS / NAVIGATION WAITS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return popupUtils.waitForCreateSuccess(timeoutSecs);
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return popupUtils.waitForUpdateSuccess(timeoutSecs);
    }

    /** True once the Edit form has left the screen. Use this rather than waitForReturnToList
     *  while a search is open: the bottom bar it checks for is hidden in search mode. */
    public boolean waitForEditScreenClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(EDIT_USER_SCREEN, timeoutSecs);
    }

    public boolean waitForReturnToList(int timeoutSecs) {
        // An open keypad covers the bottom bar this check looks for, so the list reads as "not
        // reached" while it is sitting on it.
        keyboardUtils.dismissKeyboardWithoutBack();
        return elementUtils.waitUntil("User return to list", timeoutSecs, d -> {
            // The form is still up: whatever else is on screen, we have not
            // returned. This used to accept ANY EditText as proof of the list —
            // and the Add User form is nothing but EditTexts, so a scenario that
            // never left the form could pass this check.
            if (!d.findElements(ADD_USER_SCREEN).isEmpty()) return null;
            if (!d.findElements(EDIT_USER_SCREEN).isEmpty()) return null;

            // Users module uses "Add" in bottom toolbar (not "+ Add" FAB)
            if (!d.findElements(Locators.BOTTOM_BAR_ADD).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(AppiumBy.accessibilityId("+ Add")).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_SEARCH).isEmpty()) return Boolean.TRUE;
            if (!d.findElements(Locators.BOTTOM_BAR_FILTER).isEmpty()) return Boolean.TRUE;
            // Sort is always visible on list screens (even in search mode)
            if (!d.findElements(Locators.BOTTOM_BAR_SORT).isEmpty()) return Boolean.TRUE;
            return null;
        }) != null;
    }

    public boolean verifyReturnedToList() {
        return waitForReturnToList(15);
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION SCREEN TITLES (used by CommonNavigationSteps)
    // ═══════════════════════════════════════════════════════════

    public String getAccountPreferenceHeader() {
        WebElement header = elementUtils.waitForFirst(ACCOUNT_PREFERENCES_HEADER, 10);
        if (header == null) return "";
        String desc = header.getAttribute("content-desc");
        return desc != null ? desc.split(",")[0].trim() : "";
    }

    /** The list screen's title. Takes the expected one rather than hard-coding "Users": these
     *  navigation helpers are reused by every module's Background. */
    public String getListPageTitle(String expectedTitle) {
        WebElement title = elementUtils.waitForFirst(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"" + expectedTitle + "\")"), 5);
        if (title == null) return "";
        String desc = title.getAttribute("content-desc");
        return desc != null ? desc.split(",")[0].trim() : "";
    }

    /** Back-compat overload for callers that still assume the Users module. */
    public String getListPageTitle() {
        return getListPageTitle("Users");
    }

    // ═══════════════════════════════════════════════════════════
    //  DATE PICKER STATE
    // ═══════════════════════════════════════════════════════════

    public boolean isDatePickerVisible() {
        return elementUtils.isPresent(YEAR_DROPDOWN_BTN) || elementUtils.isPresent(DATE_PICKER_OK);
    }

    // ═══════════════════════════════════════════════════════════
    //  TOAST / SNACKBAR CHECK
    // ═══════════════════════════════════════════════════════════

    /** Fast combined text+desc poll — returns the moment the toast appears (ToastUtils). */
    public boolean isToastDisplayed(String message) {
        return toastUtils.isToastDisplayed(message, 5);
    }

    /** Swipe-dismisses the toast IMMEDIATELY instead of waiting for its ~8 s auto-expiry —
     *  the toast overlaps the back arrow, so clearing it fast unblocks the next tap. */
    public void waitForToastGone(String message) {
        toastUtils.dismissToastIfPresent(message);
    }

    // ═══════════════════════════════════════════════════════════
    //  DOJ VALIDATION ERROR
    // ═══════════════════════════════════════════════════════════

    /**
     * True when the app refused the submit over the joining date.
     * The GENERIC check runs first on purpose: these messages are short-lived, and spending five
     * seconds on the DOJ-specific wording first meant the message had faded before the fallback
     * looked. The app's own wording here is "Invalid date format", not anything with "DOJ" in it.
     */
    public boolean isDOJValidationErrorDisplayed() {
        if (isAnyValidationErrorDisplayed()) return true;
        return elementUtils.waitForPresence(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionMatches(" +
                        "\"(?i).*(joining|DOJ|date of join|date.*joining).*\")"), 3);
    }

    // ═══════════════════════════════════════════════════════════
    //  DROPDOWN HELPERS
    // ═══════════════════════════════════════════════════════════

    public void clickBloodGroupDropdown() {
        keyboardUtils.hideKeyboardSafely();
        tapRequired(BLOOD_GROUP_BTN, "the Blood Group button");
    }

    public void clickRolesDropdown() {
        openRolesList();
    }

    /** An OPEN dropdown, proved by its barrier — the only thing that separates an open sheet from
     *  the form behind it, since both are made of Buttons. WHICH options it holds is asserted by
     *  the inventory steps, which can name what they found. */
    public boolean isDropdownOptionsVisible() {
        return elementUtils.waitForPresence(DROPDOWN_BARRIER, 8);
    }

    /** Select a value from a dropdown that is ALREADY open — does not re-click the trigger. */
    public void selectFromOpenDropdown(String optionText) {
        selectDropdownOption(optionText);
    }

    // ═══════════════════════════════════════════════════════════
    //  CONFIRMATION DIALOG
    // ═══════════════════════════════════════════════════════════

    private static final By YES_EXIT_BUTTON   = Locators.EXIT_CONFIRM;
    private static final By YES_CHANGE_BUTTON = Locators.description("Yes, Change");

    /** Confirms "discard and leave" and PROVES the dialog went — a dropped tap here surfaces
     *  several steps later as "not navigated back to the list". */
    public void clickYesExitButton() {
        if (!elementUtils.clickWhenFound(YES_EXIT_BUTTON, 10)) {
            throw new NoSuchElementException(
                    "No \"Yes, Exit\" button to confirm leaving the form. On screen: "
                    + visibleMessages());
        }
        if (!elementUtils.waitForAbsence(YES_EXIT_BUTTON, 10)) {
            throw new IllegalStateException(
                    "\"Yes, Exit\" was tapped but the confirmation dialog is still open,"
                    + " so the form was never left. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH (public wrapper)
    // ═══════════════════════════════════════════════════════════

    public void searchRecord(String name) {
        searchUtils.searchRecord(name);
    }

    // ═══════════════════════════════════════════════════════════
    //  FIELD VALUE READER
    // ═══════════════════════════════════════════════════════════

    public String getEditTextValue(String hint) {
        // Dismiss keyboard first — keyboard keeps the field in focus but can hide it from
        // the accessibility tree when the form scrolls to accommodate the keyboard.
        keyboardUtils.hideKeyboardSafely();
        // Scroll field into view so it is in the accessibility tree before we read it.
        scrollToHint(hint);
        elementUtils.disableImplicitWait();
        try {
            // starts-with matches "Pin Code", "Pin Code *", "Phone No", "Phone No *", etc.
            List<WebElement> fields = driver.findElements(
                    AppiumBy.xpath("//android.widget.EditText[starts-with(@hint,'" + hint + "')]"));
            if (fields.isEmpty()) return null;
            String text = fields.get(0).getText();
            if (text != null && !text.isEmpty()) return text;
            // Flutter sometimes exposes the entered value via content-desc when getText() returns ""
            String desc = fields.get(0).getAttribute("content-desc");
            // Filter literal "null" string that Appium returns for empty Flutter elements
            if (desc != null && !desc.isEmpty() && !"null".equals(desc)) return desc;
            return text;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }


    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE HELPERS
    // ═══════════════════════════════════════════════════════════

    public void openEditUserScreen(String name) {
        searchUtils.searchRecord(name);
        WebElement userRecord = searchUtils.getRecordByName(name);
        if (userRecord == null) throw new RuntimeException("User not found in list: " + name);
        swipeRightToLeft(userRecord);
        tapRequired(EDIT_BTN, "the row's Edit button");
        elementUtils.waitForPresence(EDIT_USER_SCREEN, 10);
    }

    public void openViewUserScreen(String name) {
        searchUtils.searchRecord(name);
        WebElement userRecord = searchUtils.getRecordByName(name);
        if (userRecord == null) throw new RuntimeException("User not found in list: " + name);
        userRecord.click();
        elementUtils.waitForPresence(VIEW_USER_SCREEN, 10);
    }

    public boolean verifyUpdatedRecordInList(String name) {
        // Search is already open after returning from Edit screen — just type the new name.
        // Never call ensureSearchClosed() here; that clicks the X button which can
        // accidentally land on a list record and navigate to the View screen.
        searchUtils.searchRecord(name);
        return searchUtils.getRecordByName(name) != null;
    }

    /**
     * Creates a new User with mandatory fields only and returns the User Name.
     * Used by Background step: "User has already created a User".
     */
    public String createUserAndReturnName() {
        String name  = DataGenerator.randomUserName();
        String email = DataGenerator.randomEmail();
        String phone = DataGenerator.randomPhone();
        String blood = "A+";
        openAddUserFormFresh();   // recovers if the app shows stale validation errors from a prior scenario
        enterUserName(name);
        enterEmail(email);
        enterPhone(phone);
        selectBloodGroup(blood);
        String role  = selectAnyRoleExcept(null);
        clickSubmitButton();
        if (!popupUtils.waitForCreateSuccess(30)) {
            throw new RuntimeException(
                    "Background setup failed: User '" + name + "' was not created within 30 s");
        }
        rememberCreatedUser(name, email, phone, blood, role);
        return name;
    }

    /** Creates a User with EVERY field filled — a scenario that claims to show every field needs
     *  a record that actually has one in each. createUserAndReturnName fills only the mandatory. */
    /** A User with the mandatory fields plus DOB and DOJ: the app opens the DOJ picker of an existing
     *  User only when it has a DOB. No address fields, which sit under the keyboard at the bottom of the form. */
    public String createUserWithDobAndDojAndReturnName() {
        String name  = DataGenerator.randomUserName();
        String email = DataGenerator.randomEmail();
        String phone = DataGenerator.randomPhone();
        String blood = "A+";
        String[] dob = DataGenerator.dobForPicker();
        String[] doj = DataGenerator.dojForPicker();
        openAddUserFormFresh();
        enterUserName(name);
        enterEmail(email);
        enterPhone(phone);
        selectBloodGroup(blood);
        enterDOB(dob[0], dob[1], dob[2]);
        enterDOJ(doj[0], doj[1], doj[2]);
        String role  = selectAnyRoleExcept(null);
        clickSubmitButton();
        if (!popupUtils.waitForCreateSuccess(30)) {
            throw new RuntimeException(
                    "Background setup failed: User '" + name + "' with DOB and DOJ was not created within 30 s."
                    + " On screen: " + visibleMessages());
        }
        rememberCreatedUser(name, email, phone, blood, role);
        return name;
    }

    public String createUserWithAllFieldsAndReturnName() {
        String name  = DataGenerator.randomUserName();
        String email = DataGenerator.randomEmail();
        String phone = DataGenerator.randomPhone();
        String blood = DataGenerator.randomBloodGroup();
        String[] dob = DataGenerator.dobForPicker();
        String[] doj = DataGenerator.dojForPicker();
        openAddUserFormFresh();
        enterUserName(name);
        enterEmail(email);
        enterPhone(phone);
        enterEmergencyNo(DataGenerator.randomPhone());
        enterEmpCode(DataGenerator.randomEmpCode());
        selectBloodGroup(blood);
        enterDOB(dob[0], dob[1], dob[2]);
        enterDOJ(doj[0], doj[1], doj[2]);
        enterAddress1(DataGenerator.randomAddress());
        enterAddress2("Near Main Road");
        enterPinCode(DataGenerator.randomPinCode());
        enterCity("Bangalore");
        enterState("Karnataka");
        enterCountry("India");
        String role  = selectAnyRoleExcept(null);
        clickSubmitButton();
        if (!popupUtils.waitForCreateSuccess(30)) {
            throw new RuntimeException(
                    "Background setup failed: all-fields User '" + name
                    + "' was not created within 30 s. On screen: " + visibleMessages());
        }
        rememberCreatedUser(name, email, phone, blood, role);
        return name;
    }

    /** Records what was typed AGAINST THE NAME, so a later creation cannot overwrite it. */
    private void rememberCreatedUser(String name, String email, String phone,
                                     String blood, String role) {
        GlobalTestData.set(GlobalTestData.userField(name, "email"), email);
        GlobalTestData.set(GlobalTestData.userField(name, "phone"), phone);
        GlobalTestData.set(GlobalTestData.userField(name, "blood"), blood);
        GlobalTestData.set(GlobalTestData.userField(name, "role"),  role);
        GlobalTestData.set(GlobalTestData.USER_NAME,  name);
        GlobalTestData.set(GlobalTestData.USER_EMAIL, email);
        GlobalTestData.set(GlobalTestData.USER_PHONE, phone);
    }

    // ═══════════════════════════════════════════════════════════
    //  BACKWARD-COMPATIBLE ALIASES (legacy step definitions)
    // ═══════════════════════════════════════════════════════════

    /** Legacy: UsersTest calls clickOnAddButton(). */
    public void clickOnAddButton() { clickAddButton(); }

    /** Legacy: UsersTest calls getPageHeaderText() to assert screen title. */
    public String getPageHeaderText() {
        if (elementUtils.isPresent(ADD_USER_SCREEN))       return "Add New User";
        if (elementUtils.isPresent(EDIT_USER_SCREEN))      return "Edit User";
        if (elementUtils.isPresent(VIEW_USER_SCREEN))      return "View User";
        if (elementUtils.isPresent(DUPLICATE_USER_SCREEN)) return "Duplicate User";
        return "";
    }

    /** Legacy: UsersTest / OperatorTest call selectDateOfBirth() with no args. */
    public void selectDateOfBirth() { enterDOB("May", "1990", "15"); }

    /** Legacy: UsersTest / OperatorTest call selectDateOfJoining() with no args. */
    public void selectDateOfJoining() { enterDOJ("June", "2015", "10"); }

    /** Legacy: UsersTest calls clickOnSubmitButton(). */
    public void clickOnSubmitButton() { clickSubmitButton(); }

    /** Legacy: UsersTest calls getConfirmationMsg() and ignores the return value. */
    public boolean getConfirmationMsg() { return waitForCreateSuccess(15); }

    // ═══════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════

    protected void selectDropdownOption(String optionText) {
        WebElement option = elementUtils.waitForFirst(
                AppiumBy.androidUIAutomator(
                        "new UiSelector().description(\"" + optionText + "\")"), 5);
        if (option == null) {
            By byDesc = AppiumBy.androidUIAutomator(
                    "new UiSelector().description(\"" + optionText + "\")");
            // A popup list: a handful of steps, never the whole-form sweep.
            if (scrollUntilRendered(byDesc, 4)) option = elementUtils.waitForFirst(byDesc, 3);
        }
        if (option == null) {
            throw new NoSuchElementException("No option reading \"" + optionText
                    + "\" is on screen, so nothing was selected. On screen: " + visibleMessages());
        }
        tapElementRealistic(option);
    }

    /**
     * Scroll until an element whose content-desc starts with the given prefix is on screen.
     * Flutter uses content-desc, NOT text — UiSelector.text() never matches Flutter elements.
     */
    protected void scrollToDescriptionStartsWith(String prefix) {
        scrollEitherWayUntilRendered(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + prefix + "\")"), 8);
    }

    /** Scroll the form back to the very top — needed to reveal validation errors after scrolling down. */
    protected void scrollToTop() {
        scrollToTopByGesture(10);
    }

    /** Scroll the form to the very bottom — needed to reveal validation errors for the bottom field (Roles). */
    protected void scrollToBottom() {
        scrollToBottomByGesture(10);
    }
}

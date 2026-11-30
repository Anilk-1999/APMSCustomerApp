package utilities;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * Builds locators for the element ids the app exposes.
 *
 * The ids are bare Flutter semantic ids (no "package:id/" prefix), which {@code AppiumBy.id()}
 * does NOT resolve — probed live against the app: 0 matches for both the bare and the
 * package-qualified form, while {@code UiSelector().resourceId()} matches. Appium Inspector
 * displays them under "id", which is misleading. Everything goes through here so that fact lives
 * in one place instead of being rediscovered per page object.
 */
public final class Locators {

    private Locators() { }

    /** Locator for one of the app's element ids, e.g. {@code id("bottomBarConf_Add")}. */
    public static By id(String resourceId) {
        return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + resourceId + "\")");
    }

    /** Locator for an id built from a per-row index, e.g. {@code indexedId("activityWidget_item", 0)}. */
    /**
     * Matches every element whose resource-id starts with the prefix — for rows and tiles whose id
     * carries the RECORD id (e.g. actGrp_row_1292, actGrpBottomList_activityTile_1542). The record
     * id is server data and changes per environment, so it must never be hardcoded in a locator.
     */
    public static By idStartingWith(String idPrefix) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\".*" + idPrefix + "_\\d+\")");
    }

    /** One specific record's row/tile, built from the id the app assigned to it. */
    public static By idForRecord(String idPrefix, String recordId) {
        return id(idPrefix + "_" + recordId);
    }

    /** Any element whose visible TEXT contains the value (dynamic data, never hardcoded). */
    public static By textContaining(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + value + "\")");
    }

    /** Any element whose content-desc STARTS WITH the value — e.g. a calendar day cell. */
    public static By descriptionStartingWith(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"" + value + "\")");
    }

    /** Any element whose content-desc contains the value. */
    public static By descriptionContaining(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + value + "\")");
    }

    /**
     * Exactly this content-desc. The cheapest match UiAutomator2 offers — prefer it over an
     * xpath like {@code //*[@content-desc='X']}, which walks the whole tree and, repeated in a
     * scroll loop, both slows a scenario down and can take the instrumentation with it.
     */
    public static By description(String value) {
        return AppiumBy.accessibilityId(value);
    }

    /** A specific widget class with exactly this content-desc. */
    public static By classWithDescription(String className, String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"" + className + "\").description(\"" + value + "\")");
    }

    /** A specific widget class whose content-desc starts with the value. */
    public static By classWithDescriptionStartingWith(String className, String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"" + className + "\")"
                        + ".descriptionStartsWith(\"" + value + "\")");
    }

    /** A specific widget class whose content-desc contains the value. */
    public static By classWithDescriptionContaining(String className, String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"" + className + "\")"
                        + ".descriptionContains(\"" + value + "\")");
    }

    /** Any element whose visible TEXT matches the regex. */
    public static By textMatching(String regex) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textMatches(\"" + regex + "\")");
    }

    /** Every tappable element of a widget class — e.g. the values an open dropdown lists. */
    public static By clickableOfClass(String className) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"" + className + "\").clickable(true)");
    }

    /** Every element of a widget class — e.g. all the checkboxes on a multi-select sheet. */
    public static By className(String className) {
        return AppiumBy.className(className);
    }

    /** Any element whose content-desc matches the regex — for labels built from several parts. */
    public static By descriptionMatching(String regex) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionMatches(\"" + regex + "\")");
    }

    /** Every element whose resource-id matches the pattern — for id'd rows and tiles. */
    public static By idMatching(String resourceIdPattern) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"" + resourceIdPattern + "\")");
    }

    public static By indexedId(String idPrefix, int index) {
        return id(idPrefix + "_" + index);
    }

    // ── App-wide ids (same on every module's screens) ────────────────────────
    // Bottom toolbar on every Configuration list screen, by its labels (bottomBarConf_Add etc. carry them); no screen
    // in the dumps shows any of these four labels twice.
    public static final By BOTTOM_BAR_ADD    = AppiumBy.accessibilityId("Add");
    public static final By BOTTOM_BAR_SEARCH = AppiumBy.accessibilityId("Search");
    public static final By BOTTOM_BAR_FILTER = AppiumBy.accessibilityId("Filter");
    public static final By BOTTOM_BAR_SORT   = AppiumBy.accessibilityId("Sort");

    /** The popup close X. Up to 1.0.21 the id sat on a wrapper around the Button; from 1.0.22 it is on the Button. */
    public static final By POPUP_CLOSE   = id("popupTitleMain_close");

    /**
     * The close X of ANY modal popup.
     *
     * The app uses two ids for it: popupTitleMain_close on the Add/Edit/View forms and
     * popupTitle_close on the subscription popups. Teardown has to recognise both — a scenario
     * that died inside a subscription popup used to leave it open, because the cleanup only knew
     * the "Main" one.
     */
    public static final By ANY_POPUP_CLOSE = idMatching("(popupTitle.*_close|prrOperatorTeamTitle_closeBtn)");

    /**
     * The close X of a subscription popup, which publishes NO resource-ids at all — so
     * {@link #ANY_POPUP_CLOSE}, being id-based, can never match it. A scenario that died inside
     * one therefore left it open, teardown reported success because the list toolbar underneath
     * keeps isOnListScreen() true, and every scenario after it failed on the profile button with
     * "Account Preferences drawer did not open": 40 cascade failures from one real fault.
     *
     * Measured structure — the title and the X are SIBLINGS inside the popup container:
     *   View[@content-desc='Machine Subscription']  then  Button (no desc, no id) = the X.
     */
    // The close X is a direct CHILD of the title node, not a following sibling. Measured from a
    // dump: the title View's only Button sibling is SUBMIT, so the old following-sibling::Button[1]
    // selected Submit — teardown tapped it while logging "closed via its unlabelled X", which both
    // failed to close the popup AND saved the record it was supposed to be abandoning. Every
    // scenario after one that died inside a subscription popup then failed on the profile button.
    public static final By IDLESS_SUBSCRIPTION_POPUP_CLOSE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Machine Subscription'"
            + " or @content-desc='Unit Subscription']"
            + "/android.widget.Button[not(@content-desc) or @content-desc='']");
    /** The subscription popup itself, for teardown to tell "cleared" from "still up". */
    public static final By SUBSCRIPTION_POPUP_TITLE = AppiumBy.xpath(
            "//android.view.View[@content-desc='Machine Subscription'"
            + " or @content-desc='Unit Subscription']");

    public static final By POPUP_TITLE_CLOSE = id("popupTitle_close");

    // Unsaved-changes "Confirmation Alert" shared by every form
    public static final By EXIT_ALERT       = AppiumBy.accessibilityId("Confirmation Alert");
    public static final By EXIT_CONFIRM     = AppiumBy.accessibilityId("Yes, Exit");
    public static final By EXIT_ALERT_CLOSE = id("backPop_closeBtn");

    // Shared list, menu, sheet and filter controls
    public static final By NO_RESULTS    = AppiumBy.accessibilityId("No results found");
    public static final By SCRIM_DISMISS = AppiumBy.accessibilityId("Dismiss");
    public static final By SCRIM         = AppiumBy.accessibilityId("Scrim");
    public static final By SHEET_CLEAR   = AppiumBy.accessibilityId("Clear");
    public static final By FILTER_APPLY  = id("filterWidget_applyBtn");

    public static final By BACK_BUTTON   = id("common_backButton");
    public static final By DRAWER_BACK   = id("drawer_backBtn");
    public static final By PROFILE_BUTTON = id("common_profileButton");
    public static final By UNIT_SELECTOR = id("changeUnit_selectorBtn");

    public static final By DASHBOARD_NAV_OVERVIEW = id("dashboardPage_navOverview");

    public static final By ACCOUNT_PREFERENCES_HEADER = AppiumBy.accessibilityId("Account Preferences");

    // ── Re-authentication gate (app reopened without a manual logout) ─────────
    // Two surfaces are involved:
    //  1. The APP's own lock screen — a Button with no resource-id, identified by its label.
    //  2. Samsung's SYSTEM credential dialog — genuine Android ids, so AppiumBy.id works here
    //     (unlike the Flutter app's semantic ids, which need UiSelector().resourceId()).
    private static final String SYS_BIOMETRIC = "com.samsung.android.biometrics.app.setting:id/";

    public static final By AUTH_APP_SCREEN   = AppiumBy.accessibilityId("Authentication Required");
    public static final By AUTH_APP_TAP      = AppiumBy.accessibilityId("Tap to authenticate");
    public static final By AUTH_USE_PIN      = AppiumBy.id(SYS_BIOMETRIC + "button_use_credential");
    public static final By AUTH_PIN_FIELD    = AppiumBy.id(SYS_BIOMETRIC + "lockPassword");
    public static final By AUTH_CONTINUE     = AppiumBy.id(SYS_BIOMETRIC + "btn_continue");
    public static final By AUTH_CANCEL       = AppiumBy.id(SYS_BIOMETRIC + "btn_cancel");
}

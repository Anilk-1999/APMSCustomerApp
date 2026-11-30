package pageObject.configurations.activities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import utilities.Locators;

/**
 * The activity list and the read-only View activity screen.
 */
public class ActivityViewPage extends ActivityCreatePage {

    public ActivityViewPage(AndroidDriver driver) { super(driver); }
    public boolean isViewActivityPopupStillOpen() { return elementUtils.waitForPresence(VIEW_POPUP, 3); }

    // ═══════════════════════════════════════════════════════
    //  GETTERS
    // ═══════════════════════════════════════════════════════

    public String getActivityIdValue() {
        WebElement field = elementUtils.firstOrNull(ACTIVITY_ID_FIELD);
        return field != null ? field.getAttribute("content-desc") : null;
    }

    /**
     * Captures current toggle ON/OFF state (used in View popup read-only tests).
     * /
     */
    public boolean captureToggleState() {
        WebElement toggle = elementUtils.firstOrNull(TOGGLE_SWITCH);
        return toggle != null && flutterUtils.getToggleState(toggle);
    }

    // ═══════════════════════════════════════════════════════
    //  VIEW POPUP — READ-ONLY FIELD INTERACTIONS
    // ═══════════════════════════════════════════════════════

    public void tapActivityNameInView() {
        tapIfPresent(ACTIVITY_NAME_FIELD);
    }

    public void tapDescriptionInView() {
        tapIfPresent(DESCRIPTION_FIELD);
    }

    public void tapToggleInView() {
        WebElement toggle = elementUtils.firstOrNull(TOGGLE_SWITCH);
        if (toggle != null) {
            try { toggle.click(); } catch (Exception ignored) {}
        }
    }

    /** How many popups with this title are on screen — proves a rapid tap opened only one. */
    public int countPopupsWithTitle(String title) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(Locators.descriptionContaining(title)).size();
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public void searchAndClickRecordMultipleTimesQuickly(String activityName) {
        searchUtils.searchRecord(activityName);
        WebElement record = searchUtils.getRecordByName(activityName);
        if (record != null) record.click();
        // Re-query to avoid StaleElementReferenceException on second click
        WebElement record2 = elementUtils.firstOrNull(Locators.descriptionContaining(activityName));
        if (record2 != null) {
            try { record2.click(); } catch (Exception ignored) {}
        }
    }
}

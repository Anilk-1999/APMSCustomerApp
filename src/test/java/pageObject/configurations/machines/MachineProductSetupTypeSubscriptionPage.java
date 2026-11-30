package pageObject.configurations.machines;

import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.WebElement;
import utilities.ElementUtils;

/**
 * The product setup type subscription for a machine, reached by long-pressing its row in the
 * list and picking the subscription from the action menu.
 */
public class MachineProductSetupTypeSubscriptionPage extends MachineViewPage {

    public MachineProductSetupTypeSubscriptionPage(AndroidDriver driver) { super(driver); }


    /** Per-row delete controls on the Add Product Setup Type screen. */
    public int countProductSetupTypeDeleteIcons() {
        elementUtils.disableImplicitWait();
        try { return driver.findElements(PSTYPE_DELETE_ICONS).size(); }
        catch (Exception e) { return 0; }
        finally { elementUtils.restoreImplicitWait(); }
    }

    // ═══════════════════════════════════════════════════════════
    //  PRODUCT SETUP TYPE SUBSCRIPTION
    //  Long-press a Machine -> Action Menus -> Product Setup Type Subscription -> full screen.
    //  Same add/delete/Submit structure as Operator/User, plus a per-row "Edit Product Setup
    //  Timer" popup whose two timer fields each open a "Select Duration" drum picker.
    // ═══════════════════════════════════════════════════════════

    public boolean isProductSetupTypeSubscriptionOptionVisible() {
        scrollActionMenuTo(PSTYPE_SUB_OPTION, "Product Setup Type");
        return elementUtils.waitForPresence(PSTYPE_SUB_OPTION, 6);
    }

    public boolean isProductSetupTypeSubmitVisible() {
        return elementUtils.isPresent(PSTYPE_SUBMIT);
    }

    /** The rapid "+" burst: only the first click is required. */
    public void clickPSTypeAddButtonRapidly() {
        clickAddButtonRapidly(PSTYPE_ADD, "The Product Setup Type \"+\" button");
    }

    public void clickProductSetupTypeSubmit() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> btns = driver.findElements(PSTYPE_SUBMIT);
            if (!btns.isEmpty()) { tapCenter(btns.get(0)); return; }
        } catch (Exception ignored) { /* NOSONAR */ }
        finally { elementUtils.restoreImplicitWait(); }
        elementUtils.clickWhenFoundByAccessibility("Submit", 5);
    }

    public void clickProductSetupTypeBack() {
        clickRequired(PSTYPE_BACK, "The Product Setup Type back arrow", 8);
    }

    public boolean waitForProductSetupTypeSubscriptionClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(PSTYPE_SUB_VIEW, timeoutSecs)
                || !elementUtils.isPresent(PSTYPE_SUB_VIEW);
    }
    public void selectOneProductSetupType()                   { selectOneInSheet("Select Product Setup Type"); }
    public void clickSelectAllProductSetupTypes()             { clickSelectAllInSheet("Select Product Setup Type"); }

    public void deleteProductSetupTypeFromSubscription() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> icons = driver.findElements(PSTYPE_DELETE_ICONS);
            if (!icons.isEmpty()) tapCenter(icons.get(0));   // coordinate tap — Flutter may ignore .click()
        } finally { elementUtils.restoreImplicitWait(); }
    }

    /**
     * Deletes every product setup type, looping on the DELETE ICONS until the badge reads 0.
     * Waits for the "+" first (rows load after the shell) and flings to the top to reveal
     * virtualized rows. Coordinate taps throughout — Flutter ignores .click().
     */
    public void deleteAllProductSetupTypesFromSubscription() {
        elementUtils.waitForPresence(PSTYPE_ADD, 10);   // view content loaded
        int stuck = 0;
        for (int i = 0; i < 80 && stuck < 3; i++) {
            if (countSubscribedProductSetupTypes() == 0) break;   // badge is authoritative
            elementUtils.disableImplicitWait();
            List<WebElement> icons;
            try { icons = driver.findElements(PSTYPE_DELETE_ICONS); }
            finally { elementUtils.restoreImplicitWait(); }
            if (icons.isEmpty()) {
                scrollToTopByGesture();
                if (!elementUtils.waitForPresence(PSTYPE_DELETE_ICONS, 2)) break;   // genuinely empty
                stuck++;
                continue;
            }
            int before = countSubscribedProductSetupTypes();
            tapCenter(icons.get(0));
            stuck = waitForPSTypeCountBelowOrGone(before, 5) ? 0 : stuck + 1;
        }
    }

    /** STRICT empty check: the badge reads 0 AND no delete icons remain, after flinging to the top. */
    public boolean waitForAllProductSetupTypesGone(int timeoutSecs) {
        scrollToTopByGesture();
        return elementUtils.waitUntilTrue("PSTypes gone", timeoutSecs, ElementUtils.POLL_STD,
                () -> countSubscribedProductSetupTypes() == 0
                   && driver.findElements(PSTYPE_DELETE_ICONS).isEmpty());
    }

    public boolean isProductSetupTypeSubscriptionEmpty() {
        return countSubscribedProductSetupTypes() == 0
            && !elementUtils.isPresent(PSTYPE_DELETE_ICONS);
    }

    /**
     * Taps the first subscribed row — its centre, clear of the right-edge trash icon — to open
     * the "Edit Product Setup Timer" popup.
     */
    public void openEditTimerForFirstSubscribedRecord() {
        elementUtils.disableImplicitWait();
        try {
            List<WebElement> rows = driver.findElements(PSTYPE_ITEMS);
            if (!rows.isEmpty()) { try { rows.get(0).click(); } catch (Exception e) { tapCenter(rows.get(0)); } }
        } finally { elementUtils.restoreImplicitWait(); }
    }

    public boolean isEditProductSetupTimerPopupDisplayed() {
        return elementUtils.waitForPresence(PSTYPE_EDIT_TIMER_POPUP, 10);
    }

    public boolean isMachineOutputTimerFieldVisibleInEdit() { return timerFieldCount() >= 1; }
    public boolean isProductSetupTimerFieldVisibleInEdit()  { return timerFieldCount() >= 2; }

    /** Opens the Select Duration picker for a timer field WITHOUT changing it (UI-presence checks). */
    public void openSelectDurationForTimer(int index) {
        tapTimerFieldByIndex(index);
    }

    public void clickEditProductSetupTimerSave() {
        clickRequired(PSTYPE_EDIT_TIMER_SAVE, "The Edit Product Setup Timer Save button", 8);
    }

    public void clickEditProductSetupTimerClose() {
        clickRequired(PSTYPE_EDIT_TIMER_CLOSE, "The Edit Product Setup Timer close button", 8);
    }

    public boolean waitForEditProductSetupTimerPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(PSTYPE_EDIT_TIMER_POPUP, timeoutSecs);
    }
}

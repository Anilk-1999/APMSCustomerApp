package pageObject.configurations.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import pageObject.SettingsFormPage;
import utilities.Locators;

import java.util.Map;

/** An existing machine's own settings: Machines > Action Menus > Settings > Machine. */
public class MachineSettingsPage extends SettingsFormPage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    private static final By BACK_BTN      = Locators.id("mcSettings_backBtn");
    private static final By SUBMIT_BTN    = Locators.id("mcSettings_saveBtn");
    private static final By MENU_ENTRY    = Locators.id("confBottomSheet_machine");
    private static final By ACTION_MENUS  = AppiumBy.accessibilityId("Action Menus");
    private static final By EXIT_ALERT    = Locators.id("backPop_confirmExitBtn");
    private static final By FIRST_FIELD   = Locators.id("mcSettings_authFeatureToggle");

    public MachineSettingsPage(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected String controlId(Setting s) {
        if (s.machineName() == null) throw new IllegalArgumentException("\"" + s.label() + "\" is a unit-only setting: a machine has no such control");
        return "mcSettings_" + s.machineName();
    }

    @Override
    public String screenName() {
        return "Machine settings";
    }

    @Override
    protected By submitButton() {
        return SUBMIT_BTN;
    }

    public void open(String machine) {
        MachineCreatePage machines = new MachineCreatePage(driver);
        machines.searchRecord(machine);
        machines.longPressRecord(machine);
        if (!elementUtils.waitForPresence(ACTION_MENUS, 10)) {
            throw new IllegalStateException("A long press on \"" + machine + "\" did not open Action Menus. On screen: " + visibleMessages());
        }
        Dimension size = utilities.DeviceMetrics.screenSize(driver);
        for (int step = 0; step < 4 && !elementUtils.isPresent(MENU_ENTRY); step++) {
            driver.executeScript("mobile: scrollGesture", Map.of(
                    "left", (int) (size.getWidth() * 0.10), "top", (int) (size.getHeight() * 0.50),
                    "width", (int) (size.getWidth() * 0.80), "height", (int) (size.getHeight() * 0.35),
                    "direction", "down", "percent", 0.8));
        }
        WebElement entry = elementUtils.waitForFirst(MENU_ENTRY, 5);
        if (entry == null) throw new org.openqa.selenium.NoSuchElementException("Action Menus of \"" + machine + "\" has no Settings > Machine entry");
        tapElementRealistic(entry);
        if (!elementUtils.waitForPresence(BACK_BTN, 15) || !elementUtils.waitForPresence(FIRST_FIELD, 15)) {
            throw new IllegalStateException("Machine settings of \"" + machine + "\" did not open with their fields. On screen: " + visibleMessages());
        }
    }

    public void leaveWithoutSaving() {
        WebElement back = elementUtils.waitForFirst(BACK_BTN, 10);
        if (back == null) throw new org.openqa.selenium.NoSuchElementException("Machine settings have no back arrow");
        tapElementRealistic(back);
        WebElement yes = elementUtils.waitForFirst(EXIT_ALERT, 3);
        if (yes != null) {
            throw new IllegalStateException("Machine settings asked the Confirmation Alert though nothing was changed on them");
        }
        if (!elementUtils.waitForAbsence(BACK_BTN, 10)) throw new IllegalStateException("Machine settings stayed open after the back arrow");
    }
}

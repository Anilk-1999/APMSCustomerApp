package pageObject.configurations.machines;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.SettingsFormPage;
import utilities.Locators;

/** The settings part of Add New Machine: a new machine's defaults, read without saving a machine. */
public class NewMachineSettingsPage extends SettingsFormPage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    private static final By SUBMIT_BTN = Locators.id("addMachine_submitBtn");
    private static final By ADD_TITLE  = Locators.description("Add New Machine");
    private static final By EXIT_ALERT = Locators.id("backPop_confirmExitBtn");

    public NewMachineSettingsPage(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected String controlId(Setting s) {
        if (s.machineName() == null) throw new IllegalArgumentException("\"" + s.label() + "\" is a unit-only setting: Add New Machine has no such control");
        return "addMachine_" + s.machineName();
    }

    @Override
    public String screenName() {
        return "Add New Machine";
    }

    @Override
    protected By submitButton() {
        return SUBMIT_BTN;
    }

    public void open(String license) {
        MachineCreatePage machines = new MachineCreatePage(driver);
        machines.clickAddButton();
        machines.selectLicenseType(license);
        if (!machines.isLicenseSelected(license)) throw new IllegalStateException("Add New Machine did not take the license \"" + license + "\"");
    }

    public void leaveWithoutSaving() {
        new MachineCreatePage(driver).clickBackArrow();
        WebElement yes = elementUtils.waitForFirst(EXIT_ALERT, 8);
        if (yes == null) throw new IllegalStateException("Add New Machine asked no Confirmation Alert on leaving a form with a license chosen");
        tapElementRealistic(yes);
        if (!elementUtils.waitForAbsence(ADD_TITLE, 10)) throw new IllegalStateException("Add New Machine stayed open after \"Yes, Exit\"");
    }
}

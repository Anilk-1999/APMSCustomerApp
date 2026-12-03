package StepDefinitions.configurations.units;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.SettingsFormPage;
import pageObject.SettingsFormPage.Kind;
import pageObject.SettingsFormPage.Setting;
import pageObject.configurations.machines.MachineSettingsPage;
import pageObject.configurations.machines.NewMachineSettingsPage;
import pageObject.configurations.units.UnitPage;
import pageObject.configurations.units.UnitPage.UnitRow;
import pageObject.configurations.units.UnitSettingsLedger;
import pageObject.configurations.units.UnitSettingsPage;
import pageObject.configurations.users.UserCreatePage;
import utilities.RunSettings;
import utilities.ScenarioContext;

import java.util.List;
import java.util.Map;

public class UnitSettingsSteps {

    private static final String NEW_VALUE      = "UNIT_SETTING_NEW_";
    private static final String MACHINE_VALUE  = "MACHINE_SETTING_NOTED_";
    private static final String BANNER         = "UNIT_SETTINGS_BANNER";
    private static final String TYPED          = "UNIT_SETTING_TYPED_";

    private AndroidDriver   driver;
    private final ScenarioContext context;
    private UnitSettingsPage settings;

    @SuppressWarnings("unused")
    public UnitSettingsSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UnitSettingsPage settings() {
        if (settings == null) settings = new UnitSettingsPage(driver);
        return settings;
    }

    // ═══════════════════════════════════════════════════════
    //  THE SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("the Unit settings should be displayed")
    public void theUnitSettingsShouldBeDisplayed() {
        Assert.assertTrue(settings().isDisplayed(), "The Unit settings screen is not displayed");
    }

    @And("the Unit settings should show the section {string}")
    public void theUnitSettingsShouldShowTheSection(String section) {
        Assert.assertTrue(settings().isSectionShown(section), "The Unit settings show no \"" + section + "\" section");
    }

    @And("the Unit settings field {string} should be read-only")
    public void theUnitSettingsFieldShouldBeReadOnly(String hint) {
        Assert.assertEquals(settings().readOnlyField(hint).getAttribute("enabled"), "false", "Unit settings \"" + hint + "\" is editable");
    }

    @And("the Unit settings field {string} should match the noted unit's {string}")
    public void theUnitSettingsFieldShouldMatchTheNotedUnits(String hint, String cardLabel) {
        UnitRow unit = UnitListSteps.noted(context);
        String field = settings().readOnlyField(hint).getAttribute("text").trim();
        String card = unit.detail(cardLabel);
        Assert.assertTrue(field.equals(card) || field.startsWith(card + ":"),
                "Unit settings \"" + hint + "\" reads \"" + field + "\" but unit " + unit.id() + " card shows " + cardLabel + " \"" + card + "\"");
    }

    // ═══════════════════════════════════════════════════════
    //  CHANGING A SETTING
    // ═══════════════════════════════════════════════════════

    @When("User makes sure the Unit setting {string} is on")
    public void userMakesSureTheUnitSettingIsOn(String label) {
        change(SettingsFormPage.setting(label), "on");
    }

    @When("User changes the Unit setting {string} to another value")
    public void userChangesTheUnitSettingToAnotherValue(String label) {
        Setting s = SettingsFormPage.setting(label);
        String current = settings().read(s);
        String wanted = switch (s.kind()) {
            case SWITCH -> current.equals("on") ? "off" : "on";
            case TEXT -> String.valueOf(Integer.parseInt(current) > 1 ? Integer.parseInt(current) - 1 : Integer.parseInt(current) + 1);
            case DROPDOWN -> otherOption(s, current);
            case WHEEL -> null;
        };
        if (s.kind() == Kind.WHEEL) {
            int cur = Integer.parseInt(current);
            try {
                change(s, String.valueOf(cur + 1));
            } catch (IllegalStateException atTheTop) {
                change(s, String.valueOf(cur - 1));
            }
            return;
        }
        if (s.label().equals("Allowed Roles")) {
            changeRoles();
            return;
        }
        change(s, wanted);
    }

    @When("User enters {string} in the Unit setting {string}")
    public void userEntersInTheUnitSetting(String value, String label) {
        Setting s = SettingsFormPage.setting(label);
        UnitSettingsLedger.remember(label, settings().read(s));
        settings().set(s, value);
        context.set(TYPED + label, value);
    }

    @When("User clears the Unit setting {string}")
    public void userClearsTheUnitSetting(String label) {
        userEntersInTheUnitSetting("", label);
    }

    private String otherOption(Setting s, String current) {
        List<String> options = settings().dropdownOptions(s);
        return options.stream().filter(o -> !o.equals(current)).findFirst()
                .orElseThrow(() -> new AssertionError("\"" + s.label() + "\" offers no option other than \"" + current + "\": " + options));
    }

    private void change(Setting s, String wanted) {
        String original = settings().read(s);
        if (original.equals(wanted)) {
            context.set(NEW_VALUE + s.label(), wanted);
            return;
        }
        UnitSettingsLedger.remember(s.label(), original);
        settings().set(s, wanted);
        context.set(NEW_VALUE + s.label(), wanted);
    }

    private void changeRoles() {
        Setting roles = SettingsFormPage.setting("Allowed Roles");
        String before = settings().read(roles);
        List<String> offered = settings().roleOptions();
        Assert.assertFalse(offered.isEmpty(), "The Select Roles picker offers no role");
        UnitSettingsLedger.remember(roles.label(), before);
        settings().toggleRole(offered.get(offered.size() - 1));
        String after = settings().read(roles);
        Assert.assertNotEquals(after, before, "Allowed Roles still read \"" + before + "\" after a role was ticked or unticked");
        context.set(NEW_VALUE + roles.label(), after);
        context.set("UNIT_ROLE_TOGGLED", offered.get(offered.size() - 1));
    }

    @And("User submits the Unit settings")
    public void userSubmitsTheUnitSettings() {
        context.set(BANNER, settings().submit());
    }

    @Then("the Unit settings should be saved with the message {string}")
    public void theUnitSettingsShouldBeSavedWithTheMessage(String message) {
        String banner = context.getString(BANNER);
        Assert.assertNotNull(banner, "The Unit settings were not submitted in this scenario");
        Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success") && UserCreatePage.labelHasLine(banner, message),
                "The banner after Submit reads \"" + banner.replace("\n", " / ") + "\", expected Success / " + message);
    }

    @Then("the Unit settings should not be saved and show {string}")
    public void theUnitSettingsShouldNotBeSavedAndShow(String message) {
        String banner = context.getString(BANNER);
        Assert.assertNotNull(banner, "The Unit settings were not submitted in this scenario");
        Assert.assertFalse(UserCreatePage.labelHasLine(banner, "Success"), "The refused value was saved: the banner reads \"" + banner.replace("\n", " / ") + "\"");
        List<String> shown = new java.util.ArrayList<>(settings().validationMessages());
        shown.add(banner);
        Assert.assertTrue(shown.stream().anyMatch(m -> m.contains(message)),
                "The Unit settings do not show \"" + message + "\". Validation messages on screen: " + shown + ". On screen: " + settings().visibleMessages());
        Assert.assertTrue(settings().isDisplayed(), "The Unit settings closed although the value was refused");
    }

    @Then("the Unit setting {string} should show the new value")
    public void theUnitSettingShouldShowTheNewValue(String label) {
        Assert.assertEquals(settings().read(SettingsFormPage.setting(label)), expectedNew(label), "Unit settings \"" + label + "\" after it was saved");
    }

    @Then("the Unit setting {string} should show {string}")
    public void theUnitSettingShouldShow(String label, String value) {
        Assert.assertEquals(settings().read(SettingsFormPage.setting(label)), value, "Unit settings \"" + label + "\"");
    }

    @Then("the Unit setting {string} should be hidden")
    public void theUnitSettingShouldBeHidden(String label) {
        Assert.assertFalse(settings().isShown(SettingsFormPage.setting(label)), "Unit settings still show \"" + label + "\"");
    }

    @Then("^the Unit setting \"([^\"]*)\" should be (enabled|disabled)$")
    public void theUnitSettingShouldBeEnabledOrDisabled(String label, String state) {
        Assert.assertEquals(settings().isEnabled(SettingsFormPage.setting(label)), state.equals("enabled"), "Unit settings \"" + label + "\" takes input");
    }

    @Then("the Unit setting {string} should be shown")
    public void theUnitSettingShouldBeShown(String label) {
        Assert.assertTrue(settings().isShown(SettingsFormPage.setting(label)), "Unit settings do not show \"" + label + "\"");
    }

    @Then("the Unit setting {string} should show its original value")
    public void theUnitSettingShouldShowItsOriginalValue(String label) {
        String original = UnitSettingsLedger.pending().get(label);
        Assert.assertNotNull(original, "\"" + label + "\" was not changed in this scenario");
        Assert.assertEquals(settings().read(SettingsFormPage.setting(label)), original, "Unit settings \"" + label + "\" after leaving without saving");
    }

    // ═══════════════════════════════════════════════════════
    //  LEAVING AND COMING BACK
    // ═══════════════════════════════════════════════════════

    @When("User taps the back arrow of the Unit settings")
    public void userTapsTheBackArrowOfTheUnitSettings() {
        settings().tapBack();
    }

    @Then("the Confirmation Alert should be shown for the Unit settings")
    public void theConfirmationAlertShouldBeShown() {
        Assert.assertTrue(settings().isExitAlertShown(), "No Confirmation Alert after leaving the changed Unit settings");
    }

    @Then("the Unit settings should close without a Confirmation Alert")
    public void theUnitSettingsShouldCloseWithoutAConfirmationAlert() {
        Assert.assertFalse(settings().isExitAlertShown(), "The Unit settings asked the Confirmation Alert though nothing was changed");
        Assert.assertTrue(settings().isClosed(), "The Unit settings stayed open after the back arrow");
    }

    @When("User answers {string} on the Confirmation Alert of the Unit settings")
    public void userAnswersOnTheConfirmationAlert(String answer) {
        if (answer.equals("Yes, Exit")) settings().confirmExit();
        else settings().cancelExit();
    }

    @When("User leaves the Unit settings")
    public void userLeavesTheUnitSettings() {
        settings().tapBack();
        Assert.assertFalse(settings().isExitAlertShown(), "Leaving the saved Unit settings asked the Confirmation Alert");
        Assert.assertTrue(settings().isClosed(), "The Unit settings stayed open after the back arrow");
    }

    @When("User reopens the Unit settings of the noted unit")
    public void userReopensTheUnitSettingsOfTheNotedUnit() {
        UnitPage list = new UnitPage(driver);
        if (settings().isDisplayed()) userLeavesTheUnitSettings();
        Assert.assertTrue(list.isListScreenDisplayed(), "The Units list did not show after leaving the Unit settings");
        list.longPressRow(UnitListSteps.noted(context).id());
        list.openActionMenuOption("Unit");
        Assert.assertTrue(settings().isDisplayed(), "The Unit settings did not open again");
    }

    @When("User goes back to Account Preferences")
    public void userGoesBackToAccountPreferences() {
        new UnitPage(driver).backToAccountPreferences();
    }

    @io.cucumber.java.en.Given("User opens Account Preferences")
    public void userOpensAccountPreferences() {
        new UnitPage(driver).backOutToAccountPreferences();
        Assert.assertEquals(new UserCreatePage(driver).getAccountPreferenceHeader(), "Account Preferences", "The screen header");
    }

    // ═══════════════════════════════════════════════════════
    //  A NEW MACHINE AND AN EXISTING MACHINE
    // ═══════════════════════════════════════════════════════

    @When("User opens Add New Machine with the {string} license")
    public void userOpensAddNewMachineWithTheLicense(String license) {
        new NewMachineSettingsPage(driver).open(license);
    }

    @Then("the new machine should start with the unit's new {string}")
    public void theNewMachineShouldStartWithTheUnitsNew(String label) {
        Assert.assertEquals(new NewMachineSettingsPage(driver).read(SettingsFormPage.setting(label)), expectedNew(label),
                "Add New Machine \"" + label + "\" (the unit's saved value is its default)");
    }

    @When("User leaves Add New Machine without saving")
    public void userLeavesAddNewMachineWithoutSaving() {
        new NewMachineSettingsPage(driver).leaveWithoutSaving();
    }

    @When("User opens the Machine settings of the test machine")
    public void userOpensTheMachineSettingsOfTheTestMachine() {
        new MachineSettingsPage(driver).open(RunSettings.testMachine());
    }

    @When("User notes the test machine's {string}")
    public void userNotesTheTestMachines(String label) {
        context.set(MACHINE_VALUE + label, new MachineSettingsPage(driver).read(SettingsFormPage.setting(label)));
    }

    @Then("the test machine should still show its noted {string}")
    public void theTestMachineShouldStillShowItsNoted(String label) {
        String noted = context.getString(MACHINE_VALUE + label);
        Assert.assertNotNull(noted, "The test machine's \"" + label + "\" was not noted in this scenario");
        Assert.assertEquals(new MachineSettingsPage(driver).read(SettingsFormPage.setting(label)), noted,
                RunSettings.testMachine() + " \"" + label + "\" after the unit's setting changed (an existing machine keeps its own)");
    }

    @When("User leaves the Machine settings without saving")
    public void userLeavesTheMachineSettingsWithoutSaving() {
        new MachineSettingsPage(driver).leaveWithoutSaving();
    }

    // ═══════════════════════════════════════════════════════
    //  PUTTING THE UNIT BACK
    // ═══════════════════════════════════════════════════════

    @After(value = "@unitsettings", order = 5000)
    public void putTheUnitSettingsBack() {
        driver = AppHooks.getDriver();
        settings = null;
        Map<String, String> originals = UnitSettingsLedger.pending();
        if (originals.isEmpty()) return;
        System.out.println("[UnitSettings] restoring " + originals);
        UnitPage list = new UnitPage(driver);
        list.backOutToAccountPreferences();
        new UserCreatePage(driver).clickOnSectionHeader("Configurations");
        new UserCreatePage(driver).clickOnFeature("Units");
        Assert.assertTrue(list.isListScreenDisplayed(), "Restore: the Units list did not open");
        String unit = list.waitForRows(r -> !r.isEmpty(), 10).get(0).id();
        list.longPressRow(unit);
        list.openActionMenuOption("Unit");
        UnitSettingsPage page = new UnitSettingsPage(driver);
        Assert.assertTrue(page.isDisplayed(), "Restore: the Unit settings did not open");
        boolean changed = false;
        String roles = originals.get("Allowed Roles");
        Object toggled = context.get("UNIT_ROLE_TOGGLED");
        if (roles != null && !page.read(SettingsFormPage.setting("Allowed Roles")).equals(roles)) {
            Assert.assertNotNull(toggled, "Restore: Allowed Roles differ from \"" + roles + "\" but no role toggle was recorded");
            page.toggleRole(String.valueOf(toggled));
            changed = true;
        }
        for (boolean switches : new boolean[]{true, false}) {
            for (Setting s : SettingsFormPage.SETTINGS) {
                String original = originals.get(s.label());
                if (original == null || s.label().equals("Allowed Roles") || (s.kind() == Kind.SWITCH) != switches) continue;
                if (page.read(s).equals(original)) continue;
                page.set(s, original);
                changed = true;
            }
        }
        if (!changed) {
            page.tapBack();
            if (page.isExitAlertShown()) page.confirmExit();
            for (String label : originals.keySet()) UnitSettingsLedger.restored(label);
            System.out.println("[UnitSettings] nothing to restore: every setting already reads its original " + originals.keySet());
            return;
        }
        String banner = page.submit();
        Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success"), "Restore: the Unit settings answered \"" + banner + "\"");
        Assert.assertTrue(page.isClosed(), "Restore: the Unit settings stayed open after a successful Submit");
        UnitSettingsPage check = new UnitSettingsPage(driver);
        list.longPressRow(unit);
        list.openActionMenuOption("Unit");
        for (Map.Entry<String, String> e : originals.entrySet()) {
            Assert.assertEquals(check.read(SettingsFormPage.setting(e.getKey())), e.getValue(), "Restore: Unit settings \"" + e.getKey() + "\" after the restore");
            UnitSettingsLedger.restored(e.getKey());
        }
        check.tapBack();
        System.out.println("[UnitSettings] restored and read back: " + originals.keySet());
    }

    private String expectedNew(String label) {
        String value = context.getString(NEW_VALUE + label);
        Assert.assertNotNull(value, "\"" + label + "\" was not changed in this scenario");
        return value;
    }
}

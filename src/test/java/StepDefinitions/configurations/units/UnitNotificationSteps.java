package StepDefinitions.configurations.units;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import pageObject.configurations.units.UnitNotificationPage;
import pageObject.configurations.units.UnitNotificationPage.Event;
import pageObject.configurations.units.UnitPage;
import pageObject.configurations.users.UserCreatePage;
import utilities.ScenarioContext;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

public class UnitNotificationSteps {

    private static final Path ORIGINALS = Paths.get("target", "notification-originals.properties");
    private static final String EVENT = "NOTIFICATION_EVENT";
    private static final String BANNER = "NOTIFICATION_BANNER";

    private AndroidDriver   driver;
    private final ScenarioContext context;
    private UnitNotificationPage page;

    @SuppressWarnings("unused")
    public UnitNotificationSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UnitNotificationPage page() {
        if (page == null) page = new UnitNotificationPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  THE SCREEN
    // ═══════════════════════════════════════════════════════

    @Then("Notification Setting should be displayed")
    public void notificationSettingShouldBeDisplayed() {
        Assert.assertTrue(page().isDisplayed(), "Notification Setting is not displayed");
    }

    @And("the first Notification tab should be {string}")
    public void theFirstNotificationTabShouldBe(String name) {
        List<String> tabs = page().tabs();
        Assert.assertEquals(tabs.get(0), name, "The first Notification tab of " + tabs);
    }

    @And("every event on the {string} tab should show a switch")
    public void everyEventOnTheTabShouldShowASwitch(String tab) {
        page().openTab(tab);
        List<Event> events = page().events();
        Assert.assertFalse(events.isEmpty(), "The \"" + tab + "\" tab lists no event with a switch");
        for (Event e : events) Assert.assertFalse(e.title().isEmpty(), "An event of the \"" + tab + "\" tab has no title: " + e);
    }

    // ═══════════════════════════════════════════════════════
    //  THE NOTED EVENT
    // ═══════════════════════════════════════════════════════

    @When("User notes the first event that is switched on")
    public void userNotesTheFirstEventThatIsSwitchedOn() {
        Event on = page().events().stream().filter(Event::on).findFirst()
                .orElseThrow(() -> new AssertionError("No notification event is switched on"));
        context.set(EVENT, on.title());
        remember(on.title(), true);
    }

    @When("^User switches the noted event (on|off)$")
    public void userSwitchesTheNotedEvent(String state) {
        page().setOn(event(), state.equals("on"));
    }

    @Then("^the noted event should be switched (on|off)$")
    public void theNotedEventShouldBeSwitched(String state) {
        Assert.assertEquals(page().isOn(event()), state.equals("on"), "The switch of \"" + event() + "\"");
    }

    @Then("^Notification Setting should (offer|not offer) Submit$")
    public void notificationSettingShouldOfferSubmit(String offer) {
        Assert.assertEquals(page().isSubmitShown(), offer.equals("offer"), "Notification Setting shows its Submit button");
    }

    @When("User submits the Notification settings")
    public void userSubmitsTheNotificationSettings() {
        context.set(BANNER, page().submit());
    }

    @Then("the Notification settings should be saved with the message {string}")
    public void theNotificationSettingsShouldBeSaved(String message) {
        String banner = context.getString(BANNER);
        Assert.assertNotNull(banner, "Notification Setting was not submitted in this scenario");
        Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success") && UserCreatePage.labelHasLine(banner, message),
                "The banner after the Notification Submit reads \"" + banner.replace("\n", " / ") + "\", expected Success / " + message);
    }

    @When("User taps the back arrow of Notification Setting")
    public void userTapsTheBackArrowOfNotificationSetting() {
        page().tapBack();
    }

    @Then("Notification Setting should close without a Confirmation Alert")
    public void notificationSettingShouldCloseWithoutAConfirmationAlert() {
        Assert.assertFalse(page().isExitAlertShown(), "Notification Setting asked the Confirmation Alert though nothing was changed");
        Assert.assertTrue(page().isClosed(), "Notification Setting stayed open after its back arrow");
    }

    @Then("the Confirmation Alert should be shown for Notification Setting")
    public void theConfirmationAlertShouldBeShownForNotificationSetting() {
        Assert.assertTrue(page().isExitAlertShown(), "No Confirmation Alert after leaving Notification Setting with an event switched");
    }

    @When("User answers {string} on the Confirmation Alert of Notification Setting")
    public void userAnswersOnTheConfirmationAlertOfNotificationSetting(String answer) {
        page().answerExitAlert(answer.equals("Yes, Exit"));
    }

    @When("User reopens the Notification settings of the noted unit")
    public void userReopensTheNotificationSettings() {
        UnitPage list = new UnitPage(driver);
        if (page().isOpenNow()) {
            page().tapBack();
            Assert.assertFalse(page().isExitAlertShown(), "Leaving Notification Setting after its Submit asked the Confirmation Alert");
        }
        Assert.assertTrue(list.isListScreenDisplayed(), "The Units list did not show after leaving Notification Setting");
        list.longPressRow(UnitListSteps.noted(context).id());
        list.openActionMenuOption("Notification");
        Assert.assertTrue(page().isDisplayed(), "Notification Setting did not open again");
    }

    // ═══════════════════════════════════════════════════════
    //  PUTTING THE EVENTS BACK
    // ═══════════════════════════════════════════════════════

    @After(value = "@unitnotification", order = 5000)
    public void putTheEventsBack() {
        driver = AppHooks.getDriver();
        page = null;
        Properties originals = load();
        if (originals.isEmpty()) return;
        UnitPage list = new UnitPage(driver);
        list.backOutToAccountPreferences();
        new UserCreatePage(driver).clickOnSectionHeader("Configurations");
        new UserCreatePage(driver).clickOnFeature("Units");
        Assert.assertTrue(list.isListScreenDisplayed(), "Restore: the Units list did not open");
        list.longPressRow(list.waitForRows(r -> !r.isEmpty(), 10).get(0).id());
        list.openActionMenuOption("Notification");
        Assert.assertTrue(page().isDisplayed(), "Restore: Notification Setting did not open");
        boolean changed = false;
        for (String title : originals.stringPropertyNames()) {
            boolean on = Boolean.parseBoolean(originals.getProperty(title));
            if (page().isOn(title) == on) continue;
            page().setOn(title, on);
            changed = true;
        }
        if (changed) {
            String banner = page().submit();
            Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success"), "Restore: Notification Setting answered \"" + banner + "\"");
            if (page().isOpenNow()) page().tapBack();
            list.longPressRow(list.waitForRows(r -> !r.isEmpty(), 10).get(0).id());
            list.openActionMenuOption("Notification");
            for (String title : originals.stringPropertyNames()) {
                Assert.assertEquals(page().isOn(title), Boolean.parseBoolean(originals.getProperty(title)), "Restore: the switch of \"" + title + "\" read back");
            }
        }
        page().tapBack();
        if (page().isExitAlertShown()) page().answerExitAlert(true);
        try {
            Files.deleteIfExists(ORIGINALS);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println("[Notification] restored: " + originals);
    }

    private void remember(String title, boolean on) {
        Properties p = load();
        if (p.containsKey(title)) return;
        p.setProperty(title, String.valueOf(on));
        try {
            Files.createDirectories(ORIGINALS.getParent());
            try (Writer w = Files.newBufferedWriter(ORIGINALS)) {
                p.store(w, "Notification events changed by tests - restored after each scenario");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("The notification originals could not be written", e);
        }
    }

    private static Properties load() {
        Properties p = new Properties();
        if (!Files.exists(ORIGINALS)) return p;
        try (Reader r = Files.newBufferedReader(ORIGINALS)) {
            p.load(r);
        } catch (IOException e) {
            throw new UncheckedIOException("The notification originals could not be read", e);
        }
        return p;
    }

    private String event() {
        String title = context.getString(EVENT);
        Assert.assertNotNull(title, "No notification event was noted in this scenario");
        return title;
    }
}

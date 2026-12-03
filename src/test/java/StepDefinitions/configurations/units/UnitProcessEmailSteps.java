package StepDefinitions.configurations.units;

import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pageObject.configurations.units.UnitPage;
import pageObject.configurations.units.UnitProcessEmailPage;
import pageObject.configurations.users.UserCreatePage;
import utilities.ScenarioContext;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;

public class UnitProcessEmailSteps {

    private static final Path ORIGINALS = Paths.get("target", "process-email-originals.properties");
    private static final String OWN_EMAIL = "PROCESS_EMAIL_OWN";
    private static final String REPORT    = "PROCESS_EMAIL_REPORT";
    private static final String BANNER    = "PROCESS_EMAIL_BANNER";

    private AndroidDriver   driver;
    private final ScenarioContext context;
    private UnitProcessEmailPage page;

    @SuppressWarnings("unused")
    public UnitProcessEmailSteps(AppHooks hooks, ScenarioContext context) {
        this.driver  = AppHooks.getDriver();
        this.context = context;
    }

    private UnitProcessEmailPage page() {
        if (page == null) page = new UnitProcessEmailPage(driver);
        return page;
    }

    // ═══════════════════════════════════════════════════════
    //  THE SCREEN
    // ═══════════════════════════════════════════════════════

    @And("User notes the signed-in user's email")
    public void userNotesTheSignedInUsersEmail() {
        WebElement tile = new UnitPage(driver).profileTile();
        String[] lines = String.valueOf(tile.getAttribute("content-desc")).split("\n");
        Assert.assertTrue(lines.length > 1 && lines[1].trim().contains("@"), "The profile tile shows no email: " + String.join(" / ", lines));
        context.set(OWN_EMAIL, lines[1].trim());
    }

    @Then("Process Email Settings should be displayed")
    public void processEmailSettingsShouldBeDisplayed() {
        Assert.assertTrue(page().isDisplayed(), "Process Email Settings are not displayed");
    }

    @And("the Process Email header count should equal the number of reports listed")
    public void theHeaderCountShouldEqualTheReportsListed() {
        Map<Integer, String> reports = page().reports();
        Assert.assertFalse(reports.isEmpty(), "Process Email Settings list no report");
        Assert.assertEquals(page().headerCount(), reports.size(), "Process Email header count against the reports listed " + reports.values());
    }

    @And("every report should show a switch and a recipient search box")
    public void everyReportShouldShowASwitchAndASearchBox() {
        for (Map.Entry<Integer, String> report : page().reports().entrySet()) {
            if (page().isOn(report.getKey())) {
                Assert.assertTrue(page().isSearchFieldShown(report.getKey()), "Report \"" + report.getValue() + "\" is on but shows no recipient search box");
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE NOTED REPORT
    // ═══════════════════════════════════════════════════════

    @When("User notes the first switched-on report that does not list the signed-in user's email")
    public void userNotesTheFirstReportWithoutTheOwnEmail() {
        for (Map.Entry<Integer, String> report : page().reports().entrySet()) {
            if (page().isOn(report.getKey()) && !page().emails(report.getKey()).contains(ownEmail())) {
                context.set(REPORT, report.getKey());
                remember(report.getKey());
                return;
            }
        }
        Assert.fail("Every switched-on report already lists " + ownEmail() + ", so none can take it");
    }

    @When("User notes the first report that is switched on")
    public void userNotesTheFirstReportThatIsSwitchedOn() {
        for (Map.Entry<Integer, String> report : page().reports().entrySet()) {
            if (page().isOn(report.getKey())) {
                context.set(REPORT, report.getKey());
                remember(report.getKey());
                return;
            }
        }
        Assert.fail("No report is switched on");
    }

    @When("User adds the signed-in user's email to the noted report")
    public void userAddsTheOwnEmailToTheNotedReport() {
        page().addEmail(report(), ownEmail());
    }

    @When("User removes the signed-in user's email from the noted report")
    public void userRemovesTheOwnEmailFromTheNotedReport() {
        page().removeEmail(report(), ownEmail());
    }

    @When("^User switches the noted report (on|off)$")
    public void userSwitchesTheNotedReport(String state) {
        page().setOn(report(), state.equals("on"));
    }

    @When("User types {string} in the recipient search of the noted report")
    public void userTypesInTheRecipientSearch(String text) {
        page().typeInSearch(report(), text);
    }

    @When("User presses Enter in the recipient search")
    public void userPressesEnterInTheRecipientSearch() {
        page().pressEnterInSearch();
    }

    @Then("the noted report should list the signed-in user's email")
    public void theNotedReportShouldListTheOwnEmail() {
        Assert.assertTrue(page().emails(report()).contains(ownEmail()), "Report " + report() + " recipients " + page().emails(report()) + " do not include " + ownEmail());
    }

    @Then("the noted report should not list the signed-in user's email")
    public void theNotedReportShouldNotListTheOwnEmail() {
        Assert.assertFalse(page().emails(report()).contains(ownEmail()), "Report " + report() + " still lists " + ownEmail());
    }

    @Then("the noted report should not list {string}")
    public void theNotedReportShouldNotList(String text) {
        Assert.assertFalse(page().emails(report()).contains(text), "Report " + report() + " took \"" + text + "\" as a recipient: " + page().emails(report()));
    }

    @Then("^the noted report should be switched (on|off)$")
    public void theNotedReportShouldBeSwitched(String state) {
        Assert.assertEquals(page().isOn(report()), state.equals("on"), "The switch of report " + report());
    }

    // ═══════════════════════════════════════════════════════
    //  SAVE, LEAVE, COME BACK
    // ═══════════════════════════════════════════════════════

    @When("User saves the Process Email settings")
    public void userSavesTheProcessEmailSettings() {
        context.set(BANNER, page().save());
    }

    @Then("the Process Email settings should be saved with the message {string}")
    public void theProcessEmailSettingsShouldBeSaved(String message) {
        String banner = context.getString(BANNER);
        Assert.assertNotNull(banner, "Process Email Settings were not saved in this scenario");
        Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success") && UserCreatePage.labelHasLine(banner, message),
                "The banner after the Process Email Save reads \"" + banner.replace("\n", " / ") + "\", expected Success / " + message);
    }

    @When("User reopens the Process Email settings of the noted unit")
    public void userReopensTheProcessEmailSettings() {
        UnitPage list = new UnitPage(driver);
        if (page().isOpenNow()) {
            page().tapBack();
            Assert.assertFalse(page().isExitAlertShown(), "Leaving the saved Process Email Settings asked the Confirmation Alert");
        }
        Assert.assertTrue(list.isListScreenDisplayed(), "The Units list did not show after leaving Process Email Settings");
        list.longPressRow(UnitListSteps.noted(context).id());
        list.openActionMenuOption("Process Email");
        Assert.assertTrue(page().isDisplayed(), "Process Email Settings did not open again");
    }

    @When("User taps the back arrow of Process Email Settings")
    public void userTapsTheBackArrow() {
        page().tapBack();
    }

    @Then("Process Email Settings should close without a Confirmation Alert")
    public void shouldCloseWithoutAConfirmationAlert() {
        Assert.assertFalse(page().isExitAlertShown(), "Process Email Settings asked the Confirmation Alert though nothing was changed");
        Assert.assertTrue(page().isClosed(), "Process Email Settings stayed open after the back arrow");
    }

    @Then("the Confirmation Alert should be shown for Process Email Settings")
    public void theConfirmationAlertShouldBeShown() {
        Assert.assertTrue(page().isExitAlertShown(), "No Confirmation Alert after leaving changed Process Email Settings");
    }

    @When("User answers {string} on the Confirmation Alert of Process Email Settings")
    public void userAnswersOnTheConfirmationAlert(String answer) {
        page().answerExitAlert(answer.equals("Yes, Exit"));
    }

    // ═══════════════════════════════════════════════════════
    //  PUTTING THE REPORTS BACK
    // ═══════════════════════════════════════════════════════

    @After(value = "@processemail", order = 5000)
    public void putTheReportsBack() {
        driver = AppHooks.getDriver();
        page = null;
        Properties originals = load();
        if (originals.isEmpty()) return;
        String own = String.valueOf(originals.getProperty("email"));
        UnitPage list = new UnitPage(driver);
        list.backOutToAccountPreferences();
        new UserCreatePage(driver).clickOnSectionHeader("Configurations");
        new UserCreatePage(driver).clickOnFeature("Units");
        Assert.assertTrue(list.isListScreenDisplayed(), "Restore: the Units list did not open");
        String unit = list.waitForRows(r -> !r.isEmpty(), 10).get(0).id();
        list.longPressRow(unit);
        list.openActionMenuOption("Process Email");
        Assert.assertTrue(page().isDisplayed(), "Restore: Process Email Settings did not open");
        boolean changed = false;
        for (String key : originals.stringPropertyNames()) {
            if (!key.endsWith(".on")) continue;
            int report = Integer.parseInt(key.split("\\.")[1]);
            boolean on = Boolean.parseBoolean(originals.getProperty(key));
            boolean listed = Boolean.parseBoolean(originals.getProperty("report." + report + ".own"));
            if (page().isOn(report) != on) {
                page().setOn(report, on);
                changed = true;
            }
            if (on && page().emails(report).contains(own) != listed) {
                if (listed) page().addEmail(report, own); else page().removeEmail(report, own);
                changed = true;
            }
        }
        if (changed) {
            String banner = page().save();
            Assert.assertTrue(UserCreatePage.labelHasLine(banner, "Success"), "Restore: Process Email Settings answered \"" + banner + "\"");
        } else {
            page().tapBack();
            if (page().isExitAlertShown()) page().answerExitAlert(true);
        }
        try {
            Files.deleteIfExists(ORIGINALS);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println("[ProcessEmail] restored: " + originals);
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private void remember(int report) {
        Properties p = load();
        if (p.containsKey("report." + report + ".on")) return;
        p.setProperty("email", ownEmail());
        p.setProperty("report." + report + ".on", String.valueOf(page().isOn(report)));
        p.setProperty("report." + report + ".own", String.valueOf(page().emails(report).contains(ownEmail())));
        try {
            Files.createDirectories(ORIGINALS.getParent());
            try (Writer w = Files.newBufferedWriter(ORIGINALS)) {
                p.store(w, "Process Email reports changed by tests - restored after each scenario");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("The Process Email originals could not be written", e);
        }
    }

    private static Properties load() {
        Properties p = new Properties();
        if (!Files.exists(ORIGINALS)) return p;
        try (Reader r = Files.newBufferedReader(ORIGINALS)) {
            p.load(r);
        } catch (IOException e) {
            throw new UncheckedIOException("The Process Email originals could not be read", e);
        }
        return p;
    }

    private String ownEmail() {
        String email = context.getString(OWN_EMAIL);
        Assert.assertNotNull(email, "The signed-in user's email was not noted in this scenario");
        return email;
    }

    private int report() {
        Object report = context.get(REPORT);
        Assert.assertNotNull(report, "No report was noted in this scenario");
        return (Integer) report;
    }
}

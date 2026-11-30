package StepDefinitions.insights.machines;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.Assert;

import hmi.HmiDevice;
import hmi.HmiRunData;
import hmi.HmiTestData;
import hooks.AppHooks;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiRegistrationPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.MachineNotificationsPage;
import pageObject.insights.machines.MachineNotificationsPage.Card;
import reporting.SoftFailures;

public class HmiSetupSteps extends HmiFlowSteps {

    /** The machine the HMI is registered to: from the run settings (HmiTestData), never fixed in code. */
    private static final String MACHINE = HmiTestData.machine();
    private static final List<String> STEP_TITLES = List.of("Machine info", "Sync data", "Verify data", "PLC setup", "Verify PLC", "Finish");
    private static final int OTP_WAIT_SECS = 40;

    private HmiDevice hmi;
    private HmiRegistrationPage registration;
    private static String machineGid;
    private int newestBefore;
    private Card otpCard;
    private String previousOtp;

    private HmiRegistrationPage registration() {
        if (registration == null) {
            registration = new HmiRegistrationPage();
        }
        return registration;
    }

    // ═══════════════════════════════════════════════════════
    //  PRECONDITIONS
    // ═══════════════════════════════════════════════════════

    @Given("the HMI is connected over USB")
    public void theHmiIsConnectedOverUsb() {
        hmi = HmiDevice.get();
        Assert.assertFalse(hmi.installedVersion().isEmpty(), "HMI " + hmi.serial() + ": the package " + HmiDevice.PACKAGE + " is not installed");
    }

    @Given("the HMI app is reset to its first launch")
    public void theHmiAppIsResetToItsFirstLaunch() {
        // always: the app left running may be the HMI's own kiosk copy, or one drawing in software (no OpenGL), and
        // either one shows the screen while the tests read another or lose taps (2026-11-17)
        hmi.resetToFirstLaunch();
        Assert.assertTrue(login().waitUntilShown("Machine Configuration", 30),
                "HMI after clearing its data and starting it: expected the first-launch screen \"Machine Configuration Required\"." + hmiSeen());
    }

    @Given("the HMI app is freshly installed from the HMI .deb")
    public void theHmiAppIsFreshlyInstalledFromTheHmiDeb() {
        Path deb = HmiDevice.debFile();
        Assert.assertNotNull(deb, "No HMI .deb on this computer: put apms-hmi-operator-console_<version>_arm64.deb in %USERPROFILE%\\ApkFiles or set APMS_HMI_DEB");
        hmi.installFromDeb(deb);
        Assert.assertTrue(login().waitUntilShown("Machine Configuration", 30),
                "HMI after installing " + deb.getFileName() + ": expected \"Machine Configuration Required\"." + hmiSeen());
    }

    @Given("the HMI is on its LOGOFF screen")
    public void theHmiIsOnItsLogoffScreen() {
        if (!login().onLogoffScreen(3)) {
            login().returnToLogoff(12);
        }
        Assert.assertTrue(login().onLogoffScreen(30),
                "HMI: expected the LOGOFF screen with the machine chip (\"Tap To Configure Machine\" or the machine's name)." + hmiSeen());
    }

    @Given("the HMI is registered to its machine")
    public void theHmiIsRegisteredToItsMachine() {
        registerTheHmiIfNeeded();
        Assert.assertTrue(login().onOperatorLogin(MACHINE, 30),
                "HMI: expected the operator login of the registered machine \"" + MACHINE + "\" (TEAM LOGIN, PLC & MQTT connected)." + hmiSeen());
    }

    public void registerTheHmiIfNeeded() {
        if (hmi == null) {
            theHmiIsConnectedOverUsb();
        }
        if (login().onOperatorLogin(MACHINE, 3)) {
            return;
        }
        // User, 2026-11-11: the HMI app is never restarted to get out of a screen; its own controls lead back to LOGOFF.
        boolean back = login().returnToLogoff(12);
        if (!back && login().blockedByEvidence() && hooks.AppHooks.getDriver() != null) {
            // a pending Control Plan evidence holds the HMI in SETUP or WAITING: the customer app sends it first
            if (!HmiRunData.has("machine")) HmiRunData.put("machine", login().machineChip());
            back = new ProductSetupSteps().returnHmiToLogoff();
        }
        Assert.assertTrue(back, "HMI: its own controls (Log out, Exit Setup, Cancel, Back, ...) did not lead back to LOGOFF." + hmiSeen());
        if (login().onOperatorLogin(MACHINE, 20)) {
            return;
        }
        System.out.println("[HMI] not registered - registering it with the known-good PLC settings");
        theHmiRegistrationIsOpenOnStep(6, STEP_TITLES.get(5));
        login().tap("Go to operator login");
    }

    @Given("the HMI registration is open on step {int} {string}")
    public void theHmiRegistrationIsOpenOnStep(int step, String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        Assert.assertEquals(title, STEP_TITLES.get(step - 1), "Feature: step " + step + " is called");
        userOpensTheMachinesNotificationsInTheCustomerApp();
        userNotesTheNewestOtpNotificationInTheCustomerApp();
        login().tap("Open registration");
        userEntersTheEngineersMobileNumberOnTheHmiKeypad();
        login().tap("Send OTP");
        aNewOtpNotificationShouldArriveInTheCustomerApp(MACHINE);
        userEntersTheOtpFromTheCustomerAppOnTheHmiKeypad();
        login().tap("Verify & continue");
        theHmiRegistrationShouldBeOnStep(1, STEP_TITLES.get(0));
        if (step >= 2) {
            registration().tap("Continue");
            theHmiRegistrationShouldBeOnStep(2, STEP_TITLES.get(1));
        }
        if (step >= 3) {
            registration().tap("Sync");
            Assert.assertTrue(registration().waitForSyncEnd(90), "HMI Sync data: the sync did not end within 90 s." + hmiSeen());
            registration().tap("Continue");
            theHmiRegistrationShouldBeOnStep(3, STEP_TITLES.get(2));
        }
        if (step >= 4) {
            registration().tap("Skip verification");
            theHmiRegistrationShouldBeOnStep(4, STEP_TITLES.get(3));
        }
        if (step >= 5) {
            registration().setPlcField("IP address", HmiTestData.plcIp());
            registration().setPlcField("Port", HmiTestData.setting("plc.port"));
            userConnectsTheHmiToThePlc();
            Assert.assertTrue(login().shows("PLC Register Mapping"), "HMI PLC setup: Connect to " + HmiTestData.plcIp() + " did not open the register mapping." + hmiSeen());
            registration().tap("Save mapping");
            theHmiRegistrationShouldBeOnStep(5, STEP_TITLES.get(4));
        }
        if (step >= 6) {
            registration().tap("Continue");
            Assert.assertTrue(login().waitUntilShown("STEP 6 OF 6", 15), "HMI Verify PLC: Continue did not open STEP 6 OF 6." + hmiSeen());
        }
    }

    @Given("no Modbus device should answer at {string} on the machine's PLC port")
    public void noModbusDeviceShouldAnswerAt(String ipRaw) {
        final String ip = HmiRunData.resolve(ipRaw);
        final int port = Integer.parseInt(HmiRunData.resolve("<plc port>"));
        Assert.assertFalse(hmi.portAnswers(ip, port), "HMI network: a device answers at " + ip + ":" + port + ", so it cannot stand for a PLC address with no PLC");
    }

    // ═══════════════════════════════════════════════════════
    //  ACTIONS ON THE HMI
    // ═══════════════════════════════════════════════════════

    @When("User taps {string} on the HMI")
    public void userTapsOnTheHmi(String controlRaw) {
        final String control = HmiRunData.resolve(controlRaw);
        login().tap(control);
    }

    @When("User taps {string} on the HMI {int} times quickly")
    public void userTapsOnTheHmiTimesQuickly(String controlRaw, int times) {
        final String control = HmiRunData.resolve(controlRaw);
        login().tapRepeatedly(control, times);
    }

    @When("User taps the {string} icon on the HMI")
    public void userTapsTheIconOnTheHmi(String iconRaw) {
        final String icon = HmiRunData.resolve(iconRaw);
        login().tap(icon);
    }

    @When("User enters {string} on the HMI keypad")
    public void userEntersOnTheHmiKeypad(String keysRaw) {
        final String keys = HmiRunData.resolve(keysRaw);
        login().typeOnKeypad(keys);
    }

    @When("User enters the engineer's mobile number on the HMI keypad")
    public void userEntersTheEngineersMobileNumberOnTheHmiKeypad() {
        login().typeOnKeypad(HmiTestData.engineerMobile());
    }

    @When("User enters a random unregistered mobile number on the HMI keypad")
    public void userEntersARandomUnregisteredMobileNumberOnTheHmiKeypad() {
        login().typeOnKeypad(HmiTestData.randomUnregisteredMobile());
    }

    @When("User enters the OTP from the customer app on the HMI keypad")
    public void userEntersTheOtpFromTheCustomerAppOnTheHmiKeypad() {
        Assert.assertNotNull(otpCard, "No OTP notification was read from the customer app before typing it on the HMI");
        login().typeOnKeypad(otpCard.otp());
    }

    @When("User enters the previous OTP on the HMI keypad")
    public void userEntersThePreviousOtpOnTheHmiKeypad() {
        Assert.assertNotNull(previousOtp, "No earlier OTP was read from the customer app");
        login().typeOnKeypad(previousOtp);
    }

    @When("User enters a wrong OTP on the HMI keypad")
    public void userEntersAWrongOtpOnTheHmiKeypad() {
        Assert.assertNotNull(otpCard, "No OTP notification was read from the customer app to make a wrong one from");
        StringBuilder wrong = new StringBuilder();
        for (char digit : otpCard.otp().toCharArray()) {
            wrong.append((digit - '0' + 1) % 10);
        }
        login().typeOnKeypad(wrong.toString());
    }

    @When("User waits until the HMI code expires")
    public void userWaitsUntilTheHmiCodeExpires() {
        Assert.assertTrue(login().waitUntilExpired(75), "HMI code step: \"Resend code\" did not appear within 75 s of sending the code." + hmiSeen());
    }

    @When("User restarts the HMI app")
    public void userRestartsTheHmiApp() {
        hmi.restartApp();
    }

    @When("User taps the HMI mobile number after its {int}th digit")
    public void userTapsTheHmiMobileNumberAfterItsDigit(int digit) {
        login().tapMobileNumberAfterDigit(digit);
    }

    @When("User sets the HMI PLC field {string} to {string}")
    public void userSetsTheHmiPlcFieldTo(String fieldRaw, String valueRaw) {
        final String field = HmiRunData.resolve(fieldRaw);
        final String value = HmiRunData.resolve(valueRaw);
        registration().setPlcField(field, value);
    }

    @When("User connects the HMI to the PLC")
    public void userConnectsTheHmiToThePlc() {
        String outcome = registration().connect(20);
        Assert.assertNotNull(outcome, "HMI PLC setup: Connect showed neither the register mapping nor a PLC error within 20 s." + hmiSeen());
    }

    @When("User taps the HMI Verify data tab {string}")
    public void userTapsTheHmiVerifyDataTab(String tabRaw) {
        final String tab = HmiRunData.resolve(tabRaw);
        registration().tapTab(tab);
    }

    @When("User selects width {string} for {string} in the HMI register mapping")
    public void userSelectsWidthForInTheHmiRegisterMapping(String widthRaw, String healthRaw) {
        final String width = HmiRunData.resolve(widthRaw);
        final String health = HmiRunData.resolve(healthRaw);
        registration().selectWidth(health, width);
    }

    @When("User selects the HMI 32-bit word order {string}")
    public void userSelectsTheHmi32BitWordOrder(String orderRaw) {
        final String order = HmiRunData.resolve(orderRaw);
        registration().selectWordOrder(order);
    }

    // ═══════════════════════════════════════════════════════
    //  THE CUSTOMER APP'S NOTIFICATIONS
    // ═══════════════════════════════════════════════════════

    @Given("the customer app shows the Notifications of {string}")
    public void theCustomerAppShowsTheNotificationsOf(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        if (machineGid != null && notifications().isOpenFor(machine)) {
            return;
        }
        InsightsNavigationPage navigation = new InsightsNavigationPage(AppHooks.getDriver());
        // the app is kept as it is between runs: from the machine view (or the screen over it) when it is there,
        // through the dashboard only when it is not
        if (!(info().isShown() || info().returnToMachineView()) || !machine.equals(navigation.machineViewTitle())) {
            // from the dashboard: popups the app puts over it after a login are closed first (they cover the profile button)
            openMachineView(machine);
        }
        Assert.assertEquals(navigation.machineViewTitle(), machine, "Customer app: the machine view title before opening its Notifications");
        machineGid = notifications().machineGid();
        notifications().open();
        Assert.assertTrue(notifications().isOpenFor(machine), "Customer app: the Notifications of " + machine + " did not open from the machine view menu");
    }

    @When("User opens the machine's Notifications in the customer app")
    public void userOpensTheMachinesNotificationsInTheCustomerApp() {
        theCustomerAppShowsTheNotificationsOf(MACHINE);
    }

    @When("User notes the newest OTP notification in the customer app")
    public void userNotesTheNewestOtpNotificationInTheCustomerApp() {
        notifications().refresh();
        newestBefore = notifications().newestCardId();
        Assert.assertTrue(newestBefore > 0, "Customer app Notifications of " + MACHINE + ": no notification card to start from");
    }

    @Then("a new OTP notification for {string} should arrive in the customer app")
    public void aNewOtpNotificationShouldArriveInTheCustomerApp(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        Card card = notifications().waitForOtpAfter(newestBefore, OTP_WAIT_SECS);
        Assert.assertNotNull(card, "Customer app Notifications: no new \"" + MachineNotificationsPage.OTP_TITLE + "\" card after #" + newestBefore
                + " within " + OTP_WAIT_SECS + " s of Send OTP on the HMI");
        Assert.assertTrue(card.text().contains(machine), "Customer app OTP card #" + card.id() + ": expected it to name " + machine + ", it reads: " + card.text());
        Assert.assertNotNull(card.otp(), "Customer app OTP card #" + card.id() + ": no 4-digit OTP in: " + card.text());
        if (otpCard != null) {
            previousOtp = otpCard.otp();
        }
        otpCard = card;
        newestBefore = card.id();
    }

    @Then("the OTP notification should read {string}")
    public void theOtpNotificationShouldRead(String expectedRaw) {
        final String expected = HmiRunData.resolve(expectedRaw);
        String regex = Pattern.quote(expected).replace("<otp>", "\\E\\d{4}\\Q").replace("<time>", "\\E\\d{2}-[A-Z][a-z]{2}-\\d{4} \\d{2}:\\d{2}\\Q");
        Assert.assertTrue(otpCard.text().matches(regex), "Customer app OTP card #" + otpCard.id() + ": expected \"" + expected + "\", it reads \"" + otpCard.text() + "\"");
    }

    @Then("the new OTP should differ from the expired one")
    public void theNewOtpShouldDifferFromTheExpiredOne() {
        Assert.assertNotNull(previousOtp, "No expired OTP was read before Resend code");
        Assert.assertNotEquals(otpCard.otp(), previousOtp, "Customer app OTP card #" + otpCard.id() + ": Resend code sent the same OTP as the expired one");
    }

    @Then("no new OTP notification should be in the customer app")
    public void noNewOtpNotificationShouldBeInTheCustomerApp() {
        List<Card> otp = notifications().otpCardsAfter(newestBefore);
        Assert.assertTrue(otp.isEmpty(), "Customer app Notifications: expected no OTP card after #" + newestBefore + ", found " + otp);
    }

    @Then("exactly one new OTP notification should be in the customer app")
    public void exactlyOneNewOtpNotificationShouldBeInTheCustomerApp() {
        Card first = notifications().waitForOtpAfter(newestBefore, OTP_WAIT_SECS);
        Assert.assertNotNull(first, "Customer app Notifications: no OTP card after #" + newestBefore + " within " + OTP_WAIT_SECS + " s");
        Card second = notifications().waitForOtpAfter(first.id(), 10);
        Assert.assertNull(second, "Customer app Notifications: a second OTP card #" + (second == null ? 0 : second.id()) + " came after #" + first.id() + " for one quick triple tap");
    }

    // ═══════════════════════════════════════════════════════
    //  WHAT THE HMI SHOWS
    // ═══════════════════════════════════════════════════════

    @Then("the HMI should show {string}")
    public void theHmiShouldShow(String textRaw) {
        final String text = HmiRunData.resolve(textRaw);
        Assert.assertTrue(login().waitUntilShown(text, 15), "HMI: expected \"" + text + "\" on screen." + hmiSeen());
    }

    @Then("the HMI should not show {string}")
    public void theHmiShouldNotShow(String textRaw) {
        final String text = HmiRunData.resolve(textRaw);
        Assert.assertFalse(login().shows(text), "HMI: expected no \"" + text + "\" on screen." + hmiSeen());
    }

    @Then("the HMI status should read {string}")
    public void theHmiStatusShouldRead(String statusRaw) {
        final String status = HmiRunData.resolve(statusRaw);
        Assert.assertEquals(login().status(), status, "HMI top bar: machine status");
    }

    @Then("the HMI should show the icon {string}")
    public void theHmiShouldShowTheIcon(String iconRaw) {
        final String icon = HmiRunData.resolve(iconRaw);
        Assert.assertTrue(login().waitUntilShown(icon, 15), "HMI top bar: expected the icon \"" + icon + "\"." + hmiSeen());
    }

    @Then("the HMI {string} button should be enabled")
    public void theHmiButtonShouldBeEnabled(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertTrue(login().steadyEnabledState(button, true), "HMI: expected \"" + button + "\" enabled (held for 600 ms), it is disabled." + hmiSeen());
    }

    @Then("the HMI {string} button should be disabled")
    public void theHmiButtonShouldBeDisabled(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertTrue(login().steadyEnabledState(button, false), "HMI: expected \"" + button + "\" disabled (held for 600 ms), it is enabled." + hmiSeen());
    }

    @Then("the HMI footer should show the installed HMI app version")
    public void theHmiFooterShouldShowTheInstalledHmiAppVersion() {
        String footer = login().footerVersion();
        Assert.assertTrue(footer.startsWith("· v" + hmi.installedVersion() + " "), "HMI footer: expected \"· v" + hmi.installedVersion() + " -(...)\", it reads \"" + footer + "\"");
    }

    @Then("the HMI Local settings should show the installed HMI app version")
    public void theHmiLocalSettingsShouldShowTheInstalledHmiAppVersion() {
        Assert.assertTrue(login().shows("v" + hmi.installedVersion()), "HMI Local settings > Software update: expected \"v" + hmi.installedVersion() + "\"." + hmiSeen());
    }

    @Then("the installed HMI app version should be the version of the HMI .deb")
    public void theInstalledHmiAppVersionShouldBeTheVersionOfTheHmiDeb() {
        Matcher m = Pattern.compile(Pattern.quote(HmiDevice.PACKAGE) + "_(.+?)_[a-z0-9]+\\.deb").matcher(HmiDevice.debFile().getFileName().toString());
        Assert.assertTrue(m.matches(), "HMI .deb name does not carry a version: " + HmiDevice.debFile().getFileName());
        Assert.assertEquals(hmi.installedVersion(), m.group(1), "HMI package version after installing " + HmiDevice.debFile().getFileName());
    }

    @Then("the HMI mobile number counter should read {string}")
    public void theHmiMobileNumberCounterShouldRead(String expectedRaw) {
        final String expected = HmiRunData.resolve(expectedRaw);
        Assert.assertEquals(login().waitForCounter(expected), expected, "HMI mobile number step: the counter under the number");
    }

    @Then("the HMI keypad should show the keys {string} and the {string} key")
    public void theHmiKeypadShouldShowTheKeys(String keysRaw, String iconKeyRaw) {
        final String keys = HmiRunData.resolve(keysRaw);
        final String iconKey = HmiRunData.resolve(iconKeyRaw);
        for (String key : keys.split(" ")) {
            Assert.assertTrue(login().screen().stream().anyMatch(n -> n.text().equals(key) && n.width() > 90 && n.onScreen()),
                    "HMI keypad: expected the key \"" + key + "\"." + hmiSeen());
        }
        Assert.assertTrue(login().shows(iconKey), "HMI keypad: expected the \"" + iconKey + "\" key." + hmiSeen());
    }

    @Then("the HMI code step should say it was sent to the engineer's mobile number")
    public void theHmiCodeStepShouldSayItWasSentToTheEngineersMobileNumber() {
        Assert.assertEquals(login().sentTo(), HmiTestData.formatted(HmiTestData.engineerMobile()), "HMI code step: the number after \"Sent to\"");
    }

    @Then("the HMI resend countdown should be running")
    public void theHmiResendCountdownShouldBeRunning() {
        String countdown = login().waitForCountdown(5);
        Assert.assertTrue(countdown.matches("1:00|0:[0-5]\\d"), "HMI code step: expected \"Resend in m:ss\" from 1:00 down, the countdown reads \"" + countdown + "\"." + hmiSeen());
    }

    @Then("the HMI code boxes should show {string}")
    public void theHmiCodeBoxesShouldShow(String digitsRaw) {
        final String digits = HmiRunData.resolve(digitsRaw);
        Assert.assertEquals(login().codeBoxes(), digits, "HMI code step: the digits in the four code boxes");
    }

    @Then("the HMI should open the operator login of {string}")
    public void theHmiShouldOpenTheOperatorLoginOf(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        Assert.assertTrue(login().onOperatorLogin(machine), "HMI: expected the operator login (TEAM LOGIN) of \"" + machine + "\"." + hmiSeen());
        Assert.assertEquals(login().status(), "LOGOFF", "HMI operator login: machine status");
    }

    @Then("the HMI machine chip should read {string}")
    public void theHmiMachineChipShouldRead(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        Assert.assertEquals(login().waitForMachineChip(machine, 5), machine, "HMI top bar: the machine chip (top left) within 5 s of the operator login");
    }

    @Then("the HMI TEAM LOGIN should show the team {string} led by {string}")
    public void theHmiTeamLoginShouldShowTheTeamLedBy(String teamRaw, String leadRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        final String lead = HmiRunData.resolve(leadRaw);
        List<String> teams = login().teams();
        Assert.assertTrue(teams.contains(team + " led by " + lead), "HMI TEAM LOGIN: expected the team \"" + team + "\" led by \"" + lead + "\", it shows " + teams);
    }

    // ═══════════════════════════════════════════════════════
    //  REGISTRATION STEPS
    // ═══════════════════════════════════════════════════════

    @Then("the HMI registration should be on step {int} {string}")
    public void theHmiRegistrationShouldBeOnStep(int step, String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        Assert.assertEquals(registration().waitForStep(step, 20), step, "HMI registration: the STEP n OF 6 label." + hmiSeen());
        Assert.assertEquals(registration().stepTitle(), title, "HMI registration step " + step + ": the step title");
    }

    @Then("^the HMI registration stepper should show (\\d+) steps? done$")
    public void theHmiRegistrationStepperShouldShowStepsDone(int done) {
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            expected.add(i < done ? STEP_TITLES.get(i) : String.valueOf(i + 1));
        }
        Assert.assertEquals(registration().stepper(), expected, "HMI registration stepper: a finished step shows its title, the others their number");
    }

    @Then("the HMI Machine info should show the machine {string}")
    public void theHmiMachineInfoShouldShowTheMachine(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        Assert.assertEquals(registration().machineName(), machine, "HMI Machine info: the machine name");
    }

    @Then("the HMI Machine info GID should be the machine's GID in the customer app")
    public void theHmiMachineInfoGidShouldBeTheMachinesGidInTheCustomerApp() {
        Assert.assertNotNull(machineGid, "The machine's GID was not read from the customer app's machine view");
        Assert.assertEquals(registration().gid(), machineGid, "HMI Machine info: GID against the customer app's machine view");
    }

    @Then("the HMI Machine info {string} should be {string}")
    public void theHmiMachineInfoShouldBe(String labelRaw, String valueRaw) {
        final String label = HmiRunData.resolve(labelRaw);
        final String value = HmiRunData.resolve(valueRaw);
        Assert.assertEquals(registration().infoValue(label), value, "HMI Machine info: " + label);
    }

    @Then("the HMI Machine info should show a license plan and an expiry later than today")
    public void theHmiMachineInfoShouldShowALicensePlanAndAnExpiryLaterThanToday() {
        String plan = registration().infoValue("LICENSE PLAN");
        String expiry = registration().infoValue("EXPIRY");
        Assert.assertFalse(plan.isBlank(), "HMI Machine info: LICENSE PLAN is empty." + hmiSeen());
        LocalDateTime until = LocalDateTime.parse(expiry, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Assert.assertTrue(until.isAfter(LocalDateTime.now()), "HMI Machine info: EXPIRY " + expiry + " is not later than now");
    }

    @Then("the HMI sync should finish with {string} and {string}")
    public void theHmiSyncShouldFinishWith(String headlineRaw, String summaryRaw) {
        final String headline = HmiRunData.resolve(headlineRaw);
        final String summary = HmiRunData.resolve(summaryRaw);
        Assert.assertTrue(registration().waitForSyncEnd(90), "HMI Sync data: the sync did not end within 90 s." + hmiSeen());
        Assert.assertTrue(login().shows(headline), "HMI Sync data: expected \"" + headline + "\"." + hmiSeen());
        Assert.assertTrue(login().shows(summary), "HMI Sync data: expected \"" + summary + "\"." + hmiSeen());
    }

    @Then("the HMI sync should list these APIs:")
    public void theHmiSyncShouldListTheseApis(DataTable table) {
        List<String> expected = new ArrayList<>();
        for (List<String> row : table.asLists()) {
            for (String cell : row) {
                if (cell != null && !cell.isBlank()) {
                    expected.add(cell.trim());
                }
            }
        }
        Assert.assertEquals(registration().apiNames(), expected, "HMI Sync data: the synced APIs, in screen order");
    }

    // ── generic registration checks: what the HMI lists is read from it, never fixed in the feature (user, 2026-11-18) ──

    private int apisToSync;

    @Then("the HMI should be ready to sync its APIs")
    public void theHmiShouldBeReadyToSyncItsApis() {
        apisToSync = registration().readyToSyncCount();
        Assert.assertTrue(apisToSync > 0, "HMI Sync data: \"Ready to sync " + apisToSync + " APIs\"." + hmiSeen());
        System.out.println("[HMI] Sync data: ready to sync " + apisToSync + " APIs");
    }

    /** As many APIs as "Ready to sync N APIs" said: "All N APIs synced", "N of N succeeded." and N different APIs listed. */
    @Then("the HMI sync should finish with every API synced")
    public void theHmiSyncShouldFinishWithEveryApiSynced() {
        Assert.assertTrue(apisToSync > 0, "Test setup problem: the APIs to sync were not read before the sync");
        theHmiSyncShouldFinishWith("All " + apisToSync + " APIs synced", apisToSync + " of " + apisToSync + " succeeded.");
        List<String> apis = registration().apiNames();
        System.out.println("[HMI] Sync data: synced " + apis);
        Assert.assertEquals(apis.size(), apisToSync, "HMI Sync data: the APIs listed after the sync " + apis);
        Assert.assertEquals(new java.util.HashSet<>(apis).size(), apis.size(), "HMI Sync data: an API is listed twice " + apis);
    }

    /**
     * Every dataset Verify data offers, as many as its "Dataset k of N" says: each with a table whose columns start with
     * "#", Previous disabled on the first, Next to the following one; the Health dataset's healths are noted for the
     * register mapping. A dataset that says it was not downloaded although the sync reported every API synced is an app
     * defect (Approvers: docs/HMI_SETUP_DEFECTS.md no. 2), recorded, and the walk goes on. A dataset the app adds is
     * covered as well.
     */
    @When("User checks every dataset of the HMI Verify data")
    public void userChecksEveryDatasetOfTheHmiVerifyData() {
        Matcher first = HmiRegistrationPage.DATASET.matcher(registration().waitForDatasetNumber(1));
        Assert.assertTrue(first.matches(), "HMI Verify data: no \"Dataset 1 of N\" label." + hmiSeen());
        int total = Integer.parseInt(first.group(2));
        theHmiButtonShouldBeDisabled("Previous");
        datasetNames.clear();
        for (int number = 1; number <= total; number++) {
            String label = registration().waitForDatasetNumber(number);
            Matcher m = HmiRegistrationPage.DATASET.matcher(label);
            Assert.assertTrue(m.matches() && Integer.parseInt(m.group(2)) == total, "HMI Verify data: dataset " + number + " reads \"" + label + "\", expected \"of " + total + "\"");
            String name = m.group(3).trim();
            datasetNames.add(name);
            if (registration().datasetHasTable(NOT_DOWNLOADED)) {
                List<String> columns = registration().columns();
                System.out.println("[HMI] Verify data " + label + ": columns " + columns);
                Assert.assertTrue(columns.size() > 1 && columns.get(0).equals("#") && columns.stream().noneMatch(String::isBlank),
                        "HMI Verify data " + name + ": its table should have a # column and named columns, it reads " + columns);
                if (DATASET_COLUMNS.containsKey(name)) Assert.assertEquals(columns, DATASET_COLUMNS.get(name), "HMI Verify data " + name + ": the table columns");
                if (name.equals("Health")) userNotesTheHealthsOfTheHmiHealthDataset();
            } else {
                SoftFailures.record("HMI registration, Verify data > " + name + ": \"" + NOT_DOWNLOADED + "\" although Sync data reported every API synced"
                        + (name.equals("Approvers") ? " (docs/HMI_SETUP_DEFECTS.md no. 2)" : ""));
            }
            if (number < total) userTapsOnTheHmi("Next");
        }
    }

    /** The datasets Verify data offers, in their order, as the walk above read them. */
    private final List<String> datasetNames = new ArrayList<>();

    private List<String> walkedDatasets() {
        Assert.assertFalse(datasetNames.isEmpty(), "Test setup problem: the Verify data datasets were not walked before this step");
        return datasetNames;
    }

    @Then("the HMI Verify data should show the {string} dataset")
    public void theHmiVerifyDataShouldShowTheDataset(String nameRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        System.out.println("[HMI] Verify data: " + registration().waitForDatasetNamed(name));
    }

    /** Each tab, from the last dataset to the first, opens its own dataset under its own number. */
    @When("User opens every HMI Verify data tab from the last to the first")
    public void userOpensEveryHmiVerifyDataTabFromTheLastToTheFirst() {
        List<String> names = walkedDatasets();
        for (int number = names.size(); number >= 1; number--) {
            String name = names.get(number - 1);
            registration().tapTab(name);
            String label = registration().waitForDatasetNumber(number);
            Assert.assertTrue(label.endsWith("· " + name), "HMI Verify data: the tab \"" + name + "\" opened \"" + label + "\"");
        }
    }

    @Then("Previous on the last HMI Verify data dataset should open the one before it")
    public void previousOnTheLastHmiVerifyDataDatasetShouldOpenTheOneBeforeIt() {
        List<String> names = walkedDatasets();
        int last = names.size();
        Assert.assertTrue(last > 1, "HMI Verify data offers only " + names + ", no dataset before the last");
        registration().tapTab(names.get(last - 1));
        registration().waitForDatasetNumber(last);
        userTapsOnTheHmi("Previous");
        String label = registration().waitForDatasetNumber(last - 1);
        Assert.assertTrue(label.endsWith("· " + names.get(last - 2)), "HMI Verify data: Previous on \"" + names.get(last - 1) + "\" opened \"" + label + "\"");
    }

    /** Every dataset lists rows (what they are is the machine's configuration, so they are printed, not fixed here). */
    @Then("every HMI Verify data dataset should list its rows, else an app defect is recorded")
    public void everyHmiVerifyDataDatasetShouldListItsRows() {
        List<String> names = walkedDatasets();
        for (int number = 1; number <= names.size(); number++) {
            String name = names.get(number - 1);
            registration().tapTab(name);
            registration().waitForDatasetNumber(number);
            if (!registration().datasetHasTable(NOT_DOWNLOADED)) {
                SoftFailures.record("HMI registration, Verify data > " + name + ": \"" + NOT_DOWNLOADED + "\" although Sync data reported every API synced (docs/HMI_SETUP_DEFECTS.md no. 2)");
                continue;
            }
            List<String> rows = registration().firstColumnRows();
            System.out.println("[HMI] Verify data " + name + " rows: " + rows);
            Assert.assertFalse(rows.isEmpty(), "HMI Verify data " + name + ": the table lists no rows." + hmiSeen());
        }
    }

    // ── the health register mapping: healths found by their sort, never by a fixed name ──

    /** The mapped healths in sort order (sort 1 first), each with its name, sort, selected width and register. */
    private List<Map<String, String>> mappedHealthsBySort() {
        List<String> healths = registration().mappedHealths();
        Assert.assertFalse(healths.isEmpty(), "HMI register mapping: no health cards." + hmiSeen());
        Assert.assertEquals(healths.size(), registration().mappedHealthCount(),
                "HMI register mapping: the health cards " + healths + " vs the count the mapping states (\"N · 16 / 32-bit\")");
        Map<Integer, Map<String, String>> bySort = new java.util.TreeMap<>();
        for (String health : healths) {
            Map<String, String> shown = new java.util.LinkedHashMap<>(registration().healthRow(health));
            Assert.assertTrue(shown.get("sort").matches("sort \\d+"), "HMI register mapping: " + health + " shows no \"sort N\" (found \"" + shown.get("sort") + "\")." + hmiSeen());
            shown.put("name", health);
            int sort = Integer.parseInt(shown.get("sort").substring(5));
            Assert.assertNull(bySort.put(sort, shown), "HMI register mapping: " + health + " and another health both have sort " + sort);
        }
        List<Integer> expectedSorts = new ArrayList<>();
        for (int i = 1; i <= healths.size(); i++) expectedSorts.add(i);
        Assert.assertEquals(new ArrayList<>(bySort.keySet()), expectedSorts, "HMI register mapping: the sorts of the " + healths.size() + " healths");
        return new ArrayList<>(bySort.values());
    }

    /** The widths read by the last register check, by health: what the mapping must show again after its save. */
    private final Map<String, String> notedWidths = new java.util.LinkedHashMap<>();

    /**
     * Each health's registers follow from the widths in sort order: from the health start, a 16-bit health takes one
     * register ("reg 4102"), a 32 or 32F health two ("reg 4103–4104").
     */
    @Then("the HMI register mapping should place every health's registers by its width from {string}")
    public void theHmiRegisterMappingShouldPlaceEveryHealthsRegistersByItsWidth(String startRaw) {
        int register = Integer.parseInt(HmiRunData.resolve(startRaw));
        notedWidths.clear();
        for (Map<String, String> health : mappedHealthsBySort()) {
            String width = health.get("width");
            Assert.assertTrue(WIDTHS.contains(width), "HMI register mapping: " + health.get("name") + " has no selected width of " + WIDTHS + " (found \"" + width + "\")." + hmiSeen());
            int size = width.equals("16") ? 1 : 2;
            String expected = size == 1 ? "reg " + register : "reg " + register + "–" + (register + 1);
            Assert.assertEquals(health.get("reg"), expected, "HMI register mapping: " + health.get("name") + " (" + health.get("sort") + ", " + width + "-bit) registers");
            notedWidths.put(health.get("name"), width);
            register += size;
        }
        System.out.println("[HMI] register mapping widths: " + notedWidths);
    }

    @Then("the HMI register mapping should keep the widths it had before the save")
    public void theHmiRegisterMappingShouldKeepTheWidthsItHadBeforeTheSave() {
        Assert.assertFalse(notedWidths.isEmpty(), "Test setup problem: no widths were read before the save");
        Map<String, String> now = new java.util.LinkedHashMap<>();
        for (Map<String, String> health : mappedHealthsBySort()) now.put(health.get("name"), health.get("width"));
        Assert.assertEquals(now, notedWidths, "HMI register mapping: the widths after Save mapping and Edit PLC settings");
    }

    @Then("the HMI register mapping should map every health 16-bit in sort order from {string}")
    public void theHmiRegisterMappingShouldMapEveryHealth16BitInSortOrderFrom(String startRaw) {
        for (Map<String, String> health : mappedHealthsBySort()) {
            Assert.assertEquals(health.get("width"), "16", "HMI register mapping: " + health.get("name") + " selected width (the filled button)");
        }
        theHmiRegisterMappingShouldPlaceEveryHealthsRegistersByItsWidth(startRaw);
    }

    @When("User selects width {string} for the health with sort {int} in the HMI register mapping")
    public void userSelectsWidthForTheHealthWithSort(String widthRaw, int sort) {
        List<Map<String, String>> healths = mappedHealthsBySort();
        Assert.assertTrue(sort >= 1 && sort <= healths.size(), "HMI register mapping: no health with sort " + sort + " among " + healths.size());
        registration().selectWidth(healths.get(sort - 1).get("name"), HmiRunData.resolve(widthRaw));
    }

    @When("User selects width {string} for the last health in the HMI register mapping")
    public void userSelectsWidthForTheLastHealth(String widthRaw) {
        List<Map<String, String>> healths = mappedHealthsBySort();
        registration().selectWidth(healths.get(healths.size() - 1).get("name"), HmiRunData.resolve(widthRaw));
    }

    @When("User selects width {string} for every health in the HMI register mapping")
    public void userSelectsWidthForEveryHealth(String widthRaw) {
        final String width = HmiRunData.resolve(widthRaw);
        for (Map<String, String> health : mappedHealthsBySort()) {
            if (!health.get("width").equals(width)) registration().selectWidth(health.get("name"), width);
        }
    }

    private static final List<String> WIDTHS = List.of("16", "32", "32F");

    /** The table layout of the datasets the HMI is known to download; a dataset it adds later gets the generic check only. */
    private static final Map<String, List<String>> DATASET_COLUMNS = Map.of(
            "Alarms", List.of("#", "ALARM NAME", "STOP-REASON IMAGE", "STOP-REASON SCRAP", "SCRAP TIMER", "IMAGE"),
            "Product", List.of("#", "PRODUCT", "LATEST CONVERSION", "IMAGE"),
            "Health", List.of("#", "HEALTH", "PARAMETER"));

    /** The HMI's PLC setup fields and the machine's settings they must hold (hmi.HmiTestData). */
    private static final Map<String, String> PLC_FIELDS = new java.util.LinkedHashMap<>();
    /** The register mapping's read and write rows and the settings behind them. */
    private static final Map<String, String> MAPPING_REGISTERS = new java.util.LinkedHashMap<>();
    /** Verify PLC's register tiles and the settings behind them. */
    private static final Map<String, String> VERIFY_REGISTERS = new java.util.LinkedHashMap<>();
    static {
        PLC_FIELDS.put("Protocol type", "<plc protocol>");
        PLC_FIELDS.put("IP address", "<plc ip>");
        PLC_FIELDS.put("Port", "<plc port>");
        PLC_FIELDS.put("Machine write base", "<machine write base>");
        PLC_FIELDS.put("Actuator write base", "<actuator write base>");
        PLC_FIELDS.put("Machine state register", "<machine state register>");
        PLC_FIELDS.put("Production count", "<production count register>");
        PLC_FIELDS.put("Reject count", "<reject count register>");
        PLC_FIELDS.put("Health start address", "<health start register>");
        MAPPING_REGISTERS.put("Machine state (0/1)", "<machine state register>");
        MAPPING_REGISTERS.put("Production count", "<production count register>");
        MAPPING_REGISTERS.put("Reject count", "<reject count register>");
        MAPPING_REGISTERS.put("Health start", "<health start register>");
        MAPPING_REGISTERS.put("Run-enable / lock", "<machine write base>");
        MAPPING_REGISTERS.put("Tower lamp red", "<tower lamp red>");
        MAPPING_REGISTERS.put("Tower lamp yellow", "<tower lamp yellow>");
        MAPPING_REGISTERS.put("Tower lamp green", "<tower lamp green>");
        MAPPING_REGISTERS.put("Buzzer", "<buzzer>");
        VERIFY_REGISTERS.put("MACHINE WRITE BASE", "<machine write base>");
        VERIFY_REGISTERS.put("ACTUATOR WRITE BASE", "<actuator write base>");
        VERIFY_REGISTERS.put("MACHINE STATE", "<machine state register>");
        VERIFY_REGISTERS.put("PRODUCTION COUNT", "<production count register>");
        VERIFY_REGISTERS.put("REJECT COUNT", "<reject count register>");
        VERIFY_REGISTERS.put("HEALTH START", "<health start register>");
    }

    @Then("the HMI PLC setup should show the machine's PLC settings")
    public void theHmiPlcSetupShouldShowTheMachinesPlcSettings() {
        PLC_FIELDS.forEach((field, setting) -> Assert.assertEquals(registration().plcField(field), HmiRunData.resolve(setting), "HMI PLC setup: " + field));
    }

    @Then("the HMI register mapping should show the machine's read and write registers")
    public void theHmiRegisterMappingShouldShowTheMachinesReadAndWriteRegisters() {
        MAPPING_REGISTERS.forEach((row, setting) -> Assert.assertEquals(registration().mappingRegister(row), HmiRunData.resolve(setting), "HMI register mapping: " + row));
    }

    @Then("the HMI Verify PLC should show the machine's PLC registers")
    public void theHmiVerifyPlcShouldShowTheMachinesPlcRegisters() {
        VERIFY_REGISTERS.forEach((tile, setting) -> Assert.assertEquals(registration().verifyRegister(tile), HmiRunData.resolve(setting), "HMI Verify PLC: " + tile));
    }

    @Then("the HMI Verify data should show {string}")
    public void theHmiVerifyDataShouldShow(String datasetRaw) {
        final String dataset = HmiRunData.resolve(datasetRaw);
        Assert.assertEquals(registration().waitForDataset(dataset), dataset, "HMI Verify data: the dataset label under the table");
    }

    // ── checks of known registration defects that an end-to-end journey goes past (SoftFailures) ──────────────

    private static final String NOT_DOWNLOADED = "This dataset was not downloaded. Go back to Sync data and sync again.";

    @Then("the HMI PLC setup should offer the machine's PLC address {string}, else an app defect is recorded")
    public void theHmiPlcSetupShouldOfferTheMachinesPlcAddress(String ipRaw) {
        final String ip = HmiRunData.resolve(ipRaw);
        String offered = registration().plcField("IP address");
        if (!offered.equals(ip)) {
            SoftFailures.record("HMI registration, PLC setup after a first launch offers the IP address \"" + offered + "\", not the machine's PLC "
                    + ip + " (docs/HMI_SETUP_DEFECTS.md no. 1)");
        }
    }

    @Then("the HMI machine chip should read {string}, else an app defect is recorded")
    public void theHmiMachineChipShouldReadElseADefectIsRecorded(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        String chip = login().waitForMachineChip(machine, 5);
        if (!chip.equals(machine)) {
            SoftFailures.record("HMI operator login right after the registration: the machine chip reads \"" + chip + "\" 5 s after it opened, not \""
                    + machine + "\" (docs/HMI_SETUP_DEFECTS.md no. 6)");
        }
    }

    @Then("the HMI {word} dataset should show the columns {string}")
    public void theHmiDatasetShouldShowTheColumns(String datasetRaw, String columnsRaw) {
        final String dataset = HmiRunData.resolve(datasetRaw);
        final String columns = HmiRunData.resolve(columnsRaw);
        Assert.assertEquals(registration().columns(), List.of(columns.split(", ")), "HMI Verify data " + dataset + ": the table columns");
    }

    @Then("^the HMI (\\w+) dataset should list (\".+\")$")
    public void theHmiDatasetShouldList(String datasetRaw, String quotedRaw) {
        final String dataset = HmiRunData.resolve(datasetRaw);
        final String quoted = HmiRunData.resolve(quotedRaw);
        List<String> rows = registration().firstColumnRows();
        Matcher m = Pattern.compile("\"([^\"]+)\"").matcher(quoted);
        while (m.find()) {
            Assert.assertTrue(rows.contains(m.group(1)), "HMI Verify data " + dataset + ": expected the row \"" + m.group(1) + "\", the table lists " + rows);
        }
    }

    @Then("the HMI PLC setup should show:")
    public void theHmiPlcSetupShouldShow(DataTable table) {
        for (Map.Entry<String, String> field : table.asMap(String.class, String.class).entrySet()) {
            Assert.assertEquals(registration().plcField(field.getKey()), HmiRunData.resolve(field.getValue()), "HMI PLC setup: " + field.getKey());
        }
    }

    @Then("the HMI 32-bit word order should be {string}")
    public void theHmi32BitWordOrderShouldBe(String orderRaw) {
        final String order = HmiRunData.resolve(orderRaw);
        Assert.assertEquals(registration().wordOrder(), order, "HMI register mapping: the selected 32-bit word order (the filled button)");
    }

    @Then("the HMI register mapping should show the read registers:")
    public void theHmiRegisterMappingShouldShowTheReadRegisters(DataTable table) {
        mappingRegisters(table, "read");
    }

    @Then("the HMI register mapping should show the write registers:")
    public void theHmiRegisterMappingShouldShowTheWriteRegisters(DataTable table) {
        mappingRegisters(table, "write");
    }

    private void mappingRegisters(DataTable table, String kind) {
        for (Map.Entry<String, String> register : table.asMap(String.class, String.class).entrySet()) {
            Assert.assertEquals(registration().mappingRegister(register.getKey()), HmiRunData.resolve(register.getValue()), "HMI register mapping, " + kind + " registers: " + register.getKey());
        }
    }

    /** The machine's healths as the HMI downloaded them (Verify data, Health dataset), for the register mapping check. */
    @When("User notes the healths of the HMI Health dataset")
    public void userNotesTheHealthsOfTheHmiHealthDataset() {
        List<String> healths = registration().firstColumnRows();
        Assert.assertFalse(healths.isEmpty(), "HMI Verify data, Health dataset: no health rows to note." + hmiSeen());
        HmiRunData.put("healths", String.join("\n", healths));
        System.out.println("[HMI] the machine's healths: " + healths);
    }

    /**
     * The healths the mapping lists (only those read from the PLC: the machine's manual and session healths are not
     * mapped), as many as its "N · 16 / 32-bit" says, each a health of the HMI's Health dataset, sorts 1..N, 16-bit by
     * default, and its register the health start plus its place in sort order ("Healths map to read registers in sort
     * order from 4102"). Which healths and their order are the machine's configuration (2026-11-17: Analog Health and
     * Counter Health swapped places; the dataset held 12 healths, 5 of them mapped), so they are read, never written here.
     */
    @Then("the HMI register mapping should map its healths in sort order from {string}, each a noted health and 16-bit by default")
    public void theHmiRegisterMappingShouldMapItsHealthsInSortOrder(String startRaw) {
        String noted = HmiRunData.get("healths");
        Assert.assertTrue(noted != null && !noted.isBlank(), "No healths were noted from the HMI Health dataset before the register mapping check");
        List<String> dataset = List.of(noted.split("\n"));
        for (Map<String, String> health : mappedHealthsBySort()) {
            Assert.assertTrue(dataset.contains(health.get("name")), "HMI register mapping: \"" + health.get("name") + "\" is not a health of the HMI's Health dataset " + dataset);
        }
        theHmiRegisterMappingShouldMapEveryHealth16BitInSortOrderFrom(startRaw);
    }

    @Then("the HMI register mapping should show the health registers:")
    public void theHmiRegisterMappingShouldShowTheHealthRegisters(DataTable table) {
        for (List<String> row : table.asLists()) {
            Map<String, String> shown = registration().healthRow(row.get(0));
            Assert.assertEquals(shown.get("sort"), row.get(1), "HMI register mapping: " + row.get(0) + " sort");
            Assert.assertEquals(shown.get("width"), row.get(2), "HMI register mapping: " + row.get(0) + " selected width (the filled button)");
            Assert.assertEquals(shown.get("reg"), row.get(3), "HMI register mapping: " + row.get(0) + " registers");
        }
    }

    @Then("the HMI Verify PLC should show the registers:")
    public void theHmiVerifyPlcShouldShowTheRegisters(DataTable table) {
        for (Map.Entry<String, String> register : table.asMap(String.class, String.class).entrySet()) {
            Assert.assertEquals(registration().verifyRegister(register.getKey()), HmiRunData.resolve(register.getValue()), "HMI Verify PLC: " + register.getKey());
        }
    }
}

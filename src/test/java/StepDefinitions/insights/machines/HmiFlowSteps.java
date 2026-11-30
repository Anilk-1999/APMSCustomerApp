package StepDefinitions.insights.machines;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import pageObject.hmi.HmiLoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.MachineNotificationsPage;

/**
 * What the HMI production-flow step classes share: the run's machine, the pages every one of them uses (the HMI's top
 * bar and screens, the customer app's machine view and its Notifications), the "The HMI showed: ..." end of a failure
 * message, and the way back to the machine view in the customer app.
 *
 * No step definitions or hooks here: Cucumber does not let a step class extend a class that has them.
 */
abstract class HmiFlowSteps {

    /** The middle dot the HMI and the customer app write between two values ("Present · signed in at ..."). */
    static final String DOT = "·";
    /** How long the customer app is given to show what the HMI did (it reads it from the server). */
    static final int APP_WAIT_SECS = 60;

    private HmiLoginPage login;
    private MachineInformationPage info;
    private MachineNotificationsPage notifications;

    /** The machine the run works on: found at run time (HmiProductionDataSteps), never written into the code. */
    static String machine() {
        return HmiRunData.get("machine");
    }

    /** A raw material serial no earlier run used: "AUTO" and the time to the second. */
    static String newSerial() {
        return "AUTO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
    }

    HmiLoginPage login() {
        if (login == null) login = new HmiLoginPage();
        return login;
    }

    MachineInformationPage info() {
        if (info == null || !info.isOn(AppHooks.getDriver())) info = new MachineInformationPage(AppHooks.getDriver());
        return info;
    }

    MachineNotificationsPage notifications() {
        if (notifications == null || !notifications.isOn(AppHooks.getDriver())) notifications = new MachineNotificationsPage(AppHooks.getDriver());
        return notifications;
    }

    /** The end of an HMI failure message: what its screen showed at that moment. */
    String hmiSeen() {
        return " The HMI showed: " + login().visibleTexts();
    }

    /** Within a scenario the app is already on this machine: one look, its own back arrows if needed, full navigation last. */
    void showInformation() {
        if (info().isShown() || info().returnToMachineView()) return;
        openMachineView(machine());
    }

    /**
     * The machine's Information (M2) from wherever the customer app is, the dashboard after a login included, then its
     * title checked. A Check Approval popup the app puts up for a pending evidence is closed first (and logged).
     */
    void openMachineView(String machine) {
        InsightsNavigationPage navigation = new InsightsNavigationPage(AppHooks.getDriver());
        logClosedPopup(info().closeSetupApprovalPopup());
        logClosedPopup(info().closeCheckApprovalPopup());
        if (!info().isShown() && !info().returnToMachineView()) {
            // On the dashboard (after a login) the app opens a Check Approval popup for an overdue evidence a few
            // seconds late; it covers the profile button, so it is waited for and closed first.
            logClosedPopup(info().closeCheckApprovalPopupIfItAppears(5));
            try {
                navigation.openMachineView(machine);
            } catch (org.openqa.selenium.NoSuchElementException late) {
                String popup = info().closeCheckApprovalPopup();
                if (popup == null) throw late;
                logClosedPopup(popup);
                navigation.openMachineView(machine);
            }
            // 2026-11-22 evening: a slow backend left the machine view on its loading skeleton for over 22 s
            long from = System.currentTimeMillis();
            Assert.assertTrue(info().isOpen(60), "Customer app: the machine view of " + machine + " still loading 60 s after its card was tapped");
            long took = (System.currentTimeMillis() - from) / 1000;
            if (took > 10) System.out.println("[App] the machine view of " + machine + " took " + took + " s to load");
        }
        Assert.assertEquals(navigation.machineViewTitle(), machine, "Customer app: the machine view title");
    }

    private static void logClosedPopup(String popup) {
        if (popup != null) System.out.println("[App] closed a Check Approval popup the app opened for a pending evidence: " + popup);
    }
}

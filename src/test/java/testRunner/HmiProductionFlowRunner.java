package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * The HMI production flow (operator login and logout today; product setup next), driven on the machine's HMI over
 * USB and checked in the customer app. Run: mvn test -Dtest=HmiProductionFlowRunner (APMS_DEVICE_PIN set, the HMI on
 * USB, the emulator started with -camera-back virtualscene for the approval QR scans).
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    // No 01_Login.feature: the customer app is reused as it is (keepAppState), and AppHooks logs in only when the
    // app shows it is logged out.
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Machines/HmiProductionFlow"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines", "hooks"},
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice and not @needsanswer and not @manual and not @hmirestart",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/hmi-production-flow.html",
        "json:target/cucumber-reports/hmi-production-flow.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class HmiProductionFlowRunner {

    // User, 2026-11-11: never close or restart the customer app or the HMI app between runs - logging in again costs time.
    // A static block never runs here (Cucumber does not create this class); @BeforeClass runs before the first session.
    @org.junit.BeforeClass
    public static void keepTheAppsAsTheyAre() {
        if (System.getProperty("keepAppState") == null) {
            System.setProperty("keepAppState", "true");
        }
    }
}

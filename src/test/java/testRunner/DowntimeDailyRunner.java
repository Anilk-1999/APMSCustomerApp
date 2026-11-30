package testRunner;

import java.io.IOException;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * The daily check of yesterday's downtime (Insights/Machines/HmiDowntime/downtimeSummary/DowntimeDailyCheck.feature):
 * yesterday's Summary complete and adding up, its status cards, the Details and the Analysis against it, the
 * "Yesterday" ranges, and every machine of the machine dropdown. It only reads - nothing is saved, authorized or
 * changed - so it can run every day on the production app.
 *
 * Run it:  mvn test -Dtest=DowntimeDailyRunner
 * On the production app:  add -Dapp=<the production APK> (its package is read from it) or -DappPackage=<its package>
 * when it is already installed, -DappEnv=<the word its login footer shows for that environment>, and the production
 * machine in the machine settings the Background loads.
 * The Allure report of exactly this run is built at the end: reports/allure-report/index.html.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    // No 01_Login.feature: the customer app is reused as it is (keepAppState) and AppHooks logs in only when it is logged out.
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Machines/HmiDowntime/downtimeSummary/DowntimeDailyCheck.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines", "hooks"},
    tags = "@downtimedaily and not @appdefect and not @notimplemented and not @manual",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/downtime-daily.html",
        "json:target/cucumber-reports/downtime-daily.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class DowntimeDailyRunner {

    @org.junit.BeforeClass
    public static void prepare() throws IOException {
        HmiDowntimeRunner.prepare();
    }

    @org.junit.AfterClass
    public static void buildAllureReport() {
        HmiDowntimeRunner.buildAllureReport("DowntimeDaily");
    }
}

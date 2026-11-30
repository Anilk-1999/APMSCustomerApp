package testRunner;

import java.io.IOException;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Insights > Report (src/test/resources/features/CustomerLogin/Insights/Reports): the Reports screen, and every report
 * category's Download, Share and Email for every sub category it offers. Downloads are read back from the phone
 * (target/report-downloads, attached to the Allure report); emails go to the signed-in account only.
 *
 * Run it:  mvn test -Dtest=ReportsRunner
 * One scenario:  add -Dcucumber.filter.tags="@reportswithsubcategory"
 * The Allure report of exactly this run is built at the end: reports/allure-report/index.html.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    // No 01_Login.feature: the customer app is reused as it is (keepAppState) and AppHooks logs in only when it is logged out.
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Reports"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines",
            "StepDefinitions.insights.reports", "hooks"},
    tags = "@reports and not @appdefect and not @notimplemented and not @manual",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/reports.html",
        "json:target/cucumber-reports/reports.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class ReportsRunner {

    @org.junit.BeforeClass
    public static void prepare() throws IOException {
        HmiDowntimeRunner.prepare();
    }

    @org.junit.AfterClass
    public static void buildAllureReport() {
        HmiDowntimeRunner.buildAllureReport("Reports");
    }
}

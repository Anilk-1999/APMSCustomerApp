package testRunner;

import java.io.IOException;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Insights > Machines > a machine > Information > Rejection (features/CustomerLogin/Insights/Machines/Rejection): today's live
 * records on the machine view, and the Rejection Summary, Details and Analysis with their range, Sort and Filter, Download
 * and Share. The HMI's machine comes from the run settings. Nothing is created or changed.
 *
 * Run it:  mvn test -Dtest=RejectionRunner
 * The Allure report of exactly this run is built at the end: reports/allure-report/index.html.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Machines/Rejection"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines",
            "StepDefinitions.insights.reports", "StepDefinitions.insights.sections", "hooks"},
    tags = "@rejection and not @appdefect and not @notimplemented and not @manual",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/rejection.html",
        "json:target/cucumber-reports/rejection.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class RejectionRunner {

    @org.junit.BeforeClass
    public static void prepare() throws IOException {
        HmiDowntimeRunner.prepare();
    }

    @org.junit.AfterClass
    public static void buildAllureReport() {
        HmiDowntimeRunner.buildAllureReport("Rejection");
    }
}

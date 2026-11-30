package testRunner;

import java.io.IOException;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Insights > Machines > a machine > Information > Scrap (features/CustomerLogin/Insights/Machines/Scrap): today's live
 * records on the machine view, and the Scrap Summary, Details and Analysis with their range, Sort and Filter, Download
 * and Share. The HMI's machine comes from the run settings. Nothing is created or changed.
 *
 * Run it:  mvn test -Dtest=ScrapRunner
 * The Allure report of exactly this run is built at the end: reports/allure-report/index.html.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Machines/Scrap"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines",
            "StepDefinitions.insights.reports", "StepDefinitions.insights.sections", "hooks"},
    tags = "@scrap and not @appdefect and not @notimplemented and not @manual",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/scrap.html",
        "json:target/cucumber-reports/scrap.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class ScrapRunner {

    @org.junit.BeforeClass
    public static void prepare() throws IOException {
        HmiDowntimeRunner.prepare();
    }

    @org.junit.AfterClass
    public static void buildAllureReport() {
        HmiDowntimeRunner.buildAllureReport("Scrap");
    }
}

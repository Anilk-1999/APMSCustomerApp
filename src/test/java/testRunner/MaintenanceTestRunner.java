package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Insights/Maintenance"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.maintenance", "hooks"},
    // @needsdata: waits for test data from the user (activities adding up to 100)
    tags = "not @delete and not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice and not @needsdata",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/maintenance.html",
        "json:target/cucumber-reports/maintenance.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class MaintenanceTestRunner {
}

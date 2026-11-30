package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/ActivityGroups/ActivityGroupCreation.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.activitygroups", "hooks"},
    tags = "not @delete and not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/activity-group-creation.html",
        "json:target/cucumber-reports/activity-group-creation.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class ActivityGroupCreationRunner {
}
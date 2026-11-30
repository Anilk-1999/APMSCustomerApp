package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Operators"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.operators", "hooks"},
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/operators.html",
        "json:target/cucumber-reports/operators.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    // @delete is DEFERRED for every module until the delete flows are done together — without
    // this filter, -Module Operators replaces the feature list above with the whole directory
    // and OperatorDelete.feature runs anyway.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice"
         + " and not @emptysubmitblocked and not @delete",
    monochrome = true
)
public class OperatorTestRunner {
}

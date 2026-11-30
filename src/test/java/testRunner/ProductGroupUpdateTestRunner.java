package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/ProductGroups/ProductGroupUpdate.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.productgroups", "hooks"},
    tags = "not @delete and not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/product-group-update.html",
        "json:target/cucumber-reports/product-group-update.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class ProductGroupUpdateTestRunner {
}

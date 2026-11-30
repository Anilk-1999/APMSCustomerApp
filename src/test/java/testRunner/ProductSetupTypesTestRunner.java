package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/ProductSetupTypes"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.productsetuptypes", "hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports/product-setup-types.html",
        "json:target/cucumber-reports/product-setup-types.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    // @realdevice: the gallery hands the chosen image back on a handset but not on the emulator,
    // where the picker closes and nothing reaches the form — and the system picker it leaves
    // behind takes the following scenarios down with it.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice"
)
public class ProductSetupTypesTestRunner {
}

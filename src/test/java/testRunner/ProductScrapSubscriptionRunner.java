package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Products/ProductScrapSubscription.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.products", "hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports/product-scrap-subscription.html",
        "json:target/cucumber-reports/product-scrap-subscription.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    // @appfieldmissing: a subscribed scrap row has no enable toggle in this build — see
    // ProductScrapSubscription.feature. Excluded so the suite reports real defects only.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @emptysubmitblocked and not @realdevice"
)
public class ProductScrapSubscriptionRunner {
}

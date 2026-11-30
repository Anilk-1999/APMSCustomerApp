package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapCreation.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapUpdate.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapView.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Scraps/ScrapProductSubscription.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.scraps", "hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports/scraps.html",
        "json:target/cucumber-reports/scraps.json",
        "rerun:target/rerun.txt",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    // @realdevice: the gallery hands the chosen image back on a handset but not on the emulator.
    // ScrapDelete.feature is left out entirely: delete flows are deferred for every module.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice"
)
public class ScrapsTestRunner {
}

package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/RawMaterials"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.rawmaterials", "hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports/raw-materials.html",
        "json:target/cucumber-reports/raw-materials.json",
        "rerun:target/rerun.txt",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    // @realdevice: the gallery hands the chosen image back on a handset but not on the emulator,
    // where the picker closes with nothing reaching the form and takes the next scenarios down
    // with it. @appfieldmissing and @appdefect mark what the app cannot do yet.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice"
)
public class RawMaterialsTestRunner {
}

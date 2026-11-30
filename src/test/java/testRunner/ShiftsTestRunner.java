package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * The whole Shifts module in one run: Creation, Update and View.
 *
 * Shifts previously had per-flow runners only, so run-tests.ps1 could not drive the module. That
 * script also replaces a runner's feature list with the entire module directory, which would pull
 * in ShiftDelete.feature — delete flows are deferred across every module, so the tag filter below
 * excludes them rather than relying on the feature list.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Shifts/ShiftCreation.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Shifts/ShiftUpdate.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Shifts/ShiftView.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.shifts", "hooks"},
    tags = "not @delete and not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/shifts.html",
        "json:target/cucumber-reports/shifts.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class ShiftsTestRunner {
}

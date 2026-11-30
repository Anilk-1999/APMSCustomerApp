package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Re-executes EXACTLY the scenarios a previous run recorded as failed (crash or assertion)
 * in target/rerun.txt — each module runner writes that file via its "rerun:" plugin.
 *
 * The Login feature runs first because this runner starts a FRESH Appium session (app relaunch),
 * so the app is at the onboarding/login screen — matching the requirement: after a crash,
 * relaunch and continue from the failed scenario WITH the login flow.
 *
 * Glue spans all step packages so failed scenarios from ANY module can be re-run.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "@target/rerun.txt"
    },
    glue = {"StepDefinitions", "hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports/rerun-failed.html",
        "json:target/cucumber-reports/rerun-failed.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class RerunFailedScenariosRunner {
}

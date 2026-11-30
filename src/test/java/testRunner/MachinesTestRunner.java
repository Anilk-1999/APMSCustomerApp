package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Machines"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.machines", "hooks"},
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/machines.html",
        "json:target/cucumber-reports/machines.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    // MachineDelete.feature is tagged @notimplemented: the app exposes no Machine delete yet
    // (swipe shows only Edit | Duplicate). Remove the tag there to switch those scenarios back on.
    // @appdefect: the app cannot do what the scenario checks yet; kept so it runs again once fixed
    // (as in the other module runners). @appfieldmissing: a field the app no longer renders (none
    // since QA build 1.0.22 brought the Timeout fields back).
    // @emptysubmitblocked: the app will not let a subscription popup submit with an EMPTY list —
    // at least one record must remain (user-confirmed 2026-09-27; a fix is coming from the dev
    // team). Until it lands, "delete them all and submit" cannot pass, so the two scenarios that
    // do it are kept but not run.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @emptysubmitblocked"
)
public class MachinesTestRunner {
}

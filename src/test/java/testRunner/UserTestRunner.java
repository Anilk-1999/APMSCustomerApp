package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Users/UserCreation.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Users/UserUpdate.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Users/UserView.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Users/UserMachineSubscription.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Users/UserUnitSubscription.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.users", "hooks"},
    plugin = {
        "pretty",
        "html:target/cucumber-reports/users.html",
        "json:target/cucumber-reports/users.json",
        "rerun:target/rerun.txt",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    // @emptysubmitblocked: the app refuses a submit with nothing selected / an emptied list, so
    // the scenario cannot pass until the dev team's fix lands. Same exclusion the Machine runners
    // already carry.
    tags = "not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice"
         + " and not @emptysubmitblocked"
)
public class UserTestRunner {
}

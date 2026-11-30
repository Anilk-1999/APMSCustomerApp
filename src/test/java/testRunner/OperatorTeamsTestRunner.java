package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/OperatorTeams/OperatorTeamCreation.feature",
        "src/test/resources/features/CustomerLogin/Configurations/OperatorTeams/OperatorTeamUpdate.feature",
        "src/test/resources/features/CustomerLogin/Configurations/OperatorTeams/OperatorTeamView.feature",
        "src/test/resources/features/CustomerLogin/Configurations/OperatorTeams/OperatorTeamList.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.operatorteams", "hooks"},
    tags = "not @delete and not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/operatorteams.html",
        "json:target/cucumber-reports/operatorteams.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class OperatorTeamsTestRunner {
}

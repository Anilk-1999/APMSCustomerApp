package testRunner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/CustomerLogin/01_Login.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Holidays/HolidayCreation.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Holidays/HolidayUpdate.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Holidays/HolidayView.feature",
        "src/test/resources/features/CustomerLogin/Configurations/Holidays/HolidayList.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.configurations.holidays", "hooks"},
    tags = "not @delete and not @appdefect and not @notimplemented and not @appfieldmissing and not @realdevice",
    plugin = {
        "rerun:target/rerun.txt",
        "pretty",
        "html:target/cucumber-reports/holidays.html",
        "json:target/cucumber-reports/holidays.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class HolidaysTestRunner {
}

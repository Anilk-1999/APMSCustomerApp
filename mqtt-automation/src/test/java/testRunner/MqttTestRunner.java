package testRunner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"com.apms.mqtt.hooks", "com.apms.mqtt.steps"},
    tags = "not @appdefect and not @discovery",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/mqtt.html",
        "json:target/cucumber-reports/mqtt.json",
        "rerun:target/rerun.txt"
    },
    monochrome = true
)
public class MqttTestRunner {
}

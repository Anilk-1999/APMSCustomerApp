package hooks;

import java.nio.charset.StandardCharsets;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import reporting.FailureEvidence;


public class ScreenshotHook {

    /**
     * The failure evidence for the Cucumber JSON report (which TestPilot reads) and Extent. When a step failed,
     * reporting.AllureReport has already taken the screenshot and the screen layout at that step (and put them under the
     * step in Allure), so the same evidence is reused instead of asking the device again after the screen may have
     * changed. Only a failure outside the steps (a hook) is photographed here.
     */
    @After
    public void attachScreenshot(Scenario scenario) {
        if (!scenario.isFailed()) {
            return;
        }
        byte[] hmiAtFailedStep = FailureEvidence.takeHmiScreenshotAtStep();
        String hmiLayout = FailureEvidence.takeHmiLayoutAtStep();
        if (hmiAtFailedStep != null) {
            scenario.attach(hmiAtFailedStep, "image/png", FailureEvidence.HMI_SCREENSHOT);
        }
        if (hmiLayout != null) {
            scenario.attach(hmiLayout.getBytes(StandardCharsets.UTF_8), "text/plain", FailureEvidence.HMI_LAYOUT);
        }
        byte[] atFailedStep = FailureEvidence.takeScreenshotAtStep();
        String layout = FailureEvidence.takeLayoutAtStep();
        if (atFailedStep != null) {
            scenario.attach(atFailedStep, "image/png", FailureEvidence.SCREENSHOT);
            if (layout != null) {
                scenario.attach(layout.getBytes(StandardCharsets.UTF_8), "text/xml", FailureEvidence.LAYOUT);
            }
            return;
        }
        byte[] now = FailureEvidence.screenshot();
        if (now != null) {
            scenario.attach(now, "image/png", scenario.getName());
        }
    }
}

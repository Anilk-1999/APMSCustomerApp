package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.Assert;
import org.junit.Test;
import utilities.AuthGate;

import java.net.URL;
import java.time.Duration;

/**
 * Verifies the re-auth gate can be cleared, without running the whole suite.
 * Attaches to the app already on screen (no reinstall, no relaunch).
 *
 *   mvn test -Dtest=VerifyAuthGate -DdevicePin=<pin>
 */
public class VerifyAuthGate {

    @Test
    public void clearsTheGate() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setUdid(System.getProperty("udid", "adb-RZ8NC0AXMDW-H7JJxq._adb-tls-connect._tcp"));
        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        options.setNoReset(true);
        options.setCapability("appium:autoLaunch", false);
        options.setCapability("appium:newCommandTimeout", 120);

        AndroidDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            AuthGate gate = new AuthGate(driver);
            System.out.println("[Verify] gate showing before: " + gate.isShowing());
            Assert.assertNotNull("No PIN configured — pass -DdevicePin=<pin>", AuthGate.configuredPin());

            boolean cleared = gate.clearIfShowing(60);
            System.out.println("[Verify] cleared=" + cleared + " gate showing after: " + gate.isShowing());
            Assert.assertTrue("Re-auth gate was not cleared", cleared);
        } finally {
            driver.quit();
        }
    }
}

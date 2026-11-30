package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.Test;
import org.openqa.selenium.WebElement;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Diagnostic — can Appium see and drive the system "Authentication required" prompt?
 *
 * Attaches to the app that is ALREADY running (noReset, no app path, no relaunch) so the prompt
 * currently on screen is preserved, then dumps everything it can see.
 *
 *   mvn test -Dtest=DumpAuthPrompt
 */
public class DumpAuthPrompt {

    @Test
    public void dumpPrompt() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setUdid(System.getProperty("udid", "adb-RZ8NC0AXMDW-H7JJxq._adb-tls-connect._tcp"));
        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        options.setNoReset(true);                 // do NOT reinstall or clear
        options.setCapability("appium:autoLaunch", false);   // do NOT relaunch the app
        options.setCapability("appium:newCommandTimeout", 120);
        options.setCapability("appium:ignoreHiddenApiPolicyError", true);

        AndroidDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            Path out = Paths.get("target", "ids", "auth-prompt.xml");
            Files.createDirectories(out.getParent());
            String src = driver.getPageSource();
            Files.writeString(out, src);
            System.out.println("[Auth] page source " + src.length() + " chars -> " + out);

            clickIfPresent(driver, "Use PIN");
            Thread.sleep(3000);
            String src2 = driver.getPageSource();
            Files.writeString(Paths.get("target", "ids", "auth-pin.xml"), src2);
            System.out.println("[Auth] AFTER Use PIN: page source " + src2.length() + " chars");
            for (WebElement e : driver.findElements(io.appium.java_client.AppiumBy.xpath("//*[@clickable='true' or @class='android.widget.EditText']"))) {
                System.out.println("[Auth]  el id=" + e.getAttribute("resource-id")
                        + " class=" + e.getAttribute("className")
                        + " text=" + e.getAttribute("text")
                        + " desc=" + e.getAttribute("content-desc"));
            }

            for (String label : new String[]{"Use PIN", "Cancel", "Tap to authenticate", "Continue"}) {
                List<WebElement> hits = driver.findElements(
                        io.appium.java_client.AppiumBy.androidUIAutomator(
                                "new UiSelector().textContains(\"" + label + "\")"));
                List<WebElement> desc = driver.findElements(
                        io.appium.java_client.AppiumBy.androidUIAutomator(
                                "new UiSelector().descriptionContains(\"" + label + "\")"));
                System.out.println("[Auth] '" + label + "' byText=" + hits.size() + " byDesc=" + desc.size());
                for (WebElement e : hits) {
                    System.out.println("[Auth]    id=" + e.getAttribute("resource-id")
                            + " class=" + e.getAttribute("className")
                            + " clickable=" + e.getAttribute("clickable"));
                }
            }
        } finally {
            driver.quit();
        }
    }

    private void clickIfPresent(AndroidDriver driver, String text) {
        List<WebElement> hits = driver.findElements(io.appium.java_client.AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + text + "\")"));
        if (hits.isEmpty()) { System.out.println("[Auth] '" + text + "' not present to click"); return; }
        hits.get(0).click();
        System.out.println("[Auth] clicked '" + text + "'");
    }
}

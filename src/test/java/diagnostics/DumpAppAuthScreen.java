package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.junit.Test;
import org.openqa.selenium.WebElement;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/** Cancels the system prompt, then dumps the app's own "Tap to authenticate" screen. */
public class DumpAppAuthScreen {

    @Test
    public void dumpAppAuthScreen() throws Exception {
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

            List<WebElement> cancel = driver.findElements(AppiumBy.id(
                    "com.samsung.android.biometrics.app.setting:id/btn_cancel"));
            if (!cancel.isEmpty()) { cancel.get(0).click(); System.out.println("[AppAuth] clicked Cancel"); }
            Thread.sleep(3000);

            String src = driver.getPageSource();
            Files.writeString(Paths.get("target", "ids", "app-auth-screen.xml"), src);
            System.out.println("[AppAuth] page source " + src.length() + " chars");

            for (WebElement e : driver.findElements(AppiumBy.xpath(
                    "//*[@clickable='true' or string-length(@content-desc)>0]"))) {
                System.out.println("[AppAuth] id=" + e.getAttribute("resource-id")
                        + " class=" + e.getAttribute("className")
                        + " desc=" + e.getAttribute("content-desc")
                        + " text=" + e.getAttribute("text")
                        + " clickable=" + e.getAttribute("clickable"));
            }
        } finally {
            driver.quit();
        }
    }
}

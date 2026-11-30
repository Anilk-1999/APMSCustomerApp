package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import testBase.BaseClass;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Diagnostic - read-only: the customer app's page source as it is now, written to target/page-source.xml (for a screen a
 * run stopped on; uiautomator dump does not work while Appium's server holds the device).
 *
 *   mvn test -o -Dtest=ProbePageSource -Dudid=emulator-5554 [-Ddepth=200]
 */
public class ProbePageSource {

    @Test
    public void dump() throws Exception {
        System.setProperty("keepAppState", "true");
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.writeString(Paths.get("target", "page-source.xml"), driver.getPageSource());
            if (System.getProperty("depth") != null) {
                // the same screen read again with a deeper snapshot (UiAutomator2 cuts the tree at depth 70)
                driver.setSetting("snapshotMaxDepth", Integer.parseInt(System.getProperty("depth")));
                Files.writeString(Paths.get("target", "page-source-deep.xml"), driver.getPageSource());
                System.out.println("[Probe] page source at depth " + System.getProperty("depth") + " written to target/page-source-deep.xml");
            }
            System.out.println("[Probe] page source written to target/page-source.xml");
        } finally {
            base.quitDriver();
        }
    }
}

package diagnostics;

import java.nio.charset.StandardCharsets;

import org.junit.Test;

import io.appium.java_client.android.AndroidDriver;
import testBase.BaseClass;

/**
 * Diagnostic - read-only: can "adb shell uiautomator dump" read the screen while an Appium session holds the device, and
 * does the session still answer afterwards? Prints the card ids each way. Nothing in the app is changed.
 *
 *   mvn test -o -Dtest=ProbeAdbDumpBesideSession -Dudid=emulator-5554
 */
public class ProbeAdbDumpBesideSession {

    @Test
    public void dumpBesideTheSession() throws Exception {
        System.setProperty("keepAppState", "true");
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        String udid = System.getProperty("udid", "emulator-5554");
        try {
            System.out.println("[Dump] Appium before: " + cards(driver.getPageSource()));
            for (int i = 0; i < 2; i++) {
                long t = System.currentTimeMillis();
                String out = run("adb", "-s", udid, "shell", "uiautomator", "dump", "/sdcard/apms-probe.xml");
                String xml = run("adb", "-s", udid, "exec-out", "cat", "/sdcard/apms-probe.xml");
                System.out.println("[Dump] adb dump " + i + " (" + (System.currentTimeMillis() - t) + " ms): " + out.trim() + " | " + cards(xml));
                try {
                    System.out.println("[Dump] Appium after: " + cards(driver.getPageSource()));
                } catch (Exception e) {
                    System.out.println("[Dump] Appium after: FAILED " + e.getClass().getSimpleName() + ": " + String.valueOf(e.getMessage()).split("\n")[0]);
                }
            }
        } finally {
            base.quitDriver();
        }
    }

    private static String cards(String xml) {
        StringBuilder b = new StringBuilder();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("sessionsPage_sessionItem_(\\d+)\"[^>]*?bounds=\"([^\"]+)\"").matcher(xml);
        while (m.find()) b.append('#').append(m.group(1)).append(' ').append(m.group(2)).append("  ");
        return b.length() == 0 ? "(no cards)" : b.toString();
    }

    private static String run(String... cmd) throws Exception {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.waitFor();
        return out;
    }
}

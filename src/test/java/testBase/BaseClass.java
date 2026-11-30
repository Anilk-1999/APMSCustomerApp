package testBase;

import java.net.URL;
import java.time.Duration;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public class BaseClass {

    // A run started straight from a runner class gets its device, Appium and app ready here (LocalSetup), before
    // APP_PACKAGE below is read: it can set appPackage from the APK it installed. Skipped under run-tests.ps1.
    static {
        LocalSetup.prepare();
    }

    // The QA build (1.0.22-qa) installs as com.apms.ai.qa beside the store app; its activity keeps the com.apms.ai name.
    // run-tests.ps1 reads the package off the APK and passes it as -DappPackage.
    public static final String APP_PACKAGE = System.getProperty("appPackage", "com.apms.ai.qa");
    public static final String APP_ACTIVITY = "com.apms.ai.MainActivity";

    private AndroidDriver driver;

    /**
     * Closes sessions a killed run left open on the Appium server for this device. Left alone, Appium ends such a session
     * when its newCommandTimeout (300 s) runs out, and ending it force-stops io.appium.uiautomator2.server - under the
     * session of the run that started meanwhile, which then fails with "cannot be proxied to UiAutomator2" (runs 45, 58
     * and 59, 2026-11-17/18: "Force stopping io.appium.uiautomator2.server ... from pid N" 300 s after the killed run).
     */
    private static void closeLeftoverSessions(String udid) {
        String base = "http://127.0.0.1:" + appiumPort() + "/wd/hub";
        try {
            java.net.http.HttpClient http = java.net.http.HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
            String body = http.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create(base + "/sessions")).timeout(Duration.ofSeconds(5)).GET().build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString()).body();
            // {"value":[{"id":"<uuid>","capabilities":{... "udid":"emulator-5554" ...}}, ...]}
            for (String session : body.split("\\{\"id\":\"")) {
                if (session.length() < 36) continue;
                String id = session.substring(0, 36);
                if (!id.matches("[0-9a-f-]{36}") || !session.contains("\"udid\":\"" + udid + "\"")) continue;
                http.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create(base + "/session/" + id)).timeout(Duration.ofSeconds(60)).DELETE().build(),
                        java.net.http.HttpResponse.BodyHandlers.discarding());
                System.out.println("[Capabilities] closed a session left open on " + udid + " by an earlier run: " + id);
            }
        } catch (Exception unreadable) {
            System.out.println("[Capabilities] could not look for sessions left open on " + udid + ": " + unreadable.getMessage());
        }
    }

    /** Set by AppHooks.reopenSession: the next session attaches to the app on screen without starting its activity. */
    public static volatile boolean attachWithoutLaunch;

    public AndroidDriver initDriver() throws Exception {
        if (driver != null) return driver;

        UiAutomator2Options options = new UiAutomator2Options();
        // Device name and platform version are NOT pinned: udid already identifies the target, and
        // a hardcoded platformVersion that disagrees with the device is a session risk.
        options.setDeviceName(System.getProperty("deviceName", "APMS Test Device"));
        // The EMULATOR is the target — there is no physical phone on this setup any more.
        //
        // This default used to be the Galaxy A21s's wireless-ADB mDNS serial. run-tests.ps1 always
        // passes -Dudid=emulator-5554 so the suite was unaffected, but anything run straight
        // through Maven — every diagnostics probe — silently aimed at a phone that is not there and
        // died with "was not in the list of connected devices", which reads like the emulator had
        // dropped off ADB rather than like a wrong default.
        //
        // Override without editing code:  mvn test -Dudid="<value from `adb devices`>"
        options.setUdid(System.getProperty("udid", "emulator-5554"));
        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        // The APK: -Dapp, else APMS_APP (run-tests.ps1 sets it to the APK it installed), else ~\ApkFiles\ApmsCustomer.apk,
        // else the newest APK there (LocalSetup.apkFile). Left out when this computer has none: Appium then starts the app
        // already on the device instead of failing every session with "the application does not exist".
        // -DkeepAppState=true (the HMI runners set it): attach to the app as it is - no reinstall, no data reset, the
        // login kept from the run before, the app left running when the session ends.
        boolean keepAppState = Boolean.getBoolean("keepAppState");
        String apk = keepAppState ? null : apkPath();
        if (apk != null) options.setApp(apk);
        options.setAppPackage(APP_PACKAGE);
        options.setAppActivity(APP_ACTIVITY);
        options.setCapability("adbExecTimeout", 60000);
        // ── Hardening against the intermittent "instrumentation process cannot be initialized"
        //    SessionNotCreated flake that hits right after a `pm clear` (the app's first launch races
        //    the UiAutomator2 server attach). Give the server more time and wait for any activity. ──
        // When the UiAutomator2 server wedges, Appium waits out this budget before reporting the
        // failure. The default is 240 s, and every wedge cost the suite four idle minutes; 60 s is
        // still far above any healthy command and lets AppHooks restart the session four times
        // sooner. See the "socket hang up" / "could not proxy command" instability note.
        options.setCapability("appium:uiautomator2ServerReadTimeout", 60000);
        options.setCapability("appium:uiautomator2ServerLaunchTimeout", 60000);
        options.setCapability("appium:uiautomator2ServerInstallTimeout", 60000);
        options.setCapability("appium:androidInstallTimeout", 90000);
        options.setCapability("appium:appWaitActivity", "*");
        options.setCapability("appium:appWaitDuration", 40000);
        options.setCapability("appium:autoGrantPermissions", true);
        options.setCapability("appium:newCommandTimeout", 300);
        options.setCapability("appium:ignoreHiddenApiPolicyError", true);
        options.setCapability("appium:disableWindowAnimation", true);
        // ── UiAutomator2 server kept crashing ("socket hang up", "Crash of app
        //    io.appium.uiautomator2.server running instrumentation") even with memory free. Cause:
        //    UiAutomator blocks waiting for the UI to go IDLE, and this app never does — the
        //    dashboard offers "auto refresh every 5 seconds" and Flutter animates continuously, so
        //    the idle wait runs until it times out and takes the server down with it.
        //    Capping the idle wait makes commands act on the current tree instead of waiting for a
        //    quiescence that never arrives. ──
        options.setCapability("appium:settings[waitForIdleTimeout]", 100);
        options.setCapability("appium:settings[actionAcknowledgmentTimeout]", 500);
        options.setCapability("appium:settings[waitForSelectorTimeout]", 0);
        // Flutter renders dialogs in their OWN window. By default UiAutomator2 only walks the
        // ACTIVE window, so an open popup can be completely absent from the tree — seen as the Add
        // popup being "not displayed" for 40 s (bottom bar gone, popup fields invisible) and then
        // appearing instantly once its window became active. Scan every window instead.
        options.setCapability("appium:settings[enableMultiWindows]", true);
        // NOTE: appium:unicodeKeyboard + resetKeyboard were tried here to stop the UiAutomator2
        // server dying on SendKeysToElement. They did NOT help and made onboarding flaky (the IME
        // swap races with the app's first screen), so they are deliberately not set.
        // No on-screen keyboard during runs (user, 26 Nov 2026): Appium switches the device to its EmptyIME, which
        // draws nothing, while the session lasts (during device setup, before the app starts) and puts the device's
        // keyboard back when it ends. Measured on Add New User: with Gboard up every call slowed (a keyboard check
        // 0.9-1 s instead of 0.1 s), the low fields went behind it and each field cost 5-11 s. Scenarios that check
        // the keyboard itself carry @devicekeyboard (AppHooks switches the device keyboard on for them).
        // -DdeviceKeyboard=true keeps the device keyboard for a whole run.
        if (!Boolean.getBoolean("deviceKeyboard")) {
            options.setCapability("appium:hideKeyboard", true);
        }
        options.setNoReset(keepAppState);
        if (keepAppState) {
            options.setCapability("appium:dontStopAppOnReset", true);
            options.setCapability("appium:shouldTerminateApp", false);
            System.out.println("[Capabilities] keepAppState: the customer app is reused as it is (no reinstall, no reset, no re-login)");
        } else {
            // The session's end must leave the app on its screen: AppHooks.releaseSession quits the session in the
            // middle of a scenario so the screen is read over adb (Downtime Details), and with noReset off the driver
            // force-stops the app on quit (27 Nov: ReportFiles' Downtime Details read the home screen, "Cards on
            // screen: []"). In UiAutomator2 these two only decide the stop at launch (forceAppLaunch keeps it) and
            // the stop at quit (dontStopAppOnReset drops it).
            options.setCapability("appium:forceAppLaunch", true);
            options.setCapability("appium:dontStopAppOnReset", true);
        }

        // A session attached again in the middle of a scenario (AppHooks.reopenSession) must not start the app's
        // activity: the start closes an open sheet (2026-11-21, the Downtime Summary's session sheet)
        if (attachWithoutLaunch) options.setCapability("appium:autoLaunch", false);

        // A run's own capabilities (TestPilot run settings, or APMS_CAPABILITIES) go on last, so they win over the
        // defaults above, e.g. app=<another APK>.
        java.util.Map<String, Object> extra = utilities.RunSettings.extraCapabilities();
        if (!extra.isEmpty()) {
            extra.forEach(options::setCapability);
            System.out.println("[Capabilities] from the run settings: " + extra);
        }

        // Retry session creation — the instrumentation-init failure is transient; a fresh attempt
        // after a short settle almost always succeeds. (Bootstrap-only wait — not a test-step delay.)
        closeLeftoverSessions(System.getProperty("udid", "emulator-5554"));
        Exception last = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                // An explicit HTTP read timeout. Without one the client waits on a wedged
                // UiAutomator2 indefinitely: a single tap command once blocked for ELEVEN HOURS
                // and turned a 45-minute suite into an overnight run. Two minutes is far longer
                // than any healthy command, so a hang now fails fast and AppHooks recovers.
                org.openqa.selenium.remote.http.ClientConfig clientConfig =
                        org.openqa.selenium.remote.http.ClientConfig
                                .defaultConfig()
                                .baseUrl(new URL("http://127.0.0.1:" + appiumPort() + "/wd/hub"))
                                .readTimeout(java.time.Duration.ofMinutes(2));
                driver = new AndroidDriver(clientConfig, options);
                driver.manage().timeouts().implicitlyWait(Duration.ZERO);
                System.out.println("✅ Driver initialized successfully (attempt " + attempt + ")");
                return driver;
            } catch (Exception e) {
                last = e;
                System.out.println("⚠️ Driver init attempt " + attempt + "/3 failed: " + e.getMessage());
                // Retry as soon as the Appium server answers its /status again (no fixed pause).
                utilities.ElementUtils.waitFor("Appium to answer /status", Duration.ofSeconds(30), Duration.ofMillis(500), () -> {
                    try {
                        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new URL("http://127.0.0.1:" + appiumPort() + "/wd/hub/status").openConnection();
                        c.setConnectTimeout(1000);
                        c.setReadTimeout(2000);
                        return c.getResponseCode() == 200 ? Boolean.TRUE : null;
                    } catch (java.io.IOException notYet) {
                        return null;
                    }
                });
            }
        }
        throw (last != null) ? last : new IllegalStateException("Driver init failed after 3 attempts");
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
            System.out.println("✅ Driver closed successfully");
        }
    }

    private static String apkPath() {
        java.nio.file.Path apk = LocalSetup.apkFile();
        if (apk != null) return apk.toString();
        System.out.println("[Capabilities] no APK file on this computer - starting the " + APP_PACKAGE + " already installed");
        return null;
    }

    /**
     * The Appium server port, so two suites can run against two devices at once
     * (-DappiumPort=4733 alongside -Dudid=<second device>). Defaults to the usual 4723.
     */
    private static String appiumPort() {
        String port = System.getProperty("appiumPort");
        return (port == null || port.isBlank()) ? "4723" : port.trim();
    }
}

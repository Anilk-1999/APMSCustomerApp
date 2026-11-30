package utilities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

/**
 * Clears the re-authentication gate the app raises when it is reopened without a manual logout.
 *
 * Flow (confirmed on device 2026-09-09):
 *   system "Authentication required" dialog → Use PIN → enter credential → Continue → Active machines
 * Cancelling that dialog drops to the APP's own lock screen ("Tap to authenticate"), which simply
 * reopens the same dialog — so both surfaces are handled in one loop.
 *
 * Biometrics cannot be automated, so the PIN path is the only way through. The credential is NEVER
 * hardcoded: supply it with -DdevicePin=... or the APMS_DEVICE_PIN environment variable.
 */
public class AuthGate {

    private final AndroidDriver driver;
    private final ElementUtils  elementUtils;

    public AuthGate(AndroidDriver driver) {
        this.driver       = driver;
        this.elementUtils = new ElementUtils(driver);
    }

    /**
     * The device credential, from -DdevicePin, APMS_DEVICE_PIN, or device.pin in the git-ignored
     * hmi-setup.local.properties (user, 2026-11-18: a plain "mvn test -Dtest=HmiFullJourneyRunner" must just work).
     * Null when not configured.
     */
    public static String configuredPin() {
        String pin = System.getProperty("devicePin");
        if (pin == null || pin.isBlank()) pin = System.getenv("APMS_DEVICE_PIN");
        if (pin == null || pin.isBlank()) {
            java.nio.file.Path local = java.nio.file.Paths.get("hmi-setup.local.properties");
            if (java.nio.file.Files.isRegularFile(local)) {
                java.util.Properties properties = new java.util.Properties();
                try (java.io.Reader in = java.nio.file.Files.newBufferedReader(local, java.nio.charset.StandardCharsets.UTF_8)) {
                    properties.load(in);
                    pin = properties.getProperty("device.pin");
                } catch (java.io.IOException unreadable) {
                    pin = null;
                }
            }
        }
        return (pin == null || pin.isBlank()) ? null : pin.trim();
    }

    /**
     * True when either the app lock screen or the system credential dialog is on screen.
     * One implicit-wait toggle for all three lookups, short-circuiting on the first hit — this
     * runs on every app launch, so it must cost as little as possible when the gate is absent.
     */
    public boolean isShowing() {
        elementUtils.disableImplicitWait();
        try {
            return !driver.findElements(Locators.AUTH_USE_PIN).isEmpty()
                    || !driver.findElements(Locators.AUTH_PIN_FIELD).isEmpty()
                    || !driver.findElements(Locators.AUTH_APP_TAP).isEmpty();
        } catch (Exception e) {
            return false;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    /**
     * Clears the gate if it is up. Returns true when the app is past it (including when it was
     * never showing), false when it could not be cleared — the caller should then fail loudly
     * rather than press on against a locked app.
     */
    public boolean clearIfShowing(int timeoutSecs) {
        if (!isShowing()) return true;

        String pin = configuredPin();
        if (pin == null) {
            System.out.println("[AuthGate] Re-authentication required but no PIN configured. "
                    + "Pass -DdevicePin=<pin> or set APMS_DEVICE_PIN.");
            return false;
        }

        long started = System.currentTimeMillis();
        System.out.println("[AuthGate] Re-authentication gate detected — unlocking via PIN");

        // Drive the three surfaces in order, each step waiting explicitly for the NEXT element and
        // continuing the moment it renders. Two attempts covers the Cancel bounce (system dialog →
        // app lock screen), which puts us back at the start rather than at a dead end.
        for (int attempt = 1; attempt <= 2; attempt++) {
            // 1. App's own lock screen — reopens the system dialog.
            WebElement tap = elementUtils.firstOrNull(Locators.AUTH_APP_TAP);
            if (tap != null) click(tap);

            // 2. System dialog defaults to fingerprint — switch to the credential path.
            WebElement usePin = elementUtils.waitForFirst(Locators.AUTH_USE_PIN, 10);
            if (usePin != null) click(usePin);

            // 3. Credential entry.
            WebElement field = elementUtils.waitForFirst(Locators.AUTH_PIN_FIELD, 10);
            if (field != null) {
                try {
                    field.click();
                    field.sendKeys(pin);
                } catch (Exception ignored) { /* stale between wait and type — retried below */ }
                WebElement cont = elementUtils.waitForFirst(Locators.AUTH_CONTINUE, 5);
                if (cont != null) click(cont);
            }

            if (waitForGateToGo(timeoutSecs)) {
                System.out.println("[AuthGate] Gate cleared in "
                        + (System.currentTimeMillis() - started) + " ms");
                return true;
            }
        }

        System.out.println("[AuthGate] Gate still showing after "
                + (System.currentTimeMillis() - started) + " ms");
        return !isShowing();
    }

    private boolean waitForGateToGo(int timeoutSecs) {
        // isShowing() answers false on any error, so nothing here can throw mid-poll.
        return elementUtils.waitUntilTrue("ABSENCE auth gate", timeoutSecs, () -> !isShowing());
    }

    private void click(WebElement element) {
        try {
            element.click();
        } catch (Exception ignored) { /* re-rendered between lookup and click — next step retries */ }
    }
}

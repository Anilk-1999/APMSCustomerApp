package reporting;

import java.nio.file.Path;
import java.util.Set;

import hmi.HmiDevice;
import hmi.HmiNode;
import hooks.AppHooks;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;
import utilities.SessionHealth;

/**
 * What the screen looked like when a step failed: a screenshot, and the screen's element tree (the page source), which
 * answers "why was the element not found" without rerunning; with -RecordScreen also a video of the scenario.
 * AllureReport collects the screenshot and the tree at the failed step and attaches them under that step;
 * ScreenshotHook then hands the same evidence to the Cucumber JSON report (which TestPilot reads) and Extent, so the
 * device is asked once, before any @After cleanup has navigated away.
 *
 * A dead or wedged session must never turn evidence-gathering into a second failure that kills the scenarios after
 * it: every method here returns null instead of throwing.
 */
public final class FailureEvidence {

    /** Attachment names. AllureReport recognises its own evidence by name and does not add it a second time. */
    public static final String SCREENSHOT = "Screen when the step failed";
    public static final String LAYOUT = "Screen layout when the step failed (the elements that were on screen)";
    public static final String RECORDING = "Screen recording of the failed scenario";
    public static final String HMI_SCREENSHOT = "HMI screen when the step failed";
    public static final String HMI_LAYOUT = "HMI screen elements when the step failed";
    static final Set<String> NAMES = Set.of(SCREENSHOT, LAYOUT, RECORDING, HMI_SCREENSHOT, HMI_LAYOUT);

    private static final ThreadLocal<byte[]> screenshotAtStep = new ThreadLocal<>();
    private static final ThreadLocal<String> layoutAtStep = new ThreadLocal<>();
    private static final ThreadLocal<byte[]> hmiScreenshotAtStep = new ThreadLocal<>();
    private static final ThreadLocal<String> hmiLayoutAtStep = new ThreadLocal<>();
    private static final ThreadLocal<Path> recording = new ThreadLocal<>();

    private FailureEvidence() {
    }

    public static byte[] screenshot() {
        AndroidDriver driver = usableDriver();
        if (driver == null) {
            return null;
        }
        try {
            long startedAt = System.currentTimeMillis();
            byte[] png = driver.getScreenshotAs(OutputType.BYTES);
            // Cucumber does not time this, so a slow UiAutomator2 capture would otherwise be unexplained wall-clock time
            System.out.printf("[Timing] screenshot %.1fs%n", (System.currentTimeMillis() - startedAt) / 1000.0);
            return png;
        } catch (Exception e) {
            System.out.println("[Evidence] screenshot skipped (driver unavailable): " + e.getMessage());
            return null;
        }
    }

    public static String layout() {
        AndroidDriver driver = usableDriver();
        if (driver == null) {
            return null;
        }
        try {
            long startedAt = System.currentTimeMillis();
            String xml = driver.getPageSource();
            System.out.printf("[Timing] layout %.1fs%n", (System.currentTimeMillis() - startedAt) / 1000.0);
            return xml;
        } catch (Exception e) {
            System.out.println("[Evidence] screen layout skipped (driver unavailable): " + e.getMessage());
            return null;
        }
    }

    public static byte[] hmiScreenshot() {
        HmiDevice device = HmiDevice.ifUsed();
        return device == null ? null : device.screenshot();
    }

    public static String hmiLayout() {
        HmiDevice device = HmiDevice.ifUsed();
        if (device == null) {
            return null;
        }
        try {
            StringBuilder layout = new StringBuilder();
            for (HmiNode node : device.tree()) {
                layout.append("  ".repeat(node.depth())).append(node).append('\n');
            }
            return layout.toString();
        } catch (RuntimeException e) {
            System.out.println("[Evidence] HMI screen elements skipped: " + e.getMessage());
            return null;
        }
    }

    static void rememberHmiAtStep(byte[] png, String layout) {
        hmiScreenshotAtStep.set(png);
        hmiLayoutAtStep.set(layout);
    }

    public static byte[] takeHmiScreenshotAtStep() {
        byte[] png = hmiScreenshotAtStep.get();
        hmiScreenshotAtStep.remove();
        return png;
    }

    public static String takeHmiLayoutAtStep() {
        String layout = hmiLayoutAtStep.get();
        hmiLayoutAtStep.remove();
        return layout;
    }

    private static AndroidDriver usableDriver() {
        AndroidDriver driver = AppHooks.getDriver();
        if (driver == null || SessionHealth.isWedged()) {
            System.out.println("[Evidence] skipped: no working session");
            return null;
        }
        return driver;
    }

    static void rememberAtStep(byte[] png, String layout) {
        screenshotAtStep.set(png);
        layoutAtStep.set(layout);
    }

    /** The screenshot taken at this scenario's failed step, handed out once; null when no step failed. */
    public static byte[] takeScreenshotAtStep() {
        byte[] png = screenshotAtStep.get();
        screenshotAtStep.remove();
        return png;
    }

    /** The screen layout taken at this scenario's failed step, handed out once; null when there is none. */
    public static String takeLayoutAtStep() {
        String xml = layoutAtStep.get();
        layoutAtStep.remove();
        return xml;
    }

    /** ScreenRecordingHook keeps a failed scenario's video here for AllureReport to attach when the scenario ends. */
    public static void rememberRecording(Path video) {
        recording.set(video);
    }

    static Path takeRecording() {
        Path video = recording.get();
        recording.remove();
        return video;
    }

    static void forget() {
        screenshotAtStep.remove();
        layoutAtStep.remove();
        hmiScreenshotAtStep.remove();
        hmiLayoutAtStep.remove();
        recording.remove();
    }
}

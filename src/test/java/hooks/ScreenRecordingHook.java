package hooks;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.AndroidStartScreenRecordingOptions;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import reporting.FailureEvidence;
import utilities.SessionHealth;

/**
 * With -RecordScreen (-DrecordScreen=true), records each scenario and keeps the video of a failing one in
 * target/evidence. The Cucumber report carries only its file name (a video is too large to embed); TestPilot's worker
 * uploads the file next to the run, and AllureReport attaches it to the test in Allure.
 *
 * Off by default: recording every scenario adds load on the emulator, and memory pressure is what crashes UiAutomator2.
 * Half resolution and 1 Mbit/s keep a minute of video near 7.5 MB.
 */
public class ScreenRecordingHook {

    private static final boolean ON = Boolean.getBoolean("recordScreen");
    private static final Path EVIDENCE = Paths.get("target", "evidence");

    private boolean recording;

    /** After AppHooks' own @Before (order 10000): the app is in front before the video starts. */
    @Before(order = 20000)
    public void startRecording() {
        AndroidDriver driver = AppHooks.getDriver();
        if (!ON || driver == null || SessionHealth.isWedged()) {
            return;
        }
        try {
            driver.startRecordingScreen(new AndroidStartScreenRecordingOptions()
                    .withVideoSize("540x1200")
                    .withBitRate(1_000_000)
                    .withTimeLimit(Duration.ofMinutes(30)));
            recording = true;
        } catch (Exception e) {
            System.out.println("[Recording] not started: " + e.getMessage());
        }
    }

    /** Before AppHooks' cleanup (@After runs higher orders first), while the session is still the one that recorded. */
    @After(order = 20000)
    public void stopRecording(Scenario scenario) {
        if (!recording) {
            return;
        }
        recording = false;
        try {
            String video = AppHooks.getDriver().stopRecordingScreen();
            if (!scenario.isFailed() || video == null || video.isEmpty()) {
                return;
            }
            Files.createDirectories(EVIDENCE);
            Path file = EVIDENCE.resolve(UUID.randomUUID() + ".mp4");
            Files.write(file, Base64.getMimeDecoder().decode(video));
            FailureEvidence.rememberRecording(file);
            scenario.attach(("evidence/" + file.getFileName()).getBytes(StandardCharsets.UTF_8), "text/uri-list", FailureEvidence.RECORDING);
            System.out.printf("[Recording] kept %s (%.1f MB)%n", file.getFileName(), Files.size(file) / 1_048_576.0);
        } catch (Exception e) {
            System.out.println("[Recording] not kept: " + e.getMessage());
        }
    }
}

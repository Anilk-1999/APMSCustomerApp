package utilities;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import testBase.LocalSetup;

/**
 * Puts an image in front of the emulator's back camera. The emulator runs with "-camera-back virtualscene" (LocalSetup
 * starts it so); its virtual scene has a wall poster that "adb emu virtualscene-image wall <png>" replaces at run time.
 * Once per run the camera is walked to the poster with the SDK's own macros (Reset_position, Walk_to_image_room); the
 * app's scanner keeps reading while the walk finishes, so nothing waits for it here.
 */
public final class EmulatorCamera {

    private static boolean walked;

    private EmulatorCamera() {
    }

    public static synchronized void show(BufferedImage image) {
        String serial = emulatorSerial();
        Path file = Paths.get("target", "qr", "camera-poster.png").toAbsolutePath();
        try {
            Files.createDirectories(file.getParent());
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the camera poster " + file + ": " + e.getMessage(), e);
        }
        walkToPoster(serial);
        String answer = emu(serial, "virtualscene-image", "wall", file.toString());
        if (!answer.contains("OK")) {
            throw new IllegalStateException("The emulator did not take the camera poster (is it running with -camera-back virtualscene?): " + answer);
        }
    }

    /** Walks the virtual camera to the poster once per run; done early (the run's test data) so the first scan does not wait for it. */
    public static synchronized void prepare() {
        walkToPoster(emulatorSerial());
    }

    private static void walkToPoster(String serial) {
        if (walked) return;
        Path macros = LocalSetup.emulatorFolder() == null ? null : LocalSetup.emulatorFolder().resolve("resources").resolve("macros");
        if (macros == null || !Files.isRegularFile(macros.resolve("Walk_to_image_room"))) {
            throw new IllegalStateException("The Android SDK's virtual scene macros are missing (emulator/resources/macros/Walk_to_image_room)");
        }
        emu(serial, "automation", "play", macros.resolve("Reset_position").toString());
        emu(serial, "automation", "play", macros.resolve("Walk_to_image_room").toString());
        walked = true;
    }

    static String emulatorSerial() {
        for (String line : run(List.of(LocalSetup.adbExecutable(), "devices")).split("\\R")) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length == 2 && parts[0].startsWith("emulator-") && parts[1].equals("device")) return parts[0];
        }
        throw new IllegalStateException("No emulator is attached: the approval QR can only be shown to an emulator's virtual camera");
    }

    private static String emu(String serial, String... args) {
        List<String> command = new ArrayList<>(List.of(LocalSetup.adbExecutable(), "-s", serial, "emu"));
        command.addAll(List.of(args));
        return run(command);
    }

    /**
     * Runs a command and returns what it printed. The output goes to a file, not a pipe: with a pipe, a command printing
     * more than the pipe holds (~4 KB on Windows) blocks until someone reads, and nothing read before it ended - run 48/50
     * (2026-11-17): "content query" of a media store grown to ~90 files never ended, each wait for an evidence file ran
     * its full 15-30 s and failed although the file was listed.
     */
    static String run(List<String> command) {
        Path output = null;
        try {
            output = Files.createTempFile("apms-cmd-", ".txt");
            Process process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(output.toFile()).start();
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("Timed out: " + String.join(" ", command));
            }
            return new String(Files.readAllBytes(output), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not run " + String.join(" ", command) + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted: " + String.join(" ", command), e);
        } finally {
            if (output != null) {
                try {
                    Files.deleteIfExists(output);
                } catch (IOException ignored) {
                    // a temp file left behind is harmless
                }
            }
        }
    }
}

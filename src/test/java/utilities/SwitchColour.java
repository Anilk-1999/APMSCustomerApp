package utilities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/** A switch's position read from its colour: the app's switches publish no checked state. */
public final class SwitchColour {

    private static final double ON_SHARE = 0.25;

    private SwitchColour() {
    }

    public static boolean isOn(AndroidDriver driver, WebElement sw) {
        return blueShare(screenshot(driver), sw.getRect()) > ON_SHARE;
    }

    public static BufferedImage screenshot(AndroidDriver driver) {
        try {
            return ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
        } catch (IOException e) {
            throw new UncheckedIOException("The screenshot could not be read", e);
        }
    }

    public static double blueShare(BufferedImage shot, Rectangle r) {
        int blue = 0, sampled = 0;
        for (int y = r.y + r.height / 4; y < r.y + r.height * 3 / 4 && y < shot.getHeight(); y += 2) {
            for (int x = r.x; x < r.x + r.width && x < shot.getWidth(); x += 2) {
                int rgb = shot.getRGB(x, y);
                sampled++;
                if ((rgb & 0xFF) - ((rgb >> 16) & 0xFF) > 60) blue++;
            }
        }
        return sampled == 0 ? 0 : (double) blue / sampled;
    }
}

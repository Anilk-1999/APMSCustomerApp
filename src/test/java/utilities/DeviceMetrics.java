package utilities;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.Dimension;

import java.util.Map;

/**
 * Screen measurements asked of the DEVICE, never hard-coded.
 *
 * A gesture that starts inside the status bar pulls the notification shade down over the app; every
 * tap then lands on the shade and the run ends up back at the login screen. The same literal
 * ({@code height * 0.075}, which is 120 px on a 1600 px screen against a 145 px status bar) had
 * been copied into MachineCreatePage, UsersPage, OperatorPage and AppHooks, and each copy had to be found
 * separately. It lives here now so there is one.
 */
public final class DeviceMetrics {

    private static Integer statusBar;
    private static Dimension screen;

    private DeviceMetrics() { }

    /** The screen size, read once per run. */
    public static Dimension screenSize(AndroidDriver driver) {
        if (screen == null) screen = driver.manage().window().getSize();
        return screen;
    }

    /** The device's status-bar height; nothing may be dragged or tapped inside it. */
    public static int statusBarHeight(AndroidDriver driver) {
        if (statusBar != null) return statusBar;
        statusBar = barHeight(driver, "statusBar");
        if (statusBar == null) statusBar = (int) (screenSize(driver).getHeight() * 0.09);
        return statusBar;
    }

    /** Height to stay clear of at the bottom of the screen, read once per run like the status bar: it was asked of
     *  the device before every typed field (mobile: getSystemBars, 0.2 s each, 16 times in three User scenarios). */
    public static int navBarAllowance(AndroidDriver driver) {
        if (navBar != null) return navBar;
        Integer h = barHeight(driver, "navigationBar");
        navBar = h != null ? h : (int) (screenSize(driver).getHeight() * 0.075);
        return navBar;
    }

    private static Integer navBar;

    /**
     * A y that is safely BELOW the status bar — where a top-of-screen banner is actually painted.
     * Use this for any gesture meant to reach a toast or banner at the top of the app.
     */
    public static int bannerBandY(AndroidDriver driver) {
        return statusBarHeight(driver) + (int) (screenSize(driver).getHeight() * 0.04);
    }

    private static Integer barHeight(AndroidDriver driver, String bar) {
        try {
            Object bars = driver.getSystemBars().get(bar);
            if (bars instanceof Map) {
                Object h = ((Map<?, ?>) bars).get("height");
                if (h instanceof Number && ((Number) h).intValue() > 0) return ((Number) h).intValue();
            }
        } catch (Exception deviceDidNotSay) { /* the caller falls back to a proportion */ }
        return null;
    }
}

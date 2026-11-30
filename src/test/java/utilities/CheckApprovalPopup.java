package utilities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

/**
 * The app's "Check Approval" popup: a Control Plan check (e.g. First Piece Approval) waiting for evidence, shown over
 * the Dashboard for an account that has one due (seen 26 Nov on the real device's account, right after login). While
 * it is up the Dashboard is out of the accessibility tree, so a wait for the Dashboard runs to its end (login:
 * "should be logged in" false after 72 s). User, 26 Nov: close it with its X and carry on, never wait on it.
 */
public final class CheckApprovalPopup {

    private CheckApprovalPopup() { }

    /** The X: a View with this id around the clickable Button (top-right of the popup's title bar). */
    private static final By CLOSE = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"cpEvidence_closeButton\")");

    /** Closes the popup with its X when it is showing; true when one was closed. One lookup when it is not there. */
    public static boolean closeIfShown(AndroidDriver driver) {
        ElementUtils elements = new ElementUtils(driver);
        WebElement close = elements.firstOrNull(CLOSE);
        if (close == null) return false;
        Rectangle box;
        try {
            box = close.getRect();
        } catch (Exception gone) {
            return false;
        }
        new ActionHelper(driver).tapAtRealistic(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2);
        elements.waitForAbsence(CLOSE, 5);
        System.out.println("[App] a \"Check Approval\" popup was open - closed it with its X");
        return true;
    }
}

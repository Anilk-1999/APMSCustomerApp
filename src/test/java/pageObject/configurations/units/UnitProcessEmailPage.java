package pageObject.configurations.units;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;
import utilities.SwitchColour;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** A unit's Process Email Settings: each report's on/off switch and its recipients, saved together. */
public class UnitProcessEmailPage extends BasePage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    private static final By BACK_BTN   = Locators.id("emailReportSettings_backBtn");
    private static final By SAVE_BTN   = Locators.id("emailReportSettings_saveBtn");
    private static final By HEADER     = Locators.descriptionStartingWith("Report Recipients");
    private static final By EXIT_YES   = Locators.id("backPop_confirmExitBtn");
    private static final By EXIT_CLOSE = Locators.id("backPop_closeBtn");
    private static final String CHIP   = "emailReportSettings_removeEmailChip_";
    private static final Pattern BANNER = Pattern.compile("(?s)^(Success|Invalid|Alert|Error|Failed|Warning)\\b.*");

    public UnitProcessEmailPage(AndroidDriver driver) {
        super(driver);
    }

    private static By toggle(int report) { return Locators.id("emailReportSettings_toggleSwitch_" + report); }
    private static By search(int report) { return Locators.id("emailReportSettings_searchField_" + report); }
    private static By chip(int report, String email) { return Locators.id(CHIP + report + "_" + email); }

    // ═══════════════════════════════════════════════════════════
    //  READING
    // ═══════════════════════════════════════════════════════════

    public boolean isDisplayed() {
        return elementUtils.waitForPresence(BACK_BTN, 15) && elementUtils.waitForPresence(HEADER, 15);
    }

    public int headerCount() {
        WebElement header = elementUtils.waitForFirst(HEADER, 10);
        if (header == null) return -1;
        String[] lines = String.valueOf(header.getAttribute("content-desc")).split("\n");
        try {
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (NumberFormatException unreadable) {
            return -1;
        }
    }

    public Map<Integer, String> reports() {
        scrollToTop();
        Map<Integer, String> reports = new LinkedHashMap<>();
        for (int step = 0; step < 12; step++) {
            int before = reports.size();
            List<Node> nodes = ScreenSnapshot.read(driver);
            for (Node sw : nodes) {
                if (!sw.id().startsWith("emailReportSettings_toggleSwitch_")) continue;
                int index = Integer.parseInt(sw.id().substring(sw.id().lastIndexOf('_') + 1));
                for (Node card : nodes) {
                    if (card.id().isEmpty() && card.desc().contains("\n") && card.top() <= sw.top() && card.bottom() >= sw.bottom()
                            && !card.desc().startsWith("Report Recipients")) {
                        reports.putIfAbsent(index, card.desc().split("\n")[0].trim());
                    }
                }
            }
            if (step > 0 && reports.size() == before) break;
            scroll("down");
        }
        scrollToTop();
        return reports;
    }

    public List<String> emails(int report) {
        WebElement box = reveal(search(report));
        int height = utilities.DeviceMetrics.screenSize(driver).getHeight();
        for (int step = 0; step < 4 && box.getRect().getY() > height * 0.40; step++) {
            if (!scroll("down", 0.2)) break;
            box = elementUtils.firstOrNull(search(report));
            if (box == null) break;
        }
        List<String> out = new ArrayList<>();
        String prefix = CHIP + report + "_";
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.id().startsWith(prefix) && !out.contains(n.id().substring(prefix.length()))) out.add(n.id().substring(prefix.length()));
        }
        return out;
    }

    public boolean isOn(int report) {
        return SwitchColour.isOn(driver, reveal(toggle(report)));
    }

    public boolean isSearchFieldShown(int report) {
        try {
            reveal(search(report));
            return true;
        } catch (NoSuchElementException absent) {
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  CHANGING
    // ═══════════════════════════════════════════════════════════

    public void setOn(int report, boolean on) {
        for (int tap = 1; tap <= 2; tap++) {
            WebElement sw = reveal(toggle(report));
            if (SwitchColour.isOn(driver, sw) == on) return;
            tapElementRealistic(sw);
            if (elementUtils.waitUntilTrue("report " + report + " switched", 4, () -> SwitchColour.isOn(driver, reveal(toggle(report))) == on)) return;
        }
        throw new IllegalStateException("The switch of report " + report + " did not turn " + (on ? "on" : "off") + " after two taps");
    }

    public void removeEmail(int report, String email) {
        tapElementRealistic(reveal(chip(report, email)));
        if (!elementUtils.waitForAbsence(chip(report, email), 6)) {
            throw new IllegalStateException(email + " is still a recipient of report " + report + " after its remove button");
        }
    }

    public void addEmail(int report, String email) {
        typeInSearch(report, email);
        By suggestion = AppiumBy.androidUIAutomator("new UiSelector().clickable(true).descriptionContains(\"" + email + "\")");
        WebElement pick = elementUtils.waitForFirst(suggestion, 6);
        if (pick != null) {
            tapElementRealistic(pick);
        } else {
            driver.pressKey(new KeyEvent(AndroidKey.ENTER));
        }
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        if (!elementUtils.waitForPresence(chip(report, email), 8)) {
            throw new IllegalStateException(email + " did not become a recipient of report " + report + ". On screen: " + visibleMessages());
        }
    }

    public void typeInSearch(int report, String text) {
        tapElementRealistic(reveal(search(report)));
        WebElement box = elementUtils.waitForFirst(search(report), 5);
        if (box == null) throw new NoSuchElementException("The recipient search of report " + report + " went away after a tap");
        box.sendKeys(text);
        if (!elementUtils.waitUntilTrue("\"" + text + "\" in the recipient search", 5, () -> {
            WebElement now = elementUtils.firstOrNull(search(report));
            return now != null && text.equals(String.valueOf(now.getAttribute("text")).trim());
        })) {
            throw new IllegalStateException("The recipient search of report " + report + " does not hold \"" + text + "\" after typing it");
        }
    }

    public void pressEnterInSearch() {
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
    }

    public String save() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        WebElement save = elementUtils.waitForFirst(SAVE_BTN, 10);
        if (save == null) throw new NoSuchElementException("Process Email Settings has no Save button. On screen: " + visibleMessages());
        tapElementRealistic(save);
        String[] banner = {null};
        elementUtils.waitUntilTrue("Process Email banner", 15, () -> {
            for (String label : messagesOnScreen()) {
                if (BANNER.matcher(label).matches()) {
                    banner[0] = label;
                    return true;
                }
            }
            return false;
        });
        if (banner[0] == null) throw new IllegalStateException("No banner within 15 s of the Process Email Save. On screen: " + visibleMessages());
        return banner[0];
    }

    public List<String> messages() {
        return new ArrayList<>(messagesOnScreen());
    }

    // ═══════════════════════════════════════════════════════════
    //  LEAVING
    // ═══════════════════════════════════════════════════════════

    public boolean isOpenNow() { return elementUtils.isPresent(BACK_BTN); }

    public void tapBack() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        elementUtils.waitUntilTrue("Process Email banners cleared", 10,
                () -> messagesOnScreen().stream().noneMatch(l -> BANNER.matcher(l).matches()));
        WebElement back = elementUtils.waitForFirst(BACK_BTN, 10);
        if (back == null) throw new NoSuchElementException("Process Email Settings has no back arrow. On screen: " + visibleMessages());
        tapElementRealistic(back);
    }

    public boolean isExitAlertShown() { return elementUtils.waitForPresence(EXIT_YES, 4); }

    public void answerExitAlert(boolean exit) {
        WebElement button = elementUtils.waitForFirst(exit ? EXIT_YES : EXIT_CLOSE, 5);
        if (button == null) throw new NoSuchElementException("No Confirmation Alert to answer");
        tapElementRealistic(button);
        if (!elementUtils.waitForAbsence(EXIT_YES, 6)) throw new IllegalStateException("The Confirmation Alert stayed open");
    }

    public boolean isClosed() { return elementUtils.waitForAbsence(BACK_BTN, 10); }

    // ═══════════════════════════════════════════════════════════
    //  SCROLLING
    // ═══════════════════════════════════════════════════════════

    private WebElement reveal(By by) {
        for (String direction : new String[]{"down", "up"}) {
            for (int step = 0; step < 10; step++) {
                WebElement el = elementUtils.firstOrNull(by);
                if (el != null) {
                    int centre = el.getRect().getY() + el.getRect().getHeight() / 2;
                    int height = utilities.DeviceMetrics.screenSize(driver).getHeight();
                    if (centre > height * 0.20 && centre < height * 0.85) return el;
                    scroll(centre >= height * 0.85 ? "down" : "up", 0.25);
                    continue;
                }
                if (!scroll(direction)) break;
            }
        }
        throw new NoSuchElementException("Process Email Settings show no " + by + ". On screen: " + visibleMessages());
    }

    private void scrollToTop() {
        for (int step = 0; step < 8; step++) {
            if (!scroll("up")) return;
        }
    }

    private boolean scroll(String direction) {
        return scroll(direction, 0.6);
    }

    private boolean scroll(String direction, double percent) {
        String before = ScreenSnapshot.fingerprint(driver);
        Dimension size = utilities.DeviceMetrics.screenSize(driver);
        driver.executeScript("mobile: scrollGesture", Map.of(
                "left", (int) (size.getWidth() * 0.06), "top", (int) (size.getHeight() * 0.30),
                "width", (int) (size.getWidth() * 0.20), "height", (int) (size.getHeight() * 0.45),
                "direction", direction, "percent", percent));
        return !ScreenSnapshot.fingerprint(driver).equals(before);
    }
}

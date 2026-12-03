package pageObject;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import utilities.Locators;
import utilities.SwitchColour;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Id-driven settings screen shared by Unit settings, Add New Machine and Machine settings. */
public abstract class SettingsFormPage extends BasePage {

    public enum Kind { SWITCH, TEXT, DROPDOWN, WHEEL }

    public record Setting(String label, Kind kind, String unitName, String machineName) {
    }

    public static final List<Setting> SETTINGS = List.of(
            new Setting("Enable Authorization Feature", Kind.SWITCH, "authToggle", "authFeatureToggle"),
            new Setting("Downtime (Days)", Kind.TEXT, "downtimeDaysField", "downtimeDaysField"),
            new Setting("Login Type", Kind.DROPDOWN, "loginTypeDropdown", "loginTypeDropdown"),
            new Setting("User Login On HMI", Kind.SWITCH, "userLoginToggle", "userLoginToggle"),
            new Setting("Allowed Roles", Kind.DROPDOWN, "userLogin", "userLogin"),
            new Setting("Manual Health Reminder (Hrs)", Kind.WHEEL, "healthReminderWheel", "healthReminderWheel"),
            new Setting("Enable Maintenance", Kind.SWITCH, "maintenanceToggle", "maintenanceToggle"),
            new Setting("Maintenance Login", Kind.SWITCH, "mntLoginToggle", "maintenanceLoginToggle"),
            new Setting("No of Records Limit", Kind.TEXT, "recordLimitField", null),
            new Setting("No of Days Limit", Kind.TEXT, "dayLimitField", null),
            new Setting("Maintenance Stop Days", Kind.SWITCH, "stopTriggerToggle", null),
            new Setting("Maintenance Stop Days (Max 30 Days)", Kind.TEXT, "stopTriggerField", null),
            new Setting("Stop Machine on Target Quantity", Kind.SWITCH, "targetQtyStopToggle", "targetQtyStopToggle"),
            new Setting("Target Stop Threshold (%)", Kind.WHEEL, "targetThresholdWheel", "targetThresholdWheel"),
            new Setting("Target Quantity Tolerance (%)", Kind.WHEEL, "targetToleranceWheel", "targetToleranceWheel"),
            new Setting("Raw Material Entry", Kind.SWITCH, "rawMaterialToggle", "rawMaterialEntryToggle"),
            new Setting("HMI Raw Material Entry", Kind.SWITCH, "addRawMaterialToggle", "hmiRawMaterialEntryToggle"),
            new Setting("Image Require for Stop Reason", Kind.SWITCH, "stopReasonImageToggle", "stopReasonImageRequiredToggle"),
            new Setting("Reason Image Upload Timer (Min)", Kind.WHEEL, "reasonImageTimerWheel", "reasonImageTimerWheel"));

    public static Setting setting(String label) {
        for (Setting s : SETTINGS) {
            if (s.label().equals(label)) return s;
        }
        throw new IllegalArgumentException("No setting is called \"" + label + "\". Known: " + SETTINGS.stream().map(Setting::label).toList());
    }

    private static final Pattern BANNER = Pattern.compile("(?s)^(Success|Invalid|Alert|Error|Failed|Warning)\\b.*");
    private static final By OPTION_SCRIM = AppiumBy.accessibilityId("Dismiss");

    protected SettingsFormPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  WHAT EACH SCREEN DEFINES
    // ═══════════════════════════════════════════════════════════

    protected abstract String controlId(Setting s);

    public abstract String screenName();

    protected abstract By submitButton();

    protected By control(Setting s) {
        return Locators.id(controlId(s));
    }

    // ═══════════════════════════════════════════════════════════
    //  READING
    // ═══════════════════════════════════════════════════════════

    public String read(Setting s) {
        WebElement el = reveal(s);
        return switch (s.kind()) {
            case SWITCH -> SwitchColour.isOn(driver, el) ? "on" : "off";
            case TEXT -> attr(el, "text").trim();
            case DROPDOWN -> dropdownValue(el);
            case WHEEL -> String.valueOf(wheelValue(el));
        };
    }

    public boolean isShown(Setting s) {
        try {
            reveal(s);
            return true;
        } catch (NoSuchElementException absent) {
            return false;
        }
    }

    public List<String> dropdownOptions(Setting s) {
        if (s.kind() != Kind.DROPDOWN) throw new IllegalArgumentException("\"" + s.label() + "\" is not a dropdown");
        openDropdown(s);
        List<String> options = new ArrayList<>();
        for (WebElement option : driver.findElements(AppiumBy.className("android.widget.Button"))) {
            String desc = attr(option, "content-desc").trim();
            if (!desc.isEmpty() && !desc.contains("\n")) options.add(desc);
        }
        closeDropdown();
        return options;
    }

    private static String dropdownValue(WebElement el) {
        String[] lines = attr(el, "content-desc").split("\n");
        return lines.length > 1 ? lines[lines.length - 1].trim() : "";
    }

    private static int wheelValue(WebElement wheel) {
        for (WebElement v : wheel.findElements(AppiumBy.xpath(".//android.view.View"))) {
            String cd = attr(v, "content-desc").trim();
            if (cd.matches("\\d+")) return Integer.parseInt(cd);
        }
        return -1;
    }

    // ═══════════════════════════════════════════════════════════
    //  CHANGING
    // ═══════════════════════════════════════════════════════════

    public void set(Setting s, String value) {
        switch (s.kind()) {
            case SWITCH -> setSwitch(s, value.equals("on"));
            case TEXT -> setText(s, value);
            case DROPDOWN -> chooseOption(s, value);
            case WHEEL -> setWheel(s, Integer.parseInt(value));
        }
        String now = read(s);
        if (!now.equals(value)) {
            throw new IllegalStateException(screenName() + ": \"" + s.label() + "\" reads \"" + now + "\" after it was set to \"" + value + "\"");
        }
    }

    private void setSwitch(Setting s, boolean on) {
        for (int tap = 1; tap <= 2; tap++) {
            WebElement sw = reveal(s);
            if (SwitchColour.isOn(driver, sw) == on) return;
            Rectangle r = sw.getRect();
            tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
            if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
            if (elementUtils.waitUntilTrue("\"" + s.label() + "\" " + (on ? "on" : "off"), 4,
                    () -> SwitchColour.isOn(driver, reveal(s)) == on)) return;
        }
        throw new IllegalStateException(screenName() + ": \"" + s.label() + "\" did not switch " + (on ? "on" : "off") + " after two taps");
    }

    private void setText(Setting s, String value) {
        reveal(s);
        typeInto(control(s), s.label(), value);
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
    }

    private void openDropdown(Setting s) {
        WebElement el = reveal(s);
        tapElementRealistic(el);
        if (!elementUtils.waitForPresence(OPTION_SCRIM, 8)) {
            throw new IllegalStateException(screenName() + ": tapping \"" + s.label() + "\" opened no options. On screen: " + visibleMessages());
        }
    }

    private void closeDropdown() {
        WebElement scrim = elementUtils.firstOrNull(OPTION_SCRIM);
        if (scrim == null) return;
        Rectangle r = scrim.getRect();
        tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + Math.max(20, r.getHeight() / 8));
        if (!elementUtils.waitForAbsence(OPTION_SCRIM, 6)) throw new IllegalStateException(screenName() + ": the options stayed open after a tap outside them");
    }

    private void chooseOption(Setting s, String option) {
        openDropdown(s);
        WebElement choice = elementUtils.waitForFirst(AppiumBy.accessibilityId(option), 5);
        if (choice == null) {
            closeDropdown();
            throw new NoSuchElementException(screenName() + ": \"" + s.label() + "\" offers no \"" + option + "\". On screen: " + visibleMessages());
        }
        tapElementRealistic(choice);
        if (!elementUtils.waitForAbsence(OPTION_SCRIM, 6)) throw new IllegalStateException(screenName() + ": the \"" + s.label() + "\" options stayed open after choosing \"" + option + "\"");
    }

    public void toggleRole(String role) {
        Setting roles = setting("Allowed Roles");
        tapElementRealistic(reveal(roles));
        WebElement pick = elementUtils.waitForFirst(AppiumBy.accessibilityId(role), 8);
        if (pick == null) throw new NoSuchElementException(screenName() + ": the Select Roles picker offers no \"" + role + "\". On screen: " + visibleMessages());
        tapElementRealistic(pick);
        WebElement done = elementUtils.waitForFirst(AppiumBy.accessibilityId("Done"), 5);
        if (done == null) throw new NoSuchElementException(screenName() + ": the Select Roles picker has no Done button");
        tapElementRealistic(done);
        if (!elementUtils.waitForAbsence(AppiumBy.accessibilityId("Select Roles"), 6)) {
            throw new IllegalStateException(screenName() + ": the Select Roles picker stayed open after Done");
        }
    }

    public List<String> roleOptions() {
        Setting roles = setting("Allowed Roles");
        tapElementRealistic(reveal(roles));
        if (!elementUtils.waitForPresence(AppiumBy.accessibilityId("Select Roles"), 8)) {
            throw new IllegalStateException(screenName() + ": the Select Roles picker did not open");
        }
        List<String> out = new ArrayList<>();
        for (WebElement pick : driver.findElements(Locators.idMatching(controlId(roles) + "_pick_.+"))) out.add(attr(pick, "content-desc").trim());
        WebElement close = elementUtils.firstOrNull(Locators.id(controlId(roles) + "_pickCloseBtn"));
        if (close == null) throw new NoSuchElementException(screenName() + ": the Select Roles picker has no close button");
        tapElementRealistic(close);
        if (!elementUtils.waitForAbsence(AppiumBy.accessibilityId("Select Roles"), 6)) {
            throw new IllegalStateException(screenName() + ": the Select Roles picker stayed open after its close button");
        }
        return out;
    }

    private void setWheel(Setting s, int target) {
        int stalled = 0;
        for (int move = 0; move < 40; move++) {
            WebElement wheel = reveal(s);
            int cur = wheelValue(wheel);
            if (cur < 0) throw new IllegalStateException(screenName() + ": \"" + s.label() + "\" shows no number");
            if (cur == target) return;
            Rectangle r = wheelArea(wheel);
            int x = r.getX() + r.getWidth() * 3 / 4;
            int centre = r.getY() + r.getHeight() / 2;
            int extent = Math.max(20, r.getHeight() / 3);
            boolean up = cur < target;
            int steps = Math.min(Math.abs(target - cur), 14);
            if (steps <= 2) {
                nudge(x, up ? r.getY() + r.getHeight() - 8 : r.getY() + 8, up ? r.getY() + 8 : r.getY() + r.getHeight() - 8);
            } else {
                int screenH = screen().getHeight();
                int end = up ? Math.max(160, centre - steps * extent) : Math.min(screenH - 160, centre + steps * extent);
                exactDrag(x, centre, end);
            }
            int after = settledWheel(s);
            if (after == cur && ++stalled >= 3) break;
            if (after != cur) stalled = 0;
        }
        int settled = wheelValue(reveal(s));
        if (settled != target) {
            throw new IllegalStateException(screenName() + ": \"" + s.label() + "\" would not move to " + target + " - it reads " + settled);
        }
    }

    private static Rectangle wheelArea(WebElement wheel) {
        List<WebElement> lists = wheel.findElements(AppiumBy.className("android.widget.ScrollView"));
        return lists.isEmpty() ? wheel.getRect() : lists.get(0).getRect();
    }

    private int settledWheel(Setting s) {
        int[] last = {wheelValue(reveal(s))};
        long[] since = {System.currentTimeMillis()};
        elementUtils.waitUntilTrue("\"" + s.label() + "\" settled", 4, () -> {
            int now = wheelValue(reveal(s));
            if (now != last[0]) {
                last[0] = now;
                since[0] = System.currentTimeMillis();
                return false;
            }
            return System.currentTimeMillis() - since[0] >= 400;
        });
        return last[0];
    }

    private void nudge(int x, int fromY, int toY) {
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(touch, 0);
        swipe.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        swipe.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(touch.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), x, toY));
        swipe.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }

    private void exactDrag(int x, int fromY, int toY) {
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(touch, 0);
        drag.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        drag.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(touch.createPointerMove(Duration.ofMillis(400), PointerInput.Origin.viewport(), x, toY));
        drag.addAction(new Pause(touch, Duration.ofMillis(80)));
        drag.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT
    // ═══════════════════════════════════════════════════════════

    public String submit() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        WebElement button = elementUtils.waitForFirst(submitButton(), 10);
        if (button == null) throw new NoSuchElementException(screenName() + ": no Submit button. On screen: " + visibleMessages());
        LinkedHashSet<String> before = messagesOnScreen();
        boolean errorAlreadyShown = before.stream().anyMatch(SettingsFormPage::isFieldError);
        tapElementRealistic(button);
        String[] banner = {null};
        long tapped = System.currentTimeMillis();
        boolean answered = elementUtils.waitUntilTrue(screenName() + " answer to Submit", 15, () -> {
            for (String label : messagesOnScreen()) {
                if (BANNER.matcher(label).matches()) {
                    banner[0] = label;
                    return true;
                }
                if (!before.contains(label) && isFieldError(label)) return true;
            }
            return errorAlreadyShown && System.currentTimeMillis() - tapped > 4000;
        });
        if (!answered) throw new IllegalStateException(screenName() + ": no banner and no field error within 15 s of Submit. On screen: " + visibleMessages());
        return banner[0] == null ? "" : banner[0];
    }

    private static boolean isFieldError(String label) {
        return label.matches("(?is).*(is required|must be|value must|invalid).*");
    }

    public void waitForBannersToClear() {
        elementUtils.waitUntilTrue(screenName() + " banners cleared", 10,
                () -> messagesOnScreen().stream().noneMatch(l -> BANNER.matcher(l).matches()));
    }

    public boolean isEnabled(Setting s) {
        WebElement el = reveal(s);
        if (s.kind() == Kind.WHEEL) {
            for (WebElement child : el.findElements(AppiumBy.xpath(".//*"))) {
                if ("true".equals(child.getAttribute("scrollable"))) return true;
            }
            return false;
        }
        return "true".equals(el.getAttribute("enabled"));
    }

    public List<String> validationMessages() {
        List<String> out = new ArrayList<>();
        LinkedHashSet<String> labels = messagesOnScreen();
        for (String label : labels) {
            if (label.matches("(?is).*(required|must be|between|cannot|invalid|maximum|minimum|less than|greater than).*")) out.add(label);
        }
        return out;
    }

    // ═══════════════════════════════════════════════════════════
    //  FINDING A CONTROL
    // ═══════════════════════════════════════════════════════════

    protected WebElement reveal(Setting s) {
        By by = control(s);
        int bottom = safeBottom();
        for (String direction : new String[]{"down", "up"}) {
            for (int step = 0; step < 16; step++) {
                WebElement el = elementUtils.firstOrNull(by);
                if (el != null) {
                    int centre = centreY(el);
                    if (centre > band(0.20) && centre < bottom) return el;
                    boolean moved = scroll(centre >= bottom ? "down" : "up", 0.25);
                    WebElement now = elementUtils.firstOrNull(by);
                    if (!moved && now != null && fullyVisible(now, bottom)) return now;
                    continue;
                }
                if (!scroll(direction, 0.6)) break;
            }
        }
        throw new NoSuchElementException(screenName() + ": \"" + s.label() + "\" (" + controlId(s) + ") is not on the form. On screen: " + visibleMessages());
    }

    private static int centreY(WebElement el) {
        try {
            Rectangle r = el.getRect();
            return r.getY() + r.getHeight() / 2;
        } catch (Exception stale) {
            return -1;
        }
    }

    private int safeBottom() {
        WebElement submit = elementUtils.firstOrNull(submitButton());
        int pinned = submit == null ? Integer.MAX_VALUE : submit.getRect().getY() - 4;
        return Math.min(band(0.85), pinned);
    }

    private boolean fullyVisible(WebElement el, int bottom) {
        Rectangle r = el.getRect();
        return r.getY() > band(0.15) && r.getY() + r.getHeight() <= bottom;
    }

    private int band(double fraction) {
        return (int) (screen().getHeight() * fraction);
    }

    private Dimension screen() {
        return utilities.DeviceMetrics.screenSize(driver);
    }

    protected boolean scroll(String direction, double percent) {
        String before = utilities.ScreenSnapshot.fingerprint(driver);
        Dimension size = screen();
        driver.executeScript("mobile: scrollGesture", Map.of(
                "left", (int) (size.getWidth() * 0.10), "top", (int) (size.getHeight() * 0.28),
                "width", (int) (size.getWidth() * 0.80), "height", (int) (size.getHeight() * 0.44),
                "direction", direction, "percent", percent));
        return !utilities.ScreenSnapshot.fingerprint(driver).equals(before);
    }

    protected static String attr(WebElement el, String name) {
        String v = el.getAttribute(name);
        return v == null ? "" : v;
    }
}

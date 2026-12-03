package pageObject.configurations.units;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.SettingsFormPage;
import utilities.Locators;

/** Configurations > Units > a unit's Action Menus > Settings > Unit. */
public class UnitSettingsPage extends SettingsFormPage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    private static final By BACK_BTN    = Locators.id("unitSettings_backBtn");
    private static final By SUBMIT_BTN  = Locators.id("unitSettings_submitBtn");
    private static final By EXIT_ALERT  = Locators.id("backPop_confirmExitBtn");
    private static final By EXIT_CANCEL = Locators.id("backPop_closeBtn");
    private static final By ANY_FIELD   = Locators.idMatching("unitSettings_.*(Toggle|Field|Wheel|Dropdown).*");

    public UnitSettingsPage(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected String controlId(Setting s) {
        String id = "unitSettings_" + s.unitName();
        return s.kind() == Kind.SWITCH ? id + "_switch" : id;
    }

    @Override
    public String screenName() {
        return "Unit settings";
    }

    @Override
    protected By submitButton() {
        return SUBMIT_BTN;
    }

    // ═══════════════════════════════════════════════════════════
    //  THE SCREEN
    // ═══════════════════════════════════════════════════════════

    public boolean isDisplayed() {
        return elementUtils.waitForPresence(BACK_BTN, 15) && elementUtils.waitForPresence(SUBMIT_BTN, 5)
                && elementUtils.waitForPresence(ANY_FIELD, 15);
    }

    public boolean isSectionShown(String section) {
        By header = Locators.description(section);
        for (String direction : new String[]{"down", "up"}) {
            for (int step = 0; step < 10; step++) {
                if (elementUtils.isPresent(header)) return true;
                if (!scroll(direction, 0.6)) break;
            }
        }
        return false;
    }

    public WebElement readOnlyField(String hint) {
        String id = switch (hint) {
            case "Start Time" -> "unitSettings_startTimeField";
            case "End Time" -> "unitSettings_endTimeField";
            case "Start Of Week" -> "unitSettings_startOfWeekField";
            case "Time Zone" -> "unitSettings_timeZoneField";
            default -> throw new IllegalArgumentException("Unit settings have no read-only field \"" + hint + "\"");
        };
        if (!isDisplayed()) throw new IllegalStateException("The Unit settings are not open, so \"" + hint + "\" cannot be read");
        for (int step = 0; step < 10; step++) {
            WebElement el = elementUtils.firstOrNull(Locators.id(id));
            if (el != null) return el;
            if (!scroll("up", 0.6)) break;
        }
        throw new org.openqa.selenium.NoSuchElementException("Unit settings show no \"" + hint + "\" field. On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════════
    //  LEAVING
    // ═══════════════════════════════════════════════════════════

    public void tapBack() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        waitForBannersToClear();
        WebElement back = elementUtils.waitForFirst(BACK_BTN, 10);
        if (back == null) throw new org.openqa.selenium.NoSuchElementException("Unit settings have no back arrow. On screen: " + visibleMessages());
        tapElementRealistic(back);
    }

    public boolean isExitAlertShown() {
        return elementUtils.waitForPresence(EXIT_ALERT, 4);
    }

    public void confirmExit() {
        WebElement yes = elementUtils.waitForFirst(EXIT_ALERT, 5);
        if (yes == null) throw new org.openqa.selenium.NoSuchElementException("No Confirmation Alert to answer \"Yes, Exit\"");
        tapElementRealistic(yes);
        if (!elementUtils.waitForAbsence(BACK_BTN, 10)) throw new IllegalStateException("Unit settings stayed open after \"Yes, Exit\"");
    }

    public void cancelExit() {
        WebElement no = elementUtils.waitForFirst(EXIT_CANCEL, 5);
        if (no == null) throw new org.openqa.selenium.NoSuchElementException("The Confirmation Alert has no close button");
        tapElementRealistic(no);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 6)) throw new IllegalStateException("The Confirmation Alert stayed open after its close button");
    }

    public boolean isClosed() {
        return elementUtils.waitForAbsence(BACK_BTN, 10);
    }

    public boolean isOpenNow() {
        return elementUtils.isPresent(BACK_BTN);
    }
}

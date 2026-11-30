package pageObject.configurations.users;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Unit subscription, opened from a row's action menu. See docs/USER_MODULE_FACTS.md §3. */
public class UserUnitSubscriptionPage extends UserViewPage {

    public UserUnitSubscriptionPage(AndroidDriver driver) { super(driver); }


    public void clickUnitSubscriptionOption() {
        WebElement opt = elementUtils.waitForFirst(UNIT_SUBSCRIPTION_OPTION, 5);
        if (opt != null) tap(opt);
    }

    // ═══════════════════════════════════════════════════════════
    //  UNIT SUBSCRIPTION POPUP (READ-ONLY)
    // ═══════════════════════════════════════════════════════════

    public boolean isUnitSubscriptionPopupDisplayed() {
        return elementUtils.waitForPresence(UNIT_SUBSCRIPTION_POPUP, 10);
    }

    /** Taps the X and proves it closed — Flutter drops the odd tap without throwing. */
    public void clickUnitSubscriptionCloseButton() {
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement btn = elementUtils.waitForFirst(UNIT_SUBSCRIPTION_CLOSE_BTN, attempt == 0 ? 10 : 2);
            if (btn == null) return;
            try { tapCenter(btn); } catch (Exception ignored) { }
            if (waitForUnitSubscriptionPopupClosed(4)) return;
            tapElementRealistic(btn);
            if (waitForUnitSubscriptionPopupClosed(4)) return;
        }
        throw new IllegalStateException(
                "The Unit Subscription popup is still open after three taps on its X."
                + " On screen: " + visibleMessages());
    }

    public boolean waitForUnitSubscriptionPopupClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(UNIT_SUBSCRIPTION_POPUP, timeoutSecs);
    }

    public boolean isUnitSubscriptionPopupReadOnly() {
        elementUtils.disableImplicitWait();
        try {
            boolean noSubmit   = driver.findElements(SUBMIT_BTN).isEmpty();
            boolean noEditText = driver.findElements(By.className("android.widget.EditText")).isEmpty();
            return noSubmit && noEditText;
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    public boolean hasUnitNamesInPopup() {
        return !unitRows().isEmpty();
    }

    public boolean isUnitSubscriptionEmptyState() {
        return unitRows().isEmpty();
    }

    // Title, User code, rows — the popup's three described nodes. docs/USER_MODULE_FACTS.md §3.
    private static final java.util.regex.Pattern POPUP_TITLE_DESC =
            java.util.regex.Pattern.compile("Unit Subscription.*");
    private static final java.util.regex.Pattern USER_CODE_DESC =
            java.util.regex.Pattern.compile("[A-Z]{2,5}[0-9]+");

    public java.util.List<WebElement> unitRows() {
        java.util.List<WebElement> rows = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(UNIT_ITEMS_IN_POPUP)) {
                String desc;
                try {
                    desc = String.valueOf(node.getAttribute("content-desc")).trim();
                } catch (Exception gone) {
                    continue;
                }
                if (desc.isEmpty() || "null".equals(desc))                continue;
                if (POPUP_TITLE_DESC.matcher(desc).matches())             continue;
                if (USER_CODE_DESC.matcher(desc).matches())               continue;
                rows.add(node);
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }

    public int unitRowCount() {
        return unitRows().size();
    }

    public java.util.List<String> unitNamesInPopup() {
        java.util.List<String> names = new java.util.ArrayList<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : unitRows()) {
                String desc = String.valueOf(row.getAttribute("content-desc"));
                if ("null".equals(desc) || desc.isEmpty()) continue;
                names.add(desc.split("\n")[0].trim());   // name, newline, address
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return names;
    }
}

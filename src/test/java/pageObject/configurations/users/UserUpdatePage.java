package pageObject.configurations.users;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

/** The Edit User screen — reuses the Add form, so this holds only what editing adds. */
public class UserUpdatePage extends UserCreatePage {

    public UserUpdatePage(AndroidDriver driver) { super(driver); }


    // ═══════════════════════════════════════════════════════════
    //  EDIT SCREEN — CLEAR FIELDS (for Update flow)
    // ═══════════════════════════════════════════════════════════

    public void clearUserNameField() {
        clearFieldOrFail(USER_NAME_INPUT, "User Name");
    }

    public void clearEmpCodeField() {
        keyboardUtils.hideKeyboardSafely();
        scrollToHint("Emp Code");
        clearFieldOrFail(EMP_CODE_INPUT, "Emp Code");
    }

    public void clearRoleSelection() {
        keyboardUtils.hideKeyboardSafely();
        scrollToDescriptionStartsWith("Roles");
        WebElement btn = elementUtils.waitForFirst(ROLES_BTN, 10);
        if (btn == null) return;
        btn.click();
        String[] clearLabels = {"Select Role", "Select Roles", "None", "Select"};
        for (String label : clearLabels) {
            WebElement opt = elementUtils.waitForFirst(
                    AppiumBy.androidUIAutomator("new UiSelector().description(\"" + label + "\")"), 2);
            if (opt != null) { opt.click(); return; }
        }
        tapScrimToDismissOverlay();   // no clear option — close the overlay, nothing else
    }

    /** Whether Email ID refuses input. fieldWithHint reveals it first: an unscrolled field is
     *  absent, and absence must not read as "editable". */
    public boolean isEmailFieldNonEditable() {
        WebElement email = fieldWithHint("Email ID");
        if (!"android.widget.EditText".equals(email.getAttribute("class"))) return true;
        return !email.isEnabled();
    }
}

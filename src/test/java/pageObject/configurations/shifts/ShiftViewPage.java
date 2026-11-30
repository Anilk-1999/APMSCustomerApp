package pageObject.configurations.shifts;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;

public class ShiftViewPage extends ShiftCreatePage {

    public ShiftViewPage(AndroidDriver driver) { super(driver); }

    public String getShiftIdText() {
        WebElement el = elementUtils.firstOrNull(SHIFT_ID_FIELD);
        try { return el != null ? el.getAttribute("content-desc") : ""; } catch (Exception e) { return ""; }
    }
    public String getWorkHoursValue()     { return fieldText(WORK_HOURS_ANY); }
}

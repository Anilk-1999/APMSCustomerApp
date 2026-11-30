package pageObject.configurations.login;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;

import java.time.Duration;

public class LoginPage extends BasePage {

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    // ── Onboarding elements ───────────────────────────────────────────────────

    @AndroidFindBy(accessibility = "Digitization Of Machine\nStay in control, on the go by monitor machines from anywhere, anytime on your mobile device.")
    private WebElement digitizationImage;

    @AndroidFindBy(accessibility = "World of Machines\nReceive timely notifications for abnormal readings, allowing you to address issues proactively.")
    private WebElement worldOfMachinesImage;

    @AndroidFindBy(accessibility = "Accelerating Growth\nData-driven insights from APMS.ai empower you to improve and grow within your manufacturing plant.")
    private WebElement acceleratingGrowthImage;

    @AndroidFindBy(uiAutomator = "new UiSelector().className(\"android.widget.Button\").description(\"Next\")")
    private WebElement nextButton;

    @AndroidFindBy(uiAutomator = "new UiSelector().className(\"android.widget.Button\").description(\"Finish\")")
    private WebElement finishButton;

    // ── Login elements ────────────────────────────────────────────────────────

    @AndroidFindBy(accessibility = "Login to your account")
    private WebElement loginToYourAccountText;

    @AndroidFindBy(uiAutomator = "new UiSelector().descriptionContains(\"Made in India\")")
    private WebElement apmsAiFooter;

    // Use instance(0/1) so the locator works whether the field is empty (hint visible)
    // or already filled (hint hidden by Flutter/UIAutomator2) — hint-based XPath breaks
    // when the field contains text from a previous run.
    @AndroidFindBy(uiAutomator = "new UiSelector().className(\"android.widget.EditText\").instance(0)")
    private WebElement emailField;

    @AndroidFindBy(uiAutomator = "new UiSelector().className(\"android.widget.EditText\").instance(1)")
    private WebElement passwordField;

    @AndroidFindBy(accessibility = "Login")
    private WebElement loginButton;

    @AndroidFindBy(xpath = "//*[contains(@text,'Email is required') or contains(@content-desc,'Email is required')]")
    private WebElement emailRequiredError;

    @AndroidFindBy(xpath = "//*[contains(@text,'Password is required') or contains(@content-desc,'Password is required')]")
    private WebElement passwordRequiredError;

    @AndroidFindBy(xpath = "//*[contains(@text,'valid Email') or contains(@content-desc,'valid Email')]")
    private WebElement invalidEmailFormatError;

    @AndroidFindBy(xpath = "//*[contains(@content-desc,'Information Alert') or contains(@text,'Information Alert')]")
    private WebElement informationAlertDialog;

    @AndroidFindBy(xpath = "//*[@content-desc='OK' or @text='OK']")
    private WebElement alertOkButton;

    // ── Dashboard elements ────────────────────────────────────────────────────

    @AndroidFindBy(xpath = "//*[contains(@content-desc,'Active Machines')]")
    private WebElement dashBoardElement;

    @AndroidFindBy(xpath = "//android.widget.ImageView[contains(@content-desc,'All')]")
    private WebElement allMachine;

    @AndroidFindBy(xpath = "//android.widget.ImageView[contains(@content-desc,'Log Off')]")
    private WebElement logOff;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@content-desc,'Running')]")
    private WebElement running;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@content-desc,'Stopped')]")
    private WebElement stopped;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@content-desc,'Waiting')]")
    private WebElement waiting;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@content-desc,'Idle')]")
    private WebElement idle;

    @AndroidFindBy(xpath = "//android.widget.Button[contains(@content-desc,'Maintenance')]")
    private WebElement maintenance;

    // ── Onboarding ────────────────────────────────────────────────────────────

    public boolean isOnboardingScreenDisplayed(String screenName) {
        // "Digitization" is the FIRST screen after a cold app install/launch — the splash can take
        // 20-40 s on a loaded device, far longer than the 5 s PageFactory proxy wait. Poll long for
        // it (explicit wait, no sleeps) so slow cold starts don't fail the login feature.
        if ("Digitization".equals(screenName)) {
            return elementUtils.waitForPresence(io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionStartsWith(\"Digitization Of Machine\")"), 45);
        }
        return switch (screenName) {
            case "World of Machines" -> isDisplayed(worldOfMachinesImage);
            case "Accelerating Growth" -> isDisplayed(acceleratingGrowthImage);
            case "Login to Your Account" -> isDisplayed(loginToYourAccountText);
            default -> false;
        };
    }

    public void clickOnNextButton() {
        waitForVisibility(nextButton);
        tap(nextButton);
    }

    public void clickOnFinishButton() {
        waitForVisibility(finishButton);
        tap(finishButton);
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    public boolean isLoginScreenVisible() {
        // Poll explicitly (up to 30 s) — the login form renders right after the onboarding Finish
        // tap or a slow cold start, and the 5 s PageFactory proxy window is too short on a loaded
        // device. Returns the moment the label appears.
        return elementUtils.waitForPresence(io.appium.java_client.AppiumBy.accessibilityId(
                "Login to your account"), 30);
    }

    /**
     * For a step that has just proved the login screen is up: empties a field only when it holds text (a fresh
     * install's are empty) and puts the app on the run's environment. clearLoginFields asked for the login screen a
     * second time (12 s) and waited for the email field to turn clickable (15.8 s) to clear two empty fields: 36 s on
     * the login screen before a key was typed (26 Nov, the user saw it wait there).
     */
    public void prepareLoginForm() {
        for (int field = 0; field < 2; field++) {
            WebElement f = elementUtils.firstOrNull(io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").instance(" + field + ")"));
            if (f == null) continue;
            String text = String.valueOf(f.getAttribute("text"));
            if (!text.isEmpty() && !"null".equals(text)) clearField(f);
        }
        switchToRunEnvironmentIfNeeded();
    }

    public void clearLoginFields() {
        if (isLoginScreenVisible()) {
            // Already on the login screen — clear any pre-filled credentials left by a
            // previous test run, then ensure we are on the run's environment.
            try {
                waitForClickability(emailField);
                clearField(emailField);
                clearField(passwordField);
            } catch (Exception ignored) { /* fields already empty — safe to continue */ }
            switchToRunEnvironmentIfNeeded();
            return;
        }

        // Not on login screen (e.g. on dashboard after a successful login).
        // Restart the app — the only reliable way to reset Flutter TextEditingController state.
        driver.terminateApp(testBase.BaseClass.APP_PACKAGE);
        driver.activateApp(testBase.BaseClass.APP_PACKAGE);

        // After restart the app may show onboarding (flag not persisted across process kill).
        if (isDisplayed(digitizationImage)) {
            clickOnNextButton();
            clickOnNextButton();
            clickOnFinishButton();
        }

        waitForVisibility(loginToYourAccountText, 30);
        waitForClickability(emailField);
        switchToRunEnvironmentIfNeeded();
    }

    public boolean isValidationErrorDisplayed(String message) {
        WebElement target = switch (message) {
            case "Email is required"    -> emailRequiredError;
            case "Password is required" -> passwordRequiredError;
            case "Enter valid email"    -> invalidEmailFormatError;
            default -> null;
        };
        if (target == null) return false;
        try {
            waitForVisibility(target);
            return isDisplayed(target);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isStillOnLoginScreen() {
        try {
            // Wait for the "Information Alert – Invalid username or password" popup.
            // Its presence confirms the server rejected the login attempt.
            waitForVisibility(informationAlertDialog, 20);
            tap(alertOkButton);
            // After dismissing, login screen must still be visible.
            waitForVisibility(loginToYourAccountText, 10);
            return isDisplayed(loginToYourAccountText);
        } catch (Exception e) {
            return false;
        }
    }

    /** The environment this run asked for (-AppEnv / -DappEnv, default Test): what the suite logs in to. */
    public void switchToRunEnvironmentIfNeeded() {
        switchToEnvironmentIfNeeded(utilities.RunSettings.appEnvironment());
    }

    /** Always Test, whatever the run asked for: the diagnostics probes are written against Test data. */
    public void switchToTestEnvIfNeeded() {
        switchToEnvironmentIfNeeded("Test");
    }

    /**
     * Each tap on the login footer moves the app to its next environment, and the footer's label names the one it is
     * on. Taps until the label shows the wanted environment. Ten taps without it is a failure, not a shrug: logging in
     * to whatever environment happens to be showing would turn every scenario after it into noise.
     */
    private void switchToEnvironmentIfNeeded(String wanted) {
        waitForVisibility(apmsAiFooter);
        java.util.Set<String> seen = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 10; i++) {
            String label = apmsAiFooter.getAttribute("content-desc");
            if (label.contains(wanted)) return;
            seen.add(label.replace('\n', ' '));
            apmsAiFooter.click();
            // Wait up to 800ms for the footer to show the wanted environment; if not, keep clicking
            if (elementUtils.waitUntil("login footer shows " + wanted, Duration.ofMillis(800), Duration.ofMillis(200),
                    d -> apmsAiFooter.getAttribute("content-desc").contains(wanted) ? Boolean.TRUE : null) != null) {
                return;
            }
        }
        throw new IllegalStateException("The login footer never showed the '" + wanted + "' environment in 10 taps. It showed: " + seen);
    }

    public void enterEmail(String email) {
        // clearAndType's clear() poll can time out on cold Flutter start because the
        // text field is in the accessibility tree but not yet interactable. Use
        // UIAutomator instance(0) (first EditText = email) with a direct click + sendKeys
        // fallback so it works on both cold and warm app starts.
        try {
            org.openqa.selenium.By emailUIA = io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").instance(0)");
            elementUtils.require(emailUIA.toString(), 15, d -> !d.findElements(emailUIA).isEmpty());
            org.openqa.selenium.WebElement f = driver.findElement(emailUIA);
            f.click();
            try { f.clear(); } catch (Exception ignored) { }
            f.sendKeys(email);
        } catch (Exception e) {
            clearAndType(emailField, email);
        }
    }

    public void enterPassword(String password) {
        // Same cold-start robustness for password field (second EditText on login screen).
        try {
            org.openqa.selenium.By pwdUIA = io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").instance(1)");
            elementUtils.require(pwdUIA.toString(), 15, d -> !d.findElements(pwdUIA).isEmpty());
            org.openqa.selenium.WebElement f = driver.findElement(pwdUIA);
            f.click();
            try { f.clear(); } catch (Exception ignored) { }
            f.sendKeys(password);
        } catch (Exception e) {
            clearAndType(passwordField, password);
        }
    }

    public void clickLogin() {
        hideKeyboard();
        waitForVisibility(loginButton);
        tap(loginButton);
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    public boolean isLoginSuccessful() {
        // PageFactory proxy has a 5s internal timeout per poll, so using it inside
        // a poll effectively limits each attempt to 5s, not the full timeout.
        // Use direct findElements (zero implicit wait) for a true 45s polling wait.
        // TWO signals: the "Active Machines" TILE loads backend data and can lag well behind
        // the dashboard itself, so ALSO accept the unit-selector header ("APMS-…"), which is
        // pure chrome and renders the moment the dashboard route appears.
        // A "Check Approval" popup over the Dashboard hides it: closed with its X, never waited on (user, 26 Nov).
        return elementUtils.waitUntil("dashboard", 45, Duration.ofMillis(500),
                d -> !utilities.CheckApprovalPopup.closeIfShown(driver)
                        && !d.findElements(io.appium.java_client.AppiumBy.androidUIAutomator(
                                "new UiSelector().descriptionContains(\"Active Machines\")")).isEmpty()
                        || !d.findElements(io.appium.java_client.AppiumBy.androidUIAutomator(
                                "new UiSelector().descriptionStartsWith(\"APMS\")")).isEmpty()
                        || !d.findElements(utilities.Locators.id("dashboardPage_navOverview")).isEmpty()) != null;
    }

    private int extractCount(WebElement element, boolean isLastLine) {
        waitForVisibility(element);
        String value = element.getAttribute("content-desc");
        if (value == null || value.trim().isEmpty() || value.trim().equalsIgnoreCase("null")) {
            return 0;
        }
        String[] lines = value.split("\\n");
        String targetLine = isLastLine ? lines[lines.length - 1].trim() : lines[0].trim();
        if (targetLine.matches("\\d+")) {
            return Integer.parseInt(targetLine);
        }
        return 0;
    }

    public int getAllMachineCount()  { return extractCount(allMachine, false); }
    public int getLogOffCount()      { return extractCount(logOff, false); }
    public int getRunningCount()     { return extractCount(running, true); }
    public int getStoppedCount()     { return extractCount(stopped, true); }
    public int getWaitingCount()     { return extractCount(waiting, true); }
    public int getIdleCount()        { return extractCount(idle, true); }
    public int getMaintenanceCount() { return extractCount(maintenance, true); }
}

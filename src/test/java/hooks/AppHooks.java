package hooks;

import utilities.Locators;

import io.appium.java_client.AppiumBy;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.appium.java_client.android.AndroidDriver;
import pageObject.configurations.login.LoginPage;
import testBase.BaseClass;
import utilities.ScreenSnapshot;
import utilities.SearchUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class AppHooks {

    private static final String APP_PACKAGE = testBase.BaseClass.APP_PACKAGE;
    /** The customer app user the runs log in as. */
    /** The login of the device under test; a second device signs in with its own (-DloginEmail=...). */
    public static final String LOGIN_EMAIL = System.getProperty("loginEmail", "anilkumar.m@apms.ai").trim();

    /** The pulled-down system notification shade — a genuine Android id. */
    private static final By SYSTEM_SHADE =
            AppiumBy.id("com.android.systemui:id/notification_stack_scroller");

    private static BaseClass base;
    private static AndroidDriver driver;

    /**
     * Whether the previous scenario ended red. Background steps use it to decide if the record
     * they remember still needs to be re-verified against the app: after a clean scenario the
     * run-scoped store is trustworthy, and re-searching for the record costs ~6 s every time.
     */
    private static volatile boolean lastScenarioFailed = false;

    public static boolean didLastScenarioFail() {
        return lastScenarioFailed;
    }

    /** Wall clock at the scenario's first hook — the teardown prints the elapsed total. */
    private static volatile long scenarioStartedAt = 0L;

    /** When the app last came up (session start or login): the app's own popups arrive in the seconds after it. */
    private static volatile long appCameUpAt = 0L;

    /** Milliseconds since the app last came up - a session start or a login. */
    public static long msSinceAppCameUp() {
        return appCameUpAt == 0L ? Long.MAX_VALUE : System.currentTimeMillis() - appCameUpAt;
    }

    /**
     * -DsuiteSession=true (the suites/*.xml runs: smoke, sanity, e2e). Each module of a suite is its own Cucumber
     * runtime - the modules' step texts clash, so one runtime cannot load them all - and each runtime runs this
     * BeforeAll and AfterAll. The user wants the suite to run as one chain (26 Nov: "like one scenario"): one app
     * session, one install, one login. So the session the first module opens is kept for the next module, which
     * starts from the Dashboard like a fresh run, and it is closed once, when the run ends.
     */
    private static final boolean SUITE_SESSION = Boolean.getBoolean("suiteSession");
    private static boolean suiteCloseRegistered;

    @BeforeAll
    public static void setUp() throws Exception {
        if (SUITE_SESSION && driver != null && sessionAnswers()) {
            System.out.println("[AppHooks] Suite: the next module runs on the same app session");
            utilities.ElementUtils.forgetImplicitWaitState();
            bringAppToDashboard();
            return;
        }
        base = new BaseClass();
        driver = base.initDriver();
        appCameUpAt = System.currentTimeMillis();
        utilities.ElementUtils.forgetImplicitWaitState();
        utilities.SessionHealth.reset();
        if (SUITE_SESSION && !suiteCloseRegistered) {
            suiteCloseRegistered = true;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { if (base != null) base.quitDriver(); } catch (Exception ignored) { /* the run is ending */ }
            }));
        }
    }

    private static boolean sessionAnswers() {
        try {
            return driver.getCurrentPackage() != null;
        } catch (Exception gone) {
            return false;
        }
    }

    /** The previous module left its own list or Insights screen: back to the Dashboard with the app's own back arrows
     *  (never the Back key), at most six; failing that the app is restarted, which keeps the login. */
    private static void bringAppToDashboard() {
        By drawerBack = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"drawer_backBtn\")");
        pageObject.configurations.users.UserCreatePage page = new pageObject.configurations.users.UserCreatePage(driver);
        for (int tap = 0; tap < 6; tap++) {
            if (!driver.findElements(Locators.DASHBOARD_NAV_OVERVIEW).isEmpty()) return;
            if (!driver.findElements(drawerBack).isEmpty()) {
                driver.findElements(drawerBack).get(0).click();
            } else if (!page.clickAppBarBackArrow()) {
                break;
            }
            utilities.ElementUtils.waitFor("the previous screen", Duration.ofSeconds(3), Duration.ofMillis(300),
                    () -> driver.findElements(Locators.DASHBOARD_NAV_OVERVIEW).isEmpty() ? null : Boolean.TRUE);
        }
        if (!driver.findElements(Locators.DASHBOARD_NAV_OVERVIEW).isEmpty()) return;
        System.out.println("[AppHooks] Suite: no way back to the Dashboard by the app's arrows - restarting the app");
        driver.terminateApp(APP_PACKAGE);
        driver.activateApp(APP_PACKAGE);
        utilities.ElementUtils.waitFor("the Dashboard after the restart", Duration.ofSeconds(40), Duration.ofMillis(500),
                () -> driver.findElements(Locators.DASHBOARD_NAV_OVERVIEW).isEmpty() ? null : Boolean.TRUE);
    }

    public static AndroidDriver getDriver() {
        return driver;
    }

    /**
     * Ends the Appium session and stops its UiAutomator2 server, leaving the app on screen as it is (the runner keeps
     * the app's state), so adb's own uiautomator can read the screen: it cannot while a session holds the device (its
     * dump comes back empty). Used by the Downtime Summary on a long day's list, whose tree goes stale within one
     * session (2026-11-20). {@link #reopenSession()} attaches a new session afterwards.
     */
    public static void releaseSession() {
        System.out.println("[AppHooks] Appium session released for adb reads (the app stays on its screen)");
        base.quitDriver();
        driver = null;
        utilities.ElementUtils.sessionReleased();
        String adb = testBase.LocalSetup.adbCommand();
        String udid = System.getProperty("udid", "emulator-5554");
        for (String pkg : java.util.List.of("io.appium.uiautomator2.server", "io.appium.uiautomator2.server.test")) {
            try {
                new ProcessBuilder(adb, "-s", udid, "shell", "am", "force-stop", pkg).redirectErrorStream(true).start().waitFor();
            } catch (Exception e) {
                throw new IllegalStateException("Could not stop " + pkg + " on " + udid + ": " + e.getMessage(), e);
            }
        }
    }

    /** A new Appium session on the app as it is, after {@link #releaseSession()}. */
    public static AndroidDriver reopenSession() {
        testBase.BaseClass.attachWithoutLaunch = true;
        try {
            driver = base.initDriver();
        } catch (Exception e) {
            throw new IllegalStateException("The Appium session could not be opened again after the adb reads: " + e.getMessage(), e);
        } finally {
            testBase.BaseClass.attachWithoutLaunch = false;
        }
        utilities.ElementUtils.forgetImplicitWaitState();
        utilities.SessionHealth.reset();
        System.out.println("[AppHooks] Appium session reopened on the app as it is");
        return driver;
    }

    // NOTE: an automatic per-feature session restart hook existed briefly and was REMOVED —
    // each restart is an extra opportunity for a fragile UiAutomator2 instrumentation start to
    // fail and cascade a whole feature. Session restarts happen ONLY on crash recovery
    // (see returnToListScreen/restartDriverSession).

    /**
     * Before each scenario: make sure the APP is what is on screen.
     *
     * On the emulator the notification shade sometimes ends up pulled down over the app (and the
     * app itself can slip to the background). Every tap then lands on the shade, and one stray
     * scenario turns into a whole feature of "profile button not found". Pushing the shade back
     * up here contains it to the scenario where it happened. The Back button stays banned.
     */
    // Step-level timing lives in reporting.StepTiming, a plugin: as @BeforeStep/@AfterStep hooks it put two
    // extra lines around every real step in the Allure report.

    @Before
    public void ensureAppIsInFront(Scenario scenario) {
        scenarioStartedAt = System.currentTimeMillis();
        System.out.println("[Timing] >>> " + scenario.getName());
        if (driver == null) return;
        try {
            // One question first: which app is in front. The app itself in front - nearly every scenario - means no
            // shade and no picker over it, so their lookups (about 1 s a scenario, 26 Nov) are skipped.
            boolean appInFront = APP_PACKAGE.equals(driver.getCurrentPackage());
            if (!appInFront && hasElement(SYSTEM_SHADE)) {
                System.out.println("[AppHooks] Notification shade is covering the app — closing it");
                org.openqa.selenium.Dimension screen = driver.manage().window().getSize();
                // Swipe it away, then CHECK. One swipe is not always enough, and returning while the
                // shade is still down hands the scenario a screen it cannot read — which is how a run
                // opened with "Digitization screen should be displayed" failing on a healthy app.
                for (int attempt = 1; attempt <= 3 && hasElement(SYSTEM_SHADE); attempt++) {
                    driver.executeScript("mobile: swipeGesture", java.util.Map.of(
                            "left", screen.getWidth() / 2 - 100, "top", 0,
                            "width", 200, "height", (int) (screen.getHeight() * 0.6),
                            "direction", "up", "percent", 0.9));
                    if (!hasElement(SYSTEM_SHADE)) break;
                    System.out.println("[AppHooks] shade still down after swipe " + attempt
                            + " — collapsing it through the status bar service");
                    try {
                        driver.executeScript("mobile: shell", java.util.Map.of(
                                "command", "cmd", "args", java.util.List.of("statusbar", "collapse")));
                    } catch (Exception noShell) { /* shell not permitted — the next swipe retries */ }
                }
            }
            if (!appInFront) {
                closeLeftoverPicker();
                if (!APP_PACKAGE.equals(driver.getCurrentPackage())) {
                    System.out.println("[AppHooks] Re-activating " + APP_PACKAGE);
                    driver.activateApp(APP_PACKAGE);
                }
            }
            // A re-login that failed after a session restart used to stay failed: every scenario
            // after it died on the profile button (run156 lost the whole Health run this way).
            // Only the Login feature itself is meant to start logged out.
            if (!scenario.getUri().toString().endsWith("01_Login.feature") && isLoggedOut()) {
                System.out.println("[AppHooks] Scenario starts logged out — logging in before its Background");
                performLogin();
                appCameUpAt = System.currentTimeMillis();
            }
        } catch (Exception ignored) { /* best-effort guard — never fail a scenario from here */ }
    }

    /** A scenario that checks the keyboard itself (number keypad, no keyboard on a read-only field) runs with the
     *  device's own keyboard; the rest of the run has none drawn (BaseClass hideKeyboard). After the run's own
     *  ensureAppIsInFront (order 10000). */
    @Before(value = "@devicekeyboard", order = 20000)
    public void useDeviceKeyboard() {
        if (driver != null) utilities.KeyboardUtils.useDeviceKeyboard(driver);
    }

    /** Back to no drawn keyboard; runs before the run's own cleanup (After hooks run highest order first). */
    @After(value = "@devicekeyboard", order = 20000)
    public void useNoKeyboardAgain() {
        if (driver != null) utilities.KeyboardUtils.useNoKeyboard(driver);
    }

    private static final String PHOTO_PICKER = "com.google.android.providers.media.module";

    /**
     * A failed file pick leaves the system picker on top of the app's task, and activateApp brings
     * that task back WITH the picker, so every later scenario failed at the profile menu (Health
     * sanity, 2026-11-02). The Back button stays banned: the file picker's process is stopped. The
     * photo picker runs in the media provider, a system service that must not be stopped, so it is
     * closed with its own buttons: "Navigate up" leaves a photo's preview, "Cancel" closes its grid
     * (run 18, 2026-11-13: the HMI clean-up spent 9 minutes on a dashboard the picker covered).
     */
    public static void closeLeftoverPicker() {
        if (driver == null) return;
        String front = driver.getCurrentPackage();
        if (front != null && front.endsWith(".documentsui")) {
            System.out.println("[AppHooks] File picker " + front + " left on top — force-stopping it");
            try {
                driver.executeScript("mobile: shell", java.util.Map.of(
                        "command", "am", "args", java.util.List.of("force-stop", front)));
            } catch (Exception noShell) {
                System.out.println("[AppHooks] Could not stop the file picker (adb_shell not allowed?): " + noShell.getMessage());
            }
            return;
        }
        for (int tap = 0; tap < 3 && PHOTO_PICKER.equals(driver.getCurrentPackage()); tap++) {
            List<WebElement> close = driver.findElements(pickerButton("Navigate up|Cancel"));
            if (close.isEmpty()) {
                System.out.println("[AppHooks] Photo picker left on top shows neither Navigate up nor Cancel");
                return;
            }
            String button = close.get(0).getAttribute("content-desc");
            System.out.println("[AppHooks] Photo picker left on top — tapping its " + button);
            close.get(0).click();
            utilities.ElementUtils.waitFor("the photo picker's " + button + " to go", Duration.ofSeconds(3), Duration.ofMillis(300),
                    () -> driver.findElements(pickerButton(button)).isEmpty() ? Boolean.TRUE : null);
        }
    }

    private static By pickerButton(String descriptionRegex) {
        return AppiumBy.androidUIAutomator("new UiSelector().packageName(\"" + PHOTO_PICKER + "\").descriptionMatches(\"" + descriptionRegex + "\")");
    }

    /** The login screen or the onboarding, in ONE lookup (it was two, before every scenario). */
    private static final By LOGGED_OUT_SCREEN = AppiumBy.androidUIAutomator(
            "new UiSelector().descriptionMatches(\"(?s)(Login to your account|.*Digitization.*)\")");

    private boolean isLoggedOut() {
        return hasElement(LOGGED_OUT_SCREEN);
    }

    private static boolean keepScreen;

    /**
     * A module's own teardown (order above 10000) already left the app on a screen its next scenario starts from, such
     * as the machine view for the Production Plan features: this scenario's cleanup leaves it there instead of walking
     * back to a list or the Dashboard. Holds for one scenario only.
     */
    public static void keepScreenForNextScenario() { keepScreen = true; }

    /**
     * After each scenario: back to a list, the Dashboard or the login screen, so the next scenario starts from a known
     * state. One page source settles the usual case (leftOnARestingScreen); anything left open goes through the full
     * cleanup, which closes overlays and taps a screen's own back arrow, never the Back key.
     */
    @After
    public void returnToListScreen(Scenario scenario) {
        lastScenarioFailed = scenario.isFailed();
        if (driver == null) return;
        if (utilities.SessionHealth.isWedged()) {
            // A command already proved the UiAutomator2 server is gone; cleaning up through it
            // would only pay the read timeout again on every call.
            System.out.println("[AppHooks] Session is wedged — restarting instead of cleaning up");
            restartDriverSession();
            return;
        }
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        } catch (Exception e) {
            // Session is completely dead — restart it so subsequent scenarios can run
            System.out.println("[AppHooks] Driver session dead before cleanup — restarting: " + e.getMessage());
            restartDriverSession();
            return;
        }
        try {
            if (keepScreen) {
                keepScreen = false;
                return;
            }
            hideKeyboardSilently();
            if (leftOnARestingScreen()) return;

            // If the search bar is open, close it via the X button (never Back — Back navigates
            // away from the list screen in Flutter apps).
            if (isInSearchMode()) {
                System.out.println("[AppHooks] Search bar open — closing via X button");
                new SearchUtils(driver).ensureSearchClosed();
            }

            // Fast path — zero back presses needed.
            // Give the screen a moment to settle first: closing a popup re-renders the list, and
            // during that gap an instant check sees neither list nor dashboard. Pressing back then
            // walks OUT of the module (the list screen has its own common_backButton), leaving the
            // next scenario on the Dashboard and forcing a full Background re-navigation.
            // A blocking dialog goes FIRST, before the "already on a known screen" shortcut.
            // An exit Confirmation Alert sits OVER the list, and the list's own toolbar is still in
            // the accessibility tree underneath it, so isOnListScreen() is true and teardown used to
            // return with the alert still up — every following scenario then failed on the profile
            // button with "Account Preferences drawer did not open".
            dismissDialog();
            closeBlockingOverlay();

            // A subscription popup that survives all of that is not closable from here. Inside a
            // Flutter dialog every node reports bounds that are wrong (project-dialog-bounds-are-
            // wrong), so the tap aimed at the close X lands below it on the "+" button and OPENS
            // the Select Machines sheet instead — which is why the cleanup log alternates
            // "popup closed" / "sheet dismissed" three times and converges on neither. Left up, it
            // takes every following scenario down with "Account Preferences drawer did not open".
            // A session restart costs ~30s once; a poisoned feature costs the whole run.
            if (hasElement(utilities.Locators.SUBSCRIPTION_POPUP_TITLE)) {
                System.out.println("[AppHooks] Subscription popup would not close — restarting the"
                        + " session so the next scenario starts clean");
                restartDriverSession();
                return;
            }

            if (isOnListScreen()) {
                closeSearchIfOpen();
                return;
            }
            if (isOnDashboard() || isOnLoginScreen()) return;
            // The 5 s covers a list re-rendering after its popup closed; a screen showing its own back arrow is not
            // that, and waiting the 5 s out cost every BDM scenario 5 s (sanity run of 2026-11-04).
            if (pollUntilOnKnownScreen(hasOwnBackArrow() ? 1 : 5)) return;

            // Dismiss any blocking confirmation dialog before navigating
            dismissDialog();

            // Navigate back — at most 4 attempts
            for (int i = 1; i <= 4; i++) {
                pressBack();
                pollUntilOnKnownScreen(3);
                dismissDialog();
                if (isOnListScreen() || isOnDashboard()) return;
            }

            // Four back presses and still on no screen this knows: falling out of the loop here
            // left the app wherever it had landed, and the next scenario's Background tapped the
            // profile button on it and failed with "Account Preferences drawer did not open" —
            // then so did every scenario after that. Cleanup that cannot restore a known screen
            // has not cleaned up; say so and restart rather than hand the mess to the next test.
            System.out.println("[AppHooks] Could not get back to a known screen after 4 back"
                    + " presses — restarting the session so the next scenario starts clean");
            restartDriverSession();

        } catch (Exception e) {
            // UiAutomator2 crashed mid-cleanup — restart session to unblock subsequent scenarios
            System.out.println("[AppHooks] Cleanup failed (UiAutomator2 crash) — restarting session: " + e.getMessage());
            restartDriverSession();
        } finally {
            if (driver != null) {
                try { driver.manage().timeouts().implicitlyWait(Duration.ZERO); } catch (Exception ignored) { /* session gone */ }
            }
            if (scenarioStartedAt > 0) {
                System.out.printf("[Timing] <<< %s  %.1fs%n",
                        scenario.getName(), (System.currentTimeMillis() - scenarioStartedAt) / 1000.0);
            }
        }
    }

    /** Prints where the run spent its waiting, then ends the Appium session. A JVM shutdown hook
     *  fires after Surefire has closed the log, so the report has to be written while the run is
     *  still going.
     *
     *  The session must be ended here: one left open outlives this JVM, and when its
     *  newCommandTimeout (300 s) expires Appium kills every UiAutomator2 server on the device,
     *  including the one the next run is using. With the Appium server kept between runs
     *  (-SkipAppiumRestart, the rerun command) every run after the first lost its server five
     *  minutes in, as "socket hang up" (sweep of 2026-10-31: 11 of 17 failures). */
    @AfterAll
    public static void tearDown() {
        utilities.WaitBudget.print();
        if (SUITE_SESSION) return;      // the next module of the suite runs on this session; closed when the run ends
        if (base != null) {
            try { base.quitDriver(); } catch (Exception e) { System.out.println("[AppHooks] Quit failed: " + e.getMessage()); }
        }
    }

    /**
     * Quits the dead Appium session and creates a fresh one.
     * The next scenario will start from the app launch screen (login screen).
     * Background steps that call clickOnProfileIcon will fail fast with a clear
     * TimeoutException rather than cascading UiAutomator2 "instrumentation not running" errors.
     */
    private void restartDriverSession() {
        lastScenarioFailed = true;      // the app is back at square one — re-verify the record
        System.out.println("[AppHooks] Restarting Appium session...");
        try { driver.quit(); } catch (Exception ignored) { /* best-effort quit */ }
        // quitDriver() nulls base.driver so the next initDriver() creates a truly fresh session
        base.quitDriver();
        try {
            driver = base.initDriver();
            appCameUpAt = System.currentTimeMillis();
            // New session = new server-side timeout state, so ElementUtils' cached value is stale.
            utilities.ElementUtils.forgetImplicitWaitState();
            utilities.SessionHealth.reset();   // the new server is alive — stop failing fast
            System.out.println("[AppHooks] Appium session restarted successfully.");
            // CRITICAL: a fresh session relaunches the app to the onboarding/login screen.
            // Without re-login, every subsequent scenario's Background (profile -> Configurations ->
            // Machines) fails with NoSuchElement, cascading the whole feature. Re-login here so the
            // next scenario starts logged in, exactly as after the initial Login scenarios.
            performLogin();
            appCameUpAt = System.currentTimeMillis();
        } catch (Exception e) {
            System.out.println("[AppHooks] Session restart failed: " + e.getMessage());
            driver = null;
        }
    }

    /**
     * Re-logs in when the app has dropped back to the login screen mid-run (a backend session
     * expiry, or the app restarting itself). Public so a page object can recover instead of
     * failing every remaining scenario on "profile button not found".
     */
    public static void reLoginIfNeeded() {
        AndroidDriver active = getDriver();
        if (active == null) return;
        new AppHooks().performLogin();
        appCameUpAt = System.currentTimeMillis();
    }

    /**
     * Logs in programmatically after a mid-feature session restart. Mirrors the Login feature flow
     * (onboarding -> Test env -> credentials), but is tolerant: onboarding may or may not appear, and
     * each step is guarded so a partial state never throws. Credentials match 01_Login.feature.
     */
    private void performLogin() {
        try {
            LoginPage login = new LoginPage(driver);
            // A cold app start can take a while — POLL for whichever state the app lands in
            // (onboarding carousel, login form, or already-logged-in Dashboard) instead of a
            // single instant check that gives up and cascades the whole next feature.
            String landed = waitForAppLandingState(40);
            System.out.println("[AppHooks] Re-login: app landed on '" + landed + "'");
            if ("authgate".equals(landed)) {
                // Session is still valid — only the re-auth gate stands in the way, so unlocking
                // it puts us straight back on Active machines. No credentials needed.
                if (new utilities.AuthGate(driver).clearIfShowing(60)) {
                    System.out.println("[AppHooks] Re-auth gate cleared after session restart.");
                    return;
                }
                System.out.println("[AppHooks] Re-auth gate could not be cleared.");
                return;
            }
            if ("dashboard".equals(landed)) return;                    // already logged in
            if ("onboarding".equals(landed)) {
                login.clickOnNextButton();
                login.clickOnNextButton();
                login.clickOnFinishButton();
            }
            if (!APP_PACKAGE.equals(driver.getCurrentPackage())) {
                System.out.println("[AppHooks] Re-login: " + driver.getCurrentPackage() + " is in front — re-activating the app");
                driver.activateApp(APP_PACKAGE);
            }
            if (!login.isLoginScreenVisible()) {
                System.out.println("[AppHooks] Re-login: login screen not visible after restart — skipping.");
                return;
            }
            login.switchToRunEnvironmentIfNeeded();
            login.enterEmail(LOGIN_EMAIL);
            login.enterPassword("1234");
            login.clickLogin();
            if (login.isLoginSuccessful()) {
                System.out.println("[AppHooks] Re-login successful after session restart.");
            } else {
                System.out.println("[AppHooks] Re-login completed but success not confirmed.");
            }
        } catch (Exception e) {
            System.out.println("[AppHooks] Re-login failed: " + e.getMessage());
            try {
                java.util.List<String> labels = new java.util.ArrayList<>();
                for (WebElement el : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                    if (labels.size() < 12) labels.add(el.getAttribute("content-desc").replace("\n", " / "));
                }
                System.out.println("[AppHooks] Re-login failed on " + driver.getCurrentPackage() + " showing " + labels);
            } catch (Exception unreadable) { /* the session itself is gone */ }
        }
    }

    /**
     * Polls (500 ms) until the freshly launched app shows ONE of its three possible landing
     * states; returns "onboarding", "login", "dashboard", or "unknown" on timeout.
     */
    private String waitForAppLandingState(int timeoutSecs) {
        String state = new utilities.ElementUtils(driver).waitUntil("app landing state", timeoutSecs,
                Duration.ofMillis(500), d -> {
            try {
                // Reopening the app without a manual logout lands on the re-auth gate,
                // not onboarding/login — detect it so performLogin can clear it.
                if (new utilities.AuthGate(driver).isShowing()) return "authgate";
                if (!d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"Digitization\")")).isEmpty()) return "onboarding";
                if (!d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"Login to Your Account\")")).isEmpty()
                    || !d.findElements(AppiumBy.androidUIAutomator(
                        "new UiSelector().descriptionContains(\"Login to your account\")")).isEmpty()) return "login";
                if (isOnDashboard() || isOnListScreen()) return "dashboard";
                return null;
            } catch (Exception notYet) {
                return null;
            }
        });
        return state == null ? "unknown" : state;
    }

    /** Waits for a settled resting screen; true if one appeared within the timeout. */
    private boolean pollUntilOnKnownScreen(int timeoutSecs) {
        // false on timeout — the caller decides whether to navigate
        return new utilities.ElementUtils(driver).waitUntilTrue("known screen", timeoutSecs, () -> {
            try { return isOnListScreen() || isOnDashboard(); } catch (Exception notYet) { return false; }
        });
    }

    // ── Teardown fast path: one page source ───────────────────────────────────────

    /** Labels and ids of what the full cleanup closes: dialogs, pickers, sheets, popups, the Filters sheet. */
    private static final Set<String> OVERLAY_LABELS = Set.of("Yes, Exit", "Yes, Change", "OK", "Dismiss",
            "Confirmation Alert", "Machine Subscription", "Unit Subscription");
    private static final Pattern OVERLAY_ID = Pattern.compile(
            ".*_(close|closeBtn|closeButton)|maintainFilterPage_applyBtn|maintenanceFilter_cancelBtn");

    /**
     * How most scenarios end, read from one page source instead of ~15 lookups (teardown took 2.3-6.2 s a scenario in
     * the sanity run of 2026-11-04): nothing left open, and a list, the Dashboard or the login screen showing. A screen
     * with its own back arrow (an Insights list, view or form) is left through it, one level at a time. False hands
     * teardown to the full cleanup below. Rules checked against every saved dump in target/ids on 2026-11-04.
     */
    private boolean leftOnARestingScreen() {
        // up to two levels for a stop popup and its alert, one for a sheet, the rest for back arrows
        for (int level = 0; level < 6; level++) {
            List<ScreenSnapshot.Node> screen = ScreenSnapshot.read(driver);
            // a Downtime stop popup left open by a failed step (2026-11-22: the full cleanup's back presses did not
            // close it, the session was restarted and the app relaunched - 122 s): its own X, then "Yes, Exit" when
            // the Confirmation Alert asks, so nothing typed or picked in it is saved
            ScreenSnapshot.Node exit = screen.stream().filter(n -> "eventAlert_confirmExitBtn".equals(n.id())).findFirst().orElse(null);
            ScreenSnapshot.Node popupX = screen.stream().filter(n -> "addAuthPopup_closeBtn".equals(n.id())).findFirst().orElse(null);
            if (exit != null || popupX != null) {
                ScreenSnapshot.Node tap = exit != null ? exit : popupX;
                new utilities.ActionHelper(driver).tapAtRealistic(tap.midX(), tap.midY());
                System.out.println("[AppHooks] Closed a Downtime stop popup left open (" + tap.id() + ")");
                new utilities.ElementUtils(driver).waitUntilTrue("the stop popup or its alert to change", 5, () -> {
                    List<ScreenSnapshot.Node> now = ScreenSnapshot.read(driver);
                    boolean alert = now.stream().anyMatch(n -> "eventAlert_confirmExitBtn".equals(n.id()));
                    boolean popup = now.stream().anyMatch(n -> "addAuthPopup_closeBtn".equals(n.id()));
                    return exit != null ? !alert : (alert || !popup);
                });
                continue;
            }
            // a bottom sheet left open (2026-11-22: a Downtime session sheet) covers the back arrow: a tap on its
            // scrim closes it first
            ScreenSnapshot.Node scrim = screen.stream().filter(n -> "Scrim".equals(n.desc()) && n.box().getHeight() > 200).findFirst().orElse(null);
            if (scrim != null) {
                new utilities.ActionHelper(driver).tapAtRealistic(scrim.midX(), Math.max(scrim.top() + 150, scrim.midY()));
                System.out.println("[AppHooks] Closed a sheet left open (tap on its scrim)");
                new utilities.ElementUtils(driver).waitUntilTrue("the sheet to close", 3,
                        () -> ScreenSnapshot.read(driver).stream().noneMatch(n -> "Scrim".equals(n.desc())));
                continue;
            }
            if (hasOverlay(screen)) return false;
            List<ScreenSnapshot.Node> app = screen.stream().filter(n -> APP_PACKAGE.equals(n.pkg())).toList();
            if (isRestingScreen(app)) return true;
            ScreenSnapshot.Node arrow = ownBackArrow(app);
            if (arrow == null) return false;
            By arrowBy = Locators.id(arrow.id());
            if (driver.findElements(arrowBy).isEmpty()) continue;   // its screen was already leaving: read again
            new utilities.ActionHelper(driver).tapAtRealistic(arrow.midX(), arrow.midY());
            System.out.println("[AppHooks] Left through " + arrow.id());
            new utilities.ElementUtils(driver).waitUntilTrue("left through " + arrow.id(), 3,
                    () -> driver.findElements(arrowBy).isEmpty() || hasElement(Locators.EXIT_CONFIRM));
        }
        return false;
    }

    private static boolean hasOverlay(List<ScreenSnapshot.Node> screen) {
        boolean textField = false;
        boolean listBar = false;
        for (ScreenSnapshot.Node n : screen) {
            if (OVERLAY_LABELS.contains(n.desc()) || n.desc().contains("Action Menus") || n.desc().startsWith("Select ")
                    || OVERLAY_ID.matcher(n.id()).matches()) return true;
            textField |= "android.widget.EditText".equals(n.cls());
            listBar |= Set.of("Search", "Filter", "Sort").contains(n.desc());
        }
        return textField && listBar;   // a list with its search bar open
    }

    /** A list with no text field (search closed), the Dashboard, or the login screen. */
    private static boolean isRestingScreen(List<ScreenSnapshot.Node> app) {
        boolean textField = app.stream().anyMatch(n -> "android.widget.EditText".equals(n.cls()));
        for (ScreenSnapshot.Node n : app) {
            if ("Login to your account".equals(n.desc())) return true;
            if (!textField && ("Search".equals(n.desc()) || "Add".equals(n.desc())
                    || "dashboardPage_navOverview".equals(n.id()) || "common_profileButton".equals(n.id()))) return true;
        }
        return false;
    }

    private static ScreenSnapshot.Node ownBackArrow(List<ScreenSnapshot.Node> app) {
        for (ScreenSnapshot.Node n : app) {
            if (!"common_backButton".equals(n.id()) && FORM_BACK_ID.matcher(n.id()).matches()) return n;
        }
        return null;
    }

    // ── Screen detection ──────────────────────────────────────────────────────────
    // All methods use findElements().isEmpty() with implicitlyWait = 0:
    //   • Returns in ~50 ms regardless of element presence
    //   • Never throws NoSuchElementException
    //   • Produces zero HTTP 404 responses in Appium logs

    /**
     * True when we are on any list screen.
     * Covers two modes:
     *  - Normal mode:  Search button is visible in the bottom bar.
     *  - Search mode:  Search button is replaced by the search input, but Filter
     *                  button remains visible in the bottom bar — still a list screen.
     */
    private boolean isOnListScreen() {
        // IDS FIRST — the config bottom toolbar is on every module's list screen (search mode too).
        int lowerBand = (int) (driver.manage().window().getSize().getHeight() * 0.7);
        for (By bar : List.of(utilities.Locators.BOTTOM_BAR_SEARCH, utilities.Locators.BOTTOM_BAR_ADD)) {
            for (WebElement e : driver.findElements(bar)) {
                if (e.getRect().getY() > lowerBand) {
                    System.out.println("[AppHooks] On list screen (config bottom bar visible)");
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * Leaves the list in its NORMAL state by closing the search bar.
     *
     * A scenario that fails mid-flow leaves the search open. This hook is happy with that ("on
     * list screen"), but the next scenario's Background is not: it does not recognise a searching
     * list, tries to tap the Dashboard profile icon that is not there, and fails — taking the
     * scenarios after it down too. Closing search here ends that chain. Uses the search bar's own
     * X; the Back button stays banned.
     */
    private void closeSearchIfOpen() {
        try {
            new SearchUtils(driver).ensureSearchClosed();
        } catch (Exception ignored) { /* best effort — never fail teardown from here */ }
    }

    /** True when the login screen "Login to your account" label is visible. */
    private boolean isOnLoginScreen() {
        boolean found = hasElement(AppiumBy.accessibilityId("Login to your account"));
        if (found) System.out.println("[AppHooks] On login screen — stopping");
        return found;
    }

    /** True when the dashboard is showing — detected by its own nav/profile ids. */
    private boolean isOnDashboard() {
        // IDS FIRST — they stay the primary locator wherever the app still publishes them.
        boolean found = hasElement(utilities.Locators.DASHBOARD_NAV_OVERVIEW)
                || hasElement(utilities.Locators.PROFILE_BUTTON);
        if (found) System.out.println("[AppHooks] On Dashboard — stopping");
        return found;
    }

    /**
     * True ONLY when the search bar on a list screen is open.
     * Detects by: EditText visible AND Sort/Filter button also visible.
     * Sort/Filter appear on every list screen even when the search input is open,
     * but NOT on the login form, popup forms, or the Dashboard — so this
     * check is safe across all screens and won't match login/creation forms.
     */
    private boolean isInSearchMode() {
        // Cheap discriminator FIRST. Sweeping the tree for EditText is one of the heaviest queries
        // UiAutomator2 serves, this hook runs after every scenario, and it crashed the
        // instrumentation from the login screen — where there is no list and no search bar at all.
        boolean onList = hasElement(Locators.BOTTOM_BAR_FILTER)
                      || hasElement(Locators.BOTTOM_BAR_SORT);
        if (!onList) return false;
        if (!hasElement(AppiumBy.className("android.widget.EditText"))) return false;
        System.out.println("[AppHooks] Search bar open on list screen — hiding keyboard");
        return true;
    }

    // ── Dialog handling ───────────────────────────────────────────────────────────

    /**
     * Closes whatever overlay a failed scenario left on screen — a bottom sheet, a dropdown
     * scrim, or a modal popup.
     *
     * This has to run BEFORE the "already on a known screen" shortcut. The list screen's own
     * toolbar stays in the accessibility tree UNDERNEATH an open sheet, so isOnListScreen() is
     * true and teardown used to return with the sheet still up. The next scenario's Background
     * then tapped the profile icon into that sheet and reported "Account Preferences drawer did
     * not open" — one red scenario turned into sixteen on the Scrap Subscription run of
     * 2026-10-07.
     *
     * Three layers, because this app stacks a sheet over a popup, and the topmost goes first: the
     * popup's close X is in the tree below an open sheet, and clicking it there does nothing.
     */
    private void closeBlockingOverlay() {
        for (int layer = 1; layer <= 3; layer++) {
            if (hasElement(PICKER_OK) && hasElement(PICKER_CANCEL)) {
                tapPainted(PICKER_CANCEL);
                System.out.println("[AppHooks] Calendar or clock left open — closed via its Cancel");
            } else if (hasElement(TIMER_PICKER_CLOSE)) {
                // The duration picker is not a sheet and has no scrim: nothing but its own X
                // closes it, so a scenario that died with it open hung every scenario after it.
                tapPainted(TIMER_PICKER_CLOSE);
                System.out.println("[AppHooks] Duration picker or Maintenance popup left open — closed via its X");
            } else if (hasElement(FILTERS_APPLY)) {
                tapPainted(FILTERS_CLEAR_ALL);
                tapPainted(FILTERS_APPLY);
                System.out.println("[AppHooks] Maintenance Filters left open — cleared and applied");
            } else if (isSheetOpen()) {
                org.openqa.selenium.Dimension size = driver.manage().window().getSize();
                new utilities.ActionHelper(driver)
                        .tapAt(size.getWidth() / 2, (int) (size.getHeight() * 0.16));
                System.out.println("[AppHooks] Bottom sheet left open — dismissed via the scrim");
            } else if (hasElement(utilities.Locators.ANY_POPUP_CLOSE)) {
                // A realistic press-hold-release, not click(): Flutter drops an instant click
                // without raising anything, so the cleanup reported success on a popup it had
                // left wide open.
                WebElement closeX = driver.findElements(utilities.Locators.ANY_POPUP_CLOSE).get(0);
                org.openqa.selenium.Point at = closeX.getLocation();
                org.openqa.selenium.Dimension box = closeX.getSize();
                new utilities.ActionHelper(driver).tapAtRealistic(
                        at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
                System.out.println("[AppHooks] Popup left open — closed via its X");
            } else if (hasElement(utilities.Locators.IDLESS_SUBSCRIPTION_POPUP_CLOSE)) {
                // The subscription popups carry no ids, so the id-based close above never sees
                // them. Left open, they make every following scenario fail on the profile button.
                WebElement closeX = driver.findElements(
                        utilities.Locators.IDLESS_SUBSCRIPTION_POPUP_CLOSE).get(0);
                org.openqa.selenium.Point at = closeX.getLocation();
                org.openqa.selenium.Dimension box = closeX.getSize();
                new utilities.ActionHelper(driver).tapAtRealistic(
                        at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
                System.out.println("[AppHooks] Subscription popup left open — closed via its unlabelled X");
            } else {
                return;
            }
            waitForOverlayToGo();
            dismissDialog();
            submitStuckPopup();
        }
    }

    /**
     * Last resort for a popup whose close X does nothing.
     *
     * The Scrap Subscription popup refuses its own X while it holds unsaved changes (proved on
     * 2026-10-07 — tapped twice, no alert, popup still there), so teardown cannot close it the
     * polite way and every following scenario dies in its Background. Submitting it does change
     * data, which is acceptable here and nowhere else: every scenario establishes the state it
     * needs for itself, and a stuck popup costs the whole rest of the feature.
     */
    private void submitStuckPopup() {
        if (!hasElement(utilities.Locators.ANY_POPUP_CLOSE)) {
            return;
        }
        List<WebElement> submit = driver.findElements(
                AppiumBy.androidUIAutomator("new UiSelector().description(\"Submit\")"));
        if (submit.isEmpty()) {
            return;
        }
        System.out.println("[AppHooks] Popup will not close — submitting it to free the screen");
        try {
            org.openqa.selenium.Point at = submit.get(0).getLocation();
            org.openqa.selenium.Dimension box = submit.get(0).getSize();
            new utilities.ActionHelper(driver).tapAtRealistic(
                    at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
            waitForOverlayToGo();
        } catch (Exception stale) {
            // the popup went on its own between the two reads — nothing left to do
        }
    }

    /**
     * Any screen's own back arrow except the list's common_backButton, which would leave the module. Insights >
     * Maintenance names its arrows *_backBtn (the BDM Request Form and its lists); they are listed by name, since a
     * general _backBtn would also match the drawer's drawer_backBtn. Maintenance run 1 (2026-11-03): a failure on the
     * BDM form left it open and the next nine scenarios could not start.
     */
    private static final String FORM_BACK_IDS =
            "[A-Za-z]+_backButton|newRequestForm_backBtn|(upcoming|completed|cancelled|rescheduled|periodic)Page_backBtn"
            + "|scheduleEdit_backBtn|scheduleTasks_backBtn|rescheduleDetailView_backBtn|cancelledView_backBtn|completedForm_backBtn"
            + "|machine2Page_backBtn|jsCp_backBtn|controlPlan_backBtn|jobTemplate_backBtn|completedJobSheet_backBtn|cancelledJob_backBtn"
            + "|inprogressJob_backBtn"
            + "|unitSettings_backBtn|mcSettings_backBtn|machineSubscription_backBtn|faultsPage_backBtn|emailReportSettings_backBtn"
            + "|cloudHealth_backBtn";
    private static final By ANY_FORM_BACK = utilities.Locators.idMatching(FORM_BACK_IDS);
    private static final Pattern FORM_BACK_ID = Pattern.compile(FORM_BACK_IDS);

    private boolean hasOwnBackArrow() {
        for (WebElement arrow : driver.findElements(ANY_FORM_BACK)) {
            try {
                if (!"common_backButton".equals(arrow.getAttribute("resource-id"))) return true;
            } catch (Exception stale) { /* re-rendered — try the next match */ }
        }
        return false;
    }

    private boolean tapFormBackArrow() {
        for (WebElement arrow : driver.findElements(ANY_FORM_BACK)) {
            try {
                if ("common_backButton".equals(arrow.getAttribute("resource-id"))) continue;
                org.openqa.selenium.Point at = arrow.getLocation();
                org.openqa.selenium.Dimension box = arrow.getSize();
                new utilities.ActionHelper(driver).tapAtRealistic(
                        at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
                System.out.println("[AppHooks] Form left open — leaving through its own back arrow");
                return true;
            } catch (Exception stale) { /* re-rendered — try the next match */ }
        }
        return false;
    }

    /** The duration picker's own close X; it is the only thing that dismisses that popup. The BDM form's Select
     *  Duration popup calls it durationSelector_closeButton (qa.52 runtime). */
    private static final By TIMER_PICKER_CLOSE = utilities.Locators.idMatching(
            "timerSelector_closeBtn|durationSelector_closeButton|formCancel_closeBtn|reschedulePop_closeBtn|maintenanceFilter_cancelBtn");

    /** Maintenance's Filters sheet has no close and ignores its scrim: Clear All, then Apply, leaves it as it opened. */
    private static final By FILTERS_CLEAR_ALL = utilities.Locators.id("maintainFilterPage_clearAllBtn");
    private static final By FILTERS_APPLY = utilities.Locators.id("maintainFilterPage_applyBtn");
    private static final By PICKER_OK = AppiumBy.accessibilityId("OK");
    private static final By PICKER_CANCEL = AppiumBy.accessibilityId("Cancel");

    /** Taps a control where it is painted, for the ones Flutter marks clickable=false. */
    private void tapPainted(By locator) {
        List<WebElement> hits = driver.findElements(locator);
        if (hits.isEmpty()) {
            return;
        }
        org.openqa.selenium.Point at = hits.get(0).getLocation();
        org.openqa.selenium.Dimension box = hits.get(0).getSize();
        new utilities.ActionHelper(driver).tapAtRealistic(
                at.getX() + box.getWidth() / 2, at.getY() + box.getHeight() / 2);
    }

    /** An overlay the app paints over the screen: a named sheet or its "Dismiss" scrim. */
    private boolean isSheetOpen() {
        return hasElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Action Menus\")"))
            || hasElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionStartsWith(\"Select \")"))
            || hasElement(Locators.SCRIM_DISMISS);
    }

    private void waitForOverlayToGo() {
        // On timeout another layer may be underneath; the caller's loop gets another go at it.
        new utilities.ElementUtils(driver).waitUntilTrue("overlay gone", 4, Duration.ofMillis(200), () -> {
            try {
                return !isSheetOpen()
                        && !hasElement(TIMER_PICKER_CLOSE)
                        && !hasElement(utilities.Locators.ANY_POPUP_CLOSE);
            } catch (Exception notYet) {
                return false;
            }
        });
    }

    /** Clicks the first visible blocking dialog button (Yes, Exit or Yes, Change), if any. */
    private void dismissDialog() {
        By exitBtn   = AppiumBy.androidUIAutomator("new UiSelector().description(\"Yes, Exit\")");
        By changeBtn = AppiumBy.androidUIAutomator("new UiSelector().description(\"Yes, Change\")");
        if (clickFirst(exitBtn)) {
            // Poll until button is gone (dialog dismissed) — no fixed sleep
            new utilities.ElementUtils(driver).waitUntilTrue("ABSENCE " + exitBtn, 3, Duration.ofMillis(200), () -> {
                try { return driver.findElements(exitBtn).isEmpty(); } catch (Exception notYet) { return false; }
            });
            return;
        }
        if (clickFirst(changeBtn)) {
            new utilities.ElementUtils(driver).waitUntilTrue("ABSENCE " + changeBtn, 3, Duration.ofMillis(200), () -> {
                try { return driver.findElements(changeBtn).isEmpty(); } catch (Exception notYet) { return false; }
            });
        }
    }

    // ── Core helpers ──────────────────────────────────────────────────────────────

    /**
     * Returns true when at least one element matches the locator.
     * With implicitlyWait = 0, findElements() returns immediately — no 404, no exception.
     */
    private boolean hasElement(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    /**
     * Finds and clicks the first matching element. Returns true if clicked.
     * Safe to call when the element may not be present.
     */
    private boolean clickFirst(By locator) {
        List<WebElement> matches = driver.findElements(locator);
        if (!matches.isEmpty()) {
            matches.get(0).click();
            return true;
        }
        return false;
    }

    private void hideKeyboardSilently() {
        // driver.hideKeyboard() IS a Back press on Android — it was walking this teardown out of
        // the module — and with no keyboard up it still spends seconds polling before giving up.
        // Ask first, then dismiss through the IME, never through Back.
        try {
            utilities.KeyboardUtils keyboard = new utilities.KeyboardUtils(driver);
            if (keyboard.isKeyboardVisible()) keyboard.dismissKeyboardWithoutBack();
        } catch (Exception ignored) { /* best effort — never fail teardown from here */ }
    }

    /**
     * Navigates one step back using the APP'S OWN UI — the Android system back button is
     * banned framework-wide (it pops Flutter routes unpredictably). Order of attempts:
     *  1. Swipe away any toast/banner — it overlays the AppBar and swallows the arrow tap
     *  2. AppBar back arrow  — unlabelled clickable Button anchored TOP-LEFT (full screens),
     *     tapped with a REALISTIC press→hold→release (instant taps get dropped by heavy forms)
     *  3. Popup X close      — unlabelled clickable Button anchored TOP-RIGHT (popups)
     *  4. Scrim tap          — ONLY when a bottom-sheet overlay is confirmed present (a blind
     *     top-center tap on the Dashboard would open the unit-selector dropdown)
     */
    private void pressBack() {
        try {
            // Fast, deterministic path: the app exposes ids for the popup close, the drawer back
            // and the AppBar back. Clicking one of those by id skips the toast-swipe + geometry
            // scan below entirely, which is what made teardown the slowest part of a scenario.
            //
            // Order matters, and common_backButton is deliberately last and conditional: it also
            // exists ON the module list screen, so pressing it there exits the module to Account
            // Preferences/Dashboard and forces the next scenario into a full re-navigation.
            java.util.List<By> backTargets = new java.util.ArrayList<>();
            backTargets.add(utilities.Locators.POPUP_CLOSE);
            backTargets.add(utilities.Locators.DRAWER_BACK);

            for (By backTarget : backTargets) {
                java.util.List<WebElement> hits = driver.findElements(backTarget);
                if (hits.isEmpty()) continue;
                try {
                    hits.get(0).click();
                    return;
                } catch (Exception ignored) { /* fall through to the geometry path */ }
            }

            // A full-screen form's own arrow (addHealth_backButton, …) is a non-clickable View with
            // no Button inside, so neither the id list nor the geometry scan below ever found it:
            // four "back presses" did nothing on Add New Health and teardown restarted the session.
            if (tapFormBackArrow()) return;

            if (!isOnListScreen()) {
                java.util.List<WebElement> hits = driver.findElements(utilities.Locators.BACK_BUTTON);
                if (!hits.isEmpty()) {
                    try {
                        hits.get(0).click();
                        return;
                    } catch (Exception ignored) { /* fall through to the geometry path */ }
                }
            }

            utilities.ActionHelper actions = new utilities.ActionHelper(driver);
            org.openqa.selenium.Dimension size = driver.manage().window().getSize();
            // 1. Clear any toast/banner painted over the AppBar (swipe ends mid-screen so the
            //    release never lands on the arrow). Harmless no-op when nothing is there.
            // BELOW the status bar. At 7.5% of the height this ran at y=120 on a 1600px screen,
            // inside the 145px status bar, so the drag pulled the NOTIFICATION SHADE down —
            // on the failure-recovery path, which is exactly when a run can least afford it.
            int bandY = utilities.DeviceMetrics.bannerBandY(driver);
            try {
                actions.dragFromTo((int) (size.getWidth() * 0.92), bandY, (int) (size.getWidth() * 0.45), bandY);
            } catch (Exception ignored) { /* nothing to dismiss */ }

            WebElement arrow = null;
            WebElement closeX = null;
            for (WebElement b : driver.findElements(By.xpath(
                    "//android.widget.Button[@clickable='true' and not(@content-desc)]"))) {
                try {
                    org.openqa.selenium.Point p = b.getLocation();
                    if (p.getY() >= 300) continue;                       // not in the top band
                    if (p.getX() < 200 && arrow == null) arrow = b;      // AppBar back arrow
                    else if (p.getX() > size.getWidth() - 200 && closeX == null) closeX = b; // popup X
                } catch (Exception ignored) { /* stale — try next */ }
            }
            WebElement target = (arrow != null) ? arrow : closeX;
            if (target != null) {
                org.openqa.selenium.Point p = target.getLocation();
                org.openqa.selenium.Dimension d = target.getSize();
                actions.tapAtRealistic(p.getX() + d.getWidth() / 2, p.getY() + d.getHeight() / 2);
                return;
            }
            // 4. No arrow/X — scrim-tap ONLY if an overlay is confirmed open.
            // A DROPDOWN counts too: it is neither an "Action Menus" nor a "Select …" sheet, so a
            // scenario that left one open used to survive cleanup untouched, and the next
            // scenario's Background tapped the profile icon into that overlay — reported as
            // "Account Preferences drawer did not open", which blamed navigation for it.
            boolean sheetOpen = !driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionContains(\"Action Menus\")")).isEmpty()
                || !driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().descriptionStartsWith(\"Select \")")).isEmpty()
                || !driver.findElements(Locators.SCRIM_DISMISS).isEmpty();
            if (sheetOpen) {
                actions.tapAt(size.getWidth() / 2, (int) (size.getHeight() * 0.16)   /* below notification-banner + unit-selector band */);
            }
        } catch (Exception ignored) { /* driver dead — the @After crash path handles recovery */ }
    }

}

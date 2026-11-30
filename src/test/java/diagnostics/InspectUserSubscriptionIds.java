package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserMachineSubscriptionPage;
import pageObject.configurations.users.UserUnitSubscriptionPage;
import testBase.BaseClass;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diagnostic (not a test) — dumps the screens a user's subscriptions go through, so the
 * resource-ids on them can be read and migrated into the page objects.
 *
 * {@link InspectModuleIds} stops at the list, Add, View and Edit screens. The Users module reaches
 * four more: the Action Menus sheet behind a long press, the Machine Subscription popup, the shared
 * "Select Machines" sheet its "+" opens, and the Unit Subscription popup. Those are exactly where
 * the module still uses XPath, while the Machine module reaches the same Action Menus sheet by
 * {@code confBottomSheet_*} ids — so the ids probably exist here too and are simply unused.
 *
 * Navigation goes through the page objects' own methods, which are already proven against the app,
 * rather than a second copy that could fail differently.
 *
 *   mvn -o test -Dtest=InspectUserSubscriptionIds -Dudid=emulator-5554
 *
 * Output: target/ids/usersubs-&lt;screen&gt;.xml
 */
public class InspectUserSubscriptionIds {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    private final Map<String, String> dumped = new LinkedHashMap<>();
    private final List<String> missed = new ArrayList<>();

    @Test
    public void dumpSubscriptionScreens() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            login(driver);

            UserUnitSubscriptionPage unit = new UserUnitSubscriptionPage(driver);
            unit.clickOnProfileIcon();
            unit.clickOnSectionHeader("Configurations");
            unit.clickOnFeature("Users");
            System.out.println("[Inspect] On the Users list: " + unit.getListPageTitle());
            dump(driver, "01-list", "bottomBarConf_Add");

            String record = firstRecordName(driver);
            System.out.println("[Inspect] Long-pressing record: " + record);
            unit.longPressRecord(record);
            System.out.println("[Inspect] Action Menus open: " + unit.isActionMenusBottomSheetDisplayed());
            dump(driver, "02-action-menus", "Action Menus");

            UserMachineSubscriptionPage machines = new UserMachineSubscriptionPage(driver);
            machines.clickMachineSubscriptionOption();
            dump(driver, "03-machine-subscription-popup", "Machine Subscription");

            machines.clickMachineAddButton();
            dump(driver, "04-select-machines-sheet", "Select Machines");

            report();
        } finally {
            base.quitDriver();
        }
    }

    /** The first row's record code, which is how a Users row is identified — it carries no id. */
    private String firstRecordName(AndroidDriver driver) {
        return driver.findElement(io.appium.java_client.AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionStartsWith(\"#USA\")"))
                .getAttribute("content-desc").split("\n")[0].trim();
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[Inspect] Login screen not visible — assuming already logged in.");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[Inspect] Login successful: " + login.isLoginSuccessful());
    }

    /**
     * Writes the screen, and proves it is the screen asked for by looking for something only that
     * screen shows.
     *
     * Comparing page sources is not enough on its own: the status bar clock and the notification
     * icons change between dumps, so two dumps of the SAME screen taken a minute apart differ, and
     * a screen that never opened passes the comparison. That is how the "Select Machines" sheet was
     * first reported as captured when the dump was really the list again.
     */
    private void dump(AndroidDriver driver, String screen, String marker) throws IOException {
        String source = driver.getPageSource();
        Path file = OUT_DIR.resolve("usersubs-" + screen + ".xml");
        Files.writeString(file, source);
        dumped.put(screen, Integer.toHexString(source.hashCode()));

        if (!source.contains(marker)) {
            missed.add(screen + " (nothing on it reads \"" + marker + "\")");
            System.out.println("[Inspect] " + screen + " NOT CAPTURED — no \"" + marker + "\" on screen");
        } else {
            System.out.println("[Inspect] Wrote " + file.getFileName());
        }
    }

    private void report() {
        System.out.println("[Inspect] " + dumped.size() + " subscription screens dumped");
        if (!missed.isEmpty()) {
            throw new AssertionError("These screens were never opened, so their dump repeats an "
                    + "earlier screen and must not be read as that screen's ids: " + missed);
        }
    }
}

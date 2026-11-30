package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operators.OperatorCreatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.ActionHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What the Machine Subscription popup says when it is submitted EMPTY.
 *
 * At least one machine is mandatory (confirmed by the product owner), so the popup refuses an
 * empty submit. The suite currently expects the opposite — "Machine Subscription should be saved
 * successfully" — in BOTH the Operator and the User module, and the User copy is tagged
 * @emptysubmitblocked, i.e. the rule was recorded as an app LIMIT and the scenario skipped rather
 * than asserted.
 *
 * To turn that into a real check the exact wording is needed, and a refusal wording must never be
 * guessed: it comes from the app/API and is painted for a few seconds. This diffs the screen
 * across the Submit and prints whatever is new.
 *
 *   mvn -o test -Dtest=ProbeEmptyMachineSubSubmit -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeEmptyMachineSubSubmit {

    private static final Path OUT_DIR = Paths.get("target", "ids");

    @Test
    public void whatDoesAnEmptySubmitSay() throws Exception {
        BaseClass base = new BaseClass();
        AndroidDriver driver = base.initDriver();
        try {
            Files.createDirectories(OUT_DIR);
            new utilities.AuthGate(driver).clearIfShowing(60);
            login(driver);

            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Operators");

            OperatorCreatePage page = new OperatorCreatePage(driver);

            // Open the Action Menus for the first row on the list, then Machine Subscription.
            List<WebElement> rows = driver.findElements(AppiumBy.androidUIAutomator(
                    "new UiSelector().resourceIdMatches(\"operatorCard_item_.*\")"));
            if (rows.isEmpty()) {
                System.out.println("[ES] no Operator rows on the list — nothing to probe");
                return;
            }
            String rowDesc = String.valueOf(rows.get(0).getAttribute("content-desc"));
            String name = rowDesc.split("\n").length > 1 ? rowDesc.split("\n")[1].trim() : "";
            System.out.println("[ES] long-pressing row: " + rowDesc.replace('\n', '/'));
            page.longPressRecord(name);

            tapByDescription(driver, "Machine Subscription");
            System.out.println("[ES] popup open: " + page.isMachineSubscriptionPopupDisplayed());
            System.out.println("[ES] has machines: " + page.hasMachinesInSubscription());

            if (page.hasMachinesInSubscription()) {
                page.deleteAllMachinesFromSubscription();
                System.out.println("[ES] after deleteAll, has machines: "
                        + page.hasMachinesInSubscription());
            }

            Set<String> before = new LinkedHashSet<>(page.messagesOnScreenForProbe());
            System.out.println("[ES] BEFORE submit: " + String.join(" | ", before));

            Files.writeString(OUT_DIR.resolve("operators-machinesub-empty-before.xml"),
                    driver.getPageSource());

            try {
                page.clickMachineSubscriptionSubmit();
            } catch (Exception refused) {
                System.out.println("[ES] submit threw: " + refused.getClass().getSimpleName()
                        + " — " + String.valueOf(refused.getMessage()).replace('\n', ' '));
            }

            // Watch for a few seconds: the refusal is painted and then cleared.
            Set<String> appeared = new LinkedHashSet<>();
            long deadline = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < deadline) {
                for (String m : page.messagesOnScreenForProbe()) {
                    if (!before.contains(m)) appeared.add(m);
                }
            }
            System.out.println("[ES] NEW after submit: "
                    + (appeared.isEmpty() ? "<nothing new appeared>" : String.join(" | ", appeared)));
            System.out.println("[ES] popup still open: " + page.isMachineSubscriptionPopupDisplayed());

            Files.writeString(OUT_DIR.resolve("operators-machinesub-empty-after.xml"),
                    driver.getPageSource());
            System.out.println("[ES] wrote both page sources to target/ids");
        } finally {
            base.quitDriver();
        }
    }

    private void tapByDescription(AndroidDriver driver, String desc) {
        List<WebElement> found = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + desc + "\")"));
        if (found.isEmpty()) {
            throw new IllegalStateException("No \"" + desc + "\" on screen.");
        }
        new ActionHelper(driver).tapElementRealistic(found.get(0));
        System.out.println("[ES] tapped " + desc);
    }

    private void login(AndroidDriver driver) {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) {
            System.out.println("[ES] already logged in");
            return;
        }
        login.switchToTestEnvIfNeeded();
        login.enterEmail("anilkumar.m@apms.ai");
        login.enterPassword("1234");
        login.clickLogin();
        System.out.println("[ES] login: " + login.isLoginSuccessful());
    }
}

package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.machinegroups.MachineGroupUpdatePage;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.DataGenerator;
import utilities.SearchUtils;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Build 1.0.25: which banner does Machine Groups show after Submit (create) and Save (rename)? The sanity run of
 * 26 Nov did not see "Record updated successfully" after a rename that did save. Creates one test group named like
 * the suite's own (MchGrp_<digits>, one machine), renames it to another such name, and prints every content-desc seen
 * for 6 s after each tap.
 *
 *   mvn surefire:test -Dtest=ProbeMachineGroupBanner125 -Dudid=<serial> -DloginEmail=<account>
 */
public class ProbeMachineGroupBanner125 {

    private static final Pattern DESC = Pattern.compile("content-desc=\"([^\"]+)\"");

    /** Opens the page's protected tile picker to this probe. */
    static final class Page extends MachineGroupUpdatePage {
        Page(AndroidDriver driver) { super(driver); }
        void pick(int count) { System.out.println("[MGB] picked " + tickFirstTiles(count)); }
    }

    private AndroidDriver driver;

    @Test
    public void probeBanners() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            login();
            UserCreatePage nav = new UserCreatePage(driver);
            nav.clickOnProfileIcon();
            nav.clickOnSectionHeader("Configurations");
            nav.clickOnFeature("Machine Groups");

            Page page = new Page(driver);
            String name = DataGenerator.randomMachineGroupName();
            page.clickAddButton();
            page.typeName(name);
            page.clickAddMachines();
            page.pick(1);
            page.submitSheet();
            Set<String> before = descs();
            page.clickSubmitButton();
            watch("after Submit (create '" + name + "')", before);

            SearchUtils search = new SearchUtils(driver);
            search.openSearch();
            search.tapSearchInput();
            search.typeSearchText(name);
            page.swipeRecordRightToLeft(name);
            page.clickEditOnSwipedRow();
            String renamed = DataGenerator.randomMachineGroupName();
            page.typeName(renamed);
            before = descs();
            page.clickSubmitButton();
            watch("after Save (rename to '" + renamed + "')", before);
            search.ensureSearchClosed();
        } finally {
            base.quitDriver();
        }
    }

    /** Prints each content-desc that was not on screen before the tap, for 6 s. */
    private void watch(String what, Set<String> before) {
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < end) {
            for (String d : descs()) {
                if (!before.contains(d) && seen.add(d)) {
                    System.out.println("[MGB] " + what + " +" + (6000 - (end - System.currentTimeMillis())) + " ms: '"
                            + d.replace("\n", " / ") + "'");
                }
            }
        }
        if (seen.isEmpty()) System.out.println("[MGB] " + what + ": nothing new on screen");
    }

    private Set<String> descs() {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = DESC.matcher(driver.getPageSource());
        while (m.find()) out.add(m.group(1).replace("&#10;", "\n").replace("&amp;", "&"));
        return out;
    }

    private void login() {
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (!login.isLoginScreenVisible()) return;
        login.prepareLoginForm();
        login.enterEmail(hooks.AppHooks.LOGIN_EMAIL);
        login.enterPassword(System.getProperty("loginPassword", "1234"));
        login.clickLogin();
        System.out.println("[MGB] login: " + login.isLoginSuccessful());
    }
}

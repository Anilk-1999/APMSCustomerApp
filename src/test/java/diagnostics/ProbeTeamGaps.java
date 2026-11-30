package diagnostics;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.operatorteams.OperatorTeamPage;
import pageObject.configurations.operatorteams.OperatorTeamPage.Field;
import pageObject.configurations.operatorteams.OperatorTeamPage.TeamRow;
import pageObject.configurations.users.UserCreatePage;
import testBase.BaseClass;
import utilities.Locators;
import utilities.SearchUtils;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *   mvn test -Dtest=ProbeTeamGaps -Dudid=emulator-5554 -DdevicePin=1234 [-Dsections=a,b,...]
 *
 * Settles the open Operator Team behaviours. Edits only teams the tests created (OpTeam_*).
 */
public class ProbeTeamGaps {

    private static final String SECTIONS = System.getProperty("sections", "all");

    private AndroidDriver driver;
    private OperatorTeamPage page;
    private BaseClass base;

    @Test
    public void probeTeamGaps() throws Exception {
        base = new BaseClass();
        driver = base.initDriver();
        try {
            start();
            if (wants("savecodes")) saveCodes();
            if (wants("editcodes")) editCodes();
            if (wants("scroll")) scrollList();
            if (wants("roles")) rolesAndLevelsDiag();
            if (wants("listend")) listEnd();
            if (wants("searchcode")) searchByCode();
            if (wants("codechars")) codeCharacters();
            if (wants("dupname")) duplicateName();
            if (wants("codecase")) codeCase();
            if (wants("editcode")) editCode();
            if (wants("editmember")) editMember();
            if (wants("menusize")) menuSize();
            if (wants("back")) backArrow();
            if (wants("levels")) rolesAndLevels();
        } finally {
            base.quitDriver();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SECTIONS
    // ═══════════════════════════════════════════════════════════

    private void listEnd() {
        System.out.println("[TG] ===== LIST END =====");
        System.out.println("[TG] header: " + page.headerText().replace("\n", " / "));
        for (int i = 0; i < 12 && driver.findElements(AppiumBy.accessibilityId("End Of List")).isEmpty(); i++) drag(0.80, 0.35);
        System.out.println("[TG] 'End Of List' reached: " + !driver.findElements(AppiumBy.accessibilityId("End Of List")).isEmpty()
                + "; rows rendered now: " + page.renderedRows().size());
        for (int i = 0; i < 12; i++) drag(0.35, 0.80);
    }

    private void searchByCode() {
        System.out.println("[TG] ===== SEARCH BY CODE =====");
        TeamRow withCode = page.waitForRows(r -> r.stream().anyMatch(t -> t.code().length() >= 2), 10)
                .stream().filter(t -> t.code().length() >= 2).findFirst().orElseThrow();
        new SearchUtils(driver).searchRecord(withCode.code());
        List<TeamRow> rows = page.waitForRows(r -> true, 6);
        System.out.println("[TG] searched code '" + withCode.code() + "' (team '" + withCode.name() + "') -> " + rows);
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void codeCharacters() {
        System.out.println("[TG] ===== CODE CHARACTERS =====");
        page.clickAddButton();
        for (String code : new String[]{"ab", "a b", "@#", "  ", " AB ", "AB-12_x"}) {
            String kept = page.type(Field.CODE, code);
            System.out.println("[TG] typed '" + code + "' -> field '" + kept + "' hint='" + page.hint(Field.CODE) + "'");
        }
        closeAdd();
    }

    private void duplicateName() {
        System.out.println("[TG] ===== DUPLICATE NAME =====");
        String existing = page.waitForRows(r -> !r.isEmpty(), 10).get(0).name();
        int before = page.headerCount();
        page.clickAddButton();
        page.type(Field.NAME, existing);
        page.clickAddMember();
        page.pickMenuOption("memberOperatorField", 0, 0);
        page.pickMenuOption("memberLevelField", 0, 0);
        page.clickSubmitButton();
        watch("after Submit with the existing name '" + existing + "'", 6);
        System.out.println("[TG] popup open: " + page.isAnyPopupOpen() + "; name hint='" + (page.isAnyPopupOpen() ? page.hint(Field.NAME) : "-") + "'");
        if (page.isAnyPopupOpen()) closeAdd();
        System.out.println("[TG] count " + before + " -> " + page.waitForHeaderCount(n -> n >= 0, 10));
    }

    private void codeCase() {
        System.out.println("[TG] ===== CODE CASE =====");
        TeamRow withCode = page.waitForRows(r -> r.stream().anyMatch(t -> t.code().matches(".*[A-Z].*")), 10)
                .stream().filter(t -> t.code().matches(".*[A-Z].*")).findFirst().orElseThrow();
        String lower = withCode.code().toLowerCase();
        int before = page.headerCount();
        page.clickAddButton();
        page.type(Field.CODE, lower);
        page.type(Field.NAME, "ProbeCase" + (System.currentTimeMillis() % 10000));
        page.clickAddMember();
        page.pickMenuOption("memberOperatorField", 0, 0);
        page.pickMenuOption("memberLevelField", 0, 0);
        page.clickSubmitButton();
        watch("after Submit with '" + lower + "' while '" + withCode.code() + "' exists", 6);
        System.out.println("[TG] popup open: " + page.isAnyPopupOpen() + "; code hint='" + (page.isAnyPopupOpen() ? page.hint(Field.CODE) : "-") + "'");
        if (page.isAnyPopupOpen()) closeAdd();
        System.out.println("[TG] count " + before + " -> " + page.waitForHeaderCount(n -> n >= 0, 10));
    }

    private void editCode() {
        System.out.println("[TG] ===== EDIT CODE =====");
        List<TeamRow> rows = testTeams();
        TeamRow mine = rows.stream().filter(t -> t.code().startsWith("TC")).findFirst().orElse(null);
        if (mine == null) {
            System.out.println("[TG] no test team with a TC code is listed");
            return;
        }
        TeamRow other = page.waitForRows(r -> true, 3).stream().filter(t -> !t.id().equals(mine.id()) && t.code().length() >= 2).findFirst().orElse(null);
        new SearchUtils(driver).ensureSearchClosed();
        List<TeamRow> all = page.waitForRows(r -> !r.isEmpty(), 10);
        String otherCode = all.stream().filter(t -> !t.id().equals(mine.id()) && t.code().length() >= 2).findFirst().orElseThrow().code();
        openEdit(mine.name());
        for (String code : new String[]{"X", "Y".repeat(51)}) {
            page.type(Field.CODE, code);
            System.out.println("[TG] Edit: typed " + code.length() + " chars -> hint='" + page.hint(Field.CODE) + "'");
        }
        page.type(Field.CODE, otherCode);
        page.clickSubmitButton();
        watch("Edit: Save with another team's code '" + otherCode + "'", 6);
        System.out.println("[TG] popup open: " + page.isAnyPopupOpen() + "; code hint='" + (page.isAnyPopupOpen() ? page.hint(Field.CODE) : "-") + "'");
        if (page.isAnyPopupOpen()) {
            page.clear(Field.CODE);
            page.clickSubmitButton();
            watch("Edit: Save with the code cleared", 6);
            System.out.println("[TG] popup open after clearing code + Save: " + page.isAnyPopupOpen());
            if (page.isAnyPopupOpen()) closeEdit();
        }
        new SearchUtils(driver).ensureSearchClosed();
        new SearchUtils(driver).searchRecord(mine.name());
        System.out.println("[TG] row now: " + page.waitForRows(r -> !r.isEmpty(), 8));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void editMember() {
        System.out.println("[TG] ===== EDIT MEMBER =====");
        List<TeamRow> rows = testTeams();
        if (rows.isEmpty()) {
            System.out.println("[TG] no OpTeam_ test team listed");
            return;
        }
        TeamRow mine = rows.get(0);
        openEdit(mine.name());
        System.out.println("[TG] members before: " + page.members());
        String levelBefore = page.member(0).level();
        String newLevel = page.pickMenuOptionNotIn("memberLevelField", 0, List.of(levelBefore));
        System.out.println("[TG] level " + levelBefore + " -> " + newLevel + "; header now " + page.member(0));
        String opBefore = page.member(0).operator();
        java.util.List<String> taken = new java.util.ArrayList<>();
        for (OperatorTeamPage.Member m : page.members()) if (m.operator() != null) taken.add(m.operator());
        String newOp = page.pickMenuOptionNotIn("memberOperatorField", 0, taken);
        System.out.println("[TG] operator " + opBefore + " -> " + newOp + "; header now " + page.member(0));
        page.clickSubmitButton();
        watch("after Save with a changed member", 5);
        System.out.println("[TG] edit popup still open: " + page.isEditPopupOpenNow());
        new SearchUtils(driver).ensureSearchClosed();
        new SearchUtils(driver).searchRecord(mine.name());
        page.clickRecordByName(mine.name());
        page.isViewPopupDisplayed();
        System.out.println("[TG] View members: " + page.members());
        page.expandMember(0);
        System.out.println("[TG] View member 0 fields: operator='" + page.memberFieldValue("memberOperatorField", 0)
                + "' level='" + page.memberFieldValue("memberLevelField", 0) + "'");
        page.clickCloseButton();
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void menuSize() {
        System.out.println("[TG] ===== MENU SIZE =====");
        page.clickAddButton();
        page.clickAddMember();
        List<String> first = page.openMemberMenu("memberOperatorField", 0);
        Set<String> all = new LinkedHashSet<>(first);
        for (int i = 0; i < 15; i++) {
            List<WebElement> opts = driver.findElements(AppiumBy.className("android.widget.Button"));
            if (opts.size() < 2) break;
            org.openqa.selenium.Rectangle top = opts.get(0).getRect(), bottom = opts.get(opts.size() - 1).getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", bottom.getX() + 40, "startY", bottom.getY() - 10,
                    "endX", top.getX() + 40, "endY", top.getY() + 10, "speed", 1200));
            int sizeBefore = all.size();
            for (WebElement o : driver.findElements(AppiumBy.className("android.widget.Button"))) {
                String d = o.getAttribute("content-desc");
                if (d != null && !d.isEmpty()) all.add(d);
            }
            if (all.size() == sizeBefore) break;
        }
        System.out.println("[TG] Operator menu: first screen " + first.size() + " options, " + all.size() + " distinct after scrolling: " + all);
        page.closeMenu();
        List<String> levels = page.openMemberMenu("memberLevelField", 0);
        System.out.println("[TG] Level menu: " + levels);
        page.closeMenu();
        closeAdd();
    }

    private void backArrow() {
        System.out.println("[TG] ===== BACK ARROW =====");
        driver.findElement(Locators.id("common_backButton")).click();
        watch("after the list's back arrow", 4);
    }

    private void rolesAndLevels() throws Exception {
        System.out.println("[TG] ===== ROLES & LEVELS =====");
        UserCreatePage nav = new UserCreatePage(driver);
        if (driver.findElements(AppiumBy.accessibilityId("Account Preferences")).isEmpty()) {
            nav.clickOnProfileIcon();
        }
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Roles & Levels");
        Files.writeString(Paths.get("target", "ids", "teams-40-roles-levels.xml"), driver.getPageSource());
        watch("Roles & Levels screen", 3);
    }

    private String createProbeTeam(String code, String tag) {
        String name = "OpTeam_" + tag + (System.currentTimeMillis() % 100000);
        page.clickAddButton();
        page.type(Field.CODE, code);
        page.type(Field.NAME, name);
        page.clickAddMember();
        page.pickMenuOption("memberOperatorField", 0, 0);
        page.pickMenuOption("memberLevelField", 0, 0);
        page.clickSubmitButton();
        watch("after Submit of '" + name + "' with code '" + code + "'", 6);
        boolean open = page.isAnyPopupOpen();
        System.out.println("[TG] popup open: " + open + (open ? "; code hint='" + page.hint(Field.CODE) + "'" : ""));
        if (open) {
            closeAdd();
            return null;
        }
        new SearchUtils(driver).searchRecord(name);
        System.out.println("[TG] saved row: " + page.waitForRows(r -> r.stream().anyMatch(t -> t.name().equals(name)), 10));
        new SearchUtils(driver).ensureSearchClosed();
        return name;
    }

    private void saveCodes() {
        System.out.println("[TG] ===== SAVE CODES =====");
        String stamp = Long.toString(System.currentTimeMillis(), 36).toUpperCase();
        createProbeTeam(" TP" + stamp + " ", "pad");
        createProbeTeam("   ", "blank");
        createProbeTeam("@#" + stamp, "special");
    }

    private void editCodes() {
        System.out.println("[TG] ===== EDIT CODES =====");
        String stamp = Long.toString(System.currentTimeMillis(), 36).toUpperCase();
        String name = createProbeTeam("TE" + stamp, "edit");
        if (name == null) return;
        String otherCode = page.waitForRows(r -> r.stream().anyMatch(t -> t.code().length() >= 2 && !t.name().equals(name)), 10)
                .stream().filter(t -> t.code().length() >= 2 && !t.name().equals(name)).findFirst().orElseThrow().code();
        openEdit(name);
        page.type(Field.CODE, "Z");
        System.out.println("[TG] Edit 1 char -> hint='" + page.hint(Field.CODE) + "'");
        page.type(Field.CODE, "Z".repeat(51));
        System.out.println("[TG] Edit 51 chars -> hint='" + page.hint(Field.CODE) + "'");
        page.type(Field.CODE, otherCode);
        page.clickSubmitButton();
        watch("Edit: Save with another team's code '" + otherCode + "'", 6);
        System.out.println("[TG] popup open: " + page.isAnyPopupOpen() + "; code hint='" + (page.isAnyPopupOpen() ? page.hint(Field.CODE) : "-") + "'");
        if (page.isAnyPopupOpen()) {
            page.clear(Field.CODE);
            page.clickSubmitButton();
            watch("Edit: Save with the code cleared", 6);
            System.out.println("[TG] popup open after clearing the code: " + page.isAnyPopupOpen());
            if (page.isAnyPopupOpen()) closeEdit();
        }
        new SearchUtils(driver).ensureSearchClosed();
        new SearchUtils(driver).searchRecord(name);
        System.out.println("[TG] row now: " + page.waitForRows(r -> r.stream().anyMatch(t -> t.name().equals(name)), 10));
        new SearchUtils(driver).ensureSearchClosed();
    }

    private void scrollList() {
        System.out.println("[TG] ===== SCROLL =====");
        String first = page.waitForRows(r -> !r.isEmpty(), 10).get(0).id();
        for (int i = 0; i < 30; i++) {
            List<TeamRow> rows = page.renderedRows();
            boolean end = !driver.findElements(AppiumBy.accessibilityId("End Of List")).isEmpty();
            System.out.println("[TG] drag " + i + ": first=" + (rows.isEmpty() ? "-" : rows.get(0).id()) + " last="
                    + (rows.isEmpty() ? "-" : rows.get(rows.size() - 1).id()) + " end=" + end);
            if (end) break;
            List<WebElement> cards = driver.findElements(Locators.idMatching("prrOperatorTeamWidget_card_.*"));
            if (cards.isEmpty()) break;
            org.openqa.selenium.Rectangle last = cards.get(cards.size() - 1).getRect();
            driver.executeScript("mobile: dragGesture", Map.of("startX", last.getX() + last.getWidth() / 2, "startY", last.getY() + last.getHeight() / 2,
                    "endX", last.getX() + last.getWidth() / 2, "endY", 450, "speed", 1500));
        }
        System.out.println("[TG] started at " + first);
    }

    private void rolesAndLevelsDiag() throws Exception {
        System.out.println("[TG] ===== ROLES & LEVELS =====");
        new utilities.ActionHelper(driver).tapElementRealistic(driver.findElement(Locators.id("common_backButton")));
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                .until(d -> !d.findElements(AppiumBy.accessibilityId("Account Preferences")).isEmpty());
        List<WebElement> row = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionStartsWith(\"Roles &\")"));
        System.out.println("[TG] rows starting 'Roles &': " + row.size() + (row.isEmpty() ? "" : " desc='" + row.get(0).getAttribute("content-desc") + "'"));
        if (row.isEmpty()) {
            for (int i = 0; i < 4 && row.isEmpty(); i++) {
                drag(0.75, 0.45);
                row = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionStartsWith(\"Roles &\")"));
            }
        }
        if (row.isEmpty()) return;
        new utilities.ActionHelper(driver).tapElementRealistic(row.get(0));
        watch("Roles & Levels screen", 5);
        Files.writeString(Paths.get("target", "ids", "teams-40-roles-levels.xml"), driver.getPageSource());
        List<WebElement> role = driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionStartsWith(\"#DRLA\")"));
        if (role.isEmpty()) return;
        new utilities.ActionHelper(driver).tapElementRealistic(role.get(0));
        watch("after opening the first role", 5);
        for (String node : driver.getPageSource().split("<")) {
            if (!node.contains("package=\"" + testBase.BaseClass.APP_PACKAGE + "\"")) continue;
            String rid = node.contains(" resource-id=\"") ? node.substring(node.indexOf(" resource-id=\"") + 14, node.indexOf('"', node.indexOf(" resource-id=\"") + 14)) : "";
            if (!rid.isEmpty()) System.out.println("[TG]    id=" + rid);
        }
        Files.writeString(Paths.get("target", "ids", "teams-41-role-view.xml"), driver.getPageSource());
    }

    // ═══════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════

    private List<TeamRow> testTeams() {
        new SearchUtils(driver).ensureSearchClosed();
        new SearchUtils(driver).searchRecord("OpTeam_");
        List<TeamRow> rows = page.waitForRows(r -> !r.isEmpty() && r.stream().allMatch(t -> t.name().startsWith("OpTeam_")), 15);
        if (rows.stream().anyMatch(t -> !t.name().startsWith("OpTeam_"))) {
            throw new IllegalStateException("The search did not filter to test teams — refusing to edit: " + rows);
        }
        return rows;
    }

    private void openEdit(String name) {
        if (!name.startsWith("OpTeam_")) throw new IllegalStateException("Refusing to edit a team the tests did not create: " + name);
        new SearchUtils(driver).ensureSearchClosed();
        new SearchUtils(driver).searchRecord(name);
        page.swipeRecordRightToLeft(name);
        page.clickEditOnSwipedRow();
    }

    private void closeAdd() {
        page.clickCloseButton();
        if (page.isExitAlertDisplayed(3)) page.confirmExit();
        page.waitForAllPopupsClosed(8);
    }

    private void closeEdit() {
        closeAdd();
    }

    private void watch(String tag, int secs) {
        System.out.println("[TG] --- " + tag + " ---");
        Set<String> seen = new LinkedHashSet<>();
        long end = System.currentTimeMillis() + secs * 1000L;
        while (System.currentTimeMillis() < end) {
            for (WebElement n : driver.findElements(AppiumBy.androidUIAutomator("new UiSelector().descriptionMatches(\".+\")"))) {
                try {
                    String d = n.getAttribute("content-desc");
                    if (d.contains("notification") || d.matches("[0-9]{1,2}:[0-9]{2}.*") || d.startsWith("Select an operator")) continue;
                    if (seen.add(d)) System.out.println("[TG]    \"" + d.replace("\n", " / ") + "\"");
                } catch (Exception stale) { /* next */ }
            }
        }
    }

    private void drag(double from, double to) {
        Dimension s = driver.manage().window().getSize();
        driver.executeScript("mobile: dragGesture", Map.of("startX", s.getWidth() / 2, "startY", (int) (s.getHeight() * from),
                "endX", s.getWidth() / 2, "endY", (int) (s.getHeight() * to), "speed", 1500));
    }

    private boolean wants(String section) {
        return "all".equals(SECTIONS) || List.of(SECTIONS.split(",")).contains(section);
    }

    private void start() {
        new utilities.AuthGate(driver).clearIfShowing(60);
        LoginPage login = new LoginPage(driver);
        if (login.isOnboardingScreenDisplayed("Digitization")) {
            login.clickOnNextButton();
            login.clickOnNextButton();
            login.clickOnFinishButton();
        }
        if (login.isLoginScreenVisible()) {
            login.switchToTestEnvIfNeeded();
            login.enterEmail("anilkumar.m@apms.ai");
            login.enterPassword("1234");
            login.clickLogin();
        }
        UserCreatePage nav = new UserCreatePage(driver);
        nav.clickOnProfileIcon();
        nav.clickOnSectionHeader("Configurations");
        nav.clickOnFeature("Operator Team");
        page = new OperatorTeamPage(driver);
    }
}

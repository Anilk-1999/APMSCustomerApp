package pageObject.insights;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.util.regex.Pattern;

/**
 * Account Preferences > Insights tiles, the dashboard tabs, the Machines list and a machine's information screen (M2),
 * shared by every Insights module.
 */
public class InsightsNavigationPage extends BasePage {

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    /** A machine card on any tab of the Machines list (the Favorite tab's cards carry the same ids as All's). */
    private static final By MACHINE_CARD = Locators.idMatching("allMachines_machineCard_.*");
    private static final By ALL_TAB = Locators.id("machinePage_tab_all");
    private static final By FAVORITE_TAB = Locators.id("machinePage_tab_favorite");
    /** Scroll steps on the All list before giving up: it stops earlier at the list's end. */
    private static final int ALL_LIST_SCROLL_STEPS = 150;
    private static final By MACHINE_TITLE = Locators.id("machineAppTitle_selectorBtn");
    private static final By MACHINE_BACK = Locators.id("machine2Page_backBtn");
    private static final By MACHINE_ADD = Locators.id("machine2Page_addFabBtn");

    public InsightsNavigationPage(AndroidDriver driver) { super(driver); }

    private static By insightsTile(String label) { return Locators.id("drawerComponent_menuItem_" + label); }

    private static By machinesTab(String tab) {
        return Locators.descriptionMatching("(?s)Tab \\d+ of \\d+\\n" + Pattern.quote(tab) + "(\\n\\d+)?");
    }

    // ═══════════════════════════════════════════════════════
    //  ACCOUNT PREFERENCES AND DASHBOARD
    // ═══════════════════════════════════════════════════════

    public boolean isInsightsTileVisible(String label) {
        return elementUtils.waitForPresence(insightsTile(label), 10);
    }

    public void clickInsightsTile(String label) {
        try {
            tapRequired(insightsTile(label), "the \"" + label + "\" Insights tile");
        } catch (StaleElementReferenceException redrawn) {
            tapRequired(insightsTile(label), "the \"" + label + "\" Insights tile");
        }
    }

    public void clickDashboardTab(String tab) {
        tapRequired(Locators.id("dashboardPage_nav" + tab), "the \"" + tab + "\" dashboard tab");
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINES LIST AND MACHINE VIEW
    // ═══════════════════════════════════════════════════════

    public boolean isMachinesTabShown(String tab) {
        return elementUtils.waitForPresence(machinesTab(tab), 15) && elementUtils.waitForPresence(MACHINE_CARD, 30);
    }

    /**
     * Opens a machine's card. The All tab lists every machine of the unit and not in id order: on 2026-11-17 stage had
     * 104, and Quick QA APMS Production Machine (#MCA0001) was still not reached after 30 scroll steps. A favourite
     * machine is therefore opened from the Favorite tab, where it shows at once; any other machine is scrolled for on All.
     */
    public void openMachineCard(String machine) {
        if (!elementUtils.waitForPresence(MACHINE_CARD, 30)) {
            throw new NoSuchElementException("The Machines list shows no machine card after 30 s. On screen: " + visibleMessages());
        }
        By card = Locators.descriptionContaining(machine);
        if (openFromFavoriteTab(machine, card)) return;
        if (!scrollUntilRendered(card, ALL_LIST_SCROLL_STEPS)) {
            throw new NoSuchElementException("No machine card for \"" + machine + "\": it is not on the Favorite tab, and scrolling the"
                    + " All list to its end did not show it. On screen: " + visibleMessages());
        }
        tapElementRealistic(elementUtils.waitForFirst(card, 5));
    }

    /** Opens the machine from the Favorite tab when it is there; otherwise goes back to All and answers false. */
    private boolean openFromFavoriteTab(String machine, By card) {
        if (!elementUtils.isPresent(FAVORITE_TAB)) return false;
        tapRequired(FAVORITE_TAB, "the Machines list's Favorite tab");
        if (elementUtils.waitForPresence(card, 5)) {
            try {
                tapElementRealistic(elementUtils.waitForFirst(card, 5));
            } catch (org.openqa.selenium.StaleElementReferenceException redrawn) {
                // the list redrew between the lookup and the tap (resume 5, 2026-11-18): the card is looked up again
                tapElementRealistic(elementUtils.waitForFirst(card, 5));
            }
            return true;
        }
        System.out.println("[Machines] \"" + machine + "\" is not a favourite - looking for it on the All list");
        tapRequired(ALL_TAB, "the Machines list's All tab");
        if (!elementUtils.waitForPresence(MACHINE_CARD, 30)) {
            throw new NoSuchElementException("The All tab shows no machine card after 30 s. On screen: " + visibleMessages());
        }
        return false;
    }

    public String machineViewTitle() {
        if (!elementUtils.waitForPresence(MACHINE_ADD, 20)) return "";
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.id().equals("machineAppTitle_selectorBtn")) return n.desc().trim();
        }
        return "";
    }

    public boolean isOnMachineView(String machine) {
        if (!elementUtils.isPresent(MACHINE_ADD)) return false;
        org.openqa.selenium.WebElement title = elementUtils.firstOrNull(MACHINE_TITLE);
        return title != null && machine.equals(String.valueOf(title.getAttribute("content-desc")).trim());
    }

    public void openMachineView(String machine) {
        if (isOnMachineView(machine)) return;
        new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
        clickInsightsTile("Machines");
        if (!isMachinesTabShown("All")) throw new IllegalStateException("The Machines list did not open. On screen: " + visibleMessages());
        openMachineCard(machine);
    }

    /**
     * The signed-in user's name as the profile drawer shows it ("<name> | <email>": its first line).
     * The drawer is opened from the dashboard or the Machines list and left open: the navigation that follows taps its
     * Insights tiles.
     */
    public String profileName() {
        new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
        org.openqa.selenium.WebElement tile = elementUtils.waitForFirst(Locators.id("drawer_profileTile"), 10);
        if (tile == null) throw new NoSuchElementException("The profile drawer shows no profile tile. On screen: " + visibleMessages());
        String name = String.valueOf(tile.getAttribute("content-desc")).split("\n")[0].trim();
        if (name.isEmpty()) throw new IllegalStateException("The profile drawer's tile names nobody: \"" + tile.getAttribute("content-desc") + "\"");
        return name;
    }

    // ═══════════════════════════════════════════════════════
    //  THE MACHINES LIST ORDER
    // ═══════════════════════════════════════════════════════

    private static final Pattern MACHINE_CODE = Pattern.compile("^#(MCA[0-9]+)");

    public void openMachinesTab(String tabId) {
        By tab = Locators.id(tabId);
        for (int step = 0; step < 8 && !elementUtils.isPresent(tab); step++) scrollTabBar("right");
        for (int step = 0; step < 8 && !elementUtils.isPresent(tab); step++) scrollTabBar("left");
        tapRequired(tab, "the Machines list tab " + tabId);
        settledCodes();
    }

    public java.util.List<String> machineCodesOnOpenTab() {
        for (int step = 0; step < 15; step++) {
            java.util.List<String> before = codesOnScreen();
            scrollMachinesList("up");
            if (codesOnScreen().equals(before)) break;
        }
        java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>(settledCodes());
        for (int step = 0; step < 40; step++) {
            int before = seen.size();
            scrollMachinesList("down");
            seen.addAll(settledCodes());
            if (seen.size() == before) break;
        }
        return new java.util.ArrayList<>(seen);
    }

    private java.util.List<String> codesOnScreen() {
        java.util.List<Node> cards = new java.util.ArrayList<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (MACHINE_CODE.matcher(n.desc()).find()) cards.add(n);
        }
        cards.sort(java.util.Comparator.comparingInt(Node::top));
        java.util.List<String> codes = new java.util.ArrayList<>();
        for (Node n : cards) {
            java.util.regex.Matcher m = MACHINE_CODE.matcher(n.desc());
            if (m.find() && !codes.contains(m.group(1))) codes.add(m.group(1));
        }
        return codes;
    }

    private java.util.List<String> settledCodes() {
        java.util.List<java.util.List<String>> last = new java.util.ArrayList<>(java.util.List.of(codesOnScreen()));
        elementUtils.waitUntilTrue("Machines list settled", 4, () -> {
            java.util.List<String> now = codesOnScreen();
            boolean same = now.equals(last.get(0));
            last.set(0, now);
            return same;
        });
        return last.get(0);
    }

    private void scrollMachinesList(String direction) {
        org.openqa.selenium.Dimension size = utilities.DeviceMetrics.screenSize(driver);
        driver.executeScript("mobile: scrollGesture", java.util.Map.of(
                "left", (int) (size.getWidth() * 0.10), "top", (int) (size.getHeight() * 0.32),
                "width", (int) (size.getWidth() * 0.80), "height", (int) (size.getHeight() * 0.52),
                "direction", direction, "percent", 0.7));
    }

    private void scrollTabBar(String direction) {
        Node bar = null;
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.cls().endsWith("HorizontalScrollView")) bar = n;
        }
        if (bar == null) throw new NoSuchElementException("The Machines list shows no tab bar. On screen: " + visibleMessages());
        int inset = bar.box().getWidth() / 6;
        driver.executeScript("mobile: scrollGesture", java.util.Map.of(
                "left", bar.left() + inset, "top", bar.top() + 5, "width", bar.box().getWidth() - 2 * inset, "height", bar.box().getHeight() - 10,
                "direction", direction, "percent", 0.8));
    }

    public void clickMachineViewBack() {
        tapRequired(MACHINE_BACK, "the machine view back arrow");
        if (!elementUtils.waitUntilTrue("machine view closed", 10, () -> !elementUtils.isPresent(MACHINE_ADD))) throw new IllegalStateException("Not done: " + "machine view closed" + ". On screen: " + visibleMessages());
    }
}

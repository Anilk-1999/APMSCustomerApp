package pageObject.configurations.units;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A unit's Cloud Health Parameters: health parameters pooled across machines, with their list, form and member picker. */
public class UnitCloudHealthPage extends BasePage {

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════════

    public static final String TEST_PREFIX = "AutoCloud_";

    private static final By LIST_HEADER   = Locators.descriptionContaining("Health parameters pooled across machines in this unit");
    private static final By ROWS          = Locators.idMatching("cloudHealth_row_[0-9]+");
    private static final By ADD_BTN       = Locators.id("cloudHealth_addBtn");
    private static final By SEARCH_BTN    = Locators.id("cloudHealth_searchBtn");
    private static final By SORT_BTN      = Locators.id("cloudHealth_sortBtn");
    private static final By SORT_APPLY    = Locators.id("cloudHealthSort_applyBtn");
    private static final By LIST_BACK     = Locators.BACK_BUTTON;

    private static final By FORM_BACK     = Locators.id("cloudHealth_backBtn");
    private static final By NAME          = Locators.id("cloudHealth_nameField");
    private static final By CODE          = Locators.id("cloudHealth_codeField");
    private static final By DESCRIPTION   = Locators.id("cloudHealth_descField");
    private static final By DATA_SOURCE   = Locators.id("cloudHealth_dataSourceDropdown");
    private static final By RANGE_TYPE    = Locators.id("cloudHealth_rangeTypeDropdown");
    private static final By OPENING       = Locators.id("cloudHealth_openingValueField");
    private static final By SAFE          = Locators.id("cloudHealth_rangeSafe");
    private static final By CRITICAL      = Locators.id("cloudHealth_rangeCritical");
    private static final By ADD_MEMBER    = Locators.id("cloudHealth_addMemberBtn");
    private static final By MAINT_TOGGLE  = Locators.id("cloudHealth_maintToggle");
    private static final By SUBMIT        = Locators.id("cloudHealth_saveBtn");
    private static final By STARS         = Locators.idMatching("cloudHealth_defaultStar_[0-9]+");

    private static final By SHEET_SEARCH  = Locators.id("cloudHealth_memberSheetSearch");
    private static final By SHEET_MACHINE = Locators.idMatching("cloudHealth_memberSheetMachine_.+");
    private static final By SHEET_RADIOS  = Locators.idMatching("cloudHealth_memberSheetHealthRadio_.+");
    private static final By SHEET_SAVE    = Locators.id("cloudHealth_memberSheetSaveBtn");
    private static final By SHEET_CLOSE   = Locators.id("cloudHealth_memberSheetClose");
    private static final By SHEET_TITLE   = Locators.descriptionStartingWith("Select Machine");
    private static final By OPTION_SCRIM  = AppiumBy.accessibilityId("Dismiss");

    private static final By EXIT_YES      = Locators.id("backPop_confirmExitBtn");
    private static final By EXIT_CLOSE    = Locators.id("backPop_closeBtn");

    private static final Pattern BANNER = Pattern.compile("(?s)^(Success|Invalid|Alert|Error|Failed|Warning)\\b.*");
    private static final Pattern ROW_ID = Pattern.compile("#SHPA[0-9]+");

    public UnitCloudHealthPage(AndroidDriver driver) {
        super(driver);
    }

    public record CloudRow(String id, String name, String status, String dataSource, int members, String maintTrigger) {

        static CloudRow parse(String desc) {
            String[] l = desc.split("\n");
            if (l.length < 9 || !ROW_ID.matcher(l[0].trim()).matches()) return null;
            int members;
            try {
                members = Integer.parseInt(l[5].trim());
            } catch (NumberFormatException unreadable) {
                return null;
            }
            return new CloudRow(l[0].trim(), l[1].trim(), l[2].trim(), l[3].trim(), members, l[7].trim());
        }
    }

    public record Member(String parameter, String machine, boolean isDefault) {
    }

    // ═══════════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════════

    public boolean isListDisplayed() {
        return elementUtils.waitForPresence(LIST_HEADER, 15);
    }

    public int headerCount() {
        WebElement header = elementUtils.waitForFirst(LIST_HEADER, 10);
        if (header == null) return -1;
        String[] lines = String.valueOf(header.getAttribute("content-desc")).split("\n");
        try {
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (NumberFormatException unreadable) {
            return -1;
        }
    }

    public boolean isListButtonVisible(String which) {
        By button = switch (which) {
            case "Search" -> SEARCH_BTN;
            case "Add" -> ADD_BTN;
            case "Sort" -> SORT_BTN;
            default -> throw new IllegalArgumentException("The Cloud Health list has no '" + which + "' button under test");
        };
        return elementUtils.waitForPresence(button, 5);
    }

    /** Every row, read from the top of the list to its end. */
    public List<CloudRow> rows() {
        elementUtils.waitForPresence(ROWS, 10);
        Map<String, CloudRow> seen = new LinkedHashMap<>();
        for (int step = 0; step < 20; step++) {
            int before = seen.size();
            for (CloudRow r : rowsOnScreen()) seen.putIfAbsent(r.id(), r);
            if (step > 0 && seen.size() == before) break;
            if (!scrollList("down")) break;
        }
        for (int step = 0; step < 20 && scrollList("up"); step++) {
            // back to the top so the next action starts where a person would
        }
        return new ArrayList<>(seen.values());
    }

    public List<CloudRow> rowsOnScreen() {
        List<Node> rows = new ArrayList<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (n.id().matches("cloudHealth_row_[0-9]+")) rows.add(n);
        }
        rows.sort(java.util.Comparator.comparingInt(Node::top));
        List<CloudRow> out = new ArrayList<>();
        for (Node n : rows) {
            CloudRow r = CloudRow.parse(n.desc());
            if (r != null) out.add(r);
        }
        return out;
    }

    public CloudRow row(String name) {
        for (CloudRow r : rows()) {
            if (r.name().equals(name)) return r;
        }
        return null;
    }

    private Node rowNode(String name) {
        for (int step = 0; step < 20; step++) {
            for (Node n : ScreenSnapshot.read(driver)) {
                CloudRow r = n.id().matches("cloudHealth_row_[0-9]+") ? CloudRow.parse(n.desc()) : null;
                if (r != null && r.name().equals(name)) return n;
            }
            if (!scrollList("down")) break;
        }
        throw new NoSuchElementException("Cloud Health lists no \"" + name + "\". Listed: " + rowsOnScreen());
    }

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean isSearchOpen() { return searchUtils.isSearchOpen(); }

    // ═══════════════════════════════════════════════════════════
    //  OPENING A RECORD
    // ═══════════════════════════════════════════════════════════

    public void openAdd() {
        tapRequired(ADD_BTN, "Add on the Cloud Health list");
        if (!elementUtils.waitForPresence(AppiumBy.accessibilityId("Add New Cloud Health"), 10)) {
            throw new IllegalStateException("Add New Cloud Health did not open. On screen: " + visibleMessages());
        }
    }

    public void openView(String name) {
        Node row = rowNode(name);
        tapAtRealistic(row.midX(), row.midY());
        if (!elementUtils.waitForPresence(AppiumBy.accessibilityId("View Cloud Health"), 10)) {
            throw new IllegalStateException("View Cloud Health did not open for \"" + name + "\". On screen: " + visibleMessages());
        }
    }

    public void swipeRow(String name) {
        Node row = rowNode(name);
        int width = utilities.DeviceMetrics.screenSize(driver).getWidth();
        PointerInput touch = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(touch, 0);
        swipe.addAction(touch.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), (int) (width * 0.75), row.midY()));
        swipe.addAction(touch.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(touch.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), (int) (width * 0.25), row.midY()));
        swipe.addAction(touch.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
        if (!elementUtils.waitForPresence(Locators.idMatching(row.id() + "_edit"), 6)) {
            throw new IllegalStateException("A swipe on \"" + name + "\" showed no Edit. On screen: " + visibleMessages());
        }
        lastSwiped = row.id();
    }

    private String lastSwiped;

    public boolean isRowActionShown(String action) {
        return lastSwiped != null && elementUtils.isPresent(Locators.id(lastSwiped + "_" + action.toLowerCase()));
    }

    public void tapEdit() {
        tapRequired(Locators.id(lastSwiped + "_edit"), "Edit on the swiped Cloud Health row");
        if (!elementUtils.waitForPresence(AppiumBy.accessibilityId("Edit Cloud Health"), 10)) {
            throw new IllegalStateException("Edit Cloud Health did not open. On screen: " + visibleMessages());
        }
    }

    /** Deletes a pool a test created; any other pool is refused before anything is tapped. */
    public void tapDelete(String name) {
        if (!name.startsWith(TEST_PREFIX)) throw new IllegalArgumentException("Refusing to delete \"" + name + "\": only " + TEST_PREFIX + " pools may be deleted");
        tapRequired(Locators.id(lastSwiped + "_delete"), "Delete on the swiped Cloud Health row");
    }

    public List<String> dialogLabels() {
        List<String> out = new ArrayList<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (!n.desc().isBlank() && !n.desc().contains("notification")) out.add(n.desc().replace("\n", " / ") + (n.id().isEmpty() ? "" : " [" + n.id() + "]"));
        }
        return out;
    }

    public void tapButton(String label) {
        WebElement button = elementUtils.waitForFirst(AppiumBy.accessibilityId(label), 8);
        if (button == null) throw new NoSuchElementException("No \"" + label + "\" button. On screen: " + visibleMessages());
        tapElementRealistic(button);
    }

    // ═══════════════════════════════════════════════════════════
    //  THE FORM
    // ═══════════════════════════════════════════════════════════

    private static By field(String label) {
        return switch (label) {
            case "Cloud Health Name" -> NAME;
            case "Cloud Health Code" -> CODE;
            case "Description" -> DESCRIPTION;
            case "Opening Value" -> OPENING;
            case "Safe" -> SAFE;
            case "Critical" -> CRITICAL;
            default -> throw new IllegalArgumentException("Cloud Health has no field \"" + label + "\" under test");
        };
    }

    public void type(String label, String value) {
        reveal(field(label));
        typeInto(field(label), label, value);
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
    }

    public String fieldText(String label) {
        return String.valueOf(reveal(field(label)).getAttribute("text")).trim();
    }

    public boolean isFieldEnabled(String label) {
        return "true".equals(reveal(field(label)).getAttribute("enabled"));
    }

    public String dataSource() {
        String[] lines = String.valueOf(reveal(DATA_SOURCE).getAttribute("content-desc")).split("\n");
        return lines.length > 1 ? lines[lines.length - 1].trim() : "";
    }

    public String rangeType() {
        String[] lines = String.valueOf(reveal(RANGE_TYPE).getAttribute("content-desc")).split("\n");
        return lines.length > 1 ? lines[lines.length - 1].trim() : "";
    }

    public List<String> dataSourceOptions() {
        tapElementRealistic(reveal(DATA_SOURCE));
        if (!elementUtils.waitForPresence(OPTION_SCRIM, 8)) throw new IllegalStateException("Data Source opened no options");
        List<String> options = new ArrayList<>();
        for (WebElement b : driver.findElements(AppiumBy.className("android.widget.Button"))) {
            String d = String.valueOf(b.getAttribute("content-desc")).trim();
            if (!d.isEmpty() && !d.contains("\n")) options.add(d);
        }
        WebElement scrim = elementUtils.firstOrNull(OPTION_SCRIM);
        if (scrim != null) {
            Rectangle r = scrim.getRect();
            tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + 30);
        }
        elementUtils.waitForAbsence(OPTION_SCRIM, 6);
        return options;
    }

    public void chooseDataSource(String option) {
        tapElementRealistic(reveal(DATA_SOURCE));
        WebElement choice = elementUtils.waitForFirst(AppiumBy.accessibilityId(option), 8);
        if (choice == null) throw new NoSuchElementException("Data Source offers no \"" + option + "\". On screen: " + visibleMessages());
        tapElementRealistic(choice);
        if (!elementUtils.waitUntilTrue("Data Source " + option, 6, () -> option.equals(dataSource()))) {
            throw new IllegalStateException("Data Source reads \"" + dataSource() + "\" after choosing \"" + option + "\"");
        }
    }

    public boolean isMaintenanceTriggerOn() {
        return utilities.SwitchColour.isOn(driver, reveal(MAINT_TOGGLE));
    }

    // ═══════════════════════════════════════════════════════════
    //  MEMBERS
    // ═══════════════════════════════════════════════════════════

    /** The machines the picker offers for the chosen data source, with their free parameter count; the picker is closed again. */
    public Map<String, Integer> freeMachines() {
        openMemberPicker();
        Map<String, Integer> out = machinesInPicker();
        WebElement scrim = elementUtils.waitForFirst(OPTION_SCRIM, 5);
        if (scrim == null) throw new NoSuchElementException("The member picker has nothing to tap outside it");
        Rectangle r = scrim.getRect();
        tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + 40);
        if (!elementUtils.waitForAbsence(SHEET_TITLE, 6)) throw new IllegalStateException("The member picker stayed open after a tap outside it");
        return out;
    }

    private void openMemberPicker() {
        tapElementRealistic(reveal(ADD_MEMBER));
        if (!elementUtils.waitForPresence(SHEET_TITLE, 10)) throw new IllegalStateException("The member picker did not open. On screen: " + visibleMessages());
    }

    private Map<String, Integer> machinesInPicker() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Node n : ScreenSnapshot.read(driver)) {
            if (!n.id().startsWith("cloudHealth_memberSheetMachine_")) continue;
            String[] l = n.desc().split("\n");
            out.put(l[0].trim(), l.length > 1 ? Integer.parseInt(l[1].trim()) : 0);
        }
        return out;
    }

    /** Adds the first free parameter of a machine not yet in the pool; returns the member added. */
    public Member addMemberFromAnotherMachine() {
        List<String> used = new ArrayList<>();
        for (Member m : members()) used.add(m.machine());
        openMemberPicker();
        String chosen = null;
        for (Node n : ScreenSnapshot.read(driver)) {
            if (!n.id().startsWith("cloudHealth_memberSheetMachine_")) continue;
            String machine = n.desc().split("\n")[0].trim();
            if (used.contains(machine)) continue;
            chosen = machine;
            tapAtRealistic(n.midX(), n.midY());
            break;
        }
        if (chosen == null) throw new IllegalStateException("The member picker offers no machine outside the pool " + used);
        if (!elementUtils.waitForPresence(SHEET_RADIOS, 8)) throw new IllegalStateException("No health parameter to pick for " + chosen + ". On screen: " + visibleMessages());
        String parameter = null;
        List<Node> nodes = ScreenSnapshot.read(driver);
        for (Node radio : nodes) {
            if (!radio.id().startsWith("cloudHealth_memberSheetHealthRadio_")) continue;
            for (Node label : nodes) {
                if (label.cls().endsWith("Button") && !label.desc().isBlank() && Math.abs(label.midY() - radio.midY()) < 40) parameter = label.desc().trim();
            }
            if (!radio.checked()) tapAtRealistic(radio.midX(), radio.midY());
            break;
        }
        if (parameter == null) throw new IllegalStateException("The health parameter of " + chosen + " shows no name");
        tapRequired(SHEET_SAVE, "Save in the member picker");
        if (!elementUtils.waitForAbsence(SHEET_SAVE, 8)) throw new IllegalStateException("The member picker stayed open after Save");
        String added = parameter;
        String machine = chosen;
        if (!elementUtils.waitUntilTrue("member " + machine + " added", 8, () -> members().stream().anyMatch(m -> m.machine().equals(machine)))) {
            throw new IllegalStateException(machine + " / " + added + " is not listed as a member after Save. Members: " + members());
        }
        return new Member(added, machine, false);
    }

    /** The pool's members as the form lists them: each star, then the parameter and the machine below it. */
    public List<Member> members() {
        List<Node> nodes = ScreenSnapshot.read(driver);
        List<Member> out = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) {
            Node star = nodes.get(i);
            if (!star.id().matches("cloudHealth_defaultStar_[0-9]+")) continue;
            List<String> texts = new ArrayList<>();
            for (int j = i + 1; j < nodes.size() && texts.size() < 3; j++) {
                Node n = nodes.get(j);
                if (n.id().matches("cloudHealth_defaultStar_[0-9]+")) break;
                if (!n.desc().isBlank() && n.top() < star.bottom() + 120) texts.add(n.desc().trim());
            }
            if (texts.size() >= 2) out.add(new Member(texts.get(0), texts.get(1), texts.contains("Default") || star.desc().startsWith("Default")));
        }
        return out;
    }

    public void starMember(String machine) {
        List<Node> nodes = ScreenSnapshot.read(driver);
        for (int i = 0; i < nodes.size(); i++) {
            Node star = nodes.get(i);
            if (!star.id().matches("cloudHealth_defaultStar_[0-9]+")) continue;
            for (int j = i + 1; j < nodes.size() && j < i + 6; j++) {
                if (nodes.get(j).desc().trim().equals(machine)) {
                    tapAtRealistic(star.midX(), star.midY());
                    if (!elementUtils.waitUntilTrue(machine + " starred", 6, () -> members().stream().anyMatch(m -> m.machine().equals(machine) && m.isDefault()))) {
                        throw new IllegalStateException(machine + " is not the default after its star was tapped. Members: " + members());
                    }
                    return;
                }
            }
        }
        throw new NoSuchElementException(machine + " is not a member of the pool. Members: " + members());
    }

    public String reservedRange() {
        List<Node> nodes = ScreenSnapshot.read(driver);
        for (int i = 0; i < nodes.size() - 1; i++) {
            if (nodes.get(i).desc().startsWith("Reserved Range")) return nodes.get(i + 1).desc().trim();
        }
        return "";
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT AND LEAVE
    // ═══════════════════════════════════════════════════════════

    public boolean isSubmitShown() { return elementUtils.isPresent(SUBMIT); }

    /** Taps Submit; returns the banner, or "" when the app answers with field errors only. */
    public String submit() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        LinkedHashSet<String> before = messagesOnScreen();
        tapRequired(SUBMIT, "Submit on the Cloud Health form");
        String[] banner = {null};
        long tapped = System.currentTimeMillis();
        boolean answered = elementUtils.waitUntilTrue("Cloud Health answer to Submit", 15, () -> {
            for (String label : messagesOnScreen()) {
                if (BANNER.matcher(label).matches()) {
                    banner[0] = label;
                    return true;
                }
                if (!before.contains(label) && label.matches("(?is).*(required|must|at least|greater|invalid).*")) return true;
            }
            return System.currentTimeMillis() - tapped > 6000 && messagesOnScreen().stream().anyMatch(l -> l.matches("(?is).*(required|must|at least|greater).*"));
        });
        if (!answered) throw new IllegalStateException("No banner and no field error within 15 s of the Cloud Health Submit. On screen: " + visibleMessages());
        return banner[0] == null ? "" : banner[0];
    }

    public List<String> messages() {
        return new ArrayList<>(messagesOnScreen());
    }

    public void waitForBannersToClear() {
        elementUtils.waitUntilTrue("Cloud Health banners cleared", 10,
                () -> messagesOnScreen().stream().noneMatch(l -> BANNER.matcher(l).matches()));
    }

    public boolean isFormOpen() { return elementUtils.isPresent(FORM_BACK); }

    public void tapFormBack() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        waitForBannersToClear();
        tapRequired(FORM_BACK, "the Cloud Health form back arrow");
    }

    public boolean isExitAlertShown() { return elementUtils.waitForPresence(EXIT_YES, 4); }

    public void answerExitAlert(boolean exit) {
        WebElement button = elementUtils.waitForFirst(exit ? EXIT_YES : EXIT_CLOSE, 5);
        if (button == null) throw new NoSuchElementException("No Confirmation Alert to answer");
        tapElementRealistic(button);
        if (!elementUtils.waitForAbsence(EXIT_YES, 6)) throw new IllegalStateException("The Confirmation Alert stayed open");
    }

    public boolean isFormClosed() { return elementUtils.waitForAbsence(FORM_BACK, 10); }

    public void tapListBack() {
        tapRequired(LIST_BACK, "the Cloud Health list back arrow");
    }

    // ═══════════════════════════════════════════════════════════
    //  SORT
    // ═══════════════════════════════════════════════════════════

    private static final Map<String, String> SORT_KEYS = Map.of(
            "Name", "shp_name", "Code", "shp_code", "Members", "member_count", "Display Order", "sort_order");

    public void openSort() {
        tapRequired(SORT_BTN, "Sort on the Cloud Health list");
        if (!elementUtils.waitForPresence(SORT_APPLY, 10)) throw new IllegalStateException("The Cloud Health Sort popup did not open");
    }

    public boolean isSortOptionOffered(String label) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Cloud Health sort option \"" + label + "\"");
        WebElement option = elementUtils.waitForFirst(Locators.id("sortWidget_option_" + key), 5);
        return option != null && label.equals(String.valueOf(option.getAttribute("content-desc")))
                && elementUtils.isPresent(Locators.id("sortWidget_ascBtn_" + key)) && elementUtils.isPresent(Locators.id("sortWidget_descBtn_" + key));
    }

    public void chooseSort(String label, String direction) {
        String key = SORT_KEYS.get(label);
        if (key == null) throw new IllegalArgumentException("No Cloud Health sort option \"" + label + "\"");
        tapRequired(Locators.id("sortWidget_option_" + key), label + " sort option");
        tapRequired(Locators.id("sortWidget_" + (direction.equalsIgnoreCase("asc") ? "asc" : "desc") + "Btn_" + key), label + " " + direction);
    }

    public void applySort() {
        tapRequired(SORT_APPLY, "Apply in the Cloud Health Sort popup");
        if (!elementUtils.waitForAbsence(SORT_APPLY, 10)) throw new IllegalStateException("The Cloud Health Sort popup stayed open after Apply");
    }

    // ═══════════════════════════════════════════════════════════
    //  SCROLLING
    // ═══════════════════════════════════════════════════════════

    private WebElement reveal(By by) {
        int height = utilities.DeviceMetrics.screenSize(driver).getHeight();
        WebElement submit = elementUtils.firstOrNull(SUBMIT);
        int bottom = Math.min((int) (height * 0.85), submit == null ? Integer.MAX_VALUE : submit.getRect().getY() - 4);
        for (String direction : new String[]{"down", "up"}) {
            for (int step = 0; step < 12; step++) {
                WebElement el = elementUtils.firstOrNull(by);
                if (el != null) {
                    Rectangle r = el.getRect();
                    int centre = r.getY() + r.getHeight() / 2;
                    if (centre > height * 0.18 && centre < bottom) return el;
                    if (!scrollList(centre >= bottom ? "down" : "up", 0.25) && r.getY() > height * 0.15 && r.getY() + r.getHeight() <= bottom) return el;
                    continue;
                }
                if (!scrollList(direction)) break;
            }
        }
        throw new NoSuchElementException("Cloud Health shows no " + by + ". On screen: " + visibleMessages());
    }

    private boolean scrollList(String direction) {
        return scrollList(direction, 0.6);
    }

    private boolean scrollList(String direction, double percent) {
        String before = ScreenSnapshot.fingerprint(driver);
        Dimension size = utilities.DeviceMetrics.screenSize(driver);
        driver.executeScript("mobile: scrollGesture", Map.of(
                "left", (int) (size.getWidth() * 0.06), "top", (int) (size.getHeight() * 0.30),
                "width", (int) (size.getWidth() * 0.30), "height", (int) (size.getHeight() * 0.45),
                "direction", direction, "percent", percent));
        return !ScreenSnapshot.fingerprint(driver).equals(before);
    }

    public static String testName(String stamp) {
        Matcher m = Pattern.compile("[^A-Za-z0-9]").matcher(stamp);
        return TEST_PREFIX + m.replaceAll("");
    }
}

package pageObject.configurations.operatorteams;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import pageObject.BasePage;
import utilities.DataGenerator;
import utilities.ElementUtils;
import utilities.Locators;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class OperatorTeamPage extends BasePage {

    public static final String CODE_HINT = "Team Code";
    public static final String NAME_HINT = "Team Name *";
    public static final String DESC_HINT = "Description";
    public static final String REQUIRED  = "This field is required";

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    private static final By ADD_BTN     = Locators.BOTTOM_BAR_ADD;
    private static final By SEARCH_BTN  = Locators.BOTTOM_BAR_SEARCH;
    private static final By ROW_DESC    = Locators.descriptionMatching("(?s)#OPTA[0-9]+\n.*");
    private static final By ROW_EDIT    = Locators.idMatching("prrOperatorTeamWidget_editBtn_.*");
    private static final By LIST_HEADER = Locators.descriptionContaining("View the list of all available operator teams here.");
    private static final By EDIT_TEXT   = By.className("android.widget.EditText");

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — ADD / EDIT / VIEW POPUP
    // ═══════════════════════════════════════════════════════════

    private static final By ADD_POPUP  = AppiumBy.accessibilityId("Add New Operator Team");
    private static final By EDIT_POPUP = AppiumBy.accessibilityId("Edit Operator Team");
    private static final By VIEW_POPUP = AppiumBy.accessibilityId("View Operator Team");

    private static final String P = "addPrrOperatorTeam_";

    private static final By CLOSE_BTN      = Locators.id("prrOperatorTeamTitle_closeBtn");
    private static final By CODE_FIELD     = Locators.id(P + "codeField");
    private static final By NAME_FIELD     = Locators.id(P + "nameField");
    private static final By DESC_FIELD     = Locators.id(P + "descField");
    private static final By ADD_MEMBER     = Locators.id(P + "addMemberBtn");
    private static final By SUBMIT_BTN     = Locators.id(P + "submitBtn");
    private static final By MEMBER_HEADERS = Locators.idMatching(P + "memberHeader_[0-9]+");
    private static final By MEMBER_REMOVES = Locators.idMatching(P + "memberRemoveBtn_[0-9]+");
    private static final By MEMBER_COUNT   = Locators.descriptionMatching("\\([0-9]+\\)");
    private static final By MANDATORY_STAR = Locators.descriptionMatching(" ?\\*");
    private static final By TEAM_ID        = Locators.descriptionMatching("#OPTA[0-9]+");
    private static final By ERROR_TEXT     = AppiumBy.accessibilityId(REQUIRED);

    // ═══════════════════════════════════════════════════════════
    //  LOCATORS — MENUS, BANNER, EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    private static final By BANNER       = AppiumBy.accessibilityId("Alert");
    private static final By MENU_SCRIM   = Locators.SCRIM_DISMISS;
    private static final By MENU_OPTIONS = By.className("android.widget.Button");

    private static final By EXIT_ALERT       = Locators.EXIT_ALERT;
    private static final By EXIT_ALERT_TEXT  = AppiumBy.accessibilityId("Are you sure you want to exit? Any unsaved changes will be lost.");
    private static final By EXIT_CONFIRM     = Locators.id("prrOperatorTeamExitPopup_exitBtn");
    private static final By EXIT_DISMISS     = Locators.id("prrOperatorTeamExitPopup_closeBtn");

    public OperatorTeamPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════════
    //  THE ROW AND MEMBER MODELS
    // ═══════════════════════════════════════════════════════════

    public record TeamRow(String id, String name, String status, String code, int operators) {

        static TeamRow parse(String desc) {
            if (desc == null) return null;
            String[] lines = desc.split("\n");
            if (lines.length < 3) return null;
            int codeLabel = indexOf(lines, "Team Code");
            int opsLabel = indexOf(lines, "Operators");
            String code = codeLabel > 3 ? lines[codeLabel - 1].trim() : "";
            int operators = -1;
            if (opsLabel > 0) {
                try { operators = Integer.parseInt(lines[opsLabel - 1].trim()); } catch (NumberFormatException notANumber) { operators = -1; }
            }
            return new TeamRow(lines[0].trim(), lines[1].trim(), lines[2].trim(), code, operators);
        }

        private static int indexOf(String[] lines, String label) {
            for (int i = 0; i < lines.length; i++) if (lines[i].trim().equals(label)) return i;
            return -1;
        }

        public boolean isComplete() {
            return id != null && id.matches("#OPTA[0-9]+") && name != null && !name.isEmpty()
                    && (status.equals("Active") || status.equals("Inactive")) && operators >= 0;
        }
    }

    public record Member(String operator, String level, boolean lead) {

        static Member parse(String desc) {
            String[] lines = desc == null ? new String[0] : desc.split("\n");
            String operator = null, level = null;
            boolean lead = false;
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                // older builds wrote "Team lead"; 1.0.25 writes "Lead" ("Anil kumar m\nSenior\nLead", and
                // "No operator selected\nLead" before an operator is picked - probe, 26 Nov)
                if (line.equals("Team lead") || line.equals("Lead")) lead = true;
                else if (i == 0 && !line.equals("No operator selected")) operator = line;
                else if (i == 1) level = line;
            }
            return new Member(operator, level, lead);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ═══════════════════════════════════════════════════════════

    private List<WebElement> findAll(By locator) {
        elementUtils.disableImplicitWait();
        try {
            return driver.findElements(locator);
        } finally {
            elementUtils.restoreImplicitWait();
        }
    }

    private WebElement required(By locator, String what, int timeoutSecs) {
        WebElement element = elementUtils.waitForFirst(locator, timeoutSecs);
        if (element == null) {
            throw new NoSuchElementException(what + " not found (" + locator + ")");
        }
        return element;
    }

    private void tapRealistic(By locator, String what, int timeoutSecs) {
        actionHelper.tapElementRealistic(required(locator, what, timeoutSecs));
    }

    private void tapControl(By inner, By wrapper, String what, int timeoutSecs) {
        WebElement target = elementUtils.waitForFirst(inner, timeoutSecs);
        if (target == null) target = elementUtils.waitForFirst(wrapper, 2);
        if (target == null) {
            throw new NoSuchElementException(what + " not found");
        }
        actionHelper.tapElementRealistic(target);
    }

    private <T> T poll(int timeoutSecs, Supplier<T> read, Predicate<T> done) {
        T first = read.get();
        if (done.test(first)) return first;
        return elementUtils.waitForValue("Operator Teams poll", timeoutSecs, ElementUtils.POLL_STD, read, done);
    }

    private void blurActiveField() {
        WebElement title = elementUtils.firstOrNull(ADD_POPUP);
        if (title == null) title = elementUtils.firstOrNull(EDIT_POPUP);
        if (title != null) actionHelper.tapElementRealistic(title);
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    private static By member(String part, int index) {
        return Locators.id(P + part + "_" + index);
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCREEN
    // ═══════════════════════════════════════════════════════════

    public void clickAddButton() {
        tapRealistic(ADD_BTN, "Add button on the Operator Team list", 10);
        if (!elementUtils.waitForPresence(ADD_POPUP, 15)) {
            throw new IllegalStateException("Add New Operator Team popup did not open");
        }
    }

    public boolean isListScreenDisplayed() {
        return elementUtils.waitForPresence(ADD_BTN, 15);
    }

    public boolean isAddButtonVisible()    { return elementUtils.waitForPresence(ADD_BTN, 5); }
    public boolean isSearchButtonVisible() { return elementUtils.waitForPresence(SEARCH_BTN, 5); }

    public boolean hasSortOrFilterButton() {
        return !findAll(Locators.BOTTOM_BAR_SORT).isEmpty() || !findAll(Locators.BOTTOM_BAR_FILTER).isEmpty();
    }

    public boolean verifyReturnedToList() {
        return poll(15, this::isOnTeamList, Boolean::booleanValue);
    }

    private boolean isOnTeamList() {
        if (!findAll(ADD_POPUP).isEmpty() || !findAll(EDIT_POPUP).isEmpty()
                || !findAll(VIEW_POPUP).isEmpty() || !findAll(EXIT_ALERT).isEmpty()) {
            return false;
        }
        return !findAll(ROW_DESC).isEmpty() || !findAll(ADD_BTN).isEmpty() || !findAll(SEARCH_BTN).isEmpty()
                || !findAll(EDIT_TEXT).isEmpty();
    }

    public String headerText() {
        WebElement header = elementUtils.waitForFirst(LIST_HEADER, 10);
        return header == null ? null : header.getAttribute("content-desc");
    }

    public int headerCount() {
        WebElement header = elementUtils.firstOrNull(LIST_HEADER);
        if (header == null) return -1;
        try {
            String[] lines = header.getAttribute("content-desc").split("\n");
            return lines.length > 1 ? Integer.parseInt(lines[1].trim()) : -1;
        } catch (Exception unreadable) {
            return -1;
        }
    }

    public int waitForHeaderCount(Predicate<Integer> done, int timeoutSecs) {
        return poll(timeoutSecs, this::headerCount, done);
    }

    /** The header count once the list behind it has loaded (see BasePage.settledHeaderCount). */
    public int settledCount() {
        return settledHeaderCount("Operator Team", this::headerCount, ROW_DESC, 10);
    }

    public List<TeamRow> renderedRows() {
        List<TeamRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROW_DESC)) {
            try {
                TeamRow parsed = TeamRow.parse(row.getAttribute("content-desc"));
                if (parsed != null) rows.add(parsed);
            } catch (Exception rebuilt) {
                return poll(3, this::renderedRowsStrict, r -> true);
            }
        }
        return rows;
    }

    private List<TeamRow> renderedRowsStrict() {
        List<TeamRow> rows = new ArrayList<>();
        for (WebElement row : findAll(ROW_DESC)) {
            try {
                rows.add(TeamRow.parse(row.getAttribute("content-desc")));
            } catch (Exception rebuiltAgain) {
                throw new IllegalStateException("The Operator Team list kept rebuilding while it was being read");
            }
        }
        return rows;
    }

    public List<TeamRow> waitForRows(Predicate<List<TeamRow>> done, int timeoutSecs) {
        return poll(timeoutSecs, this::renderedRows, done);
    }

    public WebElement rowElementByName(String name, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            for (WebElement row : findAll(ROW_DESC)) {
                try {
                    TeamRow parsed = TeamRow.parse(row.getAttribute("content-desc"));
                    if (parsed != null && name.equals(parsed.name())) return row;
                } catch (Exception rebuilt) {
                    return null;
                }
            }
            return null;
        }, row -> row != null);
    }

    // ═══════════════════════════════════════════════════════════
    //  SEARCH + ROW ACTIONS
    // ═══════════════════════════════════════════════════════════

    public void enterSearchText(String text) { searchUtils.typeSearchText(text); }

    public boolean recordExists(String name) {
        searchUtils.ensureSearchClosed();
        searchUtils.searchRecord(name);
        boolean found = rowElementByName(name, 15) != null;
        searchUtils.ensureSearchClosed();
        return found;
    }

    public void clickRecordByName(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) throw new NoSuchElementException("Operator Team not found in list: " + name);
        actionHelper.tapElementRealistic(row);
    }

    public void doubleTapRecordByName(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) throw new NoSuchElementException("Operator Team not found in list: " + name);
        doubleClickGestureElement(row);
    }

    public void swipeRecordRightToLeft(String name) {
        WebElement row = rowElementByName(name, 10);
        if (row == null) throw new NoSuchElementException("Operator Team not found to swipe: " + name);
        swipeRightToLeft(row);
        if (elementUtils.waitForPresence(ROW_EDIT, 3)) return;
        WebElement again = rowElementByName(name, 5);
        if (again == null) throw new IllegalStateException("Operator Team row '" + name + "' vanished after the first swipe");
        swipeRightToLeft(again);
    }

    public void clickEditOnSwipedRow() {
        tapRealistic(ROW_EDIT, "Edit action on the swiped Operator Team row", 10);
        if (!elementUtils.waitForPresence(EDIT_POPUP, 15)) {
            throw new IllegalStateException("Edit Operator Team popup did not open after tapping Edit");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — TEXT FIELDS
    // ═══════════════════════════════════════════════════════════

    public enum Field {
        CODE(CODE_FIELD, CODE_HINT), NAME(NAME_FIELD, NAME_HINT), DESCRIPTION(DESC_FIELD, DESC_HINT);

        final By locator;
        public final String hint;

        Field(By locator, String hint) {
            this.locator = locator;
            this.hint = hint;
        }
    }

    public String type(Field field, String value) {
        keyboardUtils.clearAndType(required(field.locator, field.name() + " field", 10), value);
        return value(field);
    }

    public void clear(Field field) {
        keyboardUtils.clearField(required(field.locator, field.name() + " field", 10));
        String left = value(field);
        if (!left.isEmpty()) {
            throw new IllegalStateException(field.name() + " could not be cleared, it still holds: " + left);
        }
    }

    public String value(Field field) {
        String text = required(field.locator, field.name() + " field", 10).getText();
        return text == null ? "" : text;
    }

    public String hint(Field field) {
        return required(field.locator, field.name() + " field", 10).getAttribute("hint");
    }

    public String waitForHint(Field field, Predicate<String> done, int timeoutSecs) {
        String hint = poll(timeoutSecs, () -> hint(field), done);
        if (done.test(hint)) return hint;
        blurActiveField();
        return poll(3, () -> hint(field), done);
    }

    public boolean isReadOnly(Field field) {
        WebElement element = required(field.locator, field.name() + " field", 10);
        return !element.isEnabled() && !"android.widget.EditText".equals(element.getAttribute("className"));
    }

    public void tap(Field field) {
        tapRealistic(field.locator, field.name() + " field", 10);
    }

    public String popupTeamId() {
        WebElement id = elementUtils.waitForFirst(TEAM_ID, 10);
        return id == null ? null : id.getAttribute("content-desc");
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP — STATIC TEXT
    // ═══════════════════════════════════════════════════════════

    public boolean isTextShown(String text) {
        return elementUtils.waitForPresence(AppiumBy.accessibilityId(text), 5);
    }

    public boolean isMembersSectionMarkedMandatory() {
        WebElement label = elementUtils.waitForFirst(AppiumBy.accessibilityId("Add Team Members"), 5);
        if (label == null) return false;
        Rectangle l = label.getRect();
        for (WebElement star : findAll(MANDATORY_STAR)) {
            Rectangle s = star.getRect();
            int middle = s.getY() + s.getHeight() / 2;
            if (middle >= l.getY() && middle <= l.getY() + l.getHeight() && s.getX() >= l.getX()) return true;
        }
        return false;
    }

    /**
     * The number beside "Add Team Members". Older builds wrote it "(2)"; build 1.0.25 draws a badge reading "2" on the
     * label's row (probe, 26 Nov), so the badge is found by its place: a number on that row, right of the label.
     */
    public int memberCountLabel() {
        WebElement count = elementUtils.waitForFirst(MEMBER_COUNT, 1);
        if (count != null) return Integer.parseInt(count.getAttribute("content-desc").replaceAll("[^0-9]", ""));
        List<utilities.ScreenSnapshot.Node> nodes = utilities.ScreenSnapshot.read(driver);
        utilities.ScreenSnapshot.Node label = null;
        // "Add Team Members" in Add and Edit, "Team Members" in View
        for (utilities.ScreenSnapshot.Node n : nodes) if (n.desc().trim().matches("(Add )?Team Members")) label = n;
        if (label == null) return 0;
        for (utilities.ScreenSnapshot.Node n : nodes) {
            if (n.desc().trim().matches("[0-9]+") && n.left() >= label.right() && n.midY() >= label.top() && n.midY() <= label.bottom()) {
                return Integer.parseInt(n.desc().trim());
            }
        }
        return 0;
    }

    public int waitForMemberCountLabel(int expected, int timeoutSecs) {
        return poll(timeoutSecs, this::memberCountLabel, n -> n == expected);
    }

    // ═══════════════════════════════════════════════════════════
    //  TEAM MEMBERS
    // ═══════════════════════════════════════════════════════════

    public void clickAddMember() {
        int before = findAll(MEMBER_HEADERS).size();
        blurActiveField();
        tapRealistic(ADD_MEMBER, "Add Team Member button", 10);
        if (!elementUtils.waitForPresence(member("memberHeader", before), 8)) {
            throw new IllegalStateException("Tapping Add Team Member did not add member " + (before + 1));
        }
    }

    public int memberCount() {
        return findAll(MEMBER_HEADERS).size();
    }

    public Member member(int index) {
        WebElement header = required(member("memberHeader", index), "team member " + (index + 1), 8);
        return Member.parse(header.getAttribute("content-desc"));
    }

    public List<Member> members() {
        List<Member> out = new ArrayList<>();
        for (int i = 0; i < memberCount(); i++) out.add(member(i));
        return out;
    }

    public String leadButtonCaption(int index) {
        WebElement button = elementUtils.waitForFirst(Locators.id(P + "memberLeadBtn_" + index), 5);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean isLeadButtonEnabled(int index) {
        WebElement button = required(Locators.id(P + "memberLeadBtn_" + index), "Lead button of member " + (index + 1), 5);
        return button.isEnabled();
    }

    public void makeLead(int index) {
        tapControl(Locators.id(P + "memberLeadBtn_" + index), member("memberLeadBtn", index),
                "Make team lead on member " + (index + 1), 8);
        Member now = poll(5, () -> member(index), Member::lead);
        if (!now.lead()) {
            throw new IllegalStateException("Member " + (index + 1) + " did not become Team lead: " + now);
        }
    }

    public void removeMember(int index) {
        int before = memberCount();
        tapControl(Locators.id(P + "memberRemoveBtn_" + index), member("memberRemoveBtn", index),
                "Remove on member " + (index + 1), 8);
        int after = poll(5, this::memberCount, n -> n == before - 1);
        if (after != before - 1) {
            throw new IllegalStateException("Removing member " + (index + 1) + " left " + after + " members, expected " + (before - 1));
        }
    }

    public boolean anyRemoveButton() {
        return !findAll(MEMBER_REMOVES).isEmpty();
    }

    public boolean isAddMemberButtonPresent() {
        return !findAll(ADD_MEMBER).isEmpty();
    }

    public void expandMember(int index) {
        WebElement expand = required(Locators.id(P + "memberExpandBtn_" + index), "expand on member " + (index + 1), 8);
        if ("Collapse".equals(expand.getAttribute("content-desc"))) return;
        actionHelper.tapElementRealistic(expand);
        if (!elementUtils.waitForPresence(member("memberOperatorField", index), 5)) {
            throw new IllegalStateException("Member " + (index + 1) + " did not expand");
        }
    }

    private WebElement memberField(String part, int index) {
        WebElement field = elementUtils.waitForFirst(member(part, index), 3);
        if (field == null) {
            expandMember(index);
            field = required(member(part, index), part + " of member " + (index + 1), 5);
        }
        return field;
    }

    public String memberFieldValue(String part, int index) {
        String desc = memberField(part, index).getAttribute("content-desc");
        String[] lines = desc == null ? new String[0] : desc.split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    /** What a member's Level reads before an operator is picked, and for an operator that has no Level. */
    public static final String NO_LEVEL = "No Level";

    /**
     * Build 1.0.25 (26 Nov, probed): a member's Level is no longer picked in the team. It reads "Level / No Level"
     * until an operator is picked, then that operator's own Level (set on the Operator form), e.g. "Level / Senior".
     * Waits up to 3 s for it to leave "No Level"; returns what it then shows ("No Level" for an operator with none,
     * "" when the field is missing).
     */
    public String levelFilledFromOperator(int index) {
        String level = poll(3, () -> memberFieldValue("memberLevelField", index), v -> !v.isEmpty() && !NO_LEVEL.equals(v));
        return level != null ? level : memberFieldValue("memberLevelField", index);
    }

    /** Build 1.0.25: the member's Level is drawn greyed with clickable="false" (enabled stays "true"). */
    public boolean isMemberFieldTappable(String part, int index) {
        return "true".equals(memberField(part, index).getAttribute("clickable"));
    }

    public boolean doesTappingOpenMemberMenu(String part, int index) {
        actionHelper.tapElementRealistic(memberField(part, index));
        boolean opened = elementUtils.waitForPresence(MENU_SCRIM, 3);
        if (opened) closeMenu();
        return opened;
    }

    public boolean memberFieldShowsError(String part, int index) {
        WebElement field = memberField(part, index);
        String desc = field.getAttribute("content-desc");
        if (desc != null && desc.contains(REQUIRED)) return true;
        Rectangle f = field.getRect();
        for (WebElement message : findAll(ERROR_TEXT)) {
            Rectangle m = message.getRect();
            if (m.getY() >= f.getY() + f.getHeight() - 4 && m.getY() <= f.getY() + f.getHeight() + 60
                    && m.getX() < f.getX() + f.getWidth() && m.getX() + m.getWidth() > f.getX()) {
                return true;
            }
        }
        return false;
    }

    public boolean waitForMemberFieldError(String part, int index, int timeoutSecs) {
        return poll(timeoutSecs, () -> memberFieldShowsError(part, index), Boolean::booleanValue);
    }

    public List<String> openMemberMenu(String part, int index) {
        blurActiveField();
        WebElement field = memberField(part, index);
        actionHelper.tapElementRealistic(field);
        if (!elementUtils.waitForPresence(MENU_SCRIM, 8)) {
            throw new IllegalStateException("The " + part + " menu of member " + (index + 1) + " did not open");
        }
        List<String> options = new ArrayList<>();
        for (WebElement option : findAll(MENU_OPTIONS)) {
            String desc = option.getAttribute("content-desc");
            if (desc != null && !desc.isEmpty()) options.add(desc);
        }
        if (options.isEmpty()) {
            throw new IllegalStateException("The " + part + " menu of member " + (index + 1) + " offers no options");
        }
        return options;
    }

    public void closeMenu() {
        int top = Integer.MAX_VALUE;
        for (WebElement option : findAll(MENU_OPTIONS)) {
            String desc = option.getAttribute("content-desc");
            if (desc != null && !desc.isEmpty()) top = Math.min(top, option.getRect().getY());
        }
        int width = driver.manage().window().getSize().getWidth();
        int y = top == Integer.MAX_VALUE ? 300 : Math.max(250, top - 120);
        actionHelper.tapAtRealistic(width / 2, y);
        if (!elementUtils.waitForAbsence(MENU_SCRIM, 8)) {
            throw new IllegalStateException("The member menu stayed open after tapping outside it");
        }
    }

    public String pickMenuOption(String part, int index, int position) {
        List<String> options = openMemberMenu(part, index);
        if (position >= options.size()) {
            throw new IllegalStateException("The " + part + " menu offers " + options.size() + " options; position "
                    + (position + 1) + " does not exist: " + options);
        }
        return choose(part, index, position);
    }

    public String pickMenuOptionLabelled(String part, int index, String label) {
        List<String> options = openMemberMenu(part, index);
        int position = options.indexOf(label);
        if (position < 0) {
            closeMenu();
            throw new IllegalStateException("The " + part + " menu of member " + (index + 1) + " does not offer '" + label + "': " + options);
        }
        return choose(part, index, position);
    }

    public void collapseMember(int index) {
        WebElement toggle = required(Locators.id(P + "memberExpandBtn_" + index), "expand/collapse on member " + (index + 1), 8);
        if ("Expand".equals(toggle.getAttribute("content-desc"))) return;
        actionHelper.tapElementRealistic(toggle);
        if (!elementUtils.waitForAbsence(member("memberOperatorField", index), 5)) {
            throw new IllegalStateException("Member " + (index + 1) + " did not collapse");
        }
    }

    public boolean isMemberFieldPresent(String part, int index) {
        return !findAll(member(part, index)).isEmpty();
    }

    public String pickMenuOptionNotIn(String part, int index, Collection<String> taken) {
        List<String> options = openMemberMenu(part, index);
        for (int i = 0; i < options.size(); i++) {
            if (!taken.contains(options.get(i))) return choose(part, index, i);
        }
        throw new IllegalStateException("Every " + part + " the menu offers is already in the team: " + options);
    }

    private String choose(String part, int index, int position) {
        List<WebElement> options = new ArrayList<>();
        for (WebElement option : findAll(MENU_OPTIONS)) {
            String desc = option.getAttribute("content-desc");
            if (desc != null && !desc.isEmpty()) options.add(option);
        }
        WebElement chosen = options.get(position);
        String label = chosen.getAttribute("content-desc");
        actionHelper.tapElementRealistic(chosen);
        if (!elementUtils.waitForAbsence(MENU_SCRIM, 8)) {
            throw new IllegalStateException("The " + part + " menu stayed open after choosing '" + label + "'");
        }
        String landed = poll(5, () -> memberFieldValue(part, index), label::equals);
        if (!label.equals(landed)) {
            throw new IllegalStateException("Chose '" + label + "' for the " + part + " of member " + (index + 1)
                    + " but the field shows '" + landed + "'");
        }
        return label;
    }

    // ═══════════════════════════════════════════════════════════
    //  SUBMIT / SAVE / CLOSE
    // ═══════════════════════════════════════════════════════════

    public void clickSubmitButton() {
        blurActiveField();
        tapRealistic(SUBMIT_BTN, "Submit/Save button", 10);
    }

    public void clickSubmitButtonMultipleTimes() {
        blurActiveField();
        WebElement submit = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        if (submit == null) submit = required(SUBMIT_BTN, "Submit/Save button", 5);
        doubleClickGestureElement(submit);
    }

    public String formButtonCaption() {
        WebElement button = elementUtils.waitForFirst(SUBMIT_BTN, 10);
        return button == null ? null : button.getAttribute("content-desc");
    }

    public boolean isFormButtonPresent() {
        return elementUtils.isPresent(SUBMIT_BTN);
    }

    public boolean isCloseButtonVisible() {
        return elementUtils.waitForPresence(CLOSE_BTN, 5);
    }

    public void clickCloseButton() {
        if (keyboardUtils.isKeyboardVisible()) keyboardUtils.dismissKeyboardWithoutBack();
        if (elementUtils.isPresent(BANNER) && !elementUtils.waitForAbsence(BANNER, 15)) {
            throw new IllegalStateException("A banner stayed over the popup for 15 s, so its Close X could not be reached");
        }
        for (int attempt = 1; attempt <= 2; attempt++) {
            tapRealistic(CLOSE_BTN, "popup Close (X)", 10);
            if (poll(3, () -> isExitAlertPresentNow() || !isAnyPopupOpen(), Boolean::booleanValue)) return;
        }
        throw new IllegalStateException("Two taps on the popup's Close X neither closed it nor raised the Confirmation Alert");
    }

    public boolean isBannerShown(String message) {
        return elementUtils.waitForPresence(Locators.descriptionContaining(message), 8);
    }

    public boolean waitForBannerGone(String message, int timeoutSecs) {
        return elementUtils.waitForAbsence(Locators.descriptionContaining(message), timeoutSecs);
    }

    // ═══════════════════════════════════════════════════════════
    //  EXIT CONFIRMATION
    // ═══════════════════════════════════════════════════════════

    public boolean isExitAlertDisplayed(int timeoutSecs) { return elementUtils.waitForPresence(EXIT_ALERT, timeoutSecs); }
    public boolean isExitAlertMessageShown()            { return elementUtils.isPresent(EXIT_ALERT_TEXT); }
    public boolean isExitAlertPresentNow()              { return elementUtils.isPresent(EXIT_ALERT); }
    public boolean waitForExitAlertGone(int timeoutSecs) { return elementUtils.waitForAbsence(EXIT_ALERT, timeoutSecs); }

    public void confirmExit() {
        tapRealistic(EXIT_CONFIRM, "'Yes, Exit' on the Confirmation Alert", 5);
        if (!elementUtils.waitForAbsence(EXIT_ALERT, 8)) {
            throw new IllegalStateException("The Confirmation Alert stayed open after 'Yes, Exit'");
        }
    }

    public void dismissExitAlert() {
        tapRealistic(EXIT_DISMISS, "the Confirmation Alert's close button", 5);
    }

    // ═══════════════════════════════════════════════════════════
    //  POPUP PRESENCE + READ-ONLY CHECKS
    // ═══════════════════════════════════════════════════════════

    public boolean isEditPopupOpenNow() { return elementUtils.isPresent(EDIT_POPUP); }

    public boolean isViewPopupDisplayed() { return elementUtils.waitForPresence(VIEW_POPUP, 10); }

    public int getViewPopupCount() { return findAll(VIEW_POPUP).size(); }

    public boolean isAnyPopupOpen() {
        return elementUtils.isPresent(ADD_POPUP) || elementUtils.isPresent(EDIT_POPUP) || elementUtils.isPresent(VIEW_POPUP);
    }

    public boolean waitForAllPopupsClosed(int timeoutSecs) {
        return !poll(timeoutSecs, this::isAnyPopupOpen, open -> !open);
    }

    public boolean areEditTextsAbsent() {
        return findAll(EDIT_TEXT).isEmpty();
    }

    public boolean isKeyboardShownWithin(int timeoutSecs) {
        return poll(timeoutSecs, keyboardUtils::isKeyboardVisible, Boolean::booleanValue);
    }

    // ═══════════════════════════════════════════════════════════
    //  SUCCESS SIGNALS
    // ═══════════════════════════════════════════════════════════

    public boolean waitForCreateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(ADD_POPUP, timeoutSecs);
    }

    public boolean waitForUpdateSuccess(int timeoutSecs) {
        return waitForPopupToGiveWayToList(EDIT_POPUP, timeoutSecs);
    }

    private boolean waitForPopupToGiveWayToList(By popup, int timeoutSecs) {
        boolean gone = poll(timeoutSecs, () -> findAll(popup).isEmpty() && findAll(SUBMIT_BTN).isEmpty(),
                Boolean::booleanValue);
        if (!gone) return false;
        keyboardUtils.dismissKeyboardWithoutBack();
        return verifyReturnedToList();
    }

    // ═══════════════════════════════════════════════════════════
    //  COMPOSITE — SETUP
    // ═══════════════════════════════════════════════════════════

    public record CreatedTeam(String name, String code, String operator, String level) {}

    public CreatedTeam createTeam() {
        return createTeam(null);
    }

    public CreatedTeam createTeam(String code) {
        String name = DataGenerator.randomOperatorTeamName();
        clickAddButton();
        if (code != null) {
            String codeLanded = type(Field.CODE, code);
            if (!code.equals(codeLanded)) {
                throw new IllegalStateException("Setup typed code '" + code + "' but Team Code holds '" + codeLanded + "'");
            }
        }
        String landed = type(Field.NAME, name);
        if (!name.equals(landed)) {
            throw new IllegalStateException("Setup typed '" + name + "' but Team Name holds '" + landed + "'");
        }
        clickAddMember();
        String operator = pickMenuOption("memberOperatorField", 0, 0);
        String level = levelFilledFromOperator(0);
        if (level.isEmpty()) {
            throw new IllegalStateException("Setup: team member 1's Level stayed empty after operator '" + operator
                    + "' was picked (build 1.0.25 fills it with the operator's own Level)");
        }
        clickSubmitButton();
        if (!waitForCreateSuccess(45)) {
            throw new IllegalStateException("Setup failed: Operator Team '" + name + "' was not created");
        }
        return new CreatedTeam(name, code, operator, level);
    }

    // ═══════════════════════════════════════════════════════════
    //  NAVIGATION — ACCOUNT PREFERENCES, ROLES & LEVELS
    // ═══════════════════════════════════════════════════════════

    private static final By BACK_ARROW          = Locators.BACK_BUTTON;
    private static final By ACCOUNT_PREFERENCES = Locators.ACCOUNT_PREFERENCES_HEADER;
    private static final By ROLES_LEVELS_ROW    = AppiumBy.accessibilityId("Roles & Levels");
    private static final By ROLES_LEVELS_HEADER = Locators.descriptionStartingWith("Roles and Levels\n");
    private static final By ROLE_ROWS           = Locators.descriptionMatching("(?s)#DRLA[0-9]+\n.*");
    private static final By VIEW_ROLE           = AppiumBy.accessibilityId("View Role");
    private static final By ROLE_LEVEL_HEADERS  = Locators.idMatching("prrRoleLevelsForm_levelHeader_[0-9]+");
    private static final By ROLE_CLOSE          = Locators.id("prrRoleTitle_closeBtn");
    private static final By END_OF_LIST         = AppiumBy.accessibilityId("End Of List");
    private static final By ROW_CARDS           = Locators.idMatching("prrOperatorTeamWidget_card_.*");

    private static final By SUCCESS_BANNER = Locators.descriptionStartingWith("Success");

    public void goBackToAccountPreferences() {
        for (By banner : List.of(BANNER, SUCCESS_BANNER)) {
            if (elementUtils.isPresent(banner) && !elementUtils.waitForAbsence(banner, 15)) {
                throw new IllegalStateException("A banner stayed over the back arrow for 15 s");
            }
        }
        tapRealistic(BACK_ARROW, "the list's back arrow", 10);
        if (elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 6)) return;
        if (elementUtils.isPresent(BACK_ARROW)) {
            tapRealistic(BACK_ARROW, "the list's back arrow (second tap)", 5);
            if (elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 10)) return;
        }
        throw new IllegalStateException("The back arrow did not return to Account Preferences. On screen: " + labelsOnScreen());
    }

    public boolean isOnOperatorTeamList() {
        return elementUtils.isPresent(ADD_BTN) || elementUtils.isPresent(LIST_HEADER);
    }

    public void returnToOperatorTeamList() {
        for (int step = 0; step < 4 && !elementUtils.isPresent(ACCOUNT_PREFERENCES); step++) {
            WebElement back = elementUtils.waitForFirst(BACK_ARROW, 5);
            if (back == null) break;
            actionHelper.tapElementRealistic(back);
            elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 6);
        }
        if (!elementUtils.isPresent(ACCOUNT_PREFERENCES)) {
            throw new IllegalStateException("Could not get back to Account Preferences. On screen: " + labelsOnScreen());
        }
        new pageObject.configurations.users.UserCreatePage(driver).clickOnFeature("Operator Team");
        if (!elementUtils.waitForPresence(ADD_BTN, 15)) {
            throw new IllegalStateException("Operator Team list did not open. On screen: " + labelsOnScreen());
        }
    }

    private String labelsOnScreen() {
        List<String> labels = new ArrayList<>();
        for (WebElement e : findAll(Locators.descriptionMatching(".+"))) {
            try {
                String d = e.getAttribute("content-desc");
                if (!d.contains("notification") && labels.size() < 15) labels.add(d.replace("\n", " / "));
            } catch (Exception stale) {
                return String.join(" | ", labels);
            }
        }
        return String.join(" | ", labels);
    }

    public boolean isAccountPreferencesDisplayed() {
        return elementUtils.waitForPresence(ACCOUNT_PREFERENCES, 10);
    }

    public void openRolesAndLevels() {
        WebElement row = elementUtils.waitForFirst(ROLES_LEVELS_ROW, 3);
        Dimension size = driver.manage().window().getSize();
        for (int i = 0; i < 5 && row == null; i++) {
            dragFromTo(size.getWidth() / 2, (int) (size.getHeight() * 0.75), size.getWidth() / 2, (int) (size.getHeight() * 0.45));
            row = elementUtils.waitForFirst(ROLES_LEVELS_ROW, 2);
        }
        if (row == null) throw new NoSuchElementException("No 'Roles & Levels' row under Account Preferences");
        actionHelper.tapElementRealistic(row);
        if (!elementUtils.waitForPresence(ROLES_LEVELS_HEADER, 15)) {
            throw new IllegalStateException("Roles & Levels did not open");
        }
    }

    public int roleCount() {
        return this.<Integer>poll(10, () -> findAll(ROLE_ROWS).size(), n -> n > 0);
    }

    public List<String> readSkillLevelsOfAllRoles() {
        List<String> levels = new ArrayList<>();
        int roles = roleCount();
        for (int r = 0; r < roles; r++) {
            List<WebElement> rows = findAll(ROLE_ROWS);
            if (r >= rows.size()) throw new IllegalStateException("Role " + (r + 1) + " is no longer on screen");
            actionHelper.tapElementRealistic(rows.get(r));
            if (!elementUtils.waitForPresence(VIEW_ROLE, 10)) throw new IllegalStateException("View Role did not open for role " + (r + 1));
            List<WebElement> headers = poll(8, () -> findAll(ROLE_LEVEL_HEADERS), h -> !h.isEmpty());
            if (headers.isEmpty()) throw new IllegalStateException("Role " + (r + 1) + " shows no skill levels");
            for (WebElement header : headers) {
                String[] lines = header.getAttribute("content-desc").split("\n");
                if (lines.length < 2) throw new IllegalStateException("Unreadable skill level: " + header.getAttribute("content-desc"));
                levels.add(lines[1].trim());
            }
            tapRealistic(ROLE_CLOSE, "View Role close", 5);
            if (!elementUtils.waitForAbsence(VIEW_ROLE, 8)) throw new IllegalStateException("View Role did not close");
        }
        return levels;
    }

    // ═══════════════════════════════════════════════════════════
    //  LIST SCROLLING
    // ═══════════════════════════════════════════════════════════

    public java.util.Set<String> scrollToEndCollectingIds() {
        java.util.Set<String> seen = new java.util.LinkedHashSet<>();
        for (int step = 0; step < 60; step++) {
            for (TeamRow row : renderedRows()) seen.add(row.id());
            if (elementUtils.isPresent(END_OF_LIST)) {
                for (TeamRow row : renderedRows()) seen.add(row.id());
                return seen;
            }
            List<WebElement> cards = findAll(ROW_CARDS);
            if (cards.isEmpty()) throw new IllegalStateException("The Operator Team list renders no cards to scroll");
            Rectangle last = cards.get(cards.size() - 1).getRect();
            int x = last.getX() + last.getWidth() / 2;
            dragFromTo(x, last.getY() + last.getHeight() / 2, x, 450);
        }
        throw new IllegalStateException("'End Of List' never appeared after 60 drags; saw " + seen.size() + " teams");
    }

    public boolean isEndOfListShown() {
        return elementUtils.waitForPresence(END_OF_LIST, 5);
    }

    public void scrollListToTop() {
        Dimension size = driver.manage().window().getSize();
        for (int step = 0; step < 60; step++) {
            if (elementUtils.isPresent(LIST_HEADER)) return;
            dragFromTo(size.getWidth() / 2, 500, size.getWidth() / 2, (int) (size.getHeight() * 0.85));
        }
        throw new IllegalStateException("The Operator Team list header never came back after 60 drags");
    }

    // ═══════════════════════════════════════════════════════════
    //  MACHINE — OPERATOR TEAM SUBSCRIPTION
    // ═══════════════════════════════════════════════════════════

    private static final By TEAM_SUB_OPTION  = Locators.id("confBottomSheet_operatorTeam");
    private static final By TEAM_SUB_TITLE   = Locators.descriptionStartingWith("Operator Team Subscription");
    private static final By TEAM_SUB_ADD     = Locators.id("operatorTeamPopup_addBtn");
    private static final By TEAM_SUB_CLOSE   = Locators.POPUP_TITLE_CLOSE;
    private static final By TEAM_SHEET_TITLE = Locators.descriptionStartingWith("Select Operator Teams");
    private static final By TEAM_SHEET_SEARCH = Locators.id("machineSubsList_searchField");
    private static final By TEAM_SHEET_ROWS  = Locators.idMatching("machineSubsList_itemTile_opteam_.*");

    public boolean isActionMenuOptionOffered(String label) {
        return elementUtils.waitForPresence(AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\"confBottomSheet_.*\").description(\"" + label + "\")"), 8);
    }

    public void openOperatorTeamSubscription() {
        tapRealistic(TEAM_SUB_OPTION, "'Operator Team' in Action Menus", 8);
        if (!elementUtils.waitForPresence(TEAM_SUB_TITLE, 10) || !elementUtils.waitForPresence(TEAM_SUB_ADD, 10)) {
            throw new IllegalStateException("Operator Team Subscription did not open from Action Menus");
        }
    }

    public boolean isOperatorTeamSubscriptionDisplayed() {
        return elementUtils.waitForPresence(TEAM_SUB_TITLE, 10) && elementUtils.waitForPresence(TEAM_SUB_ADD, 10);
    }

    public void clickOperatorTeamSubscriptionAdd() {
        tapRealistic(TEAM_SUB_ADD, "the '+' in Operator Team Subscription", 8);
        if (!elementUtils.waitForPresence(TEAM_SHEET_TITLE, 10)) {
            throw new IllegalStateException("'Select Operator Teams' did not open after '+'");
        }
    }

    public boolean isSelectTeamsSheetDisplayed() {
        return elementUtils.waitForPresence(TEAM_SHEET_TITLE, 10) && elementUtils.waitForPresence(TEAM_SHEET_SEARCH, 5);
    }

    public void searchSelectTeamsSheet(String text) {
        WebElement field = required(TEAM_SHEET_SEARCH, "the Select Operator Teams search field", 8);
        keyboardUtils.clearAndType(field, text);
        String landed = required(TEAM_SHEET_SEARCH, "the Select Operator Teams search field", 5).getText();
        if (!text.equals(landed)) {
            throw new IllegalStateException("Typed '" + text + "' into the sheet search but it holds '" + landed + "'");
        }
        keyboardUtils.dismissKeyboardWithoutBack();
    }

    public List<String> selectTeamsSheetRows(Predicate<List<String>> done, int timeoutSecs) {
        return poll(timeoutSecs, () -> {
            List<String> rows = new ArrayList<>();
            for (WebElement row : findAll(TEAM_SHEET_ROWS)) {
                try { rows.add(row.getAttribute("content-desc")); } catch (Exception rebuilt) { return new ArrayList<String>(); }
            }
            return rows;
        }, done);
    }

    public void dismissSelectTeamsSheet() {
        WebElement title = required(TEAM_SHEET_TITLE, "the Select Operator Teams title", 5);
        int y = Math.max(200, title.getRect().getY() - 80);
        actionHelper.tapAtRealistic(driver.manage().window().getSize().getWidth() / 2, y);
        if (!elementUtils.waitForAbsence(TEAM_SHEET_TITLE, 8)) {
            throw new IllegalStateException("'Select Operator Teams' stayed open after tapping above it");
        }
    }

    public boolean waitForSelectTeamsSheetClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(TEAM_SHEET_TITLE, timeoutSecs);
    }

    public void closeOperatorTeamSubscription() {
        tapRealistic(TEAM_SUB_CLOSE, "Operator Team Subscription close", 8);
    }

    public boolean waitForOperatorTeamSubscriptionClosed(int timeoutSecs) {
        return elementUtils.waitForAbsence(TEAM_SUB_TITLE, timeoutSecs);
    }
}

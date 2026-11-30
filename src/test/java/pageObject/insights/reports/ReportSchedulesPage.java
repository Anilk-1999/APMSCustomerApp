package pageObject.insights.reports;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import io.appium.java_client.android.AndroidDriver;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Report > Schedules: the list of report schedules (reportSchedule_item_&lt;id&gt;, "#RSA0007\nvyvy\nProduction
 * Summary\n&lt;email note&gt;"), the "+" (reportsPage_addScheduleBtn), the form "Add / Edit / View Schedule Report"
 * (addNewSchedule_*: name, Category, Sub Category, Machine / Product / Operator, Email Frequency with its note, Filter,
 * User Subscription with its users), the user picker (userSubscription_*), and a row's swipe: Edit and Delete with
 * the "Delete Confirmation" dialog (reportDelete_*).
 */
public class ReportSchedulesPage extends ReportsPage {

    private static final Pattern ROW = Pattern.compile("reportSchedule_item_(\\d+)");
    private static final String ADD = "reportsPage_addScheduleBtn";
    private static final String NAME = "addNewSchedule_nameField";
    private static final String CATEGORY = "addNewSchedule_categoryDropdown";
    private static final String SUB_CATEGORY = "addNewSchedule_subCategoryDropdown";
    private static final String ENTITY = "addNewSchedule_entityDropdown";
    private static final String FREQUENCY = "addNewSchedule_emailFrequencyDropdown";
    private static final String FILTER = "addNewSchedule_filterBtn";
    private static final String ADD_USER = "addNewSchedule_addUserBtn";
    private static final String USERS_ERROR = "addNewSchedule_usersError";
    private static final String SUBMIT = "addNewSchedule_submitBtn";
    private static final String CLOSE = "addNewSchedule_closeBtn";
    private static final Pattern REMOVE_USER = Pattern.compile("addNewSchedule_removeUserBtn_\\d+");
    private static final String PICKER_SEARCH = "userSubscription_searchField";
    private static final Pattern PICKER_ROW = Pattern.compile("userSubscription_userItem_(\\d+)");
    private static final String PICKER_ADD = "userSubscription_addSelectedUsersBtn";
    private static final String DELETE_DIALOG_CLOSE = "reportDelete_closeBtn";
    private static final String DELETE_DIALOG_DELETE = "reportDelete_deleteBtn";
    private static final String REQUIRED = "This field is required";
    private static final Pattern NUMBER = Pattern.compile("#RSA\\d+");
    private static final String NOTE_START = "An email will be sent";

    public ReportSchedulesPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════

    /** A row of the list: its record id (from its resource id), number, name, report category and email note. */
    public record Row(String id, String number, String name, String category, String note) {
    }

    private static Row row(Node item, List<Node> nodes) {
        Matcher m = ROW.matcher(item.id());
        if (!m.matches()) return null;
        // the row's text sits on an unnamed node over the same box
        for (Node n : nodes) {
            if (!n.id().isEmpty() || !n.box().equals(item.box()) || !n.desc().startsWith("#")) continue;
            String[] lines = n.desc().split("\n");
            return new Row(m.group(1), lines[0].trim(), lines.length > 1 ? lines[1].trim() : "", lines.length > 2 ? lines[2].trim() : "",
                    lines.length > 3 ? lines[3].trim() : "");
        }
        return new Row(m.group(1), "", "", "", "");
    }

    /** Every row of the list, read from its top to its end (rows the screen cuts are read when they show whole). */
    public List<Row> rows() {
        Map<String, Row> all = new LinkedHashMap<>();
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 15; drag++) {
            List<Node> nodes = snapshot();
            String before = "";
            for (Node n : nodes) {
                if (!ROW.matcher(n.id()).matches()) continue;
                before += n.id() + "@" + n.top() + ";";
                Row r = row(n, nodes);
                if (r != null && (n.box().getHeight() >= 200 || !all.containsKey(r.id()))) all.put(r.id(), r);
            }
            if (before.isEmpty()) break;
            pointerDrag(30, (int) (height * 0.85), (int) (height * 0.50));
            List<Node> after = snapshot();
            String now = "";
            for (Node n : after) if (ROW.matcher(n.id()).matches()) now += n.id() + "@" + n.top() + ";";
            if (now.equals(before)) break;
        }
        scrollListToTop();
        return new ArrayList<>(all.values());
    }

    private void scrollListToTop() {
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 15; drag++) {
            String before = position(snapshot());
            pointerDrag(30, (int) (height * 0.45), (int) (height * 0.85));
            if (position(lookAfterDrag(before)).equals(before)) return;
        }
    }

    public boolean isListShown(int seconds) {
        return elementUtils.waitUntilTrue("the Schedules list", seconds, () -> {
            List<Node> nodes = snapshot();
            return byId(nodes, ADD) != null && byId(nodes, CLOSE) == null;
        });
    }

    /** The row of the schedule with this name, read from the list (null when the list has none). */
    public Row rowNamed(String name) {
        for (Row r : rows()) if (r.name().equals(name)) return r;
        return null;
    }

    /** Brings the row on screen whole and returns its node. */
    private Node rowNode(String id) {
        String rowId = "reportSchedule_item_" + id;
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 15; drag++) {
            Node n = byId(snapshot(), rowId);
            if (n != null && n.box().getHeight() >= 200 && n.bottom() < height - 40) return n;
            String before = position(snapshot());
            pointerDrag(30, (int) (height * 0.85), (int) (height * 0.55));
            if (position(lookAfterDrag(before)).equals(before)) break;
        }
        throw new NoSuchElementException("Schedules list: no whole row " + rowId + ". On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  THE FORM
    // ═══════════════════════════════════════════════════════

    public void clickAdd() {
        Node add = byId(snapshot(), ADD);
        if (add == null) throw new NoSuchElementException("Schedules tab: no \"+\" (" + ADD + "). On screen: " + visibleMessages());
        tapNode(add);
    }

    /** The open form's title ("Add Schedule Report", "Edit Schedule Report", "View Schedule Report"), "" when none is open. */
    public String formTitle(int seconds) {
        String[] title = {""};
        elementUtils.waitUntilTrue("the schedule form", seconds, () -> {
            List<Node> nodes = snapshot();
            Node close = byId(nodes, CLOSE);
            if (close == null) return false;
            for (Node n : nodes) {
                if (!n.id().isEmpty() || n.desc().isBlank()) continue;
                if (n.top() <= close.top() + 4 && n.bottom() >= close.bottom() - 4 && n.left() < close.left()) title[0] = n.desc().trim();
            }
            return !title[0].isEmpty();
        });
        return title[0];
    }

    /**
     * Types the name with the framework's typeInto (focus, clear, type, read back) - the keyboard is closed with a tap on
     * the form's title, never with Back.
     */
    public void typeName(String name) {
        String title = formTitle(3);
        if (title.isEmpty()) throw new IllegalStateException("No schedule form is open to type a name into. On screen: " + visibleMessages());
        inPopup(utilities.Locators.description(title), () -> typeInto(utilities.Locators.id(NAME), "the schedule name box", name));
    }

    /**
     * Types into the name box as a user does, with nothing read back in between: the box decides what it keeps (it
     * keeps 50 characters). The box is emptied first with typeInto and read back empty (select-all does not reach this
     * Flutter box: run 2, 2026-11-24, a 51st key went into the middle of the old name).
     */
    public void typeNameAsIs(String text) {
        typeName("");
        if (!name().isEmpty()) throw new IllegalStateException("The schedule name box kept \"" + name() + "\" after it was emptied");
        focusName(true);
        new org.openqa.selenium.interactions.Actions(driver).sendKeys(text).perform();
        closeKeyboardOnTitle();
    }

    /** Puts the cursor at the end of the name box and types more. */
    public void appendToName(String more) {
        focusName(true);
        new org.openqa.selenium.interactions.Actions(driver).sendKeys(org.openqa.selenium.Keys.END).sendKeys(more).perform();
        closeKeyboardOnTitle();
    }

    private void focusName(boolean atEnd) {
        List<Node> nodes = snapshot();
        Node field = byId(nodes, NAME);
        if (field == null) throw new NoSuchElementException("The schedule form has no name box (" + NAME + "). On screen: " + visibleMessages());
        // the Edit form is drawn off its tree too (re-check of 27 Nov: the tap missed the name box) - see formTopOffset
        if (atEnd) tapAtRealistic(field.right() - 20, field.midY() + formTopOffset(nodes));
        else tapFormNode(field);
        // runs have no on-screen keyboard (since 26 Nov), so the name box being focused is the sign the tap took
        // (emulator, 27 Nov: Edit's name box focused with its cursor, and no keyboard to wait for)
        if (!elementUtils.waitUntilTrue("the name box focused", 5, () -> keyboardUtils.isKeyboardVisible() || nameFocused())) {
            throw new IllegalStateException("A tap on the schedule name box did not focus it. On screen: " + visibleMessages());
        }
    }

    private boolean nameFocused() {
        org.openqa.selenium.WebElement name = elementUtils.firstOrNull(utilities.Locators.id(NAME));
        return name != null && "true".equals(name.getAttribute("focused"));
    }

    private void closeKeyboardOnTitle() {
        if (!keyboardUtils.isKeyboardVisible()) return;
        Node close = byId(snapshot(), CLOSE);
        if (close == null) throw new IllegalStateException("The schedule form went away while typing. On screen: " + visibleMessages());
        tapAtRealistic(close.left() / 2, close.midY());
        if (!elementUtils.waitUntilTrue("the keyboard closed", 5, () -> !keyboardUtils.isKeyboardVisible())) {
            throw new IllegalStateException("The keyboard stayed open after a tap on the schedule form's title");
        }
    }

    public String name() {
        Node field = byId(snapshot(), NAME);
        return field == null ? "" : field.text().trim();
    }

    public List<String> categoryOptions() {
        return optionsOf(CATEGORY, "the Category dropdown", false);
    }

    public void pickCategory(String category) {
        pick(CATEGORY, "the Category dropdown", category);
    }

    public List<String> subCategoryOptions() {
        return optionsOf(SUB_CATEGORY, "the Sub Category dropdown", false);
    }

    public void pickSubCategoryOfSchedule(String sub) {
        pick(SUB_CATEGORY, "the Sub Category dropdown", sub);
    }

    /** The kind the form asks for after the sub category ("Machine"), waited for up to 4 s; null when it asks none. */
    public String awaitEntityField(String subCategory) {
        String[] kind = {null};
        elementUtils.waitUntilTrue("the \"" + subCategory + "\" field", 4, () -> {
            Node field = byId(snapshot(), ENTITY);
            kind[0] = field == null ? null : fieldLabel(field);
            return subCategory.equals(kind[0]);
        });
        return kind[0];
    }

    public void pickEntityOfSchedule(String entity) {
        pick(ENTITY, "the " + awaitEntityField(fieldLabelOf(SUB_CATEGORY)) + " dropdown", entity);
    }

    private String fieldLabelOf(String id) {
        return fieldValue(byId(snapshot(), id));
    }

    public List<String> frequencyOptions() {
        return optionsOf(FREQUENCY, "the Email Frequency dropdown", false);
    }

    public void pickFrequency(String frequency) {
        pick(FREQUENCY, "the Email Frequency dropdown", frequency);
    }

    /** The values the form shows: field label -> value ("Category" -> "Downtime Summary"), "" for an empty field. */
    public Map<String, String> fields() {
        Map<String, String> fields = new LinkedHashMap<>();
        // the form draws its dropdowns a moment after its title and name (run 3, 2026-11-24: the second View read only
        // the name)
        List<Node>[] look = new List[1];
        elementUtils.waitUntilTrue("the schedule form's fields", 5, () -> {
            look[0] = snapshot();
            return byId(look[0], CATEGORY) != null && byId(look[0], FREQUENCY) != null;
        });
        // the machine / product / operator field comes last, once its list has loaded (full run 2026-11-24: the second
        // View read "Sub Category Machine" with no Machine field yet)
        String sub = fieldValue(byId(look[0], SUB_CATEGORY));
        if (!sub.isEmpty() && byId(look[0], ENTITY) == null && awaitEntityField(sub) != null) look[0] = snapshot();
        List<Node> nodes = look[0];
        fields.put("Name", name());
        for (String id : new String[] {CATEGORY, SUB_CATEGORY, ENTITY, FREQUENCY}) {
            Node f = byId(nodes, id);
            if (f != null) fields.put(fieldLabel(f), fieldValue(f));
        }
        return fields;
    }

    /** The note under Email Frequency ("An email will be sent every week with the previous week's data"), "" when none. */
    public String frequencyNote() {
        String[] note = {""};
        elementUtils.waitUntilTrue("the email frequency note", 3, () -> {
            for (Node n : snapshot()) if (n.desc().startsWith(NOTE_START)) note[0] = n.desc().trim();
            return !note[0].isEmpty();
        });
        return note[0];
    }

    /** The form's schedule number ("#RSA0009") on View and Edit, "" on Add. */
    public String number() {
        // the number reads " #RSA0009": its leading blank is not always a plain space, so it is found, not matched; it
        // shows a moment after the form's title
        String[] number = {""};
        // full run 2026-11-24: the Edit form showed its number later than 4 s once
        elementUtils.waitUntilTrue("the schedule's number on the form", 10, () -> {
            for (Node n : snapshot()) {
                String v = n.value().strip();
                Matcher m = NUMBER.matcher(v);
                if (v.length() < 20 && m.find()) number[0] = m.group();
            }
            return !number[0].isEmpty();
        });
        return number[0];
    }

    /** Whether the field takes a tap (Edit keeps Category, Sub Category and the machine fixed). */
    public boolean isFieldTappable(String label) {
        String id = switch (label) {
            case "Name" -> NAME;
            case "Category" -> CATEGORY;
            case "Sub Category" -> SUB_CATEGORY;
            case "Email Frequency" -> FREQUENCY;
            default -> ENTITY;
        };
        Node f = byId(snapshot(), id);
        if (f == null) throw new NoSuchElementException("The schedule form has no " + label + " field (" + id + "). On screen: " + visibleMessages());
        return f.clickable();
    }

    public boolean hasFilterButton() {
        return byId(snapshot(), FILTER) != null;
    }

    /** The schedule's filter: the "Sort, Filter & Column" sheet opens; its title is returned and it is applied as it is. */
    public String applyFilterAsItIs() {
        Node button = byId(snapshot(), FILTER);
        if (button == null) throw new NoSuchElementException("The schedule form has no Filter button (" + FILTER + "). On screen: " + visibleMessages());
        tapFormIcon(button);
        String[] title = {""};
        if (!elementUtils.waitUntilTrue("the schedule's filter sheet", 10, () -> {
            for (Node n : snapshot()) if (n.desc().contains("Filter") && n.desc().contains("Column") && n.id().isEmpty()) title[0] = n.desc().trim();
            return !title[0].isEmpty() && byId(snapshot(), "reportFilter_applyBtn") != null;
        })) throw new IllegalStateException("The schedule form's Filter button opened no sheet. On screen: " + visibleMessages());
        tapRequired(utilities.Locators.id("reportFilter_applyBtn"), "Apply on the schedule's filter sheet");
        if (!elementUtils.waitUntilTrue("the schedule form back", 8, () -> byId(snapshot(), "reportFilter_applyBtn") == null && byId(snapshot(), SUBMIT) != null)) {
            throw new IllegalStateException("The schedule form did not come back after Apply on its filter sheet. On screen: " + visibleMessages());
        }
        return title[0].replace("&amp;", "&");
    }

    // ── users ────────────────────────────────────────────────────────────────

    /** A user on the form: name and e-mail ("AM\nAnil Kumar M\n<e-mail>"). */
    public record User(String name, String email) {
    }

    public List<User> users() {
        List<User> users = new ArrayList<>();
        for (Node n : snapshot()) {
            String[] lines = n.desc().split("\n");
            if (n.id().isEmpty() && lines.length == 3 && lines[2].contains("@")) users.add(new User(lines[1].trim(), lines[2].trim()));
        }
        return users;
    }

    /** The number shown after "User Subscription". */
    public String userCount() {
        List<Node> nodes = snapshot();
        Node label = byDesc(nodes, "User Subscription");
        return countRightOf(nodes, label);
    }

    /**
     * The "+" of User Subscription, the picker searched with the first word of the user's name, the row whose e-mail is
     * the user's ticked, and "Add Selected Users".
     */
    public void addUser(String name, String email) {
        Node add = byId(snapshot(), ADD_USER);
        if (add == null) throw new NoSuchElementException("The schedule form has no User Subscription \"+\" (" + ADD_USER + "). On screen: " + visibleMessages());
        tapFormIcon(add);
        if (!elementUtils.waitUntilTrue("the User Subscription picker", 10, () -> byId(snapshot(), PICKER_SEARCH) != null)) {
            throw new IllegalStateException("The User Subscription \"+\" opened no picker. On screen: " + visibleMessages());
        }
        String word = name.split("\\s+")[0];
        tapNode(byId(snapshot(), PICKER_SEARCH));
        new org.openqa.selenium.interactions.Actions(driver).sendKeys(word).perform();
        // the keyboard is closed with a tap on the picker's heading, never with Back
        Node heading = null;
        for (Node n : snapshot()) if (n.desc().startsWith("User Subscription\n")) heading = n;
        if (heading != null) tapAtRealistic(heading.midX(), heading.top() + 40);
        elementUtils.waitUntilTrue("the keyboard closed", 5, () -> !keyboardUtils.isKeyboardVisible());
        Node[] row = {null};
        if (!elementUtils.waitUntilTrue("the picker row of " + email, 8, () -> {
            for (Node n : snapshot()) if (PICKER_ROW.matcher(n.id()).matches() && n.desc().contains(email)) row[0] = n;
            return row[0] != null && row[0].box().getHeight() >= 60;
        })) throw new NoSuchElementException("The User Subscription picker searched with \"" + word + "\" lists no user " + email + ". On screen: " + visibleMessages());
        // build 1.0.25 numbers the row and its tick box differently (row ..._userItem_24, box ..._userCheckbox_74 - re-check
        // of 27 Nov), so the box is the one inside the row
        Node box = null;
        for (Node n : snapshot()) {
            if (n.id().startsWith("userSubscription_userCheckbox_") && n.midY() >= row[0].top() && n.midY() <= row[0].bottom()) box = n;
        }
        if (box == null) throw new NoSuchElementException("The User Subscription picker row of " + email + " has no tick box. On screen: " + visibleMessages());
        tapNode(box);
        Node rowNode = row[0];
        // the box is found again by place each time (its number can change once ticked); the picker's "Clear", shown
        // only while something is selected, counts too (re-check of 27 Nov: ticked, "Deselect All" and "Clear" shown)
        if (!elementUtils.waitUntilTrue("the user ticked", 5, () -> {
            List<Node> now = snapshot();
            for (Node n : now) {
                if (n.id().startsWith("userSubscription_userCheckbox_") && n.midY() >= rowNode.top() && n.midY() <= rowNode.bottom() && n.checked()) return true;
            }
            return byDesc(now, "Clear") != null;
        })) throw new IllegalStateException("The picker's tick for the signed-in user did not take. On screen: " + visibleMessages());
        tapRequired(utilities.Locators.id(PICKER_ADD), "\"Add Selected Users\"");
        if (!elementUtils.waitUntilTrue("the user on the schedule form", 8, () -> users().stream().anyMatch(u -> u.email().equals(email)))) {
            throw new IllegalStateException("After \"Add Selected Users\" the schedule form does not list " + email + ". On screen: " + visibleMessages());
        }
    }

    // ── submit, errors, close ────────────────────────────────────────────────

    /** Submit where it is painted: the form has grown by then (Sub Category, the machine), and the tree keeps the
     *  old places (see ReportsPage.formTopOffset). */
    private void tapSubmit() {
        Node submit = byId(snapshot(), SUBMIT);
        if (submit == null) throw new NoSuchElementException("The schedule form has no Submit (" + SUBMIT + "). On screen: " + visibleMessages());
        tapFormNode(submit);
    }

    public Message submit() {
        tapSubmit();
        return awaitMessage("Submit on the schedule form", 15);
    }

    /** Submit on a form that should refuse it: no message is waited for, the field messages are read. */
    public void submitExpectingErrors() {
        tapSubmit();
        elementUtils.waitUntilTrue("the schedule form's messages", 5, () -> !fieldErrors().isEmpty());
    }

    /** Field label -> the message under it, for every field showing one. */
    public Map<String, String> fieldErrors() {
        Map<String, String> errors = new LinkedHashMap<>();
        List<Node> nodes = snapshot();
        Node name = byId(nodes, NAME);
        if (name != null) {
            for (Node n : nodes) {
                if (n.id().isEmpty() && n.desc().trim().equals(REQUIRED) && n.top() >= name.bottom() - 40 && n.top() <= name.bottom() + 10
                        && n.box().getX() >= name.left()) {
                    errors.put("Name", REQUIRED);
                }
            }
        }
        for (String id : new String[] {CATEGORY, SUB_CATEGORY, ENTITY, FREQUENCY}) {
            Node f = byId(nodes, id);
            if (f == null) continue;
            String first = f.desc().split("\n")[0];
            if (first.contains(",")) errors.put(fieldLabel(f), first.substring(first.indexOf(',') + 1).trim());
        }
        Node users = byId(nodes, USERS_ERROR);
        if (users != null) errors.put("User Subscription", users.desc().trim());
        return errors;
    }

    /** The form's X: a form with changes asks "Confirmation Alert" first; its text is returned ("" when none came). */
    public String clickClose() {
        tapRequired(utilities.Locators.id(CLOSE), "the schedule form's X");
        String[] alert = {""};
        elementUtils.waitUntilTrue("the form closed or its Confirmation Alert", 8, () -> {
            List<Node> nodes = snapshot();
            if (byId(nodes, EXIT_CONFIRM) != null) {
                for (Node n : nodes) if (n.desc().startsWith("Are you sure")) alert[0] = n.desc().trim();
                if (alert[0].isEmpty()) alert[0] = "Confirmation Alert";
                return true;
            }
            return byId(nodes, CLOSE) == null && byId(nodes, ADD) != null;
        });
        return alert[0];
    }

    public void confirmExit() {
        tapRequired(utilities.Locators.id(EXIT_CONFIRM), "\"Yes, Exit\" on the Confirmation Alert");
        if (!isListShown(10)) throw new IllegalStateException("The schedule form did not close after \"Yes, Exit\". On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  A ROW: VIEW, EDIT, DELETE
    // ═══════════════════════════════════════════════════════

    public void openView(Row row) {
        tapNode(rowNode(row.id()));
    }

    /** Drags the row from right to left: its Edit and Delete show at its right end. */
    public void swipeRow(Row row) {
        Node n = rowNode(row.id());
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), n.right() - 100, n.midY()));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(Duration.ofMillis(350), PointerInput.Origin.viewport(), n.left() + 200, n.midY()));
        drag.addAction(new Pause(finger, Duration.ofMillis(80)));
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        if (!elementUtils.waitUntilTrue("the row's Edit and Delete", 6,
                () -> byId(snapshot(), "reportSchedule_editBtn_" + row.id()) != null && byId(snapshot(), "reportSchedule_deleteBtn_" + row.id()) != null)) {
            throw new IllegalStateException("Schedule " + row.number() + ": a right-to-left swipe showed no Edit and Delete. On screen: " + visibleMessages());
        }
    }

    public void clickEdit(Row row) {
        tapRequired(utilities.Locators.id("reportSchedule_editBtn_" + row.id()), "Edit of schedule " + row.number());
    }

    public void clickDelete(Row row) {
        tapRequired(utilities.Locators.id("reportSchedule_deleteBtn_" + row.id()), "Delete of schedule " + row.number());
    }

    /** The "Delete Confirmation" dialog: its title and question, "" when it is not open. */
    public String deleteDialog(int seconds) {
        String[] text = {""};
        elementUtils.waitUntilTrue("the Delete Confirmation dialog", seconds, () -> {
            List<Node> nodes = snapshot();
            if (byId(nodes, DELETE_DIALOG_DELETE) == null) return false;
            String title = "", question = "";
            for (Node n : nodes) {
                if (n.desc().trim().equals("Delete Confirmation")) title = n.desc().trim();
                if (n.desc().trim().startsWith("Are you sure")) question = n.desc().trim();
            }
            text[0] = (title + " | " + question).trim();
            return true;
        });
        return text[0];
    }

    public void closeDeleteDialog() {
        tapRequired(utilities.Locators.id(DELETE_DIALOG_CLOSE), "the Delete Confirmation dialog's X");
        if (!elementUtils.waitUntilTrue("the Delete Confirmation closed", 6, () -> byId(snapshot(), DELETE_DIALOG_DELETE) == null)) {
            throw new IllegalStateException("The Delete Confirmation dialog stayed open after its X. On screen: " + visibleMessages());
        }
    }

    public Message confirmDelete() {
        tapRequired(utilities.Locators.id(DELETE_DIALOG_DELETE), "Delete on the Delete Confirmation dialog");
        return awaitMessage("Delete on the Delete Confirmation dialog", 15);
    }
}

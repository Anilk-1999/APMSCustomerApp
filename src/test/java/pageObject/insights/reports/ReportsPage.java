package pageObject.insights.reports;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import io.appium.java_client.android.AndroidDriver;
import pageObject.insights.machines.ProductionPlanBasePage;
import utilities.ScreenSnapshot;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Report: the "Reports" screen (tabs Categories / Schedules / MIS) and a report category's popup.
 *
 * A category popup ("Downtime Summary Report", ids editCategory_*) has a Sub Category dropdown, then - for Machine,
 * Product or Operator - a dropdown of that kind (editCategory_entityDropdown), for Health Parameters a Health dropdown,
 * the "Selected Range" with its filter button, and Share, Download and Email. App Usage and MIS have their own popups
 * (appUsageReportPopup_*, misReportPopup_*) with a range, Share and Download only. Dropdown options carry no id: they
 * are the clickable labels over a "Dismiss" scrim. Download opens Android's Save screen (DocumentsUI), Share Android's
 * share sheet; the app answers with a snackbar (snackbar_success / snackbar_failed / snackbar_invalid).
 */
public class ReportsPage extends ProductionPlanBasePage {

    private static final Pattern CATEGORY = Pattern.compile("reportCategory_categoryItem_(\\d+)");
    private static final Pattern POPUP_CLOSE = Pattern.compile("(editCategory|appUsageReportPopup|misReportPopup|\\w+Popup)_closeBtn");
    protected static final String SUB_CATEGORY = "editCategory_subCategoryDropdown";
    private static final String ENTITY = "editCategory_entityDropdown";
    private static final String HEALTH = "editCategory_healthDropdown";
    protected static final String RANGE_BUTTON = "dateRangeTile_filterBtn";
    protected static final String FILTER_SHEET_RANGE = "reportFilter_dateRangeTile";
    protected static final String FILTER_SHEET_APPLY = "reportFilter_applyBtn";
    protected static final Pattern RANGE_CHIP = Pattern.compile("\\w+(?:filterChip|presetChip|Chip)_(\\d+)");
    private static final Pattern SNACKBAR = Pattern.compile("snackbar_(success|failed|invalid)");
    protected static final String SNACKBAR_CLOSE = "snackbar_closeBtn";
    protected static final String EXIT_CONFIRM = "backPop_confirmExitBtn";
    private static final String DOCS = "com.google.android.documentsui";
    private static final String SAVE_BUTTON = "android:id/button1";
    private static final String SHARE_HEADLINE = "com.android.intentresolver:id/headline";
    private static final String SHARE_FILE = "com.android.intentresolver:id/content_preview_filename";
    protected static final Pattern RANGE_TEXT = Pattern.compile("(\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2})\\s*\\nto\\n\\s*(\\d{2} [A-Z][a-z]{2} \\d{2} \\d{2}:\\d{2})");
    /** A drag on the categories list runs inside the cards' left margin: left of the cards (x 8) the list does not scroll. */
    private static final int LIST_DRAG_X = 30;

    public ReportsPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  THE REPORTS SCREEN
    // ═══════════════════════════════════════════════════════

    public boolean isOpen(int seconds) {
        return elementUtils.waitUntilTrue("the Reports screen", seconds, () -> {
            List<Node> nodes = snapshot();
            return byDesc(nodes, "Reports") != null && tab(nodes, "Categories") != null;
        });
    }

    /** The tab's label lines: "Categories", its count "10", "Tab 1 of 3". */
    protected static Node tab(List<Node> nodes, String name) {
        for (Node n : nodes) if (n.desc().startsWith(name + "\n") && n.desc().contains("Tab ")) return n;
        return null;
    }

    /** The tabs as the screen shows them, in order: name -> the count on it ("" when it shows none). */
    public Map<String, String> tabs() {
        Map<String, String> tabs = new LinkedHashMap<>();
        List<Node> shown = new ArrayList<>();
        for (Node n : snapshot()) if (n.desc().matches("(?s).+\\nTab \\d+ of \\d+")) shown.add(n);
        shown.sort(Comparator.comparingInt(Node::left));
        for (Node n : shown) {
            String[] lines = n.desc().split("\n");
            tabs.put(lines[0].trim(), lines.length > 2 ? lines[1].trim() : "");
        }
        return tabs;
    }

    /** The unit the screen is for (the selector at the top: "Apms Stage Test"). */
    public String unit() {
        Node unit = byId(snapshot(), "changeUnit_selectorBtn");
        if (unit == null) throw new NoSuchElementException("Reports screen: no unit selector (changeUnit_selectorBtn). On screen: " + visibleMessages());
        return unit.value();
    }

    /** The signed-in user as Account Preferences' profile tile names them: its first line and the e-mail line under it. */
    public record SignedIn(String name, String email) {
    }

    /**
     * From the dashboard or from Account Preferences (the profile drawer): the drawer, the signed-in user's name and
     * e-mail on its profile tile, then its "Report" tile.
     */
    public SignedIn openFromAccountPreferences() {
        if (byId(snapshot(), "drawer_profileTile") == null) {
            new pageObject.configurations.users.UserCreatePage(driver).clickOnProfileIcon();
        }
        org.openqa.selenium.WebElement tile = elementUtils.waitForFirst(utilities.Locators.id("drawer_profileTile"), 10);
        if (tile == null) throw new NoSuchElementException("Account Preferences did not open: no profile tile. On screen: " + visibleMessages());
        String[] lines = String.valueOf(tile.getAttribute("content-desc")).split("\n");
        SignedIn user = new SignedIn(lines[0].trim(), lines.length > 1 ? lines[1].trim() : "");
        if (user.email().isEmpty()) throw new IllegalStateException("Account Preferences' profile tile shows no e-mail under the name \"" + user.name() + "\"");
        tapRequired(utilities.Locators.id("drawerComponent_menuItem_Report"), "the \"Report\" tile of Account Preferences");
        if (!isOpen(15)) throw new IllegalStateException("The Report tile did not open the Reports screen within 15 s. On screen: " + visibleMessages());
        return user;
    }

    /** Opens a tab of the Reports screen ("Categories", "Schedules", "MIS") and waits for it to be the selected one. */
    public void openTab(String name) {
        Node tab = tab(snapshot(), name);
        if (tab == null) throw new NoSuchElementException("The Reports screen has no \"" + name + "\" tab. Tabs: " + tabs().keySet());
        tapNode(tab);
        if (!elementUtils.waitUntilTrue("the " + name + " tab selected", 8, () -> {
            Node now = tab(snapshot(), name);
            return now != null && now.selected();
        })) throw new IllegalStateException("The Reports screen's \"" + name + "\" tab did not become selected after a tap. On screen: " + visibleMessages());
    }

    public void clickBack() {
        tapRequired(utilities.Locators.id("common_backButton"), "the Reports screen's back arrow");
        if (!elementUtils.waitUntilTrue("the Reports screen closed", 10, () -> byDesc(snapshot(), "Reports") == null)) {
            throw new IllegalStateException("The Reports screen did not close after its back arrow. On screen: " + visibleMessages());
        }
    }

    public boolean isClosed() {
        return byDesc(snapshot(), "Reports") == null;
    }

    // ═══════════════════════════════════════════════════════
    //  CATEGORIES TAB
    // ═══════════════════════════════════════════════════════

    /** A category card: its index in the list, its name (first line) and its description (the rest). */
    public record Category(int index, String name, String description) {
    }

    protected static Map<Integer, Node> categoryNodes(List<Node> nodes) {
        Map<Integer, Node> cards = new TreeMap<>();
        for (Node n : nodes) {
            Matcher m = CATEGORY.matcher(n.id());
            if (m.matches()) cards.put(Integer.parseInt(m.group(1)), n);
        }
        return cards;
    }

    /** Where the cards are: their indexes and tops - changes whenever the list moves. */
    private static String cardsLook(Map<Integer, Node> cards) {
        StringBuilder look = new StringBuilder();
        for (Map.Entry<Integer, Node> e : cards.entrySet()) look.append(e.getKey()).append('@').append(e.getValue().top()).append(';');
        return look.toString();
    }

    /**
     * Every category card of the Categories tab, read from the top of the list to its end. The end is where a drag no
     * longer moves the cards; the last card must then show whole, or the list never scrolled and the read fails.
     */
    public List<Category> categories() {
        Map<Integer, Category> all = new TreeMap<>();
        scrollCategoriesToTop();
        int height = screenSize().getHeight();
        for (int drag = 0; drag < 12; drag++) {
            Map<Integer, Node> cards = categoryNodes(snapshot());
            for (Map.Entry<Integer, Node> e : cards.entrySet()) {
                String[] lines = e.getValue().desc().split("\n", 2);
                // a card cut by the screen edge still names itself; its text is read when it is whole
                if (!all.containsKey(e.getKey()) || e.getValue().box().getHeight() >= 120) {
                    all.put(e.getKey(), new Category(e.getKey(), lines[0].trim(), lines.length > 1 ? lines[1].trim() : ""));
                }
            }
            String before = cardsLook(cards);
            gutterDragAt(0.85, 0.45);
            Map<Integer, Node> after = categoryNodes(snapshot());
            long until = System.currentTimeMillis() + 1500;
            while (cardsLook(after).equals(before) && System.currentTimeMillis() < until) after = categoryNodes(snapshot());
            if (cardsLook(after).equals(before)) {
                Map.Entry<Integer, Node> last = ((TreeMap<Integer, Node>) after).lastEntry();
                if (last == null || last.getValue().box().getHeight() < 120 || last.getValue().bottom() > height - 4) {
                    throw new IllegalStateException("The Categories list did not move on a drag, and its last card shown (" + (last == null ? "none" : last.getValue().desc().split("\n")[0])
                            + ") is not whole: the list's end was not reached. Read so far: " + all.values().stream().map(Category::name).toList());
                }
                break;
            }
        }
        if (all.isEmpty()) throw new IllegalStateException("The Categories tab lists no report category. On screen: " + visibleMessages());
        return new ArrayList<>(all.values());
    }

    private void scrollCategoriesToTop() {
        for (int drag = 0; drag < 8; drag++) {
            Map<Integer, Node> cards = categoryNodes(snapshot());
            Node first = cards.get(0);
            if (first != null && first.box().getHeight() >= 120) return;
            String before = cardsLook(cards);
            gutterDragAt(0.45, 0.85);
            Map<Integer, Node> after = categoryNodes(snapshot());
            long until = System.currentTimeMillis() + 1500;
            while (cardsLook(after).equals(before) && System.currentTimeMillis() < until) after = categoryNodes(snapshot());
            if (cardsLook(after).equals(before)) throw new IllegalStateException("The Categories list did not move toward its top on a drag; first card shown: " + before);
        }
    }

    protected void gutterDragAt(double fromRatio, double toRatio) {
        int h = screenSize().getHeight();
        pointerDrag(LIST_DRAG_X, (int) (h * fromRatio), (int) (h * toRatio));
    }

    /** Taps the category's card (dragging the list to it first) and waits for its popup. */
    public void openCategory(Category category) {
        for (int attempt = 0; attempt < 10; attempt++) {
            List<Node> nodes = snapshot();
            Node exit = byId(nodes, EXIT_CONFIRM);
            if (exit != null) {
                // a Confirmation Alert left by the popup before: it is answered, then the card is looked for again
                tapNode(exit);
                elementUtils.waitUntilTrue("the Confirmation Alert closed", 6, () -> byId(snapshot(), EXIT_CONFIRM) == null);
                continue;
            }
            if (popupClose(nodes) != null) return;
            Map<Integer, Node> cards = categoryNodes(nodes);
            Node card = cards.get(category.index());
            if (card != null && card.box().getHeight() >= 120) {
                tapNode(card);
                if (elementUtils.waitUntilTrue("the " + category.name() + " popup", 10, () -> popupClose(snapshot()) != null)) return;
                continue;
            }
            if (cards.isEmpty()) throw new IllegalStateException("The Categories list is not on screen, so \"" + category.name() + "\" cannot be opened. On screen: " + visibleMessages());
            boolean below = card == null ? category.index() > cards.keySet().iterator().next() : card.top() > screenSize().getHeight() / 2;
            if (below) gutterDragAt(0.80, 0.50);
            else gutterDragAt(0.50, 0.80);
        }
        throw new IllegalStateException("The \"" + category.name() + "\" report popup did not open from its card. On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  THE REPORT POPUP
    // ═══════════════════════════════════════════════════════

    protected static Node popupClose(List<Node> nodes) {
        for (Node n : nodes) if (POPUP_CLOSE.matcher(n.id()).matches()) return n;
        return null;
    }

    /** "editCategory", "appUsageReportPopup", "misReportPopup": the start of the open popup's ids. */
    protected String popupPrefix(List<Node> nodes) {
        Node close = popupClose(nodes);
        if (close == null) throw new IllegalStateException("No report popup is open. On screen: " + visibleMessages());
        return close.id().substring(0, close.id().indexOf("_closeBtn"));
    }

    public boolean isPopupOpen() {
        return popupClose(snapshot()) != null;
    }

    /** The popup's title: the label on the close button's row ("Downtime Summary Report"). */
    public String popupTitle() {
        List<Node> nodes = snapshot();
        Node close = popupClose(nodes);
        if (close == null) throw new IllegalStateException("No report popup is open. On screen: " + visibleMessages());
        for (Node n : nodes) {
            if (!n.id().isEmpty() || n.desc().isBlank()) continue;
            if (n.top() <= close.top() + 4 && n.bottom() >= close.bottom() - 4 && n.left() < close.left()) return n.desc().trim();
        }
        return "";
    }

    public boolean hasSubCategoryField() {
        return byId(snapshot(), SUB_CATEGORY) != null;
    }

    /** The popup's action buttons, as named on them: "Share", "Download", "Email". */
    public List<String> actionButtons() {
        List<Node> nodes = snapshot();
        String prefix = popupPrefix(nodes);
        List<String> buttons = new ArrayList<>();
        for (String action : new String[] {"Share", "Download", "Email"}) {
            if (byId(nodes, prefix + "_" + action.toLowerCase() + "Btn") != null) buttons.add(action);
        }
        return buttons;
    }

    /** A dropdown field's chosen value: the line under its label ("Sub Category *\nUnit" -> "Unit"), "" when none. */
    protected static String fieldValue(Node field) {
        if (field == null) return "";
        String[] lines = field.desc().split("\n");
        return lines.length > 1 ? lines[lines.length - 1].trim() : "";
    }

    /** The field's label without its star: "Sub Category", "Machine", "Product", "Operator", "Health". */
    protected static String fieldLabel(Node field) {
        return field.desc().split("[\n,]")[0].replace("*", "").trim();
    }

    public String subCategory() {
        return fieldValue(byId(snapshot(), SUB_CATEGORY));
    }

    /** The message under the Sub Category field ("This field is required"), "" when it shows none. */
    public String subCategoryError() {
        Node field = byId(snapshot(), SUB_CATEGORY);
        if (field == null) throw new IllegalStateException("The report popup has no Sub Category field. On screen: " + visibleMessages());
        String[] parts = field.desc().split("\n")[0].split(",", 2);
        return parts.length > 1 ? parts[1].trim() : "";
    }

    public List<String> subCategories() {
        return optionsOf(SUB_CATEGORY, "the Sub Category dropdown", false);
    }

    public void pickSubCategory(String name) {
        pick(SUB_CATEGORY, "the Sub Category dropdown", name);
    }

    /**
     * After a sub category is picked: the field named like it ("Product *" for Product) comes once the app has loaded its
     * list - a moment after the pick (run 4, 2026-11-23: Production Summary > Product read the popup before it). Waits for
     * it up to 4 s; a sub category without one (Unit) has none at the end of the wait. Returns the field's label or null.
     */
    public String awaitEntityFieldFor(String subCategory) {
        String[] kind = {null};
        elementUtils.waitUntilTrue("the \"" + subCategory + "\" field", 4, () -> {
            Node field = byId(snapshot(), ENTITY);
            kind[0] = field == null ? null : fieldLabel(field);
            return subCategory.equals(kind[0]);
        });
        return kind[0];
    }

    /** The kind the popup asks for after the sub category ("Machine", "Product", "Operator"), null when it asks none. */
    public String entityKind() {
        Node field = byId(snapshot(), ENTITY);
        return field == null ? null : fieldLabel(field);
    }

    public String entity() {
        return fieldValue(byId(snapshot(), ENTITY));
    }

    /** The entity dropdown's options that show whole without scrolling it. */
    public List<String> entityOptionsOnFirstScreen() {
        return optionsOf(ENTITY, "the " + entityKind() + " dropdown", true);
    }

    public void pickEntity(String name) {
        pick(ENTITY, "the " + entityKind() + " dropdown", name);
    }

    public boolean hasHealthField() {
        return byId(snapshot(), HEALTH) != null;
    }

    public String health() {
        return fieldValue(byId(snapshot(), HEALTH));
    }

    public List<String> healthOptionsOnFirstScreen() {
        return optionsOf(HEALTH, "the Health dropdown", true);
    }

    public void pickHealth(String name) {
        pick(HEALTH, "the Health dropdown", name);
    }

    // ── dropdowns ────────────────────────────────────────────────────────────

    /** The open dropdown's options: clickable labels without an id, over the "Dismiss" scrim. */
    protected static List<Node> options(List<Node> nodes) {
        List<Node> options = new ArrayList<>();
        if (byDesc(nodes, "Dismiss") == null) return options;
        for (Node n : nodes) {
            if (!n.id().isEmpty() || !n.clickable() || n.desc().isBlank() || n.desc().trim().equals("Dismiss")) continue;
            if (n.desc().contains("\n")) continue;
            options.add(n);
        }
        options.sort(Comparator.comparingInt(Node::top));
        return options;
    }

    /**
     * Flutter keeps a dialog's pre-resize layout in the tree: the Add Schedule form grows when the Category adds the Sub
     * Category field (and again when Email Frequency adds its note), the dialog grows evenly both ways - top higher,
     * Submit lower - but the tree keeps the old top and lays the fields out from it (probes on the Samsung A21s, 26-27
     * Nov: a tap at Sub Category's box opened Email Frequency; the 44 px Filter icon was missed by ~33 px). The dialog's
     * light header band (RGB 204,255,247 over the dimmed screen) is found on a screenshot and compared with the tree's
     * place for the form title: the fields are painted that much off, Submit that much the other way. 0 when no
     * schedule form title is on screen or the band is not found.
     */
    protected int formTopOffset(List<Node> nodes) {
        Node title = null;
        for (Node n : nodes) if (n.id().isEmpty() && n.desc().trim().matches("(Add|Edit) Schedule Report")) title = n;
        if (title == null) return 0;
        try {
            java.awt.image.BufferedImage shot = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(
                    driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES)));
            int x = Math.min(shot.getWidth() - 1, title.left() + 30);   // inside the band, left of the title text
            for (int y = Math.max(0, title.top() - 300); y < Math.min(shot.getHeight(), title.top() + 300); y++) {
                int rgb = shot.getRGB(x, y);
                int r = rgb >> 16 & 0xff, g = rgb >> 8 & 0xff, b = rgb & 0xff;
                if (Math.abs(r - 204) <= 8 && g >= 247 && Math.abs(b - 247) <= 8) {
                    int offset = y - title.top();
                    if (Math.abs(offset) >= 6) System.out.println("[Reports] the schedule form is painted " + offset + " px from its tree");
                    return Math.abs(offset) < 6 ? 0 : offset;
                }
            }
        } catch (Exception unreadable) {
            // no screenshot: the tree's places are the best there are
        }
        return 0;
    }

    /** Taps a control of a report form where it is painted: fields by the header's offset, Submit the other way. */
    protected void tapFormNode(Node n) {
        int offset = formTopOffset(snapshot());
        boolean submit = "Submit".equals(n.desc().trim()) || n.id().endsWith("_submitBtn");
        tapAtRealistic(n.midX(), n.midY() + (submit ? -offset : offset));
    }

    /** A small icon of a report form (the schedule's Filter, its User Subscription "+"), tapped where it is painted. */
    protected void tapFormIcon(Node icon) {
        tapFormNode(icon);
    }

    protected List<Node> openDropdown(String fieldId, String what) {
        List<Node> nodes = snapshot();
        Node field = byId(nodes, fieldId);
        if (field == null) throw new NoSuchElementException("The report popup has no " + what + " (" + fieldId + "). On screen: " + visibleMessages());
        int offset = formTopOffset(nodes);   // the field is painted where the form's header says (see formTopOffset)
        for (int attempt = 0; attempt < 2; attempt++) {
            tapAtRealistic(field.midX(), field.midY() + offset);
            List<Node>[] open = new List[1];
            if (elementUtils.waitUntilTrue(what + " list", 8, () -> !(open[0] = options(snapshot())).isEmpty())) return open[0];
        }
        throw new IllegalStateException(what + " did not open its list after two taps. On screen: " + visibleMessages());
    }

    /** Closes an open dropdown without picking: a tap on its scrim above the popup. */
    protected void dismissDropdown(String what) {
        tapAtRealistic(screenSize().getWidth() / 2, 260);
        if (!elementUtils.waitUntilTrue(what + " list closed", 6, () -> byDesc(snapshot(), "Dismiss") == null || options(snapshot()).isEmpty())) {
            throw new IllegalStateException(what + " list did not close after a tap on its scrim. On screen: " + visibleMessages());
        }
    }

    protected List<String> optionsOf(String fieldId, String what, boolean wholeOnly) {
        List<String> names = new ArrayList<>();
        for (Node n : openDropdown(fieldId, what)) {
            if (!wholeOnly || n.box().getHeight() >= 70) names.add(n.desc().trim());
        }
        dismissDropdown(what);
        return names;
    }

    /**
     * Opens the dropdown and taps the option. A long list (about a hundred machines, in alphabetical order whatever the
     * case) is flung toward the name while the name sorts after the last one shown, and dragged back a screen at a time
     * when a fling went past it.
     */
    protected void pick(String fieldId, String what, String option) {
        List<Node> shown = openDropdown(fieldId, what);
        for (int move = 0; move < 30; move++) {
            Node hit = null;
            for (Node n : shown) if (n.desc().trim().equals(option)) hit = n;
            // a name at the list's foot can stay cut by the overlay's edge (run 5: the last machine); 30 px of it take a tap
            if (hit != null && hit.box().getHeight() >= 30) {
                tapNode(hit);
                if (!elementUtils.waitUntilTrue(what + " showing \"" + option + "\"", 8, () -> fieldValue(byId(snapshot(), fieldId)).equals(option))) {
                    throw new IllegalStateException(what + " does not show \"" + option + "\" after it was tapped; it shows \"" + fieldValue(byId(snapshot(), fieldId))
                            + "\". On screen: " + visibleMessages());
                }
                return;
            }
            Node first = shown.get(0), last = shown.get(shown.size() - 1);
            int top = first.top(), bottom = last.bottom();
            String before = look(shown);
            if (hit != null) {
                // half shown at an edge: a short drag brings it in
                if (hit.midY() > (top + bottom) / 2) listDrag(bottom - 20, bottom - 120, false);
                else listDrag(top + 20, top + 120, false);
            } else if (String.CASE_INSENSITIVE_ORDER.compare(option, last.desc().trim()) > 0) {
                listDrag(bottom - 20, top + 20, true);
            } else if (String.CASE_INSENSITIVE_ORDER.compare(option, first.desc().trim()) < 0) {
                listDrag(top + 20, bottom - 20, false);
            } else {
                break;
            }
            shown = settledOptions();
            if (look(shown).equals(before)) break;
        }
        String at = names(shown);
        dismissDropdown(what);
        throw new NoSuchElementException(what + " has no \"" + option + "\": the list shows " + at + " where it would be.");
    }

    /** The options with where they are: a short drag moves them without changing which names show. */
    private static String look(List<Node> options) {
        StringBuilder look = new StringBuilder();
        for (Node n : options) look.append(n.desc().trim()).append('@').append(n.top()).append(';');
        return look.toString();
    }

    protected static String names(List<Node> options) {
        List<String> names = new ArrayList<>();
        for (Node n : options) names.add(n.desc().trim());
        return names.toString();
    }

    /** Reads the list until two reads agree: a fling keeps it moving for a moment. */
    private List<Node> settledOptions() {
        List<Node> last = options(snapshot());
        long until = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < until) {
            List<Node> now = options(snapshot());
            if (!now.isEmpty() && look(now).equals(look(last))) return now;
            last = now;
        }
        return last;
    }

    /** A drag inside the open list: a fling (fast, let go at speed) or a drag that moves the list exactly its length. */
    private void listDrag(int fromY, int toY, boolean fling) {
        int x = screenSize().getWidth() / 2;
        if (fling) {
            // a W3C move of 60 ms did not fling the dropdown (run 2, 2026-11-23: the list stayed on its first names)
            utilities.ActionTimeline.run("fling", x + "," + fromY + "->" + toY, () -> utilities.ReportFiles.phoneSwipe(x, fromY, x, toY, 80));
            return;
        }
        utilities.ActionTimeline.run("drag", x + "," + fromY + "->" + toY, () -> {
            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence drag = new Sequence(finger, 0);
            drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
            drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            drag.addAction(finger.createPointerMove(Duration.ofMillis(fling ? 60 : 350), PointerInput.Origin.viewport(), x, toY));
            if (!fling) drag.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(120)));
            drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            driver.perform(List.of(drag));
        });
    }

    // ── range ────────────────────────────────────────────────────────────────

    /** The popup's "Selected Range" as "25 Aug 26 08:00 to 24 Nov 26 07:59". */
    public String range() {
        // the popup draws its range tile again after a pick: for a moment the tree has no tile (run 3, 2026-11-23)
        String[] shown = {null};
        String[] last = {""};
        if (!elementUtils.waitUntilTrue("the report popup's Selected Range", 8, () -> {
            List<Node> nodes = snapshot();
            Node close = popupClose(nodes);
            if (close == null) return false;
            Node tile = byId(nodes, close.id().replace("_closeBtn", "_dateRangeTile"));
            if (tile == null) return false;
            last[0] = tile.desc();
            Matcher m = RANGE_TEXT.matcher(tile.desc());
            if (m.find()) shown[0] = m.group(1) + " to " + m.group(2);
            return shown[0] != null;
        })) {
            throw new IllegalStateException("The report popup shows no Selected Range reading \"<dd Mmm yy HH:mm> to <dd Mmm yy HH:mm>\" within 8 s (last read: \""
                    + last[0] + "\"). On screen: " + visibleMessages());
        }
        return shown[0];
    }

    /** The range sheet's preset chips in order (Today ... Custom). */
    protected static List<Node> chips(List<Node> nodes) {
        Map<Integer, Node> chips = new TreeMap<>();
        for (Node n : nodes) {
            Matcher m = RANGE_CHIP.matcher(n.id());
            if (m.matches()) chips.put(Integer.parseInt(m.group(1)), n);
        }
        return new ArrayList<>(chips.values());
    }

    /** The preset picked and the range the popup shows after it ("25 Aug 26 08:00 to 24 Nov 26 07:59"). */
    public record PresetRange(String label, String range) {
    }

    /** A preset this long or longer is the long one asked for: the popup's range after Apply must span this many days. */
    private static final int LONG_PRESET_DAYS = 28;

    /**
     * Sets the popup's range to its longest preset - the chip before "Custom" ("Last 90 days" in a category popup, "Last 3
     * months" in App Usage and MIS): the range button, the "Date, Sort, Filter &amp; Column" sheet's range button where
     * the popup has that sheet, the chip and Apply, and Apply on the sheet. Every tap uses the look that showed its
     * button - one read per screen; the chip and the sheet's Apply are tapped from the same look (Flutter takes the taps
     * in order), and the popup's range after it proves the chip took: it must span at least four weeks.
     */
    public PresetRange pickLongestPresetRange() {
        // after a dropdown closes the popup draws itself again, and for a moment its range tile is not in the tree (run 6,
        // Health Parameters after the Health list was read)
        Node[] found = {null};
        String[] prefixOf = {null};
        if (!elementUtils.waitUntilTrue("the report popup's range filter button", 5, () -> {
            List<Node> popup = snapshot();
            if (popupClose(popup) == null) return false;
            prefixOf[0] = popupPrefix(popup);
            return (found[0] = byId(popup, RANGE_BUTTON)) != null;
        })) throw new NoSuchElementException("The report popup's range filter button (" + RANGE_BUTTON + ") did not show within 5 s. On screen: " + visibleMessages());
        String prefix = prefixOf[0];
        tapNode(found[0]);
        List<Node>[] look = new List[1];
        if (!elementUtils.waitUntilTrue("the range sheet or the filter sheet", 10, () -> {
            look[0] = snapshot();
            return !chips(look[0]).isEmpty() || byId(look[0], FILTER_SHEET_RANGE) != null;
        })) throw new IllegalStateException("The report popup's range filter button opened no sheet. On screen: " + visibleMessages());
        boolean filterSheet = chips(look[0]).isEmpty();
        if (filterSheet) {
            Node sheetButton = byId(look[0], RANGE_BUTTON);
            if (sheetButton == null) throw new NoSuchElementException("The \"Date, Sort, Filter & Column\" sheet has no range button. On screen: " + visibleMessages());
            tapNode(sheetButton);
            if (!elementUtils.waitUntilTrue("the Select Date Range sheet", 10, () -> !chips(look[0] = snapshot()).isEmpty())) {
                throw new IllegalStateException("The filter sheet's range button opened no Select Date Range sheet. On screen: " + visibleMessages());
            }
        }
        List<Node> chips = chips(look[0]);
        Node longest = null;
        for (Node chip : chips) {
            if (chip.desc().trim().equalsIgnoreCase("Custom")) break;
            longest = chip;
        }
        if (longest == null) throw new IllegalStateException("The Select Date Range sheet has no preset before Custom: " + names(chips));
        Node apply = null;
        for (Node n : look[0]) if (n.id().endsWith("_applyBtn") && !n.id().equals(FILTER_SHEET_APPLY)) apply = n;
        if (apply == null) throw new NoSuchElementException("The Select Date Range sheet has no Apply button. On screen: " + visibleMessages());
        String label = longest.desc().trim();
        tapNode(longest);
        tapNode(apply);
        if (filterSheet) {
            if (!elementUtils.waitUntilTrue("the filter sheet back", 10, () -> {
                look[0] = snapshot();
                return chips(look[0]).isEmpty() && byId(look[0], FILTER_SHEET_APPLY) != null;
            })) throw new IllegalStateException("The \"Date, Sort, Filter & Column\" sheet did not come back after Apply on the range. On screen: " + visibleMessages());
            tapNode(byId(look[0], FILTER_SHEET_APPLY));
        }
        String[] shown = {null};
        if (!elementUtils.waitUntilTrue("the report popup back with its new range", 10, () -> {
            List<Node> nodes = snapshot();
            if (byId(nodes, prefix + "_downloadBtn") == null || byId(nodes, FILTER_SHEET_APPLY) != null || !chips(nodes).isEmpty()) return false;
            Node tile = byId(nodes, prefix + "_dateRangeTile");
            Matcher m = tile == null ? null : RANGE_TEXT.matcher(tile.desc());
            if (m == null || !m.find()) return false;
            shown[0] = m.group(1) + " to " + m.group(2);
            return true;
        })) throw new IllegalStateException("The report popup did not come back with a range after \"" + label + "\" was applied. On screen: " + visibleMessages());
        long days = spanDays(shown[0]);
        if (days < LONG_PRESET_DAYS) {
            throw new IllegalStateException("After \"" + label + "\" and Apply the report popup's range is " + shown[0] + " (" + days + " days): the preset did not take");
        }
        System.out.println("[Report] range " + label + ": " + shown[0]);
        return new PresetRange(label, shown[0]);
    }

    private static final java.time.format.DateTimeFormatter SHOWN_DAY = java.time.format.DateTimeFormatter.ofPattern("dd MMM yy", java.util.Locale.ENGLISH);

    /** Whole days from the range's first day to its last: "25 Aug 26 08:00 to 24 Nov 26 07:59" -> 91. */
    private static long spanDays(String range) {
        String[] ends = range.split(" to ");
        java.time.LocalDate from = java.time.LocalDate.parse(ends[0].substring(0, 9), SHOWN_DAY);
        java.time.LocalDate to = java.time.LocalDate.parse(ends[1].substring(0, 9), SHOWN_DAY);
        return java.time.temporal.ChronoUnit.DAYS.between(from, to);
    }

    private void tapRangeButton(String what) {
        Node button = byId(snapshot(), RANGE_BUTTON);
        if (button == null) throw new NoSuchElementException(what + " (" + RANGE_BUTTON + ") is not on screen. On screen: " + visibleMessages());
        tapNode(button);
    }

    /** Taps the popup's range filter button: before a sub category is picked it marks the Sub Category field instead. */
    public void clickRangeFilterButton() {
        tapRangeButton("the report popup's range filter button");
    }

    public boolean isFilterSheetOpen(int seconds) {
        return elementUtils.waitUntilTrue("the filter sheet", seconds, () -> byId(snapshot(), FILTER_SHEET_RANGE) != null);
    }

    /** Taps "Filter" (the range filter button) or the popup's "Share", "Download" or "Email" button, and nothing more. */
    public void clickPopupButton(String button) {
        if (button.equalsIgnoreCase("Filter")) clickRangeFilterButton();
        else tapAction(button);
    }

    /** Waits for the Sub Category field to show the message under it; returns what it shows (or "" after the wait). */
    public String awaitSubCategoryError(String expected, int seconds) {
        elementUtils.waitUntilTrue("\"" + expected + "\" under Sub Category", seconds, () -> subCategoryError().equals(expected));
        return subCategoryError();
    }

    /**
     * What opened over the report popup within the seconds: the filter sheet, Android's Save screen or share sheet, or an
     * app message - "" when nothing did.
     */
    public String whatOpenedOverPopup(int seconds) {
        String[] seen = {""};
        elementUtils.waitUntilTrue("anything opening over the report popup", seconds, () -> {
            List<Node> all = ScreenSnapshot.read(driver);
            if (byId(all, FILTER_SHEET_RANGE) != null || !chips(all).isEmpty()) seen[0] = "the range / filter sheet";
            else if (saveButton(all) != null) seen[0] = "Android's Save screen";
            else if (byId(all, SHARE_HEADLINE) != null || byId(all, SEM_ROOT) != null) seen[0] = "Android's share sheet";
            else if (snackbar(all) != null) seen[0] = "the message " + messageOf(snackbar(all));
            return !seen[0].isEmpty();
        });
        return seen[0];
    }

    /** Opens, one after another, the categories until one whose popup starts with an empty Sub Category; returns it. */
    public Category openFirstWithEmptySubCategory() {
        // the cards at the top first: reading the whole list costs a drag per screen
        scrollCategoriesToTop();
        for (Map.Entry<Integer, Node> e : categoryNodes(snapshot()).entrySet()) {
            if (e.getValue().box().getHeight() < 120) continue;
            String[] lines = e.getValue().desc().split("\n", 2);
            Category c = new Category(e.getKey(), lines[0].trim(), lines.length > 1 ? lines[1].trim() : "");
            openCategory(c);
            if (hasSubCategoryField() && subCategory().isEmpty()) return c;
            closePopup();
        }
        for (Category c : categories()) {
            openCategory(c);
            if (hasSubCategoryField() && subCategory().isEmpty()) return c;
            closePopup();
        }
        throw new IllegalStateException("No report category opens with an empty Sub Category");
    }

    public boolean isCategoriesListShown() {
        return elementUtils.waitUntilTrue("the Categories list", 10, () -> {
            List<Node> nodes = snapshot();
            return popupClose(nodes) == null && !categoryNodes(nodes).isEmpty();
        });
    }

    // ── actions ──────────────────────────────────────────────────────────────

    /** The app's snackbar: its kind (success / failed / invalid), its title line and its message. */
    public record Message(String kind, String title, String text) {
        public static final Message NONE = new Message("", "", "");

        @Override
        public String toString() {
            return kind.isEmpty() ? "no message" : kind + " \"" + title + " / " + text + "\"";
        }
    }

    /**
     * What Download did: the name on Android's Save screen (null when it never opened), the app's message after, and the
     * one file the download added to the phone's Download folder (null when there was not exactly one).
     */
    public record Download(String savedAs, Message message, String phoneFile) {
    }

    /** What Share did: the share sheet's headline ("Sharing 1 file") and file name, or the app's message instead. The
     *  headline is null on a share sheet that has none (Samsung's); its file name is still read. */
    public record Share(String headline, String fileName, Message message) {
    }

    protected Node snackbar(List<Node> nodes) {
        for (Node n : nodes) if (SNACKBAR.matcher(n.id()).matches()) return n;
        return null;
    }

    protected static Message messageOf(Node snackbar) {
        String[] lines = snackbar.desc().split("\n", 2);
        return new Message(snackbar.id().substring("snackbar_".length()), lines[0].trim(), lines.length > 1 ? lines[1].trim() : "");
    }

    /** Reads the snackbar once it shows (it lasts a few seconds), then closes it with its X so the next action starts clean. */
    protected Message awaitMessage(String after, int seconds) {
        Node[] bar = new Node[1];
        if (!elementUtils.waitUntilTrue("the app's message after " + after, seconds, () -> (bar[0] = snackbar(snapshot())) != null)) {
            return Message.NONE;
        }
        Message message = messageOf(bar[0]);
        closeSnackbar();
        return message;
    }

    protected void closeSnackbar() {
        Node close = byId(snapshot(), SNACKBAR_CLOSE);
        if (close != null) tapNode(close);
        if (!elementUtils.waitUntilTrue("the message closed", 6, () -> snackbar(snapshot()) == null)) {
            throw new IllegalStateException("The app's message did not close with its X: " + messageOf(snackbar(snapshot())));
        }
    }

    private void tapAction(String action) {
        List<Node> nodes = snapshot();
        String id = popupPrefix(nodes) + "_" + action.toLowerCase() + "Btn";
        Node button = byId(nodes, id);
        if (button == null) throw new NoSuchElementException("The report popup \"" + popupTitle() + "\" has no " + action + " button (" + id + "). On screen: " + visibleMessages());
        tapNode(button);
    }

    /**
     * Download: Android's Save screen opens with the file's name (the app makes the file first - up to 60 s for a long
     * range), SAVE puts it in Download/, and the app says how it went. A report without data answers at once with its
     * message and no Save screen.
     */
    public Download download() {
        return download(popupTitle(), () -> tapAction("Download"));
    }

    /**
     * The same for any screen's Download button (the machine's Scrap Details): the tap is the caller's, the Save screen,
     * SAVE, the message and the file added to the phone's Download folder are read here.
     */
    public Download download(String popup, Runnable tap) {
        java.util.Set<String> before = utilities.ReportFiles.phoneDownloads();
        tap.run();
        Node[] save = new Node[1];
        Message[] early = {null};
        // 90 s: the app gives up on a long report after about a minute and says so (App Usage, 3 months: 64 s)
        if (!elementUtils.waitUntilTrue("Android's Save screen or the app's message after Download", 90, () -> {
            List<Node> all = ScreenSnapshot.read(driver);
            save[0] = saveButton(all);
            if (save[0] != null) return true;
            Node bar = snackbar(all);
            if (bar != null) early[0] = messageOf(bar);
            return early[0] != null;
        })) {
            throw new IllegalStateException("\"" + popup + "\": Download opened no Save screen and showed no message within 90 s. On screen: " + visibleMessages());
        }
        if (save[0] == null) {
            closeSnackbar();
            return new Download(null, early[0], null);
        }
        // the name box comes with the save bar; the file names of the folder's grid share its id, so only the box inside
        // the bar is read (run 2, 2026-11-23: a read before the bar showed took the grid's first file name)
        String[] name = {null};
        if (!elementUtils.waitUntilTrue("the Save screen's name box", 10, () -> (name[0] = saveName(ScreenSnapshot.read(driver))) != null)) {
            throw new IllegalStateException("\"" + popup + "\": Android's Save screen shows no file name box in its save bar");
        }
        Node button = saveButton(ScreenSnapshot.read(driver));
        tapAtRealistic(button.midX(), button.midY());
        Message after = awaitMessage("SAVE on Android's Save screen", 30);
        if (after == Message.NONE && saveButton(ScreenSnapshot.read(driver)) != null) {
            throw new IllegalStateException("\"" + popup + "\": Android's Save screen stayed open after SAVE (file \"" + name[0] + "\")");
        }
        String[] added = {null};
        elementUtils.waitUntilTrue("the saved file in the phone's Download folder", 5, () -> (added[0] = utilities.ReportFiles.addedFile(before, name[0])) != null);
        return new Download(name[0], after, added[0]);
    }

    private static Node saveButton(List<Node> all) {
        for (Node n : all) if (n.id().equals(SAVE_BUTTON) && n.pkg().startsWith(DOCS)) return n;
        return null;
    }

    /** The file name in the name box of the Save screen's save bar (container_save); null while the bar is not shown. */
    private static String saveName(List<Node> all) {
        // the box is the title that follows the save bar in the tree: a grid file half hidden behind the bar has its
        // title inside the bar's bounds too, and comes first (run 4, 2026-11-23)
        int bar = -1;
        for (int i = 0; i < all.size(); i++) if (all.get(i).id().equals(DOCS + ":id/container_save")) bar = i;
        if (bar < 0) return null;
        for (int i = bar + 1; i < all.size(); i++) {
            Node n = all.get(i);
            if (n.id().equals("android:id/title") && n.pkg().startsWith(DOCS) && !n.text().isBlank()) return n.text().trim();
        }
        return null;
    }

    /** Share: Android's share sheet with the report file; a tap above the sheet closes it again. */
    public Share share() {
        return share(popupTitle(), () -> tapAction("Share"));
    }

    /** The same for any screen's Share button: the tap is the caller's. */
    public Share share(String popup, Runnable tap) {
        return share(popup, tap, this::isPopupOpen);
    }

    /** The same from a screen that is not a report popup: {@code back} tells that screen is shown again. */
    public Share share(String popup, Runnable tap, java.util.function.BooleanSupplier back) {
        tap.run();
        List<Node>[] look = new List[1];
        Message[] early = {null};
        if (!elementUtils.waitUntilTrue("Android's share sheet or the app's message after Share", 60, () -> {
            look[0] = ScreenSnapshot.read(driver);
            if (byId(look[0], SHARE_HEADLINE) != null || byId(look[0], SEM_ROOT) != null) return true;
            Node bar = snackbar(look[0]);
            if (bar != null) early[0] = messageOf(bar);
            return early[0] != null;
        })) {
            throw new IllegalStateException("\"" + popup + "\": Share opened no share sheet and showed no message within 60 s. On screen: " + visibleMessages());
        }
        if (early[0] != null) {
            closeSnackbar();
            return new Share(null, null, early[0]);
        }
        if (byId(look[0], SHARE_HEADLINE) == null && byId(look[0], SEM_ROOT) != null) return samsungShare(popup, look[0], back);
        // the file's name comes a moment after the headline
        elementUtils.waitUntilTrue("the shared file's name", 5, () -> byId(look[0] = ScreenSnapshot.read(driver), SHARE_FILE) != null);
        Node headline = byId(look[0], SHARE_HEADLINE);
        Node file = byId(look[0], SHARE_FILE);
        Share share = new Share(headline.text().trim(), file == null ? "" : file.text().trim(), Message.NONE);
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(120, headline.top() / 3));
        if (!elementUtils.waitUntilTrue("the report popup back after the share sheet", 10,
                () -> byId(ScreenSnapshot.read(driver), SHARE_HEADLINE) == null && back.getAsBoolean())) {
            throw new IllegalStateException("\"" + popup + "\": the share sheet did not close with a tap above it. On screen: " + visibleMessages());
        }
        return share;
    }

    /** Samsung's share sheet (the A21s, sanity run 26 Nov): android:id/sem_chooser_*, with no headline. */
    private static final String SEM_ROOT = "android:id/sem_chooser_frame_root";
    private static final String SEM_HEADER = "android:id/chooser_header";
    private static final String SEM_PREVIEW = "android:id/sem_chooser_preview_icon_container";

    /**
     * Samsung's share sheet names the file in the android:id/text1 beside its preview icon and has no "Sharing 1 file"
     * headline, so the Share comes back with a null headline. Its rows hold real people's Outlook contacts: nothing in
     * the sheet is tapped - a tap above it closes it, as on the emulator.
     */
    private Share samsungShare(String popup, List<Node> first, java.util.function.BooleanSupplier back) {
        List<Node>[] look = new List[] {first};
        elementUtils.waitUntilTrue("the shared file's name", 5, () -> samsungFile(look[0] = ScreenSnapshot.read(driver)) != null);
        Node file = samsungFile(look[0]);
        Node header = byId(look[0], SEM_HEADER);
        Share share = new Share(null, file == null ? "" : file.text().trim(), Message.NONE);
        int sheetTop = header != null ? header.top() : screenSize().getHeight() / 2;
        tapAtRealistic(screenSize().getWidth() / 2, Math.max(120, sheetTop / 3));
        if (!elementUtils.waitUntilTrue("the screen back after Samsung's share sheet", 10,
                () -> byId(ScreenSnapshot.read(driver), SEM_ROOT) == null && back.getAsBoolean())) {
            throw new IllegalStateException("\"" + popup + "\": Samsung's share sheet did not close with a tap above it. On screen: " + visibleMessages());
        }
        return share;
    }

    /** The file name on Samsung's share sheet: the android:id/text1 on the row of the preview icon. */
    private static Node samsungFile(List<Node> nodes) {
        Node preview = null;
        for (Node n : nodes) if (SEM_PREVIEW.equals(n.id())) preview = n;
        if (preview == null) return null;
        for (Node n : nodes) {
            if ("android:id/text1".equals(n.id()) && !n.text().isBlank() && n.midY() >= preview.top() && n.midY() <= preview.bottom()) return n;
        }
        return null;
    }

    /** Email: no dialog - the app sends the file to the signed-in account and says so. */
    public Message email() {
        String popup = popupTitle();
        tapAction("Email");
        Message message = awaitMessage("Email", 60);
        if (message == Message.NONE) throw new IllegalStateException("\"" + popup + "\": Email showed no message within 60 s. On screen: " + visibleMessages());
        return message;
    }

    /**
     * After a scenario: whatever a failed step left over the Reports screen - Android's Save screen (stopped), its share
     * sheet (a tap above it), the app's message (its X), the range or filter sheet (Cancel / Apply) and the popup (X).
     */
    public void leaveOverlays() {
        List<Node> all = ScreenSnapshot.read(driver);
        if (saveButton(all) != null) {
            utilities.ReportFiles.forceStop(DOCS);
            elementUtils.waitUntilTrue("the app back after the Save screen", 8, () -> saveButton(ScreenSnapshot.read(driver)) == null);
            all = ScreenSnapshot.read(driver);
        }
        Node headline = byId(all, SHARE_HEADLINE);
        if (headline == null) headline = byId(all, SEM_HEADER);   // Samsung's share sheet
        if (headline != null) {
            tapAtRealistic(screenSize().getWidth() / 2, Math.max(120, headline.top() / 3));
            elementUtils.waitUntilTrue("the share sheet closed", 8, () -> {
                List<Node> now = ScreenSnapshot.read(driver);
                return byId(now, SHARE_HEADLINE) == null && byId(now, SEM_ROOT) == null;
            });
        }
        if (snackbar(snapshot()) != null) closeSnackbar();
        if (!chips(snapshot()).isEmpty()) {
            for (Node n : snapshot()) if (n.id().endsWith("_cancelBtn")) tapNode(n);
            elementUtils.waitUntilTrue("the range sheet closed", 6, () -> chips(snapshot()).isEmpty());
        }
        if (byId(snapshot(), FILTER_SHEET_APPLY) != null) {
            tapRequired(utilities.Locators.id(FILTER_SHEET_APPLY), "Apply on the \"Date, Sort, Filter & Column\" sheet");
            elementUtils.waitUntilTrue("the filter sheet closed", 6, () -> byId(snapshot(), FILTER_SHEET_APPLY) == null);
        }
        if (byDesc(snapshot(), "Dismiss") != null && !options(snapshot()).isEmpty()) dismissDropdown("the open dropdown");
        closePopup();
    }

    /** The popup's X; a popup with changes asks "Confirmation Alert" first, answered "Yes, Exit". */
    public void closePopup() {
        List<Node> nodes = snapshot();
        Node close = popupClose(nodes);
        if (close == null) return;
        tapNode(close);
        // the Confirmation Alert comes a moment after the popup has gone (run 8, 2026-11-23: a read in between found
        // neither, and the next card tap met the alert): closed means the categories list shows, twice in a row, with no
        // popup and no alert
        int[] closedReads = {0};
        boolean[] asked = {false};
        if (!elementUtils.waitUntilTrue("the report popup closed", 10, () -> {
            List<Node> now = snapshot();
            if (byId(now, EXIT_CONFIRM) != null) {
                asked[0] = true;
                return true;
            }
            boolean closed = popupClose(now) == null && !categoryNodes(now).isEmpty();
            closedReads[0] = closed ? closedReads[0] + 1 : 0;
            return closedReads[0] >= 2;
        })) throw new IllegalStateException("The report popup did not close with its X. On screen: " + visibleMessages());
        if (asked[0]) {
            tapRequired(utilities.Locators.id(EXIT_CONFIRM), "\"Yes, Exit\" on the Confirmation Alert");
            if (!elementUtils.waitUntilTrue("the report popup closed", 10, () -> {
                List<Node> now = snapshot();
                return popupClose(now) == null && byId(now, EXIT_CONFIRM) == null && !categoryNodes(now).isEmpty();
            })) {
                throw new IllegalStateException("The report popup did not close after \"Yes, Exit\". On screen: " + visibleMessages());
            }
        }
    }
}

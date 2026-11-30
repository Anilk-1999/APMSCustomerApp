package pageObject.insights.machines;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Add Production Plan (job sheet) form of a machine: schedule, instruction, template, the product sheet with its Add
 * New Product popup, each product's target, instruction and raw materials, the date and time pickers, and Submit.
 */
public class ProductionPlanCreatePage extends ProductionPlanBasePage {

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By FORM_TITLE = Locators.description("Add Production Plan");
    private static final By FORM_BACK = Locators.BACK_BUTTON;
    private static final By MACHINE = Locators.id("addNewPlan_machineDropdown");
    private static final By START = Locators.id("addNewPlan_scheduleStartDateField");
    private static final By END = Locators.id("addNewPlan_scheduleEndDateField");
    private static final By INSTRUCTION = Locators.id("addNewPlan_instructionField");
    private static final By TEMPLATE_SWITCH = Locators.id("addNewPlan_templateSwitch");
    private static final By TEMPLATE_NAME = Locators.id("addNewPlan_templateNameField");
    private static final By TEMPLATE_DESC = Locators.id("addNewPlan_templateDescField");
    private static final By ADD_PRODUCT = Locators.id("addNewPlan_addProductBtn");
    private static final By SUBMIT = Locators.id("addNewPlan_submitBtn");
    private static final By EXIT_CONFIRM = Locators.idMatching("jobAlert_confirmExitBtn|backPop_confirmExitBtn");

    private static final By MACHINE_SEARCH = AppiumBy.xpath("//android.widget.EditText[@hint='Search...']");
    private static final By MACHINE_SEARCH_FIELD = AppiumBy.className("android.widget.EditText");

    private static final By SHEET_SEARCH = Locators.id("productSheet_searchField");
    private static final By SHEET_ADD = Locators.idMatching("productSheet_addProductBtn.*");
    private static final By SHEET_SUBMIT = Locators.id("productSheet_submitBtn");
    private static final String SHEET_ITEM = "productSheet_(un)?subscribedItem_(\\d+)";

    private static final By NEW_PRODUCT_TITLE = Locators.description("Add New Product");
    private static final By NEW_PRODUCT_CLOSE = Locators.id("popupTitleMain_close");
    private static final By NEW_PRODUCT_NAME = Locators.id("addProduct_productNameField");
    private static final By NEW_PRODUCT_UOM = Locators.id("addProduct_uomDropdown");
    private static final By NEW_PRODUCT_CONVERSION = Locators.id("addProduct_conversionValueField");
    private static final By NEW_PRODUCT_CONVERSION_UOM = Locators.id("addProduct_conversionUomDropdown");
    private static final By NEW_PRODUCT_SUBMIT = Locators.id("addProduct_submitBtn");

    private static final By RM_TITLE = Locators.descriptionStartingWith("Raw Material List");
    private static final By RM_SEARCH = Locators.id("rawMaterialBottomSheet_searchField");
    private static final By RM_SELECT_ALL = Locators.id("rawMaterialBottomSheet_selectAllButton");
    private static final By RM_CLEAR = Locators.id("rawMaterialBottomSheet_clearSelectedButton");
    private static final By RM_SUBMIT = Locators.id("rawMaterialBottomSheet_submitButton");
    private static final String RM_ITEM = "rawMaterialBottomSheet_rawItem_(\\d+)";

    private static final By DIALOG_OK = AppiumBy.accessibilityId("OK");
    private static final By DIALOG_CANCEL = AppiumBy.accessibilityId("Cancel");
    private static final By NEXT_MONTH = AppiumBy.accessibilityId("Next month");
    private static final By PREVIOUS_MONTH = AppiumBy.accessibilityId("Previous month");
    private static final By CALENDAR_HEADER = Locators.descriptionStartingWith("Select date");
    private static final By CLOCK = Locators.descriptionStartingWith("Select hours");
    private static final By CLOCK_MINUTES = Locators.descriptionStartingWith("Select minutes");
    private static final By CLOCK_TEXT_MODE = AppiumBy.accessibilityId("Switch to text input mode");
    private static final By TEXT_BOXES = AppiumBy.className("android.widget.EditText");
    private static final By PICKER_TILES = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"com.google.android.documentsui:id/item_root\")");
    private static final By PICKER_ROOT = AppiumBy.androidUIAutomator("new UiSelector().packageName(\"com.google.android.documentsui\")");
    private static final By PICKER_SELECT = AppiumBy.xpath(
            "//*[@resource-id='com.google.android.documentsui:id/action_menu_select' or @text='SELECT' or @text='Select']");

    private static final Pattern DAY_BUTTON = Pattern.compile("^(\\d+), \\w+, (\\w+) (\\d+), (\\d{4})(, Today)?$");
    private static final Pattern SELECTED = Pattern.compile("^(\\d+) selected$");

    private final Map<String, String> productIds = new LinkedHashMap<>();
    private Set<String> lastMessages = Set.of();
    private String tickedProduct;
    private String tickedRawMaterial;
    private String tickedRawMaterialProduct;

    public ProductionPlanCreatePage(AndroidDriver driver) { super(driver); }

    private static By fieldOf(String label) {
        return switch (label) {
            case "Schedule Start Date *" -> START;
            case "Schedule End Date *" -> END;
            case "Instruction" -> INSTRUCTION;
            case "Template Name *" -> TEMPLATE_NAME;
            case "Description *" -> TEMPLATE_DESC;
            default -> throw new IllegalArgumentException("No form field \"" + label + "\"");
        };
    }

    private String productId(String product) {
        String id = productIds.get(product);
        if (id == null) throw new IllegalStateException("\"" + product + "\" was not ticked in the product sheet in this scenario");
        return id;
    }

    // ═══════════════════════════════════════════════════════
    //  THE FORM
    // ═══════════════════════════════════════════════════════

    public boolean isFormDisplayed() {
        return elementUtils.waitForPresence(SUBMIT, 15) && elementUtils.isPresent(FORM_TITLE);
    }

    public boolean isFormClosed(int seconds) {
        return elementUtils.waitUntilTrue("form closed", seconds, () -> !elementUtils.isPresent(SUBMIT));
    }

    public boolean isSubmitVisible() { return reveal(SUBMIT, 4); }

    public String formText(String text) {
        return isTextShown(text, 5) ? text : "";
    }

    public String fieldValue(String label) {
        WebElement field = revealed(fieldOf(label), "\"" + label + "\" field");
        return String.valueOf(field.getAttribute("text")).trim();
    }

    public String fieldError(String label) {
        WebElement field = revealed(fieldOf(label), "\"" + label + "\" field");
        String hint = String.valueOf(field.getAttribute("hint"));
        int comma = hint.indexOf(", ");
        return comma < 0 ? "" : hint.substring(comma + 2).trim();
    }

    public boolean isFieldVisible(String label) { return reveal(fieldOf(label), 4); }

    public void typeField(String label, String value) {
        revealed(fieldOf(label), "\"" + label + "\" field");
        typeAllowingRefusal(fieldOf(label), "\"" + label + "\"", value);
        closeKeyboardIfShown();
    }

    public void clickBack() {
        closeKeyboardIfShown();
        tapRequired(FORM_BACK, "the Add Production Plan back arrow");
    }

    public boolean isExitAlertShown(int seconds) { return elementUtils.waitForPresence(EXIT_CONFIRM, seconds); }

    // ═══════════════════════════════════════════════════════
    //  MACHINE NAME
    // ═══════════════════════════════════════════════════════

    private Node machineNode() {
        reveal(MACHINE, 6);
        Node n = byId(snapshot(), "addNewPlan_machineDropdown");
        if (n == null) throw new NoSuchElementException("No Machine Name dropdown on the form. On screen: " + visibleMessages());
        return n;
    }

    public String machineName() {
        String[] lines = machineNode().desc().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public String machineError() {
        String first = machineNode().desc().split("\n")[0];
        int comma = first.indexOf(", ");
        return comma < 0 ? "" : first.substring(comma + 2).trim();
    }

    public boolean isMachineChangeable() { return machineNode().clickable(); }

    public void tapMachineName() { tapNode(machineNode()); }

    public boolean isMachineDropdownOpen(int seconds) { return elementUtils.waitForPresence(MACHINE_SEARCH, seconds); }

    public void openMachineDropdown() {
        tapNode(machineNode());
        if (!isMachineDropdownOpen(8)) throw new IllegalStateException("The Machine Name dropdown did not open. On screen: " + visibleMessages());
    }

    public List<String> machineOptions() {
        List<Node> nodes = snapshot();
        Node search = null;
        for (Node n : nodes) if (n.cls().endsWith("EditText")) search = n;
        List<String> names = new ArrayList<>();
        if (search == null) return names;
        for (Node n : nodes) {
            if (n.cls().endsWith("Button") && n.id().isEmpty() && !n.desc().isBlank() && n.top() > search.bottom()) names.add(n.desc().trim());
        }
        return names;
    }

    public void searchMachine(String text) {
        typeKeepingKeyboard(MACHINE_SEARCH_FIELD, "the Machine Name search", text);
        elementUtils.waitUntilTrue("machine list filtered", 8, () -> machineOptions().stream().allMatch(n -> n.contains(text)));
    }

    public boolean machineListed(String machine) {
        for (int i = 0; i < 20; i++) {
            List<String> options = machineOptions();
            if (options.contains(machine)) return true;
            Node last = null;
            for (Node n : snapshot()) if (n.cls().endsWith("Button") && n.id().isEmpty() && options.contains(n.desc().trim())) last = n;
            if (last == null) return false;
            String before = String.join("|", options);
            pointerDrag(last.midX(), last.midY(), last.midY() - 400);
            if (String.join("|", machineOptions()).equals(before)) return machineOptions().contains(machine);
        }
        return machineOptions().contains(machine);
    }

    public void chooseMachine(String machine) {
        Node option = null;
        for (Node n : snapshot()) if (n.cls().endsWith("Button") && n.id().isEmpty() && n.desc().trim().equals(machine)) option = n;
        if (option == null) throw new NoSuchElementException("The Machine Name dropdown lists no \"" + machine + "\": " + machineOptions());
        tapNode(option);
        if (!elementUtils.waitUntilTrue("machine chosen", 8, () -> machine.equals(machineName()))) throw new IllegalStateException("Not done: " + "machine chosen" + ". On screen: " + visibleMessages());
    }

    public void closeMachineDropdown() {
        closeKeyboardIfShown();
        tapScrimToDismissOverlay();
        if (!elementUtils.waitUntilTrue("dropdown closed", 6, () -> !elementUtils.isPresent(MACHINE_SEARCH))) throw new IllegalStateException("Not done: " + "dropdown closed" + ". On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  TEMPLATE
    // ═══════════════════════════════════════════════════════

    public boolean isTemplateOn() { return reveal(TEMPLATE_NAME, 3); }

    public void switchTemplate(boolean on) {
        if (isTemplateOn() == on) throw new IllegalStateException("The template switch is already " + (on ? "on" : "off"));
        tapElementRealistic(revealed(TEMPLATE_SWITCH, "template switch"));
        if (!elementUtils.waitUntilTrue("template switched", 6, () -> elementUtils.isPresent(TEMPLATE_NAME) == on)) {
            throw new IllegalStateException("The template switch did not turn " + (on ? "on" : "off"));
        }
    }

    // ═══════════════════════════════════════════════════════
    //  DATE AND TIME PICKERS
    // ═══════════════════════════════════════════════════════

    private static By dayButton(LocalDate day) {
        return Locators.descriptionStartingWith(day.getDayOfMonth() + ", " + day.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + ", " + day.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + day.getDayOfMonth() + ", " + day.getYear());
    }

    public void openCalendar(String label) {
        closeKeyboardIfShown();
        revealed(fieldOf(label), "\"" + label + "\" field");
        if (!tapUntilOpens(fieldOf(label), DIALOG_OK, "the \"" + label + "\" calendar")) {
            throw new IllegalStateException("The \"" + label + "\" calendar did not open. On screen: " + visibleMessages());
        }
    }

    public void pickDayInCalendar(LocalDate day) {
        for (int i = 0; i < 3 && !elementUtils.isPresent(dayButton(day)); i++) tapRequired(NEXT_MONTH, "Next month");
        tapRequired(dayButton(day), "day " + day + " in the calendar");
        tapRequired(DIALOG_OK, "the calendar's OK");
        if (!elementUtils.waitForPresence(CLOCK, 6)) throw new IllegalStateException("No clock followed the calendar");
    }

    public void setClock(LocalDateTime at) {
        if (!tapUntilOpens(CLOCK_TEXT_MODE, TEXT_BOXES, "the clock's text input")) {
            throw new IllegalStateException("The clock's text input did not open. On screen: " + visibleMessages());
        }
        List<WebElement> boxes = elementUtils.waitForAll(TEXT_BOXES, 6);
        if (boxes.size() < 2) throw new IllegalStateException("The clock's text input shows " + boxes.size() + " boxes");
        int hour12 = at.getHour() % 12 == 0 ? 12 : at.getHour() % 12;
        clearAndType(boxes.get(0), String.valueOf(hour12));
        clearAndType(boxes.get(1), String.format("%02d", at.getMinute()));
        tapRequired(AppiumBy.accessibilityId(at.getHour() < 12 ? "AM" : "PM"), "AM/PM");
        if (!elementUtils.isPresent(DIALOG_OK)) keyboardUtils.requireKeyboardClosed("the clock's OK");
        tapRequired(DIALOG_OK, "the clock's OK");
        if (!elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(DIALOG_OK))) throw new IllegalStateException("Not done: " + "clock closed" + ". On screen: " + visibleMessages());
    }

    public void pickDateTime(String label, LocalDateTime at) {
        openCalendar(label);
        pickDayInCalendar(at.toLocalDate());
        setClock(at);
    }

    public LocalDateTime pickNow(String label) {
        openCalendar(label);
        tapRequired(DIALOG_OK, "the calendar's OK");
        if (!elementUtils.waitForPresence(CLOCK, 6)) throw new IllegalStateException("No clock followed the calendar");
        tapRequired(DIALOG_OK, "the clock's OK");
        if (!elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(DIALOG_OK))) throw new IllegalStateException("Not done: " + "clock closed" + ". On screen: " + visibleMessages());
        return ProductionPlanTestData.fromField(fieldValue(label));
    }

    public void cancelCalendar() {
        tapRequired(DIALOG_CANCEL, "the calendar's Cancel");
        if (!elementUtils.waitUntilTrue("calendar closed", 6, () -> !elementUtils.isPresent(DIALOG_OK))) throw new IllegalStateException("Not done: " + "calendar closed" + ". On screen: " + visibleMessages());
    }

    public void cancelClock() {
        tapRequired(DIALOG_CANCEL, "the clock's Cancel");
        if (!elementUtils.waitUntilTrue("clock closed", 6, () -> !elementUtils.isPresent(CLOCK))) throw new IllegalStateException("Not done: " + "clock closed" + ". On screen: " + visibleMessages());
    }

    public String calendarSelectedDay() {
        Node header = null;
        for (Node n : snapshot()) if (n.desc().startsWith("Select date")) header = n;
        if (header == null) return "";
        String[] lines = header.desc().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public static String calendarDay(LocalDate day) {
        return day.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH));
    }

    public Map<LocalDate, Boolean> calendarDays() {
        Map<LocalDate, Boolean> days = new LinkedHashMap<>();
        DateTimeFormatter month = DateTimeFormatter.ofPattern("MMMM d yyyy", Locale.ENGLISH);
        for (Node n : snapshot()) {
            Matcher m = DAY_BUTTON.matcher(n.desc().trim());
            if (m.matches()) days.put(LocalDate.parse(m.group(2) + " " + m.group(3) + " " + m.group(4), month), n.enabled());
        }
        return days;
    }

    public boolean isCalendarButtonEnabled(String label) {
        By by = label.equals("Previous month") ? PREVIOUS_MONTH : AppiumBy.accessibilityId(label);
        WebElement b = elementUtils.waitForFirst(by, 5);
        if (b == null) throw new NoSuchElementException("No \"" + label + "\" button in the calendar");
        return "true".equals(b.getAttribute("enabled"));
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCT SHEET
    // ═══════════════════════════════════════════════════════

    public void openProductSheet() {
        closeKeyboardIfShown();
        revealed(ADD_PRODUCT, "Add Products \"+\"");
        if (!tapUntilOpens(ADD_PRODUCT, SHEET_SEARCH, "the product sheet")) {
            throw new IllegalStateException("The product sheet did not open. On screen: " + visibleMessages());
        }
    }

    public boolean isSheetDisplayed(String title) {
        return elementUtils.waitForPresence(Locators.description(title), 10);
    }

    private void sheetDrag(double from, double to) {
        int h = screenSize().getHeight(), w = screenSize().getWidth();
        pointerDrag(w / 2, (int) (h * from), (int) (h * to));
    }

    private Node sheetNode(java.util.function.Predicate<Node> wanted) {
        closeKeyboardIfShown();
        for (double[] way : new double[][] {{0.80, 0.45}, {0.35, 0.80}}) {
            String before = "";
            for (int i = 0; i < 10; i++) {
                List<Node> nodes = i == 0 ? snapshot() : lookAfterDrag(before);
                for (Node n : nodes) if (wanted.test(n)) return n;
                String now = position(nodes);
                if (now.equals(before)) break;
                before = now;
                sheetDrag(way[0], way[1]);
            }
        }
        return null;
    }

    private Node sheetProduct(String name) {
        return sheetNode(n -> n.id().matches(SHEET_ITEM) && n.desc().trim().equals(name));
    }

    public void tickProduct(String name) {
        Node item = sheetProduct(name);
        if (item == null) throw new NoSuchElementException("The product sheet lists no \"" + name + "\". It lists: " + sheetProducts());
        productIds.put(name, item.id().replaceAll(SHEET_ITEM, "$2"));
        tickedProduct = name;
        tapNode(item);
    }

    public void untickProduct(String name) {
        Node item = sheetProduct(name);
        if (item == null) throw new NoSuchElementException("The product sheet lists no \"" + name + "\". It lists: " + sheetProducts());
        tapNode(item);
    }

    public String tickFirstProductOf(String group) {
        String prefix = group.equals("Subscribed") ? "productSheet_subscribedItem_" : "productSheet_unsubscribedItem_";
        Node item = sheetNode(n -> n.id().startsWith(prefix));
        if (item == null) throw new NoSuchElementException("The product sheet has no \"" + group + "\" product");
        tickedProduct = item.desc().trim();
        productIds.put(tickedProduct, item.id().replaceAll(SHEET_ITEM, "$2"));
        tapNode(item);
        return tickedProduct;
    }

    public String tickedProduct() {
        if (tickedProduct == null) throw new IllegalStateException("No product was ticked in this scenario");
        return tickedProduct;
    }

    public boolean isProductTicked(String name) {
        Node item = sheetProduct(name);
        if (item == null) throw new NoSuchElementException("The product sheet lists no \"" + name + "\". It lists: " + sheetProducts());
        return blueShare(new Rectangle(item.left(), item.top(), item.box().getHeight(), 70)) > 0.10;
    }

    private Node groupSelectAll(String group) {
        String id = group.equals("Subscribed") ? "productSheet_selectAllSubscribedBtn" : "productSheet_selectAllUnsubscribedBtn";
        Node n = sheetNode(x -> x.id().equals(id));
        if (n == null) throw new NoSuchElementException("No \"" + group + "\" group in the product sheet");
        return n;
    }

    public String groupSelected(String group) {
        Node selectAll = groupSelectAll(group);
        for (Node n : snapshot()) {
            if (SELECTED.matcher(n.desc().trim()).matches() && Math.abs(n.midY() - selectAll.midY()) < 20) return n.desc().trim();
        }
        return "";
    }

    public int groupCount(String group) {
        Node label = sheetNode(n -> n.desc().trim().equals(group));
        if (label == null) throw new NoSuchElementException("No \"" + group + "\" group in the product sheet");
        String count = countRightOf(snapshot(), label);
        if (count.isEmpty()) throw new IllegalStateException("The \"" + group + "\" group shows no count");
        return Integer.parseInt(count);
    }

    public void clickGroupSelectAll(String group) { tapNode(groupSelectAll(group)); }

    public int groupItemCount(String group) {
        String prefix = group.equals("Subscribed") ? "productSheet_subscribedItem_" : "productSheet_unsubscribedItem_";
        java.util.Set<String> ids = new java.util.LinkedHashSet<>();
        for (double[] way : new double[][] {{0.35, 0.80}, {0.80, 0.45}}) {
            String before = "";
            for (int i = 0; i < 12; i++) {
                List<Node> nodes = i == 0 ? snapshot() : lookAfterDrag(before);
                for (Node n : nodes) if (n.id().startsWith(prefix)) ids.add(n.id());
                String now = position(nodes);
                if (now.equals(before)) break;
                before = now;
                sheetDrag(way[0], way[1]);
            }
        }
        return ids.size();
    }

    public boolean isSheetSearchShown(String hint) {
        WebElement s = elementUtils.waitForFirst(SHEET_SEARCH, 5);
        return s != null && hint.equals(String.valueOf(s.getAttribute("hint")).trim());
    }

    public boolean isSheetSubmitEnabled() {
        Node submit = byId(snapshot(), "productSheet_submitBtn");
        if (submit == null) throw new NoSuchElementException("No Submit on the product sheet");
        return submit.enabled();
    }

    public void searchProducts(String text) {
        inPopup(Locators.description("Select Products"), () -> {
            typeKeepingKeyboard(SHEET_SEARCH, "the product sheet search", text);
            closeKeyboardIfShown();
        });
        elementUtils.waitUntilTrue("products filtered", 8, () -> sheetProducts().stream().allMatch(n -> n.contains(text)));
    }

    public void clearProductSearch() {
        inPopup(Locators.description("Select Products"), () -> {
            clearFieldOrFail(SHEET_SEARCH, "the product sheet search");
            closeKeyboardIfShown();
        });
    }

    public List<String> sheetProducts() {
        List<String> names = new ArrayList<>();
        for (Node n : snapshot()) if (n.id().matches(SHEET_ITEM)) names.add(n.desc().trim());
        return names;
    }

    public boolean sheetListsProduct(String name) { return sheetProduct(name) != null; }

    public void submitProductSheet() {
        tapRequired(SHEET_SUBMIT, "Submit on the product sheet");
        if (!elementUtils.waitUntilTrue("product sheet closed", 8, () -> !elementUtils.isPresent(SHEET_SEARCH))) {
            throw new IllegalStateException("The product sheet stayed open after Submit. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  ADD NEW PRODUCT POPUP
    // ═══════════════════════════════════════════════════════

    public void openNewProductPopup() {
        if (!tapUntilOpens(SHEET_ADD, NEW_PRODUCT_TITLE, "the Add New Product popup")) {
            throw new IllegalStateException("The Add New Product popup did not open. On screen: " + visibleMessages());
        }
    }

    public boolean isPopupDisplayed(String title) {
        By alone = Locators.description(title), withBody = Locators.descriptionStartingWith(title + "\n");
        return elementUtils.waitUntilTrue(title + " shown", 10, () -> elementUtils.isPresent(alone) || elementUtils.isPresent(withBody));
    }

    private static By newProductField(String label) {
        return switch (label) {
            case "Product Name *" -> NEW_PRODUCT_NAME;
            case "Product UOM *" -> NEW_PRODUCT_UOM;
            case "Conversion Value *" -> NEW_PRODUCT_CONVERSION;
            case "Conversion UOM *" -> NEW_PRODUCT_CONVERSION_UOM;
            default -> throw new IllegalArgumentException("No Add New Product field \"" + label + "\"");
        };
    }

    public boolean isNewProductFieldVisible(String label) { return elementUtils.waitForPresence(newProductField(label), 5); }

    public String newProductFieldError(String label) {
        WebElement f = elementUtils.waitForFirst(newProductField(label), 5);
        if (f == null) throw new NoSuchElementException("No \"" + label + "\" in Add New Product");
        String text = f.getAttribute("hint") + " " + f.getAttribute("content-desc");
        for (String message : messagesOnScreen()) if (text.contains(message) && !message.equals(label)) return message;
        int comma = text.indexOf(", ");
        return comma < 0 ? "" : text.substring(comma + 2).split("\n")[0].trim();
    }

    // The popup draws its title first and its fields a moment later; a drag made before they come lands on the product
    // sheet behind it and closes both.
    private void newProductFieldsLoaded() {
        if (!elementUtils.waitForPresence(NEW_PRODUCT_NAME, 10)) {
            throw new IllegalStateException("The Add New Product popup shows no fields. On screen: " + visibleMessages());
        }
    }

    public void typeNewProductField(String label, String value) {
        newProductFieldsLoaded();
        inPopup(NEW_PRODUCT_TITLE, () -> {
            reveal(newProductField(label), 6);
            typeInto(newProductField(label), "Add New Product " + label, value);
            closeKeyboardIfShown();
        });
    }

    // Not clearFieldOrFail: the tap opens the keyboard over the lower fields, which takes them out of the tree, and its
    // look-again then scrolls the screen - a downward drag that closes the popup and the sheet behind it. typeInto
    // closes the keyboard before it reads the field back (the Products module clears these fields the same way).
    public void clearNewProductField(String label) {
        newProductFieldsLoaded();
        inPopup(NEW_PRODUCT_TITLE, () -> {
            reveal(newProductField(label), 6);
            typeInto(newProductField(label), "Add New Product " + label, "");
            closeKeyboardIfShown();
        });
    }

    public void chooseNewProductOption(String label, String option) {
        By dropdown = newProductField(label);
        WebElement trigger = elementUtils.waitForFirst(dropdown, 5);
        if (trigger == null) throw new NoSuchElementException("No " + label + " dropdown in Add New Product");
        Rectangle field = trigger.getRect();
        tapRequired(dropdown, "the Add New Product " + label + " dropdown");
        WebElement choice = null;
        for (int i = 0; i < 10 && choice == null; i++) {
            for (WebElement e : driver.findElements(AppiumBy.accessibilityId(option))) {
                if (!e.getRect().equals(field)) choice = e;
            }
            if (choice == null) elementUtils.waitForPresence(AppiumBy.accessibilityId(option), 1);
        }
        if (choice == null) throw new NoSuchElementException("The " + label + " dropdown offers no \"" + option + "\"");
        tapElementRealistic(choice);
        if (!elementUtils.waitUntilTrue(label + " chosen", 6, () -> {
            WebElement f = elementUtils.firstOrNull(dropdown);
            return f != null && String.valueOf(f.getAttribute("content-desc")).endsWith(option);
        })) throw new IllegalStateException("The " + label + " dropdown did not take \"" + option + "\". On screen: " + visibleMessages());
    }

    public void submitNewProduct() {
        tapRequired(NEW_PRODUCT_SUBMIT, "Submit on Add New Product");
        lastMessages = messagesUntil(15, () -> !elementUtils.isPresent(NEW_PRODUCT_TITLE));
    }

    public void closeNewProductPopup() {
        tapRequired(NEW_PRODUCT_CLOSE, "the Add New Product X");
        if (!elementUtils.waitUntilTrue("popup closed", 8, () -> !elementUtils.isPresent(NEW_PRODUCT_TITLE))) throw new IllegalStateException("Not done: " + "popup closed" + ". On screen: " + visibleMessages());
    }

    public void noteNewProduct(String name) {
        Node item = sheetProduct(name);
        if (item == null) throw new NoSuchElementException("The product sheet lists no new product \"" + name + "\"");
        productIds.put(name, item.id().replaceAll(SHEET_ITEM, "$2"));
        tickedProduct = name;
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCTS ON THE FORM
    // ═══════════════════════════════════════════════════════

    public String addProductsCount() {
        reveal(ADD_PRODUCT, 6);
        List<Node> nodes = snapshot();
        return countRightOf(nodes, byDesc(nodes, "Add Products"));
    }

    private Node productBlock(String product) {
        By remove = Locators.id("addNewPlan_removeProductBtn_" + productId(product));
        if (!reveal(remove, 10)) return null;
        for (Node n : snapshot()) if (n.desc().startsWith(product + "\n")) return n;
        return null;
    }

    private WebElement productControl(By control, String what) {
        if (!reveal(control, 10)) throw new NoSuchElementException("No " + what + " on the form. On screen: " + visibleMessages());
        int height = screenSize().getHeight();
        for (int i = 0; i < 3; i++) {
            WebElement e = elementUtils.waitForFirst(control, 3);
            if (e == null) break;
            Rectangle r = e.getRect();
            if (r.getHeight() >= 40 && r.getY() >= 240 && r.getY() + r.getHeight() <= height * 0.82) return e;
            if (r.getY() < 240) gutterDrag(0.40, 0.55); else gutterDrag(0.65, 0.45);
        }
        WebElement e = elementUtils.waitForFirst(control, 3);
        if (e == null) throw new NoSuchElementException("No " + what + " on the form. On screen: " + visibleMessages());
        return e;
    }

    public boolean isProductOnForm(String product) { return productBlock(product) != null; }

    /**
     * Whether the product's card has a Raw Materials part (its "+"), read going down its card only: the "+" comes after
     * the target and the product instruction, and the card ends with its Control Plan row. Revealing that row first and
     * then coming back up to the "+" sent every product's raw materials on a trip to the form's end and back (2026-11-17).
     */
    public boolean offersRawMaterials(String product) {
        String pid = productId(product);
        By add = Locators.id("addNewPlan_addRawMaterialBtn_" + pid);
        By cpRow = Locators.id("jsCp_row_" + pid);
        if (revealBelowUntil(add, cpRow, 8)) return true;
        // the card's end reached without a "+": no raw materials. Neither below the view (a caller whose view is past
        // the card): the card is searched both ways as before
        if (!elementUtils.isPresent(cpRow)) revealed(cpRow, "the Control Plan row of " + product);
        if (elementUtils.isPresent(add)) return true;
        for (Node n : snapshot()) if (n.desc().startsWith(product + "\n")) return n.desc().contains("\nRaw Materials");
        throw new NoSuchElementException("\"" + product + "\" is not on the form. On screen: " + visibleMessages());
    }

    public void removeProduct(String product) {
        By remove = Locators.id("addNewPlan_removeProductBtn_" + productId(product));
        for (int tap = 0; tap < 2; tap++) {
            tapElementRealistic(revealed(remove, "the X of " + product));
            if (elementUtils.waitUntilTrue(product + " removed", 6, () -> !elementUtils.isPresent(remove))) return;
        }
        throw new IllegalStateException("Not done: " + product + " removed. On screen: " + visibleMessages());
    }

    private By targetOf(String product) { return Locators.id("addNewPlan_targetQuantityField_" + productId(product)); }

    private By productInstructionOf(String product) { return Locators.id("addNewPlan_productInstructionField_" + productId(product)); }

    public void typeTarget(String product, String value) {
        productControl(targetOf(product), "Target Quantity of " + product);
        typeAllowingRefusal(targetOf(product), "Target Quantity of " + product, value);
        closeKeyboardIfShown();
    }

    public String target(String product) {
        return String.valueOf(productControl(targetOf(product), "Target Quantity of " + product).getAttribute("text")).trim();
    }

    public void typeProductInstruction(String product, String value) {
        productControl(productInstructionOf(product), "Instruction of " + product);
        typeAllowingRefusal(productInstructionOf(product), "Instruction of " + product, value);
        closeKeyboardIfShown();
    }

    public String productInstruction(String product) {
        return String.valueOf(productControl(productInstructionOf(product), "Instruction of " + product).getAttribute("text")).trim();
    }

    public String rawMaterialsCount(String product) {
        Node block = productBlock(product);
        if (block == null) throw new NoSuchElementException("\"" + product + "\" is not on the form");
        String[] lines = block.desc().split("\n");
        for (int i = 0; i < lines.length - 1; i++) if (lines[i].trim().equals("Raw Materials")) return lines[i + 1].trim();
        return "";
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIAL SHEET
    // ═══════════════════════════════════════════════════════

    public void openRawMaterialSheet(String product) {
        closeKeyboardIfShown();
        By add = Locators.id("addNewPlan_addRawMaterialBtn_" + productId(product));
        productControl(add, "Raw Materials \"+\" of " + product);
        if (!tapUntilOpens(add, RM_SEARCH, "the raw material sheet")) {
            throw new IllegalStateException("The raw material sheet did not open. On screen: " + visibleMessages());
        }
        tickedRawMaterialProduct = product;
    }

    public boolean isRawMaterialSheetDisplayed() { return elementUtils.waitForPresence(RM_TITLE, 10); }

    private List<Node> rawItems() {
        List<Node> items = new ArrayList<>();
        for (Node n : snapshot()) if (n.id().matches(RM_ITEM)) items.add(n);
        return items;
    }

    public List<String> rawMaterialNames() {
        List<String> names = new ArrayList<>();
        for (Node n : rawItems()) names.add(n.desc().split("\n")[0].trim());
        return names;
    }

    public String tickFirstRawMaterial() {
        List<Node> items = rawItems();
        if (items.isEmpty()) throw new NoSuchElementException("The raw material sheet lists no raw material");
        tickedRawMaterial = items.get(0).desc().split("\n")[0].trim();
        tapElementRealistic(elementUtils.waitForFirst(Locators.id(items.get(0).id() + "_checkbox"), 5));
        if (!elementUtils.waitUntilTrue("raw material ticked", 6, () -> isRawMaterialTicked(tickedRawMaterial))) throw new IllegalStateException("Not done: " + "raw material ticked" + ". On screen: " + visibleMessages());
        return tickedRawMaterial;
    }

    public String tickedRawMaterial() {
        if (tickedRawMaterial == null) throw new IllegalStateException("No raw material was ticked in this scenario");
        return tickedRawMaterial;
    }

    private Node rawItem(String name) {
        for (Node n : rawItems()) if (n.desc().split("\n")[0].trim().equals(name)) return n;
        throw new NoSuchElementException("The raw material sheet lists no \"" + name + "\"");
    }

    public boolean isRawMaterialTicked(String name) {
        Node box = byId(snapshot(), rawItem(name).id() + "_checkbox");
        return box != null && box.checked();
    }

    public int tickedRawMaterialCount() {
        int ticked = 0;
        for (Node n : snapshot()) if (n.id().matches(RM_ITEM + "_checkbox") && n.checked()) ticked++;
        return ticked;
    }

    public String rawMaterialQuantity(String name) {
        String[] lines = rawItem(name).desc().split("\n");
        return lines.length > 1 ? lines[1].trim() : "";
    }

    public void changeRawMaterialQuantity(String name, boolean up) {
        String button = rawItem(name).id() + (up ? "_increaseButton" : "_decreaseButton");
        String before = rawMaterialQuantity(name);
        tapRequired(Locators.id(button), (up ? "+" : "-") + " of " + name);
        elementUtils.waitUntilTrue(name + " quantity changed", 3, () -> !rawMaterialQuantity(name).equals(before));
    }

    public String rawMaterialSheetTitle() {
        for (Node n : snapshot()) if (n.desc().startsWith("Raw Material List")) return n.desc().trim();
        return "";
    }

    public String rawMaterialSelectAllLabel() {
        Node n = byId(snapshot(), "rawMaterialBottomSheet_selectAllButton");
        if (n == null) throw new NoSuchElementException("No Select All on the raw material sheet");
        return n.desc().trim();
    }

    public void clickRawMaterialSheet(String label) {
        By by = label.equals("Clear") ? RM_CLEAR : RM_SELECT_ALL;
        if (!label.equals("Clear") && !rawMaterialSelectAllLabel().equals(label)) {
            throw new IllegalStateException("The raw material sheet button reads \"" + rawMaterialSelectAllLabel() + "\", not \"" + label + "\"");
        }
        int before = tickedRawMaterialCount();
        tapRequired(by, "\"" + label + "\" on the raw material sheet");
        if (!elementUtils.waitUntilTrue("selection changed", 6, () -> tickedRawMaterialCount() != before)) {
            throw new IllegalStateException("\"" + label + "\" left " + before + " raw materials ticked");
        }
    }

    public void searchRawMaterials(String text) {
        inPopup(RM_TITLE, () -> {
            typeKeepingKeyboard(RM_SEARCH, "the raw material search", text);
            closeKeyboardIfShown();
        });
        elementUtils.waitUntilTrue("raw materials filtered", 8, () -> rawMaterialNames().stream().allMatch(n -> n.contains(text)));
    }

    public void submitRawMaterialSheet() {
        tapRequired(RM_SUBMIT, "Submit on the raw material sheet");
        if (!elementUtils.waitUntilTrue("raw material sheet closed", 8, () -> !elementUtils.isPresent(RM_SEARCH))) {
            throw new IllegalStateException("The raw material sheet stayed open after Submit. On screen: " + visibleMessages());
        }
    }

    public void closeRawMaterialSheet() {
        tapScrimToDismissOverlay();
        if (!elementUtils.waitUntilTrue("raw material sheet closed", 8, () -> !elementUtils.isPresent(RM_SEARCH))) {
            throw new IllegalStateException("The raw material sheet did not close. On screen: " + visibleMessages());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIAL ROWS ON THE FORM
    // ═══════════════════════════════════════════════════════

    private String rawMaterialIndex(String product, String rawMaterial) {
        String pid = productId(product);
        By anyRow = Locators.idMatching("addNewPlan_rmSerialNoField_" + pid + "_\\d+_\\d+");
        if (!reveal(anyRow, 10)) throw new NoSuchElementException("\"" + product + "\" shows no raw material row");
        Node block = null;
        for (int i = 0; i < 6 && block == null; i++) {
            for (Node n : snapshot()) if (n.desc().startsWith(rawMaterial + " (") || n.desc().startsWith(rawMaterial + "\n")) block = n;
            if (block == null) gutterDrag(0.70, 0.50);
        }
        if (block == null) throw new NoSuchElementException("No raw material block \"" + rawMaterial + "\" under " + product);
        for (Node n : byIdPattern(snapshot(), "addNewPlan_rmSerialNoField_" + pid + "_(\\d+)_\\d+")) {
            if (n.top() >= block.top() && n.bottom() <= block.bottom()) {
                return n.id().replaceAll("addNewPlan_rmSerialNoField_" + pid + "_(\\d+)_\\d+", "$1");
            }
        }
        throw new NoSuchElementException("No Serial No row inside the \"" + rawMaterial + "\" block");
    }

    private By rowField(String kind, int row) {
        String pid = productId(tickedRawMaterialProduct);
        String k = rawMaterialIndex(tickedRawMaterialProduct, tickedRawMaterial());
        return Locators.id("addNewPlan_rm" + kind + "Field_" + pid + "_" + k + "_" + (row - 1));
    }

    public int rawMaterialRowCount() {
        String pid = productId(tickedRawMaterialProduct);
        String k = rawMaterialIndex(tickedRawMaterialProduct, tickedRawMaterial());
        int rows = 0;
        while (reveal(Locators.id("addNewPlan_rmSerialNoField_" + pid + "_" + k + "_" + rows), 3)) rows++;
        return rows;
    }

    public void typeRowField(String kind, int row, String value) {
        By field = rowField(kind, row);
        revealed(field, kind + " " + row);
        typeAllowingRefusal(field, kind + " " + row + " of " + tickedRawMaterial(), value);
        closeKeyboardIfShown();
    }

    public String rowFieldValue(String kind, int row) {
        return String.valueOf(revealed(rowField(kind, row), kind + " " + row).getAttribute("text")).trim();
    }

    public String rowFieldError(String kind, int row) {
        String hint = String.valueOf(revealed(rowField(kind, row), kind + " " + row).getAttribute("hint"));
        int comma = hint.indexOf(", ");
        return comma < 0 ? "" : hint.substring(comma + 2).trim();
    }

    public void removeRow(int row) {
        String pid = productId(tickedRawMaterialProduct);
        String k = rawMaterialIndex(tickedRawMaterialProduct, tickedRawMaterial());
        By remove = Locators.id("addNewPlan_rmRemoveBtn_" + pid + "_" + k + "_" + (row - 1));
        int before = rawMaterialRowCount();
        tapElementRealistic(revealed(remove, "the remove button of row " + row));
        if (!elementUtils.waitUntilTrue("row removed", 6, () -> rawMaterialRowCount() == before - 1)) throw new IllegalStateException("Not done: " + "row removed" + ". On screen: " + visibleMessages());
    }

    /**
     * Every serial row of the product's raw materials, top to bottom. The card lists them between its raw material "+"
     * and its Control Plan row (jsCp_row_<product>), so the search only goes down and ends at the next raw material's
     * first row or at that Control Plan row - it used to search up and down for rows that do not exist (2026-11-17).
     */
    public void fillEveryRawMaterial(String product, String serialPrefix, String quantity) {
        String pid = productId(product);
        By cpRow = Locators.id("jsCp_row_" + pid);
        int filled = 0;
        for (int k = 0; k < 20; k++) {
            By first = Locators.id("addNewPlan_rmSerialNoField_" + pid + "_" + k + "_0");
            if (!revealBelowUntil(first, cpRow, 6)) break;
            By nextMaterial = Locators.idMatching("addNewPlan_rmSerialNoField_" + pid + "_" + (k + 1) + "_0|jsCp_row_" + pid);
            for (int r = 0; r == 0 || revealBelowUntil(Locators.id("addNewPlan_rmSerialNoField_" + pid + "_" + k + "_" + r), nextMaterial, 3); r++) {
                typeInto(Locators.id("addNewPlan_rmSerialNoField_" + pid + "_" + k + "_" + r), "Serial No", serialPrefix + "-" + k + "-" + r);
                typeInto(Locators.id("addNewPlan_rmQuantityField_" + pid + "_" + k + "_" + r), "Quantity", quantity);
                closeKeyboardIfShown();
                filled++;
            }
        }
        if (filled == 0) throw new IllegalStateException("\"" + product + "\" has no raw material rows to fill");
    }

    // ═══════════════════════════════════════════════════════
    //  RAW MATERIAL PDF
    // ═══════════════════════════════════════════════════════

    public void openPdfPicker() {
        reveal(Locators.description("Upload PDF"), 8);
        Node upload = byDesc(snapshot(), "Upload PDF");
        if (upload == null) throw new NoSuchElementException("No \"Upload PDF\" under " + tickedRawMaterial());
        tapNode(upload);
        if (!elementUtils.waitForPresence(PICKER_ROOT, 15)) throw new IllegalStateException("The file picker did not open. On screen: " + visibleMessages());
    }

    public boolean pickerOffers(String fileName) {
        for (WebElement tile : driver.findElements(PICKER_TILES)) {
            if (!tile.findElements(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + fileName + "\")")).isEmpty()) {
                return "true".equals(tile.getAttribute("enabled"));
            }
        }
        return false;
    }

    public void pickFile(String fileName) {
        By named = AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + fileName + "\")");
        for (int scroll = 0; scroll < 8; scroll++) {
            for (WebElement tile : driver.findElements(PICKER_TILES)) {
                if (tile.findElements(named).isEmpty()) continue;
                Rectangle r = tile.getRect();
                tapAtRealistic(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
                if (!elementUtils.waitUntilTrue("back in the app", 8, () -> !elementUtils.isPresent(PICKER_ROOT))) {
                    WebElement select = elementUtils.waitForFirst(PICKER_SELECT, 3);
                    if (select != null) tapElementRealistic(select);
                    if (!elementUtils.waitUntilTrue("back in the app", 20, () -> !elementUtils.isPresent(PICKER_ROOT))) {
                        throw new IllegalStateException("Choosing \"" + fileName + "\" did not return to the form. On screen: " + visibleMessages());
                    }
                }
                return;
            }
            int h = screenSize().getHeight(), w = screenSize().getWidth();
            pointerDrag(w / 2, (int) (h * 0.75), (int) (h * 0.30));
        }
        throw new NoSuchElementException("The file picker lists no \"" + fileName + "\" - push it to /sdcard/Download first");
    }

    public void uploadPdf(String fileName) {
        openPdfPicker();
        pickFile(fileName);
        lastMessages = messagesUntil(6, () -> hasPdfAttached());
    }

    public boolean hasPdfAttached() {
        String pid = productId(tickedRawMaterialProduct);
        for (Node n : snapshot()) {
            if (n.id().startsWith("addNewPlan_rmViewPdfBtn_" + pid) || n.id().startsWith("addNewPlan_viewPdfBtn_" + pid)
                    || n.id().startsWith("addNewPlan_removePdfBtn_" + pid)) return true;
        }
        return false;
    }

    // ═══════════════════════════════════════════════════════
    //  SUBMIT AND MESSAGES
    // ═══════════════════════════════════════════════════════

    public void submit() {
        closeKeyboardIfShown();
        revealed(SUBMIT, "Submit");
        tapRequired(SUBMIT, "Submit on the production plan form");
        lastMessages = messagesUntil(10, () -> !elementUtils.isPresent(SUBMIT) || hasValidationError());
    }

    public void submitTwiceQuickly() {
        closeKeyboardIfShown();
        WebElement submit = revealed(SUBMIT, "Submit");
        Rectangle r = submit.getRect();
        int x = r.getX() + r.getWidth() / 2, y = r.getY() + r.getHeight() / 2;
        driver.executeScript("mobile: clickGesture", Map.of("x", x, "y", y));
        driver.executeScript("mobile: clickGesture", Map.of("x", x, "y", y));
        lastMessages = messagesUntil(10, () -> !elementUtils.isPresent(SUBMIT));
    }

    private boolean hasValidationError() {
        for (Node n : snapshot()) {
            String t = (n.desc() + " " + n.hint()).toLowerCase();
            if (t.contains("required") || t.contains("must be") || t.contains("should") || t.contains("greater")) return true;
        }
        return false;
    }

    public boolean wasMessageShown(String message) {
        for (String seen : lastMessages) {
            if (seen.equals(message) || List.of(seen.split("/")).contains(message)) return true;
        }
        return isTextShown(message, 5);
    }

    public Set<String> lastMessages() { return lastMessages; }
}

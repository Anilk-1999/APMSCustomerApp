package pageObject.configurations.products;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import utilities.Locators;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * The product list and the read-only View product screen.
 *
 * View renders the same addProduct_* ids as the Add/Edit form, but as android.view.View with
 * enabled=false, and the three dropdowns as Buttons with clickable=false. The rows under Raw
 * Materials / Machine Subscription / Upload PDF are plain Views too — on Edit the same rows are
 * CLICKABLE ImageViews carrying a delete icon, so "is the row clickable" is what separates the
 * two screens, and it is what the delete-icon assertions below read.
 */
public class ProductViewPage extends ProductCreatePage {

    public ProductViewPage(AndroidDriver driver) { super(driver); }


    /** Any node on the View screen; the rows are told apart from the labels by their width. */
    private static final By ANY_NODE = Locators.className("android.view.View");


    /** A locked input: the app renders it as a View with enabled=false. */
    private boolean isFieldLocked(By locator, String label) {
        return !fieldNode(locator, label).isEnabled();
    }

    /** A locked dropdown: the Button stays enabled, but the app clears its clickable flag. */
    private boolean isDropdownLocked(By locator, String label) {
        return !"true".equals(fieldNode(locator, label).getAttribute("clickable"));
    }

    public boolean isProductNameFieldNonEditable()      { return isFieldLocked(NAME_INPUT, "Product Name"); }

    public boolean isProductCodeFieldNonEditable()      { return isFieldLocked(CODE_INPUT, "Product Code"); }

    public boolean isDescriptionFieldNonEditable()      { return isFieldLocked(DESC_INPUT, "Description"); }

    public boolean isConversionValueFieldNonEditable()  { return isFieldLocked(CONVERSION_VALUE_INPUT, "Conversion Value"); }

    public boolean isProductGroupFieldNonEditable()     { return isDropdownLocked(PRODUCT_GROUP_DROPDOWN, "Product Group"); }

    public boolean isProductUOMFieldNonEditable()       { return isDropdownLocked(PRODUCT_UOM_DROPDOWN, "Product UOM"); }

    public boolean isConversionUOMFieldNonEditable()    { return isDropdownLocked(CONVERSION_UOM_DROPDOWN, "Conversion UOM"); }

    public String productNameShownValue()     { return fieldValue(NAME_INPUT, "Product Name"); }

    public String productCodeShownValue()     { return fieldValue(CODE_INPUT, "Product Code"); }

    public String descriptionShownValue()     { return fieldValue(DESC_INPUT, "Description"); }

    public String conversionValueShownValue() { return fieldValue(CONVERSION_VALUE_INPUT, "Conversion Value"); }

    public String productGroupShownValue()  { return dropdownValue(PRODUCT_GROUP_DROPDOWN, "Product Group"); }

    public String productUomShownValue()    { return dropdownValue(PRODUCT_UOM_DROPDOWN, "Product UOM"); }

    public String conversionUomShownValue() { return dropdownValue(CONVERSION_UOM_DROPDOWN, "Conversion UOM"); }

    // ═══════════════════════════════════════════════════════════
    //  SECTION ROWS ON THE READ-ONLY SCREEN
    // ═══════════════════════════════════════════════════════════

    /**
     * The names listed under {@code section}, read off the READ-ONLY screen.
     *
     * {@link ProductCreatePage#countRowsUnder} cannot be reused here: it counts clickable
     * ImageViews, and View has none — it would report every section as empty whatever the
     * Product actually carries. A row here is a full-width View with a content-desc, sitting
     * between this section's label and the next one. The section labels are themselves Views
     * with a content-desc, so width is what tells a row from a label.
     */
    public List<String> viewSectionRowNames(String section, String nextSection) {
        scrollToText(section);
        int from = sectionLabelY(section);
        if (from < 0) {
            throw new NoSuchElementException(
                    "The " + section + " section is not on screen. On screen: " + visibleMessages());
        }
        int to = sectionLabelY(nextSection);
        if (to < 0) {
            to = Integer.MAX_VALUE;
        }
        int rowWidth = driver.manage().window().getSize().getWidth() / 2;
        LinkedHashSet<String> names = new LinkedHashSet<>();
        elementUtils.disableImplicitWait();
        try {
            for (WebElement node : driver.findElements(ANY_NODE)) {
                int y = node.getLocation().getY();
                if (y <= from || y >= to) {
                    continue;
                }
                if (node.getSize().getWidth() < rowWidth) {
                    continue;                      // a label or a caption, not a subscribed row
                }
                String name = node.getAttribute("content-desc");
                if (name != null && !name.trim().isEmpty()) {
                    names.add(name.trim());
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return new ArrayList<>(names);
    }

    public List<String> rawMaterialRowNames() {
        return viewSectionRowNames("Raw Materials", "Machine Subscription");
    }

    public List<String> machineRowNames() {
        return viewSectionRowNames("Machine Subscription", "Upload PDF");
    }

    /**
     * Whether a section still offers its "+", which View must not.
     *
     * Raw Materials publishes an id for its "+"; Machine Subscription does not, so that one is
     * reached the same way the Add form reaches it — the clickable control level with the label.
     */
    public boolean hasSectionAddButton(String section) {
        scrollToText(section);
        if (elementUtils.isPresent(ADD_RAW_MATERIAL_BTN) && "Raw Materials".equals(section)) {
            return true;
        }
        WebElement label = elementUtils.firstOrNull(Locators.descriptionContaining(section));
        if (label == null) {
            throw new NoSuchElementException(
                    "The " + section + " section is not on screen. On screen: " + visibleMessages());
        }
        return controlOnTheRightOf(label) != null;
    }

    /**
     * Rows below the first section label that are still clickable.
     *
     * A row's delete icon has no node of its own — it is painted at the right end of the row, and
     * the row being clickable is the only thing that says it is there. On View that count must be
     * zero.
     */
    public int deletableSectionRowCount() {
        scrollToText("Raw Materials");
        int from = sectionLabelY("Raw Materials");
        if (from < 0) {
            throw new NoSuchElementException(
                    "The Raw Materials section is not on screen. On screen: " + visibleMessages());
        }
        int rows = 0;
        elementUtils.disableImplicitWait();
        try {
            for (WebElement row : driver.findElements(SECTION_ROWS)) {
                if (row.getLocation().getY() > from) {
                    rows++;
                }
            }
        } finally {
            elementUtils.restoreImplicitWait();
        }
        return rows;
    }
}

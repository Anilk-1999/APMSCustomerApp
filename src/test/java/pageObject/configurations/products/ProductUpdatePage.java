package pageObject.configurations.products;

import io.appium.java_client.android.AndroidDriver;

/**
 * The Edit product screen. Editing reuses the Add form, so this extends
 * {@link ProductCreatePage} and holds only what editing adds.
 */
public class ProductUpdatePage extends ProductCreatePage {

    public ProductUpdatePage(AndroidDriver driver) { super(driver); }


    public boolean isProductIdVisible() { return elementUtils.waitForPresence(PRODUCT_ID_FIELD, 5); }

    public boolean isProductNameFieldEditable()     { return isInputEditable(NAME_INPUT); }
    public boolean isProductCodeFieldEditable()      { return isInputEditable(CODE_INPUT); }
    public boolean isProductGroupDropdownEditable()  { return isClickable(PRODUCT_GROUP_DROPDOWN); }
    public void deleteFirstRawMaterialRow() { deleteFirstRowNear("Raw Materials"); }
    public void deleteFirstMachineRow()     { deleteFirstRowNear("Machine Subscription"); }
}

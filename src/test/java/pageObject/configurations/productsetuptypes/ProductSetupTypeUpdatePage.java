package pageObject.configurations.productsetuptypes;

import io.appium.java_client.android.AndroidDriver;

/**
 * The Edit Product Setup Type form.
 *
 * Editing reuses the Add form down to its ids, so everything it needs is on
 * {@link ProductSetupTypeCreatePage}; this type exists to name the flow.
 */
public class ProductSetupTypeUpdatePage extends ProductSetupTypeCreatePage {

    public ProductSetupTypeUpdatePage(AndroidDriver driver) { super(driver); }
}

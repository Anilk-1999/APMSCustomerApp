package pageObject.configurations.productsetuptypes;

import io.appium.java_client.android.AndroidDriver;

/**
 * The read-only View Product Setup Type popup.
 *
 * It renders the same addProductSetup_* ids as the Add and Edit forms, so everything it needs is
 * on {@link ProductSetupTypeCreatePage}; what separates it is the class of each field and the
 * absence of any action button, which that page already reads.
 */
public class ProductSetupTypeViewPage extends ProductSetupTypeCreatePage {

    public ProductSetupTypeViewPage(AndroidDriver driver) { super(driver); }
}

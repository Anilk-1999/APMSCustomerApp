package utilities;

import java.util.HashMap;
import java.util.Map;

/**
 * Shares test state between Step Definition classes within one scenario.
 * PicoContainer injects the same instance across all step classes in a scenario.
 *
 * Usage:
 *   context.set(ContextKey.ACTIVITY_NAME, "Activity_1234");
 *   context.getString(ContextKey.ACTIVITY_NAME);
 */
public class ScenarioContext {

    private final Map<String, Object> store = new HashMap<>();

    // ── Keys (avoid raw string literals in step defs) ─────────────────────────

    public static final String ACTIVITY_NAME          = "ACTIVITY_NAME";
    public static final String ACTIVITY_GROUP_NAME    = "ACTIVITY_GROUP_NAME";
    public static final String HOLIDAY_NAME           = "HOLIDAY_NAME";
    public static final String MACHINE_NAME           = "MACHINE_NAME";
    public static final String PRODUCT_GROUP_NAME     = "PRODUCT_GROUP_NAME";
    public static final String PRODUCT_GROUP_CODE     = "PRODUCT_GROUP_CODE";
    public static final String PRODUCT_NAME           = "PRODUCT_NAME";
    public static final String PRODUCT_SETUP_NAME          = "PRODUCT_SETUP_NAME";
    public static final String PRODUCT_SETUP_TYPE_NAME     = "PRODUCT_SETUP_TYPE_NAME";
    public static final String RAW_MATERIAL_NAME      = "RAW_MATERIAL_NAME";
    /** The names ticked on a Select sheet, so the form can be checked against them. */
    public static final String SELECTED_ITEM_NAMES   = "SELECTED_ITEM_NAMES";

    // What a scenario put INTO a form, so a retention or read-back assertion compares against a
    // known value instead of against whatever the screen happens to show.
    public static final String TYPED_CODE        = "TYPED_CODE";
    public static final String TYPED_DESCRIPTION = "TYPED_DESCRIPTION";
    public static final String TYPED_CONVERSION  = "TYPED_CONVERSION";
    public static final String PICKED_GROUP      = "PICKED_GROUP";
    public static final String PICKED_UOM        = "PICKED_UOM";
    public static final String PICKED_CONV_UOM   = "PICKED_CONV_UOM";
    public static final String SCRAP_NAME             = "SCRAP_NAME";
    public static final String SHIFT_NAME             = "SHIFT_NAME";
    public static final String SHIFT_START_TIME       = "SHIFT_START_TIME";
    public static final String SHIFT_END_TIME         = "SHIFT_END_TIME";
    public static final String SPARE_NAME             = "SPARE_NAME";
    public static final String SPARE_CODE             = "SPARE_CODE";
    public static final String REASON_NAME            = "REASON_NAME";
    public static final String REASON_GROUP_NAME      = "REASON_GROUP_NAME";
    public static final String USER_NAME              = "USER_NAME";
    // Captured off the list row at long-press time: once a sheet or popup is drawn over the list,
    // the row is no longer in the accessibility tree and its code can no longer be read.
    public static final String USER_CODE              = "USER_CODE";
    // The values actually typed into the Add form. Without these the View screen's "should match
    // created data" steps have nothing to compare against and can only ever pass.
    public static final String USER_PHONE             = "USER_PHONE";
    public static final String USER_BLOOD_GROUP       = "USER_BLOOD_GROUP";
    public static final String USER_ROLE              = "USER_ROLE";
    // Every role the Add New User form's Roles list offers, read off the app (never fixed names).
    public static final String USER_ROLES_OFFERED     = "USER_ROLES_OFFERED";
    // The Phone No another User has, read off the Users list, for the duplicate check on the Edit screen.
    public static final String OTHER_USER_PHONE       = "OTHER_USER_PHONE";
    public static final String OTHER_OPERATOR_PHONE   = "OTHER_OPERATOR_PHONE";
    // What a field held after a value it should refuse was typed into it.
    public static final String FIELD_HELD_AFTER_TYPING = "FIELD_HELD_AFTER_TYPING";
    public static final String UPDATED_USER_NAME      = "UPDATED_USER_NAME";
    public static final String OPERATOR_NAME          = "OPERATOR_NAME";
    public static final String UPDATED_OPERATOR_NAME  = "UPDATED_OPERATOR_NAME";
    // The Level picked on the Add / Edit Operator form, and every level its list offers (read off the app).
    public static final String OPERATOR_LEVEL         = "OPERATOR_LEVEL";
    public static final String OPERATOR_LEVELS_OFFERED = "OPERATOR_LEVELS_OFFERED";
    public static final String CURRENT_STATUS         = "CURRENT_STATUS";
    public static final String PENDING_ACTIVITY_NAME  = "PENDING_ACTIVITY_NAME";
    public static final String VIEW_TOGGLE_STATE        = "VIEW_TOGGLE_STATE";
    public static final String MACHINE_COUNT_BEFORE     = "MACHINE_COUNT_BEFORE";

    // ── API ───────────────────────────────────────────────────────────────────

    public void set(String key, Object value) {
        store.put(key, value);
    }

    public Object get(String key) {
        return store.get(key);
    }

    public String getString(String key) {
        Object value = store.get(key);
        return value != null ? String.valueOf(value) : null;
    }

    public boolean contains(String key) {
        return store.containsKey(key);
    }

    public void clear() {
        store.clear();
    }
}

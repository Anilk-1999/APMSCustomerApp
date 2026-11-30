package StepDefinitions.configurations.scraps;

import java.util.ArrayList;
import java.util.List;

public final class ScrapContext {

    private ScrapContext() { }

    private static String sharedName;
    private static String sharedDescription;
    private static String sharedType;
    private static String sharedMetric;
    private static String sharedUom;

    private static String secondName;
    private static String throwawayName;
    private static String typedName;
    private static String typedDescription;
    private static String notedName;
    private static String notedDescription;
    private static String notedRecordId;
    private static String notedRowDescription;

    private static int notedListCount = -1;
    private static int notedSubscribedCount = -1;
    private static int notedTileCount = -1;

    private static int notedSelectedCount = -1;

    private static final List<String> NOTED_OFFERED = new ArrayList<>();
    private static final List<String> NOTED_SUBSCRIBED = new ArrayList<>();
    private static final List<String> TICKED = new ArrayList<>();
    private static final List<String> NOTED_ROW_ORDER = new ArrayList<>();

    private static String lastRemovedCode;

    private static boolean editingShared = true;

    private static String sharedPurpose;

    private static String currentType;
    private static String currentMetric;
    private static String currentUom;

    public static void reset() {
        typedName = null;
        typedDescription = null;
        notedName = null;
        notedDescription = null;
        notedRecordId = null;
        notedRowDescription = null;
        notedListCount = -1;
        notedSubscribedCount = -1;
        notedTileCount = -1;
        notedSelectedCount = -1;
        NOTED_OFFERED.clear();
        NOTED_SUBSCRIBED.clear();
        TICKED.clear();
        NOTED_ROW_ORDER.clear();
        lastRemovedCode = null;
        editingShared = true;
        currentType = null;
        currentMetric = null;
        currentUom = null;
    }

    public static void forgetSharedRecords() {
        sharedName = null;
        sharedDescription = null;
        sharedType = null;
        sharedMetric = null;
        sharedUom = null;
        secondName = null;
        throwawayName = null;
    }

    public static String sharedName() { return require(sharedName, "shared Scrap"); }

    public static boolean hasSharedName() { return sharedName != null; }

    public static void sharedName(String value) { sharedName = value; }

    public static String sharedDescription() { return sharedDescription == null ? "" : sharedDescription; }

    public static void sharedDescription(String value) { sharedDescription = value; }

    /** The record this scenario is working on — the shared one unless it made its own. */
    public static String currentType() {
        return currentType != null ? currentType : sharedType();
    }

    public static String currentMetric() {
        return currentMetric != null ? currentMetric : sharedMetric();
    }

    public static String currentUom() {
        return currentUom != null ? currentUom : sharedUom();
    }

    public static void current(String type, String metric, String unit) {
        currentType = type;
        currentMetric = metric;
        currentUom = unit;
    }

    public static String sharedType() { return require(sharedType, "shared Scrap's type"); }

    public static void sharedType(String value) { sharedType = value; }

    public static String sharedMetric() { return require(sharedMetric, "shared Scrap's metric"); }

    public static void sharedMetric(String value) { sharedMetric = value; }

    public static String sharedUom() { return require(sharedUom, "shared Scrap's unit"); }

    public static void sharedUom(String value) { sharedUom = value; }

    public static String secondName() { return require(secondName, "second Scrap"); }

    public static void secondName(String value) { secondName = value; }

    public static String throwawayName() { return require(throwawayName, "throwaway Scrap"); }

    public static void throwawayName(String value) { throwawayName = value; }

    public static String typedName() { return require(typedName, "name that was entered"); }

    public static void typedName(String value) { typedName = value; }

    public static String typedDescription() { return require(typedDescription, "description that was entered"); }

    public static void typedDescription(String value) { typedDescription = value; }

    public static String notedName() { return require(notedName, "noted name"); }

    public static void notedName(String value) { notedName = value; }

    public static String notedDescription() { return notedDescription == null ? "" : notedDescription; }

    public static void notedDescription(String value) { notedDescription = value; }

    public static String notedRecordId() { return require(notedRecordId, "noted Scrap ID"); }

    public static void notedRecordId(String value) { notedRecordId = value; }

    public static String notedRowDescription() { return require(notedRowDescription, "noted row"); }

    public static void notedRowDescription(String value) { notedRowDescription = value; }

    public static int notedListCount() { return requireCount(notedListCount, "Scraps count"); }

    public static void notedListCount(int value) { notedListCount = value; }

    public static int notedSubscribedCount() {
        return requireCount(notedSubscribedCount, "subscribed product count");
    }

    public static void notedSubscribedCount(int value) { notedSubscribedCount = value; }

    public static int notedTileCount() { return requireCount(notedTileCount, "product tile count"); }

    public static void notedTileCount(int value) { notedTileCount = value; }

    public static int notedSelectedCount() {
        return requireCount(notedSelectedCount, "selected product count");
    }

    public static void notedSelectedCount(int value) { notedSelectedCount = value; }

    public static List<String> notedOffered() { return NOTED_OFFERED; }

    public static List<String> notedSubscribed() { return NOTED_SUBSCRIBED; }

    public static List<String> ticked() { return TICKED; }

    public static List<String> notedRowOrder() { return NOTED_ROW_ORDER; }

    public static String sharedPurpose() { return sharedPurpose; }

    public static void sharedPurpose(String value) { sharedPurpose = value; }

    public static boolean editingShared() { return editingShared; }

    public static void editingShared(boolean value) { editingShared = value; }

    public static String lastRemovedCode() { return require(lastRemovedCode, "removed product"); }

    public static void lastRemovedCode(String value) { lastRemovedCode = value; }

    private static String require(String value, String what) {
        if (value == null) {
            throw new IllegalStateException("No " + what
                    + " has been recorded, so this step has nothing to work with.");
        }
        return value;
    }

    private static int requireCount(int value, String what) {
        if (value < 0) {
            throw new IllegalStateException("No " + what
                    + " was noted, so this step has nothing to compare against.");
        }
        return value;
    }
}

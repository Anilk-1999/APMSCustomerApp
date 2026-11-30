package pageObject.insights.machines;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object — cancelling a New production plan: the swipe actions of a plan card, the Cancel Record popup, its
 * Confirmation Alert, the Cancelled list and the Cancelled Plan Details popup.
 */
public class ProductionPlanCancelPage extends ProductionPlanViewPage {

    private static final By CANCEL_TITLE = Locators.description("Cancel Record");
    private static final By CANCEL_REASON = Locators.id("cancelledJobSheet_reasonField");
    private static final By CANCEL_CONFIRM = Locators.id("cancelledJobSheet_confirmCancelBtn");
    private static final By CANCEL_CLOSE = Locators.id("cancelledJobSheet_closeBtn");
    private static final By EXIT_CONFIRM = Locators.idMatching("jobAlert_confirmExitBtn|backPop_confirmExitBtn");
    private static final By EXIT_CLOSE = Locators.idMatching("jobAlert_closeBtn|backPop_closeBtn");
    private static final By ACTIONS = Locators.idMatching("m2PlanWidget_(edit|reschedule|cancel|completed)Btn_\\d+");
    private static final By CANCELLED_RANGE = Locators.id("cancelledJob_filterTile");
    private static final By DETAILS_TITLE = Locators.description("Cancelled Plan Details");

    public ProductionPlanCancelPage(AndroidDriver driver) { super(driver); }

    // ═══════════════════════════════════════════════════════
    //  SWIPE ACTIONS
    // ═══════════════════════════════════════════════════════

    public List<String> swipeForActions(String number) {
        Node card = null;
        if (!reveal(Locators.descriptionStartingWith(number + "\n"), 10)) throw new NoSuchElementException("No plan " + number + " in the list. On screen: " + visibleMessages());
        for (Node n : snapshot()) if (n.desc().startsWith(number + "\n")) card = n;
        if (card == null) throw new NoSuchElementException("No plan " + number + " in the list");
        slowSwipeLeft(card.box());
        elementUtils.waitForPresence(ACTIONS, 3);
        return shownActions();
    }

    public List<String> shownActions() {
        List<String> labels = new ArrayList<>();
        for (Node n : byIdPattern(snapshot(), "m2PlanWidget_(edit|reschedule|cancel|completed)Btn_\\d+")) labels.add(n.desc().trim());
        return labels;
    }

    public String openNewListWithAutomationPlan() {
        clickCell("New");
        List<Card> cards = cards();
        String plan = lowestPriorityLedgerNewPlan(cards);
        if (plan != null) return plan;
        clickListBack();
        if (cards.size() >= ProductionPlanTestData.PLAN_LIMIT) {
            ensureBelowLimit();
            plan = createQuickPlan(new ProductionPlanCreatePage(driver), 0);
            clickCell("New");
            return plan;
        }
        java.util.Set<String> before = new java.util.LinkedHashSet<>();
        for (Card c : cards) before.add(c.number());
        return saveQuickPlanAndOpenNewList(new ProductionPlanCreatePage(driver), 0, before);
    }

    public String firstPlanWithStatus(String status) {
        for (Card c : cards()) if (c.status().replace("-", " ").equalsIgnoreCase(status)) return c.number();
        return null;
    }

    public String planStatus(String number) {
        for (Card c : cards()) if (c.number().equals(number)) return c.status();
        return "";
    }

    public String planSchedule(String number) {
        for (Card c : cards()) if (c.number().equals(number)) return c.schedule();
        throw new NoSuchElementException("No plan " + number + " in the list");
    }

    // ═══════════════════════════════════════════════════════
    //  CANCEL RECORD POPUP
    // ═══════════════════════════════════════════════════════

    public String cancelReasonHint() {
        WebElement field = elementUtils.waitForFirst(CANCEL_REASON, 5);
        if (field == null) throw new NoSuchElementException("No Reason to Cancel field. On screen: " + visibleMessages());
        return String.valueOf(field.getAttribute("hint")).trim();
    }

    public String cancelReasonLabel() {
        String hint = cancelReasonHint();
        int comma = hint.indexOf(", ");
        return (comma < 0 ? hint : hint.substring(0, comma)).trim();
    }

    public String cancelReasonError() {
        String hint = cancelReasonHint();
        int comma = hint.indexOf(", ");
        return comma < 0 ? "" : hint.substring(comma + 2).trim();
    }

    public String cancelReason() {
        WebElement field = elementUtils.waitForFirst(CANCEL_REASON, 5);
        if (field == null) throw new NoSuchElementException("No Reason to Cancel field. On screen: " + visibleMessages());
        return String.valueOf(field.getAttribute("text"));
    }

    public boolean isYesCancelShown() {
        WebElement b = elementUtils.waitForFirst(CANCEL_CONFIRM, 5);
        return b != null && "Yes, Cancel".equals(String.valueOf(b.getAttribute("content-desc")).trim());
    }

    public void typeCancelReasonAllowingRefusal(String reason) {
        typeAllowingRefusal(CANCEL_REASON, "Reason to Cancel", reason);
        closeKeyboardIfShown();
    }

    public void tryYesCancel() {
        tapRequired(CANCEL_CONFIRM, "\"Yes, Cancel\"");
        elementUtils.waitUntilTrue("refusal shown", 6, () -> !cancelReasonError().isEmpty() || !elementUtils.isPresent(CANCEL_TITLE));
    }

    public void closeCancelPopup() {
        tapRequired(CANCEL_CLOSE, "the Cancel Record X");
        if (!elementUtils.waitUntilTrue("popup closed or alert shown", 8, () -> !elementUtils.isPresent(CANCEL_TITLE) || elementUtils.isPresent(EXIT_CONFIRM))) {
            throw new IllegalStateException("The Cancel Record X did nothing. On screen: " + visibleMessages());
        }
    }

    public boolean isCancelPopupClosed() {
        return elementUtils.waitUntilTrue("Cancel Record closed", 6, () -> !elementUtils.isPresent(CANCEL_TITLE));
    }

    // ═══════════════════════════════════════════════════════
    //  CONFIRMATION ALERT
    // ═══════════════════════════════════════════════════════

    public boolean isExitAlertShown(int seconds) { return elementUtils.waitForPresence(EXIT_CONFIRM, seconds); }

    public void confirmExit() {
        tapRequired(EXIT_CONFIRM, "\"Yes, Exit\" on the Confirmation Alert");
        if (!elementUtils.waitUntilTrue("alert closed", 6, () -> !elementUtils.isPresent(EXIT_CONFIRM))) throw new IllegalStateException("Not done: " + "alert closed" + ". On screen: " + visibleMessages());
    }

    public void closeExitAlert() {
        tapRequired(EXIT_CLOSE, "the Confirmation Alert X");
        if (!elementUtils.waitUntilTrue("alert closed", 6, () -> !elementUtils.isPresent(EXIT_CONFIRM))) throw new IllegalStateException("Not done: " + "alert closed" + ". On screen: " + visibleMessages());
    }

    // ═══════════════════════════════════════════════════════
    //  CANCELLED LIST AND DETAILS
    // ═══════════════════════════════════════════════════════

    public String[] cancelledCard(String number) {
        if (!elementUtils.waitForPresence(CANCELLED_RANGE, 20)) throw new IllegalStateException("The Cancelled list did not open. On screen: " + visibleMessages());
        elementUtils.waitUntilTrue("cancelled plans loaded", 15, () -> anyDescContains(snapshot(), "#JS") || anyDescContains(snapshot(), "End Of List"));
        String[] card = cardShown(snapshot(), number);
        if (card != null) return card;
        // The list runs oldest first and grows all day (120 plans by 01:54, the newest last), so a plan just cancelled
        // sits at its end. It does not fling - a fast stroke moves it one screen like a slow one (ProbeFlingDistance) -
        // so it is crossed in long drags, five at a time with the screen read only between batches, then searched
        // upward from the end.
        for (int batch = 0; batch < 12 && byDesc(snapshot(), "End Of List") == null; batch++) {
            for (int drag = 0; drag < 5; drag++) gutterDrag(0.90, 0.10);
        }
        String before = "";
        for (int drag = 0; drag < 80; drag++) {
            List<Node> nodes = drag == 0 ? snapshot() : lookAfterDrag(before);
            card = cardShown(nodes, number);
            if (card != null) return card;
            String now = position(nodes);
            if (now.equals(before)) break;
            before = now;
            gutterDrag(0.30, 0.75);
        }
        throw new NoSuchElementException("Plan " + number + " is not in the Cancelled list (searched from its end to its top). On screen: " + visibleMessages());
    }

    private static String[] cardShown(List<Node> nodes, String number) {
        for (Node n : nodes) if (n.desc().startsWith(number + "\n") && n.bottom() - n.top() > 100) return n.desc().split("\n");
        return null;
    }

    public void openCancelledCard(String number) {
        cancelledCard(number);
        Node card = null;
        for (Node n : snapshot()) if (n.desc().startsWith(number + "\n")) card = n;
        if (card == null) throw new NoSuchElementException("Plan " + number + " is not in the Cancelled list");
        tapAtRealistic(card.left() + 90, card.midY());
        if (!elementUtils.waitForPresence(DETAILS_TITLE, 10)) throw new IllegalStateException("Plan " + number + " opened no Cancelled Plan Details. On screen: " + visibleMessages());
        if (!elementUtils.waitUntilTrue("details loaded", 10, () -> anyDescContains(snapshot(), number))) {
            throw new IllegalStateException("The Cancelled Plan Details of " + number + " showed only its title");
        }
    }

    public List<String> cancelledDetailsLines() {
        List<String> lines = new ArrayList<>();
        for (Node n : snapshot()) for (String line : n.desc().split("\n")) if (!line.isBlank()) lines.add(line.trim());
        return lines;
    }

}

package pageObject.hmi;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * The HMI's full-screen reason pickers: "Select logout reason" (Log out on IDLE), "Exit reason" (Exit Setup) and "On
 * Hold reason" (Hold Setup). Each has a subtitle, a "Search reason..." field, a refresh button and one card per
 * reason (the card's text and description are the reason's name); picking a card carries on at once.
 * The screen behind the picker stays in the accessibility tree (its tiles look like reason cards), so everything is
 * read from the nodes that come after the picker's title.
 */
public class HmiReasonPage extends HmiPage {

    public static final String LOGOUT = "Select logout reason";
    public static final String EXIT_SETUP = "Exit reason";
    public static final String HOLD_SETUP = "On Hold reason";

    private static final int CARD_MIN_HEIGHT = 150;
    private final String title;

    public HmiReasonPage(String title) {
        this.title = title;
    }

    private Optional<HmiNode> titleNode(List<HmiNode> nodes) {
        return first(nodes, text(title));
    }

    private List<HmiNode> after(List<HmiNode> nodes, Predicate<HmiNode> match) {
        HmiNode heading = titleNode(nodes).orElse(null);
        if (heading == null) {
            return List.of();
        }
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() > heading.index()).filter(match).collect(Collectors.toList());
    }

    private List<HmiNode> cards(List<HmiNode> nodes) {
        return after(nodes, n -> n.height() >= CARD_MIN_HEIGHT && n.width() < 400 && !n.text().isEmpty() && n.text().equals(n.description()))
                .stream().sorted(Comparator.comparingInt(HmiNode::y).thenComparingInt(HmiNode::x)).collect(Collectors.toList());
    }

    public boolean isOpen(int secs) {
        return waitFor("the reason picker \"" + title + "\"", secs, nodes -> titleNode(nodes).isPresent() && !cards(nodes).isEmpty() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the reason picker \"" + title + "\" to close", secs, nodes -> titleNode(nodes).isEmpty() ? Boolean.TRUE : null) != null;
    }

    public String subtitle() {
        HmiNode heading = require("\"" + title + "\"", WAIT_SECS, text(title));
        return after(screen(), n -> n.y() > heading.y() + 10 && n.y() < heading.y() + 60 && !n.text().isEmpty()).stream()
                .map(HmiNode::text).findFirst().orElse("");
    }

    public List<String> reasons() {
        return cards(screen()).stream().map(HmiNode::text).collect(Collectors.toList());
    }

    public List<String> waitForReasons(String what, int secs, Predicate<List<String>> done) {
        List<String> seen = waitFor(what, secs, nodes -> {
            List<String> now = cards(nodes).stream().map(HmiNode::text).collect(Collectors.toList());
            return done.test(now) ? now : null;
        });
        return seen != null ? seen : reasons();
    }

    private HmiNode searchField() {
        return after(screen(), n -> n.role().equals("text") && n.width() > 500).stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI " + title + ": no search field. The HMI showed: " + visibleTexts()));
    }

    public boolean hasSearchField() {
        return !after(screen(), n -> n.role().equals("text") && n.width() > 500).isEmpty();
    }

    public void search(String text) {
        hmi.tap(searchField());
        hmi.typeText(text);
    }

    /** Empties the search field so every reason is listed again (a search with no match leaves no card to pick). */
    public void clearSearch() {
        hmi.tap(searchField());
        hmi.keys("ctrl+a BackSpace");
        if (waitFor("the reasons to come back", 5, nodes -> cards(nodes).isEmpty() ? null : Boolean.TRUE) == null) {
            throw new IllegalStateException("HMI " + title + ": clearing the search brought no reason back. The HMI showed: " + visibleTexts());
        }
    }

    public boolean hasRefresh() {
        return !after(screen(), desc("Refresh Reasons")).isEmpty();
    }

    public void refresh() {
        hmi.tap(after(screen(), desc("Refresh Reasons")).stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI " + title + ": no refresh button. The HMI showed: " + visibleTexts())));
    }

    /** A Cancel that the user can see and tap: on screen with a real height (the logout picker's has none, finding F12). */
    public boolean hasVisibleCancel() {
        return !after(screen(), text("Cancel").and(n -> n.height() >= 20)).isEmpty();
    }

    public void pick(String reason) {
        HmiNode card = cards(screen()).stream().filter(n -> n.text().equals(HmiNode.normalize(reason))).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI " + title + ": no reason \"" + reason + "\". The HMI showed: " + visibleTexts()));
        hmi.tap(card);
    }
}

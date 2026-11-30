package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.WebElement;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Machine view > ⋮ > Upcoming Manual Health: one card per manual health parameter of the machine, "# <code>\n/ \n<name>\n
 * <unit>\n<due time>\n<due date>\nUpdate between <from> - <to> time to avoid machine stoppage.\n<who> has updated the
 * health value to <value> <unit> at <time>.\n<who>". A card opens "Add Manual Health Value" (value, comments, images,
 * Submit). When a due time passes without a value the HMI stops the machine and refuses actions ("Action required
 * first"), so the runs send the parameter's last value again before that.
 */
public class MachineManualHealthPage extends ProductionPlanBasePage {

    private static final String CARD = "manualHealthWidget_card_.+";
    private static final Pattern LAST_VALUE = Pattern.compile("updated the health value to (\\S+)");

    public record Entry(String code, String name, String dueDate, String lastUpdate) {
    }

    public MachineManualHealthPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isOpen(int secs) {
        return elementUtils.waitForPresence(Locators.idMatching(CARD), secs);
    }

    /**
     * Each card with its text: on the card node itself, or (2026-11-19) on the child that starts with "# <code>" - the card
     * node then has none. The text's lines without the empty ones and the "/" before the icon: "# HPA0002", name, unit,
     * due time, due date, "Update between ...", "<who> has updated the health value to ...".
     */
    private java.util.Map<Node, List<String>> cards() {
        List<Node> nodes = snapshot();
        java.util.Map<Node, List<String>> cards = new java.util.LinkedHashMap<>();
        for (Node card : byIdPattern(nodes, CARD)) {
            String code = card.id().substring(card.id().lastIndexOf('_') + 1);
            String text = card.desc();
            if (text.isBlank()) {
                for (Node n : nodes) if (n.desc().startsWith("# " + code)) { text = n.desc(); break; }
            }
            List<String> lines = new ArrayList<>();
            for (String l : text.split("\n")) if (!l.isBlank() && !l.trim().equals("/")) lines.add(l.trim());
            cards.put(card, lines);
        }
        return cards;
    }

    public List<Entry> entries() {
        List<Entry> entries = new ArrayList<>();
        for (List<String> l : cards().values()) {
            if (l.size() < 5) continue;
            String last = l.stream().filter(s -> LAST_VALUE.matcher(s).find()).findFirst().orElse("");
            entries.add(new Entry(l.get(0).replace("#", "").trim(), l.get(1), l.get(4), last));
        }
        return entries;
    }

    /**
     * Opens the parameter's card, types its last value again ("has updated the health value to <value>") and submits.
     * Returns the value sent.
     */
    public String sendLastValue(String name) {
        Node card = null;
        String text = "";
        for (java.util.Map.Entry<Node, List<String>> c : cards().entrySet()) {
            if (c.getValue().size() > 1 && c.getValue().get(1).equals(name)) { card = c.getKey(); text = String.join("\n", c.getValue()); }
        }
        if (card == null) throw new IllegalStateException("Customer app Upcoming Manual Health lists no \"" + name + "\": " + entries());
        Matcher last = LAST_VALUE.matcher(text);
        if (!last.find()) throw new IllegalStateException("Customer app Upcoming Manual Health: \"" + name + "\" shows no last value: " + card.desc().replace('\n', '/'));
        String value = last.group(1);
        tapNode(card);
        WebElement field = elementUtils.waitForFirst(Locators.id("addManualAnalog_healthValueField"), 10);
        if (field == null) throw new IllegalStateException("Customer app: \"" + name + "\" did not open Add Manual Health Value. On screen: " + visibleMessages());
        field.click();
        field.sendKeys(value);
        keyboardUtils.requireKeyboardClosed("the manual health Submit");
        tapRequired(Locators.id("addManualAnalog_submitBtn"), "the manual health Submit");
        if (!elementUtils.waitForAbsence(Locators.id("addManualAnalog_healthValueField"), 15)) {
            throw new IllegalStateException("Customer app: Add Manual Health Value stayed open after Submit. On screen: " + visibleMessages());
        }
        System.out.println("[App] manual health " + name + " updated with its last value " + value);
        return value;
    }
}

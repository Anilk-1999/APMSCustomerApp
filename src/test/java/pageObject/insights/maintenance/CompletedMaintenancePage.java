package pageObject.insights.maintenance;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.NoSuchElementException;

import io.appium.java_client.android.AndroidDriver;
import pageObject.insights.machines.ProductionPlanBasePage;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Maintenance > Maintenance Tracker > Completed: "Completed Maintenance", its "Selected Range" (01 Nov 2026
 * 08:00 to 25 Nov 2026 07:59 - this month when it opens), the tabs "Preventive (PM)" and "Breakdown (BDM)" with their
 * counts (completedPage_pmTab / _bdmTab) - the counts are what the checks read - and a card per request.
 */
public class CompletedMaintenancePage extends ProductionPlanBasePage {

    private static final String TILE = "maintenanceAnalysis_completedTile";

    public CompletedMaintenancePage(AndroidDriver driver) {
        super(driver);
    }

    /** The count on the Maintenance Tracker's Completed tile ("13\nCompleted"), read once the tracker shows it. */
    public int trackerCompletedCount() {
        String[] count = {""};
        if (!elementUtils.waitUntilTrue("the Completed tile's count", 15, () -> {
            Node tile = byId(snapshot(), TILE);
            if (tile == null) return false;
            count[0] = tile.desc().split("\n")[0].trim();
            return count[0].matches("\\d+");
        })) throw new NoSuchElementException("The Maintenance Tracker's Completed tile shows no count. On screen: " + visibleMessages());
        return Integer.parseInt(count[0]);
    }

    /** From the Maintenance Tracker: its Completed tile, then the list's tabs waited for. */
    public void openFromTracker() {
        if (!elementUtils.waitUntilTrue("the Maintenance Tracker's Completed tile", 15, () -> byId(snapshot(), TILE) != null)) {
            throw new NoSuchElementException("The Maintenance Tracker shows no Completed tile (" + TILE + "). On screen: " + visibleMessages());
        }
        tapNode(byId(snapshot(), TILE));
        if (!elementUtils.waitUntilTrue("the Completed list", 15, () -> byId(snapshot(), "completedPage_pmTab") != null)) {
            throw new IllegalStateException("The Completed tile opened no Completed list. On screen: " + visibleMessages());
        }
        // the list loads after its frame: "Selected Range" with no dates and both tabs at 0 for a moment (2026-11-24);
        // loaded = the range has its dates and two reads in a row show the same tabs
        String[] last = {""};
        if (!elementUtils.waitUntilTrue("the Completed list loaded", 20, () -> {
            List<Node> nodes = snapshot();
            String look = rangeIn(nodes) + "|" + nodes.stream().filter(n -> n.id().matches("completedPage_\\w+Tab")).map(Node::desc).toList();
            boolean loaded = !rangeIn(nodes).isEmpty() && look.equals(last[0]);
            last[0] = look;
            return loaded;
        })) throw new IllegalStateException("The Completed list did not load its range and counts within 20 s. On screen: " + visibleMessages());
    }

    private static final Pattern SHOWN = Pattern.compile("\\d{2} \\w{3} \\d{4} \\d{2}:\\d{2} to \\d{2} \\w{3} \\d{4} \\d{2}:\\d{2}");

    /** The range in these nodes, "" when the list has not shown its dates yet. */
    private static String rangeIn(List<Node> nodes) {
        for (Node n : nodes) {
            // its blanks are not all plain spaces (a no-break space reads like one): every kind of blank is made a space
            String desc = n.desc().replaceAll("[\\p{Z}\\s]+", " ");
            if (!desc.contains("Selected Range")) continue;
            Matcher m = SHOWN.matcher(desc);
            if (m.find()) return m.group();
        }
        return "";
    }

    /** "01 Nov 2026 08:00 to 25 Nov 2026 07:59". */
    public String range() {
        String shown = rangeIn(snapshot());
        if (!shown.isEmpty()) return shown;
        throw new NoSuchElementException("The Completed list shows no Selected Range. On screen: " + visibleMessages());
    }

    private Node tab(String name) {
        for (Node n : snapshot()) if (n.id().matches("completedPage_\\w+Tab") && n.desc().contains("\n" + name + "\n")) return n;
        throw new NoSuchElementException("The Completed list has no \"" + name + "\" tab. On screen: " + visibleMessages());
    }

    /** The count on the tab ("Preventive (PM)" -> 12). */
    public int tabCount(String name) {
        String[] lines = tab(name).desc().split("\n");
        return Integer.parseInt(lines[lines.length - 1].trim());
    }
}

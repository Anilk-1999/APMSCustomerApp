package pageObject.insights.reports;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.NoSuchElementException;

import io.appium.java_client.android.AndroidDriver;
import utilities.ScreenSnapshot.Node;

/**
 * Insights > Report > MIS: a row per PDF report the unit can e-mail ("Daily MIS Report\n&lt;description&gt;") with its
 * switch (reportPdfPage_toggleSwitch_&lt;key&gt;, checked = subscribed). A tap on a switch asks "Confirmation Alert" -
 * "Are you sure you want to enable|disable &lt;report&gt;?" - with Cancel (reportPdfPage_cancelBtn) and Yes
 * (reportPdfPage_confirmYesBtn); Yes answers with a message. The subscription is the signed-in user's own.
 */
public class ReportMisPage extends ReportsPage {

    private static final String SWITCH = "reportPdfPage_toggleSwitch_";
    private static final String CANCEL = "reportPdfPage_cancelBtn";
    private static final String YES = "reportPdfPage_confirmYesBtn";

    public ReportMisPage(AndroidDriver driver) {
        super(driver);
    }

    /** A MIS report: its key (from the switch id), name, description and whether its switch is on. */
    public record MisReport(String key, String name, String description, boolean on) {
    }

    public boolean isListShown(int seconds) {
        return elementUtils.waitUntilTrue("the MIS list", seconds, () -> snapshot().stream().anyMatch(n -> n.id().startsWith(SWITCH)));
    }

    public List<MisReport> reports() {
        List<Node> nodes = snapshot();
        List<MisReport> reports = new ArrayList<>();
        for (Node s : nodes) {
            if (!s.id().startsWith(SWITCH)) continue;
            String name = "", description = "";
            for (Node n : nodes) {
                if (!n.id().isEmpty() || !n.desc().contains("\n")) continue;
                if (n.top() <= s.midY() && n.bottom() >= s.midY() && n.left() < s.left()) {
                    String[] lines = n.desc().split("\n", 2);
                    name = lines[0].trim();
                    description = lines[1].trim();
                }
            }
            reports.add(new MisReport(s.id().substring(SWITCH.length()), name, description, s.checked()));
        }
        return reports;
    }

    public MisReport report(String key) {
        for (MisReport r : reports()) if (r.key().equals(key)) return r;
        throw new NoSuchElementException("The MIS tab has no switch " + SWITCH + key + ". On screen: " + visibleMessages());
    }

    /** Taps the report's switch and returns the question of the Confirmation Alert it opens. */
    public String clickSwitch(String key) {
        Node s = byId(snapshot(), SWITCH + key);
        if (s == null) throw new NoSuchElementException("The MIS tab has no switch " + SWITCH + key + ". On screen: " + visibleMessages());
        tapNode(s);
        String[] question = {""};
        if (!elementUtils.waitUntilTrue("the MIS Confirmation Alert", 8, () -> {
            List<Node> nodes = snapshot();
            if (byId(nodes, YES) == null) return false;
            for (Node n : nodes) if (n.desc().trim().startsWith("Are you sure")) question[0] = n.desc().trim();
            return !question[0].isEmpty();
        })) throw new IllegalStateException("The MIS switch " + key + " opened no Confirmation Alert. On screen: " + visibleMessages());
        return question[0];
    }

    public void cancel() {
        tapRequired(utilities.Locators.id(CANCEL), "Cancel on the MIS Confirmation Alert");
        if (!elementUtils.waitUntilTrue("the Confirmation Alert closed", 6, () -> byId(snapshot(), YES) == null)) {
            throw new IllegalStateException("The MIS Confirmation Alert stayed open after Cancel. On screen: " + visibleMessages());
        }
    }

    /** Yes on the Confirmation Alert; returns the app's message. */
    public Message yes() {
        tapRequired(utilities.Locators.id(YES), "Yes on the MIS Confirmation Alert");
        return awaitMessage("Yes on the MIS Confirmation Alert", 15);
    }
}

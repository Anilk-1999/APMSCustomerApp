package pageObject.insights.machines;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import io.appium.java_client.android.AndroidDriver;
import utilities.Locators;
import utilities.ScreenSnapshot.Node;

/**
 * Machine Information > "+" > QR Scan: the camera screen "Scan QR Code". Scanning an HMI approval QR opens a popup
 * "User Login OTP" / "Log in using the OTP for <machine>" with the 4-digit code in four boxes and OK (finding F4: the
 * popup is titled for a login although it is an approval code).
 */
public class MachineQrScanPage extends ProductionPlanBasePage {

    public static final String CODE_TITLE = "User Login OTP";

    public MachineQrScanPage(AndroidDriver driver) {
        super(driver);
    }

    public void openScanner() {
        if (!tapUntilOpens(Locators.id("machine2Page_addFabBtn"), Locators.idMatching("machine2Page_addMenuItem_\\d+"), "the machine view \"+\"")) {
            throw new IllegalStateException("Customer app: the machine view \"+\" opened no menu. On screen: " + visibleMessages());
        }
        Node item = null;
        for (Node n : byIdPattern(snapshot(), "machine2Page_addMenuItem_\\d+")) if (n.desc().trim().equals("QR Scan")) item = n;
        if (item == null) throw new IllegalStateException("Customer app: the \"+\" menu has no QR Scan. On screen: " + visibleMessages());
        tapNode(item);
        // the camera can read the QR before the screen is looked at: its code popup counts as opened too. One lookup per
        // look: with the camera preview running every lookup is slow (run 48: 11.9 s in this wait with two per look)
        if (!elementUtils.waitForPresence(Locators.descriptionMatching("Scan QR Code|" + CODE_TITLE), 10)) {
            throw new IllegalStateException("Customer app: QR Scan did not open the camera screen. On screen: " + visibleMessages());
        }
    }

    /** Waits for the code popup the scan opens; returns its title, message and code, or null when nothing was read. */
    public List<String> waitForCode(int secs) {
        if (!elementUtils.waitForPresence(Locators.description(CODE_TITLE), secs)) return null;
        List<Node> nodes = snapshot();
        Node title = byDesc(nodes, CODE_TITLE);
        List<Node> digits = new ArrayList<>();
        String message = "";
        for (Node n : nodes) {
            if (n.top() <= title.top()) continue;
            if (n.desc().trim().matches("\\d")) digits.add(n);
            else if (n.desc().startsWith("Log in using")) message = n.desc().replace('\n', ' ').trim();
        }
        digits.sort(Comparator.comparingInt(Node::left));
        StringBuilder code = new StringBuilder();
        for (Node d : digits) code.append(d.desc().trim());
        return List.of(CODE_TITLE, message, code.toString());
    }

    public void closeCodePopup() {
        tapRequired(Locators.description("OK"), "OK on the " + CODE_TITLE + " popup");
        elementUtils.waitForAbsence(Locators.description(CODE_TITLE), 8);
    }
}

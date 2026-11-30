package pageObject.hmi;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * The HMI's approval panel, the same for "Setup Verification" and "First Piece Approval": the approvers on the left
 * (the first one is selected by default), and for the selected approver a QR with a countdown, "Approval code" in four
 * boxes typed on a side keypad, and Approve (enabled at four digits). The QR is read off the HMI screenshot and shown to
 * the customer app's QR Scan through the emulator camera.
 */
public class HmiApprovalPage extends HmiPage {

    private static final String SCAN_HINT = "Scan this QR in the APMS app to receive the 4-digit code.";
    private final String title;

    public HmiApprovalPage(String title) {
        this.title = title;
    }

    public boolean isOpen(int secs) {
        return waitFor("the " + title + " approver panel", secs, nodes -> first(nodes, text(title).and(n -> n.x() < 300 && n.y() < 140)).isPresent()
                && first(nodes, text("Select an approver.")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the " + title + " panel to close", secs, nodes -> first(nodes, text("Select an approver.")).isEmpty() ? Boolean.TRUE : null) != null;
    }

    /** Every approver in the left list (the list scrolls; names below the fold are in the tree too). */
    public List<String> approvers() {
        return screen().stream().filter(n -> n.x() < 460 && n.width() > 300 && n.height() >= 60 && n.height() <= 90
                        && !n.text().isEmpty() && n.text().equals(n.description()))
                .sorted(Comparator.comparingInt(HmiNode::y)).map(HmiNode::text).collect(Collectors.toList());
    }

    /** The close X of the right-hand panel; the panel moves left while the code keypad is open, so only its row is fixed. */
    private static final Predicate<HmiNode> CLOSE_X = n -> n.description().equals("Close") && n.x() > 480 && n.y() < 160;

    /**
     * The approver named at the top of the right-hand panel, read from the panel's own nodes: those after its title in
     * the tree. The screen behind stays in the tree, and the Switch Job screen's "Product View" sits on the close X's row
     * (run 11, 2026-11-12: it was read as the selected approver).
     */
    public String selectedApprover() {
        List<HmiNode> nodes = screen();
        int after = first(nodes, text(title).and(n -> n.x() < 300 && n.y() < 140)).map(HmiNode::index).orElse(-1);
        HmiNode close = nodes.stream().filter(CLOSE_X).filter(n -> n.index() > after).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI " + title + ": no close X on the approver panel. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(n -> n.index() > after && Math.abs(n.centerY() - close.centerY()) < 20 && n.x() > 540 && n.x() < close.x()
                && !n.text().isEmpty()).map(HmiNode::text).findFirst().orElse("");
    }

    public void selectApprover(String approver) {
        HmiNode row = screen().stream().filter(n -> n.x() < 460 && n.width() > 300 && n.text().equals(HmiNode.normalize(approver))
                && n.description().equals(n.text())).findFirst()
                .orElseThrow(() -> new IllegalStateException("HMI " + title + ": no approver " + approver + ". It lists " + approvers()));
        if (!row.onScreen() || row.y() + row.height() > 740) {
            hmi.scroll(240, 450, Math.max(1, (row.y() - 400) / 80));
            row = require(approver + " in the approver list", WAIT_SECS, text(approver).and(desc(approver)).and(n -> n.x() < 460 && n.y() + n.height() <= 740));
        }
        hmi.tap(row);
        if (waitFor(approver + " selected", 5, nodes -> selectedApprover().equals(HmiNode.normalize(approver)) ? Boolean.TRUE : null) == null) {
            throw new IllegalStateException("HMI " + title + ": tapping " + approver + " did not select them; the panel shows " + selectedApprover());
        }
    }

    public String scanHint() {
        return require("the scan hint", WAIT_SECS, n -> n.text().startsWith("Scan this QR")).text();
    }

    public int qrCountdown() {
        HmiNode hint = require("the scan hint", WAIT_SECS, text(SCAN_HINT));
        return first(screen(), n -> n.text().matches("\\d{1,2}") && n.y() > hint.y() && n.y() < hint.y() + 120 && n.x() > hint.x())
                .map(n -> Integer.parseInt(n.text())).orElse(-1);
    }

    /** The QR card under the hint, cut from a fresh screenshot, scaled 3x and given a white border for the scanner. */
    public BufferedImage qrImage() {
        HmiNode hint = require("the scan hint", WAIT_SECS, text(SCAN_HINT));
        int size = 290;
        int x = hint.centerX() - size / 2;
        int y = hint.y() + 41;
        BufferedImage shot = screenshotImage();
        BufferedImage qr = shot.getSubimage(x, y, size, size);
        int scaled = size * 3, border = scaled / 6;
        BufferedImage out = new BufferedImage(scaled + 2 * border, scaled + 2 * border, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.drawImage(qr.getScaledInstance(scaled, scaled, Image.SCALE_REPLICATE), border, border, null);
        g.dispose();
        return out;
    }

    private List<HmiNode> codeBoxes(List<HmiNode> nodes) {
        HmiNode label = first(nodes, text("Approval code")).orElse(null);
        if (label == null) return List.of();
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.y() > label.y() + 20 && n.y() < label.y() + 60 && n.width() >= 40
                && n.width() <= 70 && n.height() >= 50).sorted(Comparator.comparingInt(HmiNode::x)).collect(Collectors.toList());
    }

    public String codeShown() {
        return codeBoxes(screen()).stream().map(HmiNode::text).collect(Collectors.joining());
    }

    /**
     * A key of the side keypad: on screen and after the panel's "Approval code" in the tree. The screen behind stays in the
     * tree with digits of its own - WAITING's health cards off to the right carry a "0" that a plain "right of x 900"
     * match took for the key (run 12, 2026-11-12: the code stopped at "58").
     */
    private Predicate<HmiNode> key(String key, List<HmiNode> nodes) {
        int after = first(nodes, text("Approval code")).map(HmiNode::index).orElse(-1);
        return text(key).and(n -> n.x() > 900 && n.width() < 30 && n.onScreen() && n.index() > after);
    }

    /** Taps the first code box, which opens the side keypad, and types the digits on it in one go. */
    public void typeCode(String code) {
        List<HmiNode> boxes = codeBoxes(screen());
        if (boxes.size() != 4) throw new IllegalStateException("HMI " + title + ": expected 4 code boxes, found " + boxes.size() + ". The HMI showed: " + visibleTexts());
        hmi.tap(boxes.get(0));
        // Taps during the keypad's opening animation are lost (only the 3rd of "123" landed): wait until it is at rest.
        atRestFor("the code keypad", key("1", screen()), Duration.ofMillis(600));
        for (int i = 0; i < code.length(); i++) {
            String key = String.valueOf(code.charAt(i));
            List<HmiNode> onScreen = screen();
            HmiNode node = first(onScreen, key(key, onScreen))
                    .orElseThrow(() -> new IllegalStateException("HMI code keypad has no key " + key + ". The HMI showed: " + visibleTexts()));
            hmi.tap(node);
            int typed = i + 1;
            Function<List<HmiNode>, Boolean> filled = nodes -> codeBoxes(nodes).stream().filter(b -> !b.text().isEmpty()).count() >= typed ? Boolean.TRUE : null;
            if (waitFor("code box " + typed + " filled", 2, filled) == null) {
                // the same digit twice in a row: the HMI can take the second tap as a double tap and drop it - tapped again
                hmi.tap(node);
                if (waitFor("code box " + typed + " filled after a second tap", 3, filled) == null) {
                    throw new IllegalStateException("HMI " + title + ": key " + key + " did not fill code box " + typed + "; the boxes read \"" + codeShown() + "\"");
                }
            }
            if (codeShown().length() != typed) {
                throw new IllegalStateException("HMI " + title + ": after " + typed + " key(s) the boxes read \"" + codeShown() + "\"");
            }
        }
    }

    public void close() {
        hmi.tap(require("the approver panel's close X", WAIT_SECS, CLOSE_X));
    }
}

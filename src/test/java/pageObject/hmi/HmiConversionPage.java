package pageObject.hmi;

import java.util.List;
import java.util.stream.Collectors;

import hmi.HmiNode;

/**
 * "Update Conversion Value", asked at the first piece approval after the rejection entry: "Confirm or correct the
 * conversion value for <product> before approval.", CURRENT CONVERSION "<value> <unit>", the value field, Back, Approve
 * and a close X. Approve opens the First Piece Approval panel.
 */
public class HmiConversionPage extends HmiPage {

    public static final String TITLE = "Update Conversion Value";

    public boolean isOpen(int secs) {
        return waitFor("the conversion value", secs, nodes -> first(nodes, text(TITLE)).isPresent()
                && first(nodes, text("CURRENT CONVERSION")).isPresent() ? Boolean.TRUE : null) != null;
    }

    public boolean isClosed(int secs) {
        return waitFor("the conversion value to close", secs, nodes -> first(nodes, text(TITLE)).isEmpty() ? Boolean.TRUE : null) != null;
    }

    private List<HmiNode> popup(List<HmiNode> nodes) {
        HmiNode heading = first(nodes, text(TITLE)).orElseThrow(() -> new IllegalStateException("HMI: no \"" + TITLE + "\". The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> n.index() > heading.index()).collect(Collectors.toList());
    }

    public String subtitle() {
        return popup(screen()).stream().filter(n -> n.text().startsWith("Confirm or correct")).map(HmiNode::text).findFirst().orElse("");
    }

    /** "2 Kg": the line under CURRENT CONVERSION. */
    public String current() {
        List<HmiNode> popup = popup(screen());
        HmiNode label = popup.stream().filter(text("CURRENT CONVERSION")).findFirst().orElseThrow();
        return popup.stream().filter(n -> n.y() > label.y() + 10 && n.y() < label.y() + 60 && !n.text().isEmpty()).map(HmiNode::text).findFirst().orElse("");
    }

    /** The value in the field. */
    public String value() {
        return popup(screen()).stream().filter(n -> n.role().equals("text")).map(HmiNode::text).findFirst().orElse("");
    }

    public boolean hasClose() {
        return popup(screen()).stream().anyMatch(desc("Close"));
    }
}

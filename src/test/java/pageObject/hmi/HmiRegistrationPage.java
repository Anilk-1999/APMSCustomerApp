package pageObject.hmi;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import hmi.HmiNode;
import hmi.HmiTestData;

public class HmiRegistrationPage extends HmiPage {

    private static final Pattern STEP = Pattern.compile("STEP (\\d) OF 6");
    /** "Dataset 2 of 4 · Approvers": its number, how many there are and its name - read, never assumed. */
    public static final Pattern DATASET = Pattern.compile("Dataset (\\d+) of (\\d+) · (.+)");
    private static final Pattern READY_TO_SYNC = Pattern.compile("Ready to sync (\\d+) APIs");
    private static final List<String> WIDTHS = List.of("16", "32", "32F");
    private static final List<String> WORD_ORDERS = List.of("ABCD", "BADC", "CDAB", "DCBA");
    private static final String PLC_ERROR_PREFIX = "Could not connect to PLC";
    private static final Set<String> WRITE_FIELDS = Set.of("Machine write base", "Actuator write base");
    private static final java.time.Duration KEYPAD_OPENING = java.time.Duration.ofMillis(600);

    // ═══════════════════════════════════════════════════════
    //  STEPS
    // ═══════════════════════════════════════════════════════

    private static Optional<HmiNode> stepLabel(List<HmiNode> nodes) {
        return nodes.stream().filter(n -> STEP.matcher(n.text()).matches()).findFirst();
    }

    public int step() {
        return stepLabel(screen()).map(n -> STEP.matcher(n.text())).filter(Matcher::matches).map(m -> Integer.parseInt(m.group(1))).orElse(0);
    }

    public int waitForStep(int wanted, int secs) {
        Integer seen = waitFor("registration step " + wanted, secs,
                nodes -> stepLabel(nodes).filter(n -> n.text().equals("STEP " + wanted + " OF 6")).isPresent() ? wanted : null);
        return seen != null ? seen : step();
    }

    public String stepTitle() {
        List<HmiNode> nodes = screen();
        HmiNode label = stepLabel(nodes).orElseThrow(() -> new IllegalStateException("HMI: no STEP label. The HMI showed: " + visibleTexts()));
        return nodes.stream().filter(n -> n.index() > label.index() && n.x() == label.x() && n.y() > label.y()).map(HmiNode::text).findFirst().orElse("");
    }

    public List<String> stepper() {
        List<String> rows = new ArrayList<>();
        for (HmiNode n : screen()) {
            if (n.onScreen() && n.x() == 28 && n.width() == 304 && n.height() == 73) {
                rows.add(n.text());
            }
        }
        return rows;
    }

    // ═══════════════════════════════════════════════════════
    //  1 MACHINE INFO
    // ═══════════════════════════════════════════════════════

    public String machineName() {
        return require("the machine name on Machine info", WAIT_SECS, n -> n.x() == 524 && n.y() < 230 && !n.text().startsWith("GID")).text();
    }

    public String gid() {
        String label = require("the GID on Machine info", WAIT_SECS, n -> n.text().startsWith("GID · ")).text();
        return label.substring("GID · ".length());
    }

    public String infoValue(String label) {
        List<HmiNode> nodes = screen();
        HmiNode title = first(nodes, text(label)).orElseThrow(() -> new IllegalStateException("HMI: no \"" + label + "\" on Machine info. The HMI showed: " + visibleTexts()));
        return first(nodes, n -> n.x() == title.x() && n.y() > title.y() && n.y() < title.y() + 60).map(HmiNode::text).orElse("");
    }

    // ═══════════════════════════════════════════════════════
    //  2 SYNC DATA
    // ═══════════════════════════════════════════════════════

    public boolean waitForSyncEnd(int secs) {
        return waitFor("the sync to end", secs, nodes -> first(nodes, n -> n.text().matches("\\d+ of \\d+ succeeded\\.") || n.text().contains("failed")).orElse(null)) != null;
    }

    public List<String> apiNames() {
        HmiNode summary = require("the sync summary", WAIT_SECS, text("All set — continue to check the data."));
        List<String> names = new ArrayList<>();
        for (HmiNode n : screen()) {
            if (n.onScreen() && n.y() > 360 && n.y() < summary.y() && n.x() > 450 && n.text().matches("[a-z][a-z-]+")) {
                names.add(n.text());
            }
        }
        return names;
    }

    // ═══════════════════════════════════════════════════════
    //  3 VERIFY DATA
    // ═══════════════════════════════════════════════════════

    public String dataset() {
        return require("the Dataset k of N label", WAIT_SECS, n -> DATASET.matcher(n.text()).matches()).text();
    }

    /** The label of the dataset with this number once the HMI shows it ("Dataset 3 of 4 · Product"). */
    public String waitForDatasetNumber(int number) {
        String label = waitFor("dataset " + number, WAIT_SECS, nodes -> first(nodes, n -> {
            Matcher m = DATASET.matcher(n.text());
            return m.matches() && Integer.parseInt(m.group(1)) == number;
        }).map(HmiNode::text).orElse(null));
        if (label == null) throw new IllegalStateException("HMI Verify data: dataset " + number + " did not show. The HMI showed: " + visibleTexts());
        return label;
    }

    /** The label of the dataset with this name once the HMI shows it, whatever its number ("Dataset 2 of 4 · Approvers"). */
    public String waitForDatasetNamed(String name) {
        String label = waitFor("the " + name + " dataset", WAIT_SECS, nodes -> first(nodes, n -> {
            Matcher m = DATASET.matcher(n.text());
            return m.matches() && m.group(3).trim().equals(name);
        }).map(HmiNode::text).orElse(null));
        if (label == null) throw new IllegalStateException("HMI Verify data: the " + name + " dataset did not show. The HMI showed: " + visibleTexts());
        return label;
    }

    /**
     * The dataset's content once it has come: true for its table (the header "#"), false for the line saying it was not
     * downloaded (run 69, 2026-11-18: Approvers shows that line and no table).
     */
    public boolean datasetHasTable(String notDownloaded) {
        // a word, not Boolean.FALSE: waitFor reads false as "not yet" (run 70, 2026-11-18: it waited 10 s on Approvers)
        String content = waitFor("the dataset's table or \"" + notDownloaded + "\"", WAIT_SECS,
                nodes -> first(nodes, text("#")).isPresent() ? "table" : first(nodes, text(notDownloaded)).isPresent() ? "not downloaded" : null);
        if (content == null) throw new IllegalStateException("HMI Verify data: neither a table nor \"" + notDownloaded + "\" within " + WAIT_SECS + " s. The HMI showed: " + visibleTexts());
        return content.equals("table");
    }

    /** How many APIs Sync data will download: "Ready to sync N APIs". */
    public int readyToSyncCount() {
        Matcher m = READY_TO_SYNC.matcher(require("Ready to sync N APIs", WAIT_SECS, n -> READY_TO_SYNC.matcher(n.text()).matches()).text());
        if (!m.matches()) throw new IllegalStateException("HMI Sync data: no \"Ready to sync N APIs\" on screen");
        return Integer.parseInt(m.group(1));
    }

    public String waitForDataset(String expected) {
        String seen = waitFor("dataset " + expected, 5, nodes -> first(nodes, text(expected)).map(HmiNode::text).orElse(null));
        return seen != null ? seen : dataset();
    }

    public void tapTab(String tab) {
        hmi.tap(require("the Verify data tab " + tab, WAIT_SECS, text(tab).and(n -> n.y() > 150 && n.y() < 220)));
    }

    public List<String> columns() {
        List<String> columns = new ArrayList<>();
        HmiNode hash = require("the table header #", WAIT_SECS, text("#"));
        for (HmiNode n : screen()) {
            if (n.onScreen() && Math.abs(n.y() - hash.y()) < 4 && n.x() >= hash.x()) {
                columns.add(n.text());
            }
        }
        return columns;
    }

    public List<String> firstColumnRows() {
        Set<String> rows = new LinkedHashSet<>();
        int stable = 0;
        for (int pass = 0; pass < 12 && stable < 2; pass++) {
            int before = rows.size();
            HmiNode hash = require("the table header #", WAIT_SECS, text("#"));
            List<HmiNode> nodes = screen();
            Optional<HmiNode> firstColumnHeader = first(nodes, n -> Math.abs(n.y() - hash.y()) < 4 && n.x() > hash.x());
            int x = firstColumnHeader.map(HmiNode::x).orElse(hash.x() + 44);
            for (HmiNode n : nodes) {
                if (n.onScreen() && n.x() == x && n.y() > hash.y() + 20 && n.y() < 700 && !n.text().isEmpty()) {
                    rows.add(n.text());
                }
            }
            stable = rows.size() == before ? stable + 1 : 0;
            hmi.scroll(800, 500, 3);
        }
        hmi.scroll(800, 500, -40);
        return new ArrayList<>(rows);
    }

    // ═══════════════════════════════════════════════════════
    //  4 PLC SETUP
    // ═══════════════════════════════════════════════════════

    public String plcField(String label) {
        return plcFieldNode(label).text();
    }

    private void openFieldKeypad(HmiNode field) {
        hmi.tap(field.x() + field.width() - 12, field.centerY());
        atRestFor("the field keypad", desc("backspace"), KEYPAD_OPENING);
    }

    private static Optional<String> fieldText(List<HmiNode> nodes, String label) {
        Optional<HmiNode> title = first(nodes, text(label));
        return title.flatMap(t -> first(nodes, n -> n.x() == t.x() && n.y() > t.y() && n.y() < t.y() + 50 && n.height() > 50)).map(HmiNode::text);
    }

    private HmiNode plcFieldNode(String label) {
        List<HmiNode> nodes = screen();
        for (int attempt = 0; attempt < 2 && first(nodes, text(label)).isEmpty(); attempt++) {
            // the form had scrolled down with a field's keypad open, its Connection fields out of the tree (2026-11-20
            // journey: only WRITE and READ REGISTERS were listed): the keypad is closed and the form wheeled to its top
            Optional<HmiNode> done = first(nodes, text("Done").and(HmiNode::onScreen));
            if (first(nodes, desc("backspace")).isPresent() && done.isPresent()) {
                hmi.tap(done.get());
                waitFor("the field keypad to close", 3, now -> first(now, desc("backspace")).isEmpty() ? Boolean.TRUE : null);
            }
            hmi.scroll(800, 300, -20);
            nodes = screen();
        }
        List<HmiNode> found = nodes;
        HmiNode title = first(found, text(label)).orElseThrow(() -> new IllegalStateException("HMI: no PLC setup field \"" + label + "\". The HMI showed: " + visibleTexts()));
        return first(nodes, n -> n.x() == title.x() && n.y() > title.y() && n.y() < title.y() + 50 && n.height() > 50)
                .orElseThrow(() -> new IllegalStateException("HMI: no input under \"" + label + "\". The HMI showed: " + visibleTexts()));
    }

    public void setPlcField(String label, String value) {
        if (WRITE_FIELDS.contains(label)) {
            String allowed = label.equals("Machine write base") ? HmiTestData.setting("plc.machineWriteBase") : HmiTestData.setting("plc.actuatorWriteBase");
            if (!value.equals(allowed)) {
                throw new IllegalArgumentException("Refused: " + label + " is a write register of the real PLC and stays " + allowed);
            }
        }
        HmiNode field = plcFieldNode(label);
        String left = field.text();
        if (left.equals(value)) {
            return;
        }
        if (!left.isEmpty()) {
            openFieldKeypad(field);
            HmiNode backspace = require("the field keypad", WAIT_SECS, desc("backspace"));
            hmi.tapAll(java.util.Collections.nCopies(left.length() + 2, backspace));
            left = fieldText(screen(), label).orElse(left);
        }
        int presses = 0;
        while (!left.isEmpty()) {
            if (++presses > field.text().length() + 8) {
                throw new IllegalStateException("HMI PLC setup: \"" + label + "\" still reads \"" + left + "\" after " + (presses - 1) + " backspaces");
            }
            Optional<HmiNode> backspace = first(screen(), desc("backspace"));
            if (backspace.isEmpty()) {
                openFieldKeypad(field);
                continue;
            }
            hmi.tap(backspace.get());
            int before = left.length();
            String shorter = waitFor("backspace in \"" + label + "\"", 2, nodes -> first(nodes, desc("backspace")).isPresent()
                    ? fieldText(nodes, label).filter(now -> now.length() < before).orElse(null) : null);
            left = shorter != null ? shorter : fieldText(screen(), label).orElse(left);
        }
        if (!value.isEmpty() && first(screen(), desc("backspace")).isEmpty()) {
            openFieldKeypad(field);
        }
        typeOnFieldKeypad(value);
        if (first(screen(), text("Done")).isPresent()) {
            tap("Done");
        }
        String now = plcField(label);
        if (!now.equals(value)) {
            throw new IllegalStateException("HMI PLC setup: \"" + label + "\" reads \"" + now + "\" after typing \"" + value + "\"");
        }
    }

    public String connect(int secs) {
        HmiNode ip = plcFieldNode("IP address");
        HmiNode port = plcFieldNode("Port");
        for (String label : WRITE_FIELDS) {
            String value = plcField(label);
            String allowed = label.equals("Machine write base") ? HmiTestData.setting("plc.machineWriteBase") : HmiTestData.setting("plc.actuatorWriteBase");
            if (!value.equals(allowed)) {
                throw new IllegalStateException("Refused to Connect: " + label + " reads " + value + ", the real PLC's is " + allowed);
            }
        }
        if (!ip.text().equals(HmiTestData.plcIp()) && ip.text().matches("\\d{1,3}(\\.\\d{1,3}){3}") && port.text().matches("\\d{1,5}")
                && Integer.parseInt(port.text()) >= 1 && Integer.parseInt(port.text()) <= 65535
                && hmi.portAnswers(ip.text(), Integer.parseInt(port.text()))) {
            throw new IllegalStateException("Refused to Connect: a device answers at " + ip.text() + ":" + port.text()
                    + " and it is not the machine's PLC " + HmiTestData.plcIp());
        }
        HmiNode connect = control("Connect");
        if (connect.centerY() > 760) {
            hmi.scroll(1100, 600, 3);
            connect = control("Connect");
        }
        if (!connect.enabled()) {
            throw new IllegalStateException("HMI PLC setup: Connect is disabled (IP address \"" + ip.text() + "\", Port \"" + port.text() + "\")");
        }
        String before = first(screen(), n -> n.text().startsWith(PLC_ERROR_PREFIX)).map(HmiNode::text).orElse("");
        long tapped = System.currentTimeMillis();
        hmi.tap(connect);
        String outcome = waitFor("Connect to end", secs, nodes -> {
            if (first(nodes, text("PLC Register Mapping")).isPresent()) {
                return "PLC Register Mapping";
            }
            Optional<HmiNode> error = first(nodes, n -> n.text().startsWith(PLC_ERROR_PREFIX));
            if (error.isEmpty()) {
                return null;
            }
            boolean fresh = before.isEmpty() || !error.get().text().equals(before) || System.currentTimeMillis() - tapped > 4000;
            return fresh ? error.get().text() : null;
        });
        if ("PLC Register Mapping".equals(outcome)) {
            atRestFor("the register mapping", text("Save mapping"), KEYPAD_OPENING);
        }
        return outcome;
    }

    // ═══════════════════════════════════════════════════════
    //  REGISTER MAPPING POPUP
    // ═══════════════════════════════════════════════════════

    private HmiNode healthTitle(List<HmiNode> nodes, String health) {
        return first(nodes, text(health).and(n -> n.y() > 340 && n.y() < 660 && n.x() < 700))
                .orElseThrow(() -> new IllegalStateException("HMI register mapping: no health \"" + health + "\". The HMI showed: " + visibleTexts()));
    }

    private List<HmiNode> widthButtons(List<HmiNode> nodes, HmiNode title) {
        int right = title.x() < 640 ? 640 : 1280;
        List<HmiNode> buttons = new ArrayList<>();
        for (String width : WIDTHS) {
            buttons.add(first(nodes, text(width).and(n -> Math.abs(n.y() - title.y() - 9) < 20 && n.x() > title.x() && n.x() < right))
                    .orElseThrow(() -> new IllegalStateException("HMI register mapping: no " + width + " button for " + title.text())));
        }
        return buttons;
    }

    public void selectWidth(String health, String width) {
        List<HmiNode> nodes = screen();
        HmiNode button = widthButtons(nodes, healthTitle(nodes, health)).get(WIDTHS.indexOf(width));
        hmi.tap(button);
    }

    private static final Pattern MAPPED_COUNT = Pattern.compile("(\\d+) · 16 / 32-bit");

    /** The number of healths the mapping says it maps: "5 · 16 / 32-bit" right of HEALTH REGISTERS. */
    public int mappedHealthCount() {
        String header = require("the HEALTH REGISTERS count", WAIT_SECS, n -> MAPPED_COUNT.matcher(n.text()).matches()).text();
        Matcher m = MAPPED_COUNT.matcher(header);
        if (!m.matches()) throw new IllegalStateException("HMI register mapping: unreadable count \"" + header + "\"");
        return Integer.parseInt(m.group(1));
    }

    /**
     * The healths the mapping lists, in screen order: each card's title sits above its "sort N" (34 px) to its left.
     * Only the healths read from the PLC are mapped; a machine's manual and session healths are not (2026-11-17).
     */
    public List<String> mappedHealths() {
        List<HmiNode> nodes = screen();
        List<String> names = new ArrayList<>();
        for (HmiNode sort : nodes) {
            if (!sort.onScreen() || !sort.text().matches("sort \\d+")) continue;
            first(nodes, n -> n.onScreen() && !n.text().isEmpty() && !n.text().matches("sort \\d+|reg \\d+|Active|Inactive|16|32|32F")
                    && Math.abs(sort.y() - n.y() - 34) < 12 && n.x() <= sort.x() && sort.x() - n.x() < 200)
                    .map(HmiNode::text).ifPresent(names::add);
        }
        return names;
    }

    public Map<String, String> healthRow(String health) {
        List<HmiNode> nodes = screen();
        HmiNode title = healthTitle(nodes, health);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("sort", first(nodes, n -> n.text().startsWith("sort ") && Math.abs(n.y() - title.y() - 34) < 12 && n.x() > title.x() && n.x() < title.x() + 200)
                .map(HmiNode::text).orElse(""));
        row.put("reg", first(nodes, n -> n.text().startsWith("reg ") && Math.abs(n.y() - title.y() - 34) < 12 && n.x() > title.x() && n.x() < title.x() + 300)
                .map(HmiNode::text).orElse(""));
        BufferedImage image = screenshotImage();
        List<String> selected = new ArrayList<>();
        List<HmiNode> buttons = widthButtons(nodes, title);
        for (int i = 0; i < buttons.size(); i++) {
            if (filled(image, buttons.get(i))) {
                selected.add(WIDTHS.get(i));
            }
        }
        row.put("width", String.join("+", selected));
        return row;
    }

    public void selectWordOrder(String order) {
        hmi.tap(require("word order " + order, WAIT_SECS, text(order).and(n -> n.y() < 200)));
    }

    public String wordOrder() {
        List<HmiNode> nodes = screen();
        BufferedImage image = screenshotImage();
        List<String> selected = new ArrayList<>();
        for (String order : WORD_ORDERS) {
            HmiNode button = first(nodes, text(order).and(n -> n.y() < 200))
                    .orElseThrow(() -> new IllegalStateException("HMI register mapping: no word order " + order));
            if (filled(image, button)) {
                selected.add(order);
            }
        }
        return String.join("+", selected);
    }

    public String mappingRegister(String label) {
        List<HmiNode> nodes = screen();
        HmiNode title = first(nodes, text(label).and(n -> n.y() > 180 && n.y() < 320))
                .orElseThrow(() -> new IllegalStateException("HMI register mapping: no register \"" + label + "\". The HMI showed: " + visibleTexts()));
        return first(nodes, n -> Math.abs(n.centerY() - title.centerY()) < 8 && n.x() > title.x() && n.x() < title.x() + 300 && n.text().matches("\\d+"))
                .map(HmiNode::text).orElse("");
    }

    // ═══════════════════════════════════════════════════════
    //  5 VERIFY PLC
    // ═══════════════════════════════════════════════════════

    public String verifyRegister(String label) {
        List<HmiNode> nodes = screen();
        HmiNode title = first(nodes, text(label)).orElseThrow(() -> new IllegalStateException("HMI Verify PLC: no \"" + label + "\". The HMI showed: " + visibleTexts()));
        return first(nodes, n -> n.x() == title.x() && n.y() > title.y() && n.y() < title.y() + 50).map(HmiNode::text).orElse("");
    }
}

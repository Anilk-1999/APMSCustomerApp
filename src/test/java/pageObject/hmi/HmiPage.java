package pageObject.hmi;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import hmi.HmiDevice;
import hmi.HmiNode;
import utilities.ElementUtils;

public abstract class HmiPage {

    protected static final int WAIT_SECS = 10;
    protected static final Duration POLL = Duration.ofMillis(200);
    protected final HmiDevice hmi;

    protected HmiPage() {
        hmi = HmiDevice.get();
    }

    // ═══════════════════════════════════════════════════════
    //  READING THE SCREEN
    // ═══════════════════════════════════════════════════════

    public List<HmiNode> screen() {
        return hmi.tree();
    }

    protected static Optional<HmiNode> first(List<HmiNode> nodes, Predicate<HmiNode> match) {
        return nodes.stream().filter(HmiNode::onScreen).filter(match).findFirst();
    }

    /**
     * The nodes of the window on top. Each HMI popup is a full-screen window of its own; the tree lists the windows top
     * first and keeps the ones beneath, so a dialog covered by another popup is in the tree but cannot be tapped (run 18
     * clean-up, 2026-11-13: the OK of "Upload the approval image" under the setup's "Time completed" popup landed on that
     * popup's "Custom time", and the walk back went round in circles).
     */
    protected static List<HmiNode> topWindow(List<HmiNode> nodes) {
        int shallowest = nodes.stream().filter(HmiPage::isWindow).mapToInt(HmiNode::depth).min().orElse(-1);
        List<HmiNode> windows = nodes.stream().filter(n -> isWindow(n) && n.depth() == shallowest).toList();
        if (windows.size() < 2) {
            return nodes;
        }
        int from = windows.get(0).index(), to = windows.get(1).index();
        return nodes.stream().filter(n -> n.index() >= from && n.index() < to).toList();
    }

    private static boolean isWindow(HmiNode n) {
        return n.role().equals("groupbox") && n.x() == 0 && n.y() == 0 && n.width() >= 1200 && n.height() >= 760;
    }

    protected static Predicate<HmiNode> text(String text) {
        String wanted = HmiNode.normalize(text);
        return n -> n.text().equals(wanted);
    }

    protected static Predicate<HmiNode> desc(String desc) {
        String wanted = HmiNode.normalize(desc);
        return n -> n.description().equals(wanted);
    }

    public boolean shows(String shown) {
        return first(screen(), text(shown).or(desc(shown))).isPresent();
    }

    public boolean waitUntilShown(String shown, int secs) {
        return waitFor("HMI shows \"" + shown + "\"", secs, nodes -> first(nodes, text(shown).or(desc(shown))).orElse(null)) != null;
    }

    public boolean waitUntilGone(String shown, int secs) {
        return waitFor("HMI no longer shows \"" + shown + "\"", secs, nodes -> first(nodes, text(shown).or(desc(shown))).isEmpty() ? Boolean.TRUE : null) != null;
    }

    protected <T> T waitFor(String what, int secs, Function<List<HmiNode>, T> read) {
        return ElementUtils.waitFor(what, Duration.ofSeconds(secs), POLL, () -> read.apply(screen()));
    }

    protected HmiNode require(String what, int secs, Predicate<HmiNode> match) {
        HmiNode node = waitFor(what, secs, nodes -> first(nodes, match).orElse(null));
        if (node == null) {
            throw new IllegalStateException("HMI: " + what + " did not appear within " + secs + " s. The HMI showed: " + visibleTexts());
        }
        return node;
    }

    public HmiNode control(String textOrDesc) {
        return require("\"" + textOrDesc + "\"", WAIT_SECS, text(textOrDesc).or(desc(textOrDesc)));
    }

    public boolean steadyEnabledState(String textOrDesc, boolean enabled) {
        Predicate<HmiNode> match = text(textOrDesc).or(desc(textOrDesc));
        control(textOrDesc);
        long[] since = {0};
        return waitFor("\"" + textOrDesc + "\" steadily " + (enabled ? "enabled" : "disabled"), 3, nodes -> {
            boolean now = first(nodes, match).map(HmiNode::enabled).orElse(!enabled);
            if (now != enabled) {
                since[0] = 0;
                return null;
            }
            if (since[0] == 0) {
                since[0] = System.currentTimeMillis();
            }
            return System.currentTimeMillis() - since[0] >= 600 ? Boolean.TRUE : null;
        }) != null;
    }

    protected HmiNode settled(String textOrDesc) {
        return atRestFor("\"" + textOrDesc + "\"", text(textOrDesc).or(desc(textOrDesc)), Duration.ZERO);
    }

    protected HmiNode atRestFor(String what, Predicate<HmiNode> match, Duration rest) {
        long[] since = {0};
        HmiNode[] previous = {null};
        HmiNode node = waitFor(what + " at rest", WAIT_SECS, nodes -> {
            HmiNode now = first(nodes, match).orElse(null);
            HmiNode before = previous[0];
            previous[0] = now;
            boolean same = now != null && before != null && now.x() == before.x() && now.y() == before.y()
                    && now.width() == before.width() && now.height() == before.height();
            if (!same) {
                since[0] = System.currentTimeMillis();
                return null;
            }
            return System.currentTimeMillis() - since[0] >= rest.toMillis() ? now : null;
        });
        if (node == null) {
            throw new IllegalStateException("HMI: " + what + " did not appear and come to rest within " + WAIT_SECS + " s. The HMI showed: " + visibleTexts());
        }
        return node;
    }

    public String visibleTexts() {
        return screen().stream().filter(HmiNode::onScreen)
                .map(n -> !n.text().isEmpty() ? n.text() : n.description())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(" | ", "[", "]"));
    }

    // ═══════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════

    /**
     * Taps the control once it is at rest - and enabled, when it is there but still disabled: a pick turns "Continue" on a
     * moment after it is taken, and a tap before that is dropped (run 47: setup type; run 60, 2026-11-18: the product,
     * the HMI stayed on SELECT A JOB SHEET). A control that stays disabled is tapped after 5 s as before.
     */
    public void tap(String textOrDesc) {
        HmiNode node = settled(textOrDesc);
        if (!node.enabled()) {
            HmiNode enabled = waitFor("\"" + textOrDesc + "\" enabled", 5,
                    nodes -> first(nodes, text(textOrDesc).or(desc(textOrDesc)).and(HmiNode::enabled).and(HmiNode::onScreen)).orElse(null));
            if (enabled != null) node = enabled;
        }
        if (NEEDS_RUN_ALLOWED.contains(textOrDesc) && first(screen(), desc("Machine run locked")).isPresent()) {
            // after "Machine Setup Completed" the HMI keeps the machine run-locked (PLC run_enable=0) for ~15 s and drops
            // these taps meanwhile though the button reads enabled (HMI log 2026-11-19 22:12:19 -> 22:12:34)
            System.out.println("[HMI] \"" + textOrDesc + "\" waits until the machine is allowed to run");
            if (waitFor("the machine allowed to run", 60, nodes -> first(nodes, desc("Machine allowed to run")).isPresent() ? Boolean.TRUE : null) == null) {
                throw new IllegalStateException("HMI: the machine stayed run-locked for 60 s, so \"" + textOrDesc + "\" cannot be used. The HMI showed: " + visibleTexts());
            }
            node = settled(textOrDesc);
        }
        // what the screen already shows, read three times: a label redrawn by itself between two looks is not an answer
        java.util.Set<String> before = new java.util.HashSet<>();
        if (isBottomAction(node)) for (int i = 0; i < 3; i++) before.addAll(signature(screen()));
        tapUncovered(node);
        if (isBottomAction(node)) retapIfIgnored(node, before);
    }

    /** The setup's last buttons: the HMI acts on them only once the machine is allowed to run. */
    private static final java.util.Set<String> NEEDS_RUN_ALLOWED = java.util.Set.of("Start Production", "First Piece Approval");

    /** The wide action button at the bottom of a screen (Start Production, First Piece Approval, Complete, Run First Piece). */
    private static boolean isBottomAction(HmiNode n) {
        return n.width() >= 500 && n.y() >= 640 && n.height() <= 60;
    }

    /**
     * The screen's labels without the ones that tick by themselves (timers, counts, times): what changes when a tap did
     * something.
     */
    private static java.util.Set<String> signature(List<HmiNode> nodes) {
        // toasts come and go by themselves ("Manual Analog updated · Synced from APMS just now", bottom right): a toast
        // taken for the HMI's answer let a dropped Start Production tap pass (2026-11-19 full run, 20:20)
        return nodes.stream().filter(HmiNode::onScreen).filter(n -> !isToast(n) && !inToastCorner(n)).map(HmiNode::text)
                .filter(t -> !t.isEmpty() && t.chars().noneMatch(Character::isDigit) && !t.contains("Synced") && !t.endsWith(" updated"))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    /** A small label in the bottom-right corner where the HMI's toasts show (a wide action button is not one). */
    private static boolean inToastCorner(HmiNode n) {
        return n.x() >= 780 && n.y() >= 600 && n.width() < 500 && n.height() <= 110;
    }

    /**
     * A bottom action button tapped right after its screen came up can be ignored: on 2026-11-19 "Start Production" and
     * "First Piece Approval", each just shown after "Machine Setup Completed", were tapped and the HMI stayed exactly as
     * it was (a tap through the probe a minute later worked at once). When nothing on the screen changed within 3 s and
     * the same button is still where it was, it is tapped once more; a second tap can never land on another screen.
     */
    private void retapIfIgnored(HmiNode tapped, java.util.Set<String> before) {
        // the HMI can ignore the button for a while after its screen came up although it reads enabled (2026-11-19:
        // "First Piece Approval" ignored three times over 13 s, then a tap half a minute later worked at once): tapped
        // again every 5 s, up to a minute, while no label the screen did not have before has come
        long until = System.currentTimeMillis() + 60_000;
        int wait = 3;
        for (int tries = 1; ; tries++) {
            java.util.Set<String> added = new java.util.LinkedHashSet<>();
            if (waitFor("the HMI to react to \"" + tapped.text() + "\"", wait, nodes -> {
                added.clear();
                added.addAll(signature(nodes));
                added.removeAll(before);
                return added.isEmpty() ? null : Boolean.TRUE;
            }) != null) {
                System.out.println("[HMI] after \"" + tapped.text() + "\" the screen changed: new " + added);
                return;
            }
            HmiNode again = first(screen(), text(tapped.text()).and(n -> n.x() == tapped.x() && n.y() == tapped.y()).and(HmiNode::enabled).and(HmiNode::onScreen))
                    .orElse(null);
            if (again == null || System.currentTimeMillis() > until) return;
            System.out.println("[HMI] \"" + tapped.text() + "\" did nothing (no new label on the screen): tap " + (tries + 1));
            tapUncovered(again);
            wait = 5;
        }
    }

    /**
     * Taps the part of the control that nothing is drawn over. An HMI toast ("Manual Analog updated · Synced from APMS
     * just now", bottom right, a few seconds) is listed after the controls at the same depth and covers them, so a tap on
     * the control's centre lands on the toast and is lost (run 68, 2026-11-18: Switch Job's confirm under that toast, the
     * HMI stayed on SELECT A JOB SHEET). The uncovered point nearest the centre is tapped at once; a control covered
     * across its whole width is tapped once its cover has gone (at most 8 s).
     */
    protected void tapUncovered(HmiNode control) {
        List<HmiNode> nodes = screen();
        HmiNode target = nodes.stream().filter(HmiNode::onScreen)
                .filter(n -> n.text().equals(control.text()) && n.x() == control.x() && n.y() == control.y()).findFirst().orElse(control);
        List<HmiNode> covers = nodes.stream().filter(HmiNode::onScreen)
                .filter(n -> isToast(n) && n.index() > target.index() && overlaps(n, target)).toList();
        int y = target.centerY();
        int x = covers.isEmpty() ? target.centerX() : uncoveredX(target, y, covers);
        if (x < 0) {
            System.out.println("[HMI] \"" + target.text() + "\" is covered by " + covers.stream().map(HmiNode::text).toList() + ", tapped once that has gone");
            waitFor("\"" + target.text() + "\" uncovered", 8, now -> covers.stream().noneMatch(c -> first(now, text(c.text()).and(n -> n.x() == c.x() && n.y() == c.y())).isPresent()) ? Boolean.TRUE : null);
            x = target.centerX();
        } else if (!covers.isEmpty()) {
            System.out.println("[HMI] \"" + target.text() + "\" is partly covered by " + covers.stream().map(HmiNode::text).toList() + ", tapped at x " + x);
        }
        hmi.tap(x, y);
    }

    /**
     * An HMI toast: a label card anchored at the bottom-right corner ("Manual Analog updated" at 856,679 400x77, run 68).
     * Only these count as covers - screens left behind stay in the HMI's tree with their controls "showing" (run 69: the
     * PLC setup's Connect counted as covering the register mapping's Save mapping, and the tap waited 8 s for nothing).
     * A toast is a two-line card (title and "Synced from APMS just now.", 77 px high); buttons are one line, about 50 px
     * (run 70: Connect, a bottom-right label too, still counted while the height floor was 40).
     */
    private static boolean isToast(HmiNode n) {
        return n.role().equals("label") && !n.text().isEmpty() && n.x() + n.width() >= 1200 && n.y() + n.height() >= 720
                && n.width() >= 300 && n.width() <= 500 && n.height() >= 65 && n.height() <= 110;
    }

    private static boolean overlaps(HmiNode a, HmiNode b) {
        return a.x() < b.x() + b.width() && b.x() < a.x() + a.width() && a.y() < b.y() + b.height() && b.y() < a.y() + a.height();
    }

    /** The x on the control's middle line, nearest its centre, that no cover contains; -1 when it is covered end to end. */
    private static int uncoveredX(HmiNode target, int y, List<HmiNode> covers) {
        int best = -1;
        for (int x = target.x() + 8; x <= target.x() + target.width() - 8; x += 8) {
            int px = x;
            boolean covered = covers.stream().anyMatch(c -> px >= c.x() && px < c.x() + c.width() && y >= c.y() && y < c.y() + c.height());
            if (!covered && (best < 0 || Math.abs(px - target.centerX()) < Math.abs(best - target.centerX()))) best = px;
        }
        return best;
    }

    public void tapRepeatedly(String textOrDesc, int times) {
        hmi.tapRepeatedly(settled(textOrDesc), times);
    }

    public void typeOnKeypad(String keys) {
        typeKeys(keys, n -> n.width() > 90 && n.height() > 40 && n.enabled(), "keypad");
    }

    public void typeOnFieldKeypad(String keys) {
        typeKeys(keys, n -> n.width() < 30 && n.y() > 400, "field keypad");
    }

    private void typeKeys(String keys, Predicate<HmiNode> isKey, String keypad) {
        if (keys.isEmpty()) {
            return;
        }
        require(keypad, WAIT_SECS, text(String.valueOf(keys.isEmpty() ? '0' : keys.charAt(0))).and(isKey));
        List<HmiNode> nodes = screen();
        List<HmiNode> taps = new ArrayList<>();
        for (char key : keys.toCharArray()) {
            String label = String.valueOf(key);
            taps.add(first(nodes, text(label).and(isKey))
                    .orElseThrow(() -> new IllegalStateException("HMI " + keypad + ": no key \"" + label + "\". The HMI showed: " + visibleTexts())));
        }
        hmi.tapAll(taps);
    }

    // ═══════════════════════════════════════════════════════
    //  COLOUR: SELECTIONS THE HMI SHOWS ONLY AS A FILLED BUTTON
    // ═══════════════════════════════════════════════════════

    public BufferedImage screenshotImage() {
        byte[] png = hmi.screenshot();
        if (png == null) {
            throw new IllegalStateException("No HMI screenshot, cannot read which button is selected");
        }
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
            if (image == null) {
                throw new IllegalStateException("The HMI screenshot is not an image");
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the HMI screenshot: " + e.getMessage(), e);
        }
    }

    protected static boolean filled(BufferedImage image, HmiNode button) {
        int rgb = image.getRGB(button.x() + 4, button.centerY());
        int r = (rgb >> 16) & 0xff, g = (rgb >> 8) & 0xff, b = rgb & 0xff;
        return r < 90 && g > 80 && g < 170 && b > 90 && b < 180;
    }
}

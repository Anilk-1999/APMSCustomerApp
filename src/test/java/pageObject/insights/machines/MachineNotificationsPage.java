package pageObject.insights.machines;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import io.appium.java_client.android.AndroidDriver;
import pageObject.BasePage;
import utilities.Locators;
import utilities.ScreenSnapshot;

public class MachineNotificationsPage extends BasePage {

    // ═══════════════════════════════════════════════════════
    //  LOCATORS
    // ═══════════════════════════════════════════════════════

    private static final By MORE = Locators.id("machine2Page_moreMenuBtn");
    private static final By NOTIFICATIONS_ITEM = Locators.description("Notifications");
    private static final By HEADER = Locators.descriptionContaining("Centralized alerts for machine status");
    private static final By MACHINE_CARD = Locators.descriptionMatching("(?s).*#[A-Z]{3}\\d{4}\\n.*");
    private static final Pattern CARD = Pattern.compile("(?s)# (\\d+)\\n([^\\n]*)\\n([^\\n]*)\\n(.*)");
    private static final Pattern GID = Pattern.compile("#([A-Z]{3}\\d{4})\\n");
    private static final Pattern OTP = Pattern.compile("the OTP is: (\\d{4}) ");
    public static final String OTP_TITLE = "OTP - HMI Admin Login";

    public record Card(int id, String title, String age, String text) {
        public String otp() {
            Matcher m = OTP.matcher(text);
            return m.find() ? m.group(1) : null;
        }
    }

    public MachineNotificationsPage(AndroidDriver driver) {
        super(driver);
    }

    // ═══════════════════════════════════════════════════════
    //  MACHINE VIEW
    // ═══════════════════════════════════════════════════════

    public String machineGid() {
        WebElement card = waitForFirst(MACHINE_CARD, 10);
        if (card == null) {
            throw new IllegalStateException("The machine view shows no card with the machine's GID (#ABC0000)");
        }
        Matcher m = GID.matcher(String.valueOf(card.getAttribute("content-desc")));
        if (!m.find()) {
            throw new IllegalStateException("The machine view card has no GID: " + card.getAttribute("content-desc"));
        }
        return m.group(1);
    }

    /** A machine's Notifications screen is open (whichever machine). */
    public boolean isOpen() {
        return elementUtils.isPresent(HEADER);
    }

    public boolean isOpenFor(String machine) {
        return elementUtils.isPresent(HEADER) && elementUtils.isPresent(Locators.description(machine));
    }

    public void open() {
        // a tap on ⋮ while the machine view is still loading is dropped: tapped again until the menu shows
        if (!tapUntilOpens(MORE, NOTIFICATIONS_ITEM, "the machine view menu (⋮)")) {
            throw new IllegalStateException("Customer app: the machine view menu (⋮) did not open its items. On screen: " + visibleMessages());
        }
        tapRequired(NOTIFICATIONS_ITEM, "Notifications in the machine view menu");
        if (waitForFirst(HEADER, 15) == null) {
            throw new IllegalStateException("Notifications did not open from the machine view menu within 15 s");
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THE LIST
    // ═══════════════════════════════════════════════════════

    public void refresh() {
        WebElement header = waitForFirst(HEADER, 5);
        if (header == null) {
            throw new IllegalStateException("Notifications header is not on screen, cannot pull the list to refresh it");
        }
        Rectangle r = header.getRect();
        int x = r.getX() + r.getWidth() / 2;
        int y = r.getY() + 56;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence pull = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), x, y + 650))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(pull));
    }

    /**
     * The cards on screen, top to bottom. One page source per look: reading each card's description on its own cost one
     * Appium call per card (a screen of ten cards took ten calls), the page source holds them all.
     */
    public List<Card> cards() {
        List<Card> found = elementUtils.waitUntil("notification cards", 10, d -> {
            List<Card> cards = new ArrayList<>();
            for (ScreenSnapshot.Node n : ScreenSnapshot.read(d)) {
                Matcher m = CARD.matcher(n.desc());
                if (m.matches()) {
                    cards.add(new Card(Integer.parseInt(m.group(1)), m.group(2), m.group(3), m.group(4).replace('\n', ' ').trim()));
                }
            }
            return cards.isEmpty() ? null : cards;
        });
        return found == null ? new ArrayList<>() : found;
    }

    public int newestCardId() {
        return cards().stream().mapToInt(Card::id).max().orElse(0);
    }

    public List<Card> otpCardsAfter(int id) {
        refresh();
        List<Card> otp = new ArrayList<>();
        for (Card card : cards()) {
            if (card.id() > id && card.title().equals(OTP_TITLE)) {
                otp.add(card);
            }
        }
        otp.sort((a, b) -> Integer.compare(b.id(), a.id()));
        return otp;
    }

    /** Cards newer than the noted id with this title, newest first, from the list as it is on screen (no refresh). */
    public List<Card> loadedCardsAfter(int id, String title) {
        List<Card> found = new ArrayList<>();
        for (Card card : cards()) {
            if (card.id() > id && card.title().equals(title)) {
                found.add(card);
            }
        }
        found.sort((a, b) -> Integer.compare(b.id(), a.id()));
        return found;
    }

    /**
     * The newest card after the id with this title: first from the list already on screen; the list is pulled to
     * refresh only while the card has not arrived yet.
     */
    public Card waitForCardAfterLoaded(int id, String title, int timeoutSecs) {
        List<Card> loaded = loadedCardsAfter(id, title);
        if (!loaded.isEmpty()) return loaded.get(0);
        return waitForCardAfter(id, title, timeoutSecs);
    }

    /** Cards newer than the noted id with this title, newest first (the list is pulled to refresh first). */
    public List<Card> cardsAfter(int id, String title) {
        refresh();
        List<Card> found = new ArrayList<>();
        for (Card card : cards()) {
            if (card.id() > id && card.title().equals(title)) {
                found.add(card);
            }
        }
        found.sort((a, b) -> Integer.compare(b.id(), a.id()));
        return found;
    }

    public Card waitForCardAfter(int id, String title, int timeoutSecs) {
        return elementUtils.waitUntil("a new \"" + title + "\" notification after #" + id, timeoutSecs, d -> {
            List<Card> found = cardsAfter(id, title);
            return found.isEmpty() ? null : found.get(0);
        });
    }

    /**
     * Every card newer than the noted id in the list as loaded (no pull to refresh): read from the top and down the list
     * until the noted card (or an older one) comes into view, so a batch longer than one screen is read whole.
     */
    public List<Card> loadedCardsSince(int id) {
        java.util.Map<Integer, Card> seen = new java.util.LinkedHashMap<>();
        Dimension size = driver.manage().window().getSize();
        for (int look = 0; look < 8; look++) {
            List<Card> now = cards();
            int before = seen.size();
            boolean older = false;
            for (Card c : now) {
                if (c.id() > id) seen.putIfAbsent(c.id(), c);
                else older = true;
            }
            if (older || (look > 0 && seen.size() == before)) break;
            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            driver.perform(List.of(new Sequence(finger, 1)
                    .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), size.getWidth() / 2, (int) (size.getHeight() * 0.80)))
                    .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                    .addAction(finger.createPointerMove(Duration.ofMillis(400), PointerInput.Origin.viewport(), size.getWidth() / 2, (int) (size.getHeight() * 0.40)))
                    .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()))));
        }
        List<Card> found = new ArrayList<>(seen.values());
        found.sort((a, b) -> Integer.compare(a.id(), b.id()));
        return found;
    }

    /** Every card newer than the noted id, oldest first: what one action on the HMI sent, in the order it arrived. */
    public List<Card> allCardsAfter(int id) {
        refresh();
        List<Card> found = new ArrayList<>();
        for (Card card : cards()) {
            if (card.id() > id) {
                found.add(card);
            }
        }
        found.sort((a, b) -> Integer.compare(a.id(), b.id()));
        return found;
    }

    public Card waitForOtpAfter(int id, int timeoutSecs) {
        return elementUtils.waitUntil("a new " + OTP_TITLE + " notification", timeoutSecs, d -> {
            List<Card> otp = otpCardsAfter(id);
            return otp.isEmpty() ? null : otp.get(0);
        });
    }
}

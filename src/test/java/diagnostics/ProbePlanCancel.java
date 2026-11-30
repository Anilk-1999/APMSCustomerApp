package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import pageObject.configurations.login.LoginPage;
import pageObject.configurations.users.UserCreatePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanLedger;
import pageObject.insights.machines.ProductionPlanTestData;
import pageObject.insights.machines.ProductionPlanViewPage;
import pageObject.insights.machines.ProductionPlanViewPage.Card;
import testBase.BaseClass;
import utilities.Locators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Diagnostic — the Cancel flow of a New production plan. Cancels exactly one plan, and only one automation created
 * (target/production-plan-ledger.txt; a quick plan is made first if the ledger has no New plan). Prints and saves what
 * the Cancel Record popup does with an empty reason, a reason of spaces, a 300-character reason and its X, the
 * messages after "Yes, Cancel", the cancelled card and what tapping it opens, and the swipe actions of an In Progress
 * and an On Hold plan (shown only, never tapped).
 *
 *   mvn test -Dtest=ProbePlanCancel -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbePlanCancel {

    private static final Pattern DESC = Pattern.compile("content-desc=\"([^\"]+)\"");
    private static final By REASON = Locators.id("cancelledJobSheet_reasonField");
    private static final By CONFIRM = Locators.id("cancelledJobSheet_confirmCancelBtn");
    private static final By CLOSE = Locators.id("cancelledJobSheet_closeBtn");
    private static final By ACTIONS = Locators.idMatching("m2PlanWidget_\\w+Btn_\\d+");

    private AndroidDriver driver;

    @Test
    public void cancelFlow() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            if (login.isLoginScreenVisible()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            InsightsNavigationPage nav = new InsightsNavigationPage(driver);
            ProductionPlanViewPage view = new ProductionPlanViewPage(driver);
            new UserCreatePage(driver).clickOnProfileIcon();
            nav.clickInsightsTile("Machines");
            nav.openMachineCard(ProductionPlanTestData.MACHINE);

            view.clickCell("New");
            List<Card> cards = view.cards();
            String plan = view.oldestLedgerNewPlan(cards);
            System.out.println("[PC] list: " + cards);
            view.clickListBack();
            if (plan == null) {
                view.ensureBelowLimit();
                plan = view.createQuickPlan(new ProductionPlanCreatePage(driver), 0);
            }
            if (!ProductionPlanLedger.contains(plan)) throw new IllegalStateException(plan + " is not an automation plan - stop");
            System.out.println("[PC] plan to cancel: " + plan);

            view.clickCell("New");
            String inProgress = null, onHold = null;
            for (Card c : view.cards()) {
                if (inProgress == null && c.status().startsWith("In")) inProgress = c.number();
                if (onHold == null && c.status().startsWith("On Hold")) onHold = c.number();
            }
            if (inProgress != null) showActions(inProgress, "In Progress");
            if (onHold != null) showActions(onHold, "On Hold");

            view.swipeCard(plan);
            dump("cancel-actions");
            view.clickAction("Cancel");
            if (!view.isCancelPopupShown()) throw new IllegalStateException("No Cancel Record popup");
            dump("cancel-open");

            tap(CONFIRM);
            dump("cancel-empty-reason");

            try {
                view.typeCancelReason("   ");
            } catch (IllegalStateException e) {
                System.out.println("[PC] typing spaces: " + e.getMessage().substring(0, Math.min(160, e.getMessage().length())));
            }
            tap(CONFIRM);
            dump("cancel-spaces-reason");
            System.out.println("[PC] popup still shown after spaces: " + view.isCancelPopupShown());
            if (!view.isCancelPopupShown()) {
                System.out.println("[PC] a reason of spaces CANCELLED " + plan);
                ProductionPlanLedger.forget(plan);
                return;
            }

            driver.findElement(REASON).clear();
            try {
                view.typeCancelReason("R".repeat(300));
            } catch (IllegalStateException e) {
                System.out.println("[PC] typing 300: " + e.getMessage().substring(0, Math.min(160, e.getMessage().length())));
            }
            System.out.println("[PC] 300 characters typed, the field holds " + driver.findElement(REASON).getAttribute("text").length());
            dump("cancel-long-reason");

            tap(CLOSE);
            System.out.println("[PC] after X, popup shown: " + !driver.findElements(Locators.description("Cancel Record")).isEmpty());
            dump("cancel-x-with-reason");
            List<WebElement> exit = driver.findElements(Locators.EXIT_CONFIRM);
            if (!exit.isEmpty()) {
                for (WebElement e : driver.findElements(Locators.idMatching(".*(Alert|alert|Pop|pop)_\\w+"))) {
                    System.out.println("[PC] alert control: " + e.getAttribute("resource-id") + " '" + e.getAttribute("content-desc") + "'");
                }
                tap(Locators.EXIT_CONFIRM);
                System.out.println("[PC] after Yes, Exit - popup shown: " + !driver.findElements(Locators.description("Cancel Record")).isEmpty());
            }

            view.swipeCard(plan);
            view.clickAction("Cancel");
            if (!view.isCancelPopupShown()) throw new IllegalStateException("No Cancel Record popup the second time");
            System.out.println("[PC] reason after reopening: '" + driver.findElement(REASON).getAttribute("text") + "'");
            view.typeCancelReason("Probe cancel - automation plan");
            tap(CONFIRM);
            long tapped = System.currentTimeMillis();
            while (System.currentTimeMillis() - tapped < 6000) dumpQuiet("cancel-after-yes");
            if (view.isCancelPopupShown()) throw new IllegalStateException("Yes, Cancel left the popup open - " + plan + " stays in the ledger");
            ProductionPlanLedger.forget(plan);
            System.out.println("[PC] list after cancel: " + view.cards());
            String inProgressNow = null;
            for (Card c : view.cards()) if (c.status().startsWith("In")) inProgressNow = c.number();
            if (inProgressNow != null) {
                for (int i = 0; i < 3; i++) driver.executeScript("mobile: dragGesture", Map.of("startX", 12, "startY", 500, "endX", 12, "endY", 1300, "speed", 1200));
                showActions(inProgressNow, "In Progress");
            }
            view.clickListBack();

            view.clickCell("Cancelled");
            dump("cancelled-list");
            List<WebElement> card = driver.findElements(Locators.descriptionStartingWith(plan + "\n"));
            System.out.println("[PC] cancelled card for " + plan + ": " + (card.isEmpty() ? "none" : card.get(0).getAttribute("content-desc").replace('\n', '/')));
            if (!card.isEmpty()) {
                org.openqa.selenium.Rectangle r = card.get(0).getRect();
                driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + 90, "y", r.getY() + r.getHeight() / 2));
                long tappedCard = System.currentTimeMillis();
                while (System.currentTimeMillis() - tappedCard < 5000) dumpQuiet("cancelled-card-tapped");
                dump("cancelled-card-tapped");
            }
        } finally {
            base.quitDriver();
        }
    }

    private void showActions(String number, String what) throws Exception {
        List<WebElement> card = driver.findElements(Locators.descriptionStartingWith(number + "\n"));
        if (card.isEmpty()) {
            System.out.println("[PC] " + number + " (" + what + ") is not on screen - its swipe was not tried");
            return;
        }
        org.openqa.selenium.Rectangle r = card.get(0).getRect();
        int y = r.getY() + r.getHeight() / 2;
        org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
        org.openqa.selenium.interactions.Sequence drag = new org.openqa.selenium.interactions.Sequence(finger, 0);
        drag.addAction(finger.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), r.getX() + (int) (r.getWidth() * 0.60), y));
        drag.addAction(finger.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(120)));
        drag.addAction(finger.createPointerMove(java.time.Duration.ofMillis(700), org.openqa.selenium.interactions.PointerInput.Origin.viewport(), r.getX() + (int) (r.getWidth() * 0.05), y));
        drag.addAction(finger.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        driver.findElements(ACTIONS);
        StringBuilder shown = new StringBuilder();
        for (WebElement a : driver.findElements(ACTIONS)) shown.append(a.getAttribute("resource-id")).append('=').append(a.getAttribute("content-desc")).append(' ');
        System.out.println("[PC] swipe on " + number + " (" + what + ") shows: " + (shown.length() == 0 ? "no actions" : shown));
        dump("swipe-" + number.replace("#", ""));
    }

    private void tap(By by) {
        org.openqa.selenium.Rectangle r = driver.findElement(by).getRect();
        driver.executeScript("mobile: clickGesture", Map.of("x", r.getX() + r.getWidth() / 2, "y", r.getY() + r.getHeight() / 2));
    }

    private void dump(String name) throws Exception {
        String source = driver.getPageSource();
        Path out = Path.of("target", "ids", "production-plan", "probe-" + name + ".xml");
        Files.createDirectories(out.getParent());
        Files.writeString(out, source);
        StringBuilder labels = new StringBuilder();
        Matcher m = DESC.matcher(source);
        while (m.find()) labels.append(" | ").append(m.group(1).replace("&#10;", "/"));
        Matcher h = Pattern.compile("hint=\"([^\"]+)\"").matcher(source);
        while (h.find()) if (!h.group(1).equals("false")) labels.append(" | hint=").append(h.group(1));
        System.out.println("[PC] " + name + ":" + labels);
    }

    private void dumpQuiet(String name) throws Exception {
        String source = driver.getPageSource();
        StringBuilder labels = new StringBuilder();
        Matcher m = DESC.matcher(source);
        while (m.find()) if (!m.group(1).contains("JS26A")) labels.append(" | ").append(m.group(1).replace("&#10;", "/"));
        System.out.println("[PC] " + name + ":" + labels.substring(0, Math.min(400, labels.length())));
    }
}

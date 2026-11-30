package diagnostics;

import io.appium.java_client.android.AndroidDriver;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import pageObject.configurations.login.LoginPage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.ProductionPlanTestData;
import testBase.BaseClass;
import utilities.ElementUtils;
import utilities.Locators;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Diagnostic — read-only: on 2026-11-05 22:30 the machine view's accessibility tree ended after the "Add PPP" card while
 * the screen showed the Production Plan section below it (an "Action Required" card had appeared at the top). Scrolls
 * the machine view down and reads the tree at UiAutomator2's default snapshotMaxDepth (70) and at 200, printing the
 * deepest node and whether the Production Plan cells are in each.
 *
 *   mvn test -Dtest=ProbeMachineViewTree -Dudid=emulator-5554 -DdevicePin=1234
 */
public class ProbeMachineViewTree {

    private AndroidDriver driver;

    @Test
    public void tree() throws Exception {
        BaseClass base = new BaseClass();
        driver = base.initDriver();
        try {
            new utilities.AuthGate(driver).clearIfShowing(60);
            LoginPage login = new LoginPage(driver);
            if (login.isOnboardingScreenDisplayed("Digitization")) { login.clickOnNextButton(); login.clickOnNextButton(); login.clickOnFinishButton(); }
            By loggedIn = Locators.descriptionStartingWith("Talk & Go");
            if (!new ElementUtils(driver).waitUntilTrue("app ready", 30, () -> login.isLoginScreenVisible() || !driver.findElements(loggedIn).isEmpty())) {
                throw new IllegalStateException("Neither Login nor a logged-in screen appeared");
            }
            if (driver.findElements(loggedIn).isEmpty()) {
                login.switchToTestEnvIfNeeded();
                login.enterEmail("anilkumar.m@apms.ai");
                login.enterPassword("1234");
                login.clickLogin();
            }
            new InsightsNavigationPage(driver).openMachineView(ProductionPlanTestData.MACHINE);
            new ElementUtils(driver).waitForPresence(Locators.id("machine2Page_addFabBtn"), 20);
            report("top of the view, depth 70");
            for (int i = 0; i < 3; i++) {
                drag(12, 1100, 600);
                report("after drag " + (i + 1) + ", depth 70");
            }
            for (int read = 1; read <= 6; read++) {
                long start = System.currentTimeMillis();
                while (System.currentTimeMillis() - start < 1000) Thread.onSpinWait();
                report("same place, read " + read);
            }
        } finally {
            base.quitDriver();
        }
    }

    private void report(String when) throws Exception {
        String xml = driver.getPageSource();
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        int[] deepest = {0};
        int[] nodes = {0};
        walk(doc.getDocumentElement(), 0, deepest, nodes);
        boolean cells = xml.contains("m2ProductionPlan_newJobCell");
        boolean header = xml.contains("Production Plan&#10;") || xml.contains("Production Plan\n");
        StringBuilder lowest = new StringBuilder();
        for (String line : xml.split("<")) {
            if (line.contains("content-desc=\"") && !line.contains("content-desc=\"\"")) {
                String desc = line.replaceAll("(?s).*content-desc=\"([^\"]{0,40}).*", "$1").replace("&#10;", "/");
                String bounds = line.replaceAll("(?s).*bounds=\"([^\"]*)\".*", "$1");
                lowest.setLength(0);
                lowest.append(desc).append(' ').append(bounds);
            }
        }
        System.out.println("[MT] " + when + ": " + nodes[0] + " nodes, deepest " + deepest[0] + ", PP header " + header + ", PP cells " + cells + ", last labelled node: " + lowest);
        java.io.File out = new java.io.File("target/probe-tree");
        out.mkdirs();
        String name = when.replaceAll("[^a-z0-9]+", "-");
        java.nio.file.Files.writeString(new java.io.File(out, name + ".xml").toPath(), xml);
        java.nio.file.Files.write(new java.io.File(out, name + ".png").toPath(), driver.getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
    }

    private static void walk(Node node, int depth, int[] deepest, int[] nodes) {
        if (node instanceof Element) {
            nodes[0]++;
            deepest[0] = Math.max(deepest[0], depth);
            for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) walk(child, depth + 1, deepest, nodes);
        }
    }

    private void drag(int x, int fromY, int toY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence s = new Sequence(finger, 0);
        s.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, fromY));
        s.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        s.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), x, toY));
        s.addAction(new Pause(finger, Duration.ofMillis(60)));
        s.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(s));
    }
}

package StepDefinitions.insights.reports;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.Assert;

import hooks.AppHooks;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.insights.reports.ReportMisPage;
import pageObject.insights.reports.ReportMisPage.MisReport;
import pageObject.insights.reports.ReportsPage.Message;

/**
 * Insights > Report > MIS: every PDF report's switch - the Confirmation Alert, Cancel, Yes and its message, the state
 * kept across the tabs, and every switch set back to how the run found it.
 */
public class ReportMisSteps {

    /** How the run found every switch: key -> on. Every scenario leaves them so (the After hook sets back any left over). */
    private static final Map<String, Boolean> FOUND = new LinkedHashMap<>();

    private ReportMisPage mis;
    private List<MisReport> listed;
    private final Map<String, String> asked = new LinkedHashMap<>();
    private final Map<String, Message> answered = new LinkedHashMap<>();
    private final Map<String, Boolean> atStart = new LinkedHashMap<>();

    @SuppressWarnings("unused")
    public ReportMisSteps(AppHooks hooks) { }

    private ReportMisPage page() {
        if (mis == null || !mis.isOn(AppHooks.getDriver())) mis = new ReportMisPage(AppHooks.getDriver());
        return mis;
    }

    /** A switch a failed step left changed is switched back (Yes), so the user's e-mail subscriptions stay as they were. */
    @After(value = "@reportmis", order = 20005)
    public void setEverySwitchBack() {
        try {
            if (FOUND.isEmpty() || !page().isListShown(2)) return;
            for (MisReport r : page().reports()) {
                Boolean found = FOUND.get(r.key());
                if (found == null || found == r.on()) continue;
                page().clickSwitch(r.key());
                System.out.println("[MIS] clean-up: " + r.name() + " set back to " + (found ? "on" : "off") + " -> " + page().yes());
            }
        } catch (RuntimeException e) {
            System.out.println("[MIS] clean-up could not finish: " + e.getMessage());
        }
    }

    @Then("the MIS list should be displayed")
    public void theMisListShouldBeDisplayed() {
        Assert.assertTrue(page().isListShown(10), "Reports > MIS: no report switch showed within 10 s. On screen: " + page().visibleMessages());
    }

    @When("User reads every MIS report of the MIS tab")
    public void userReadsEveryMisReport() {
        listed = page().reports();
        for (MisReport r : listed) {
            FOUND.putIfAbsent(r.key(), r.on());
            atStart.put(r.key(), r.on());
        }
        System.out.println("[MIS] " + listed);
    }

    @Then("every MIS report should show its name, a description and a switch")
    public void everyMisReportShouldShowItsDetails() {
        Assert.assertFalse(listed.isEmpty(), "Reports > MIS lists no report");
        List<String> missed = listed.stream().filter(r -> r.name().isBlank() || r.description().isBlank()).map(MisReport::toString).toList();
        Assert.assertTrue(missed.isEmpty(), "Reports > MIS: switches without a report name or description - " + missed);
    }

    @Then("the MIS tab's count should equal the number of MIS reports listed")
    public void theMisTabsCountShouldEqualTheNumberListed() {
        Assert.assertEquals(page().tabs().get("MIS"), String.valueOf(listed.size()), "Reports screen: the count on the MIS tab against the reports it lists");
    }

    @When("User switches every MIS report and answers {string} on the Confirmation Alert")
    public void userSwitchesEveryMisReport(String answer) {
        asked.clear();
        answered.clear();
        for (MisReport r : listed) {
            asked.put(r.key(), page().clickSwitch(r.key()));
            if (answer.equals("Cancel")) page().cancel();
            else if (answer.equals("Yes")) answered.put(r.key(), page().yes());
            else Assert.fail("The MIS Confirmation Alert is answered \"Cancel\" or \"Yes\", not \"" + answer + "\"");
        }
    }

    @Then("every MIS report should have asked {string}")
    public void everyMisReportShouldHaveAsked(String template) {
        List<String> missed = new ArrayList<>();
        Map<String, Boolean> now = states(page().reports());
        for (MisReport r : listed) {
            // the question names what the tap would do: enable a switch that was off when it was tapped
            boolean wasOn = answered.isEmpty() ? now.get(r.key()) : !now.get(r.key());
            String expected = template.replace("<enable or disable>", wasOn ? "disable" : "enable").replace("<report name>", r.name());
            if (!expected.equals(asked.get(r.key()))) missed.add(r.name() + ": \"" + asked.get(r.key()) + "\", expected \"" + expected + "\"");
        }
        Assert.assertTrue(missed.isEmpty(), "Reports > MIS: Confirmation Alert questions - " + missed);
    }

    /**
     * The message after Yes: "Subscription updated successfully", or "Subscribed successfully" the first time the user
     * is subscribed to a report at all (2026-11-24: Daily Machine Status Report, never subscribed before, said the second;
     * switched back, it said the first).
     */
    @Then("every switch should have answered {string} with {string} or {string}")
    public void everySwitchShouldHaveAnswered(String title, String text, String firstTimeText) {
        List<String> missed = new ArrayList<>();
        for (MisReport r : listed) {
            Message m = answered.get(r.key());
            String got = m == null ? "" : m.title() + " / " + m.text();
            if (!got.equals(title + " / " + text) && !got.equals(title + " / " + firstTimeText)) missed.add(r.name() + ": " + m);
        }
        Assert.assertTrue(missed.isEmpty(), "Reports > MIS: messages after Yes, expected \"" + title + " / " + text + "\" (or \"" + firstTimeText + "\") - " + missed);
    }

    private static Map<String, Boolean> states(List<MisReport> reports) {
        Map<String, Boolean> states = new LinkedHashMap<>();
        for (MisReport r : reports) states.put(r.key(), r.on());
        return states;
    }

    private void assertStates(boolean flipped, String when) {
        Map<String, Boolean> now = states(page().reports());
        Map<String, Boolean> expected = new LinkedHashMap<>();
        for (Map.Entry<String, Boolean> e : atStart.entrySet()) expected.put(e.getKey(), flipped != e.getValue());
        Assert.assertEquals(now, expected, "Reports > MIS: switches (key -> on) " + when + "; at the start " + atStart);
    }

    @Then("every MIS report's switch should still be as it was")
    public void everySwitchShouldStillBeAsItWas() {
        assertStates(false, "after Cancel");
    }

    @Then("every MIS report's switch should be the other way round")
    public void everySwitchShouldBeTheOtherWayRound() {
        assertStates(true, "after Yes");
    }

    @Then("every MIS report's switch should still be the other way round")
    public void everySwitchShouldStillBeTheOtherWayRound() {
        assertStates(true, "after leaving the MIS tab and coming back");
    }

    @Then("every MIS report's switch should be as it was at the start")
    public void everySwitchShouldBeAsAtTheStart() {
        assertStates(false, "after switching every report back");
    }
}

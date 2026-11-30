package StepDefinitions.insights.machines;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pageObject.hmi.HmiIdlePage;
import pageObject.hmi.HmiReasonPage;
import pageObject.hmi.HmiTeamAttendancePage;
import pageObject.insights.machines.MachineInformationPage.StatusCard;
import pageObject.insights.machines.MachineInformationPage.TeamChip;
import pageObject.insights.machines.MachineNotificationsPage.Card;
import pageObject.insights.machines.MachineTeamAttendancePage;
import pageObject.insights.machines.MachineTeamAttendancePage.AttendanceCard;
import pageObject.insights.machines.MachineTeamAttendancePage.Member;
import pageObject.insights.machines.MachineTeamAttendancePage.Session;
import utilities.ElementUtils;

/**
 * Operator login and logout on the HMI (LOGOFF, Team Attendance, IDLE, logout reasons) and their read-back in the
 * customer app (Notifications, the Machine Information status card, Team Attendance and Attendance Details).
 */
public class OperatorLoginSteps extends HmiFlowSteps {

    private static final int NOTIFICATION_WAIT_SECS = 90;
    private static final String TIME = "\\E\\d{2}-[A-Z][a-z]{2}-\\d{4} \\d{2}:\\d{2}\\Q";
    private static final String HMI_TIME = "\\E\\d{1,2}:\\d{2} [AP]M\\Q";
    private static final String DURATION = "\\E\\d+h:\\d+m:\\d+s\\Q";

    /** The shift line the machine view showed while a team was signed in; the attendance cards are per team and shift. */
    private String machineShift;
    /** The shift line of the attendance card that is open (its start is what First In is measured from). */
    private String openShift;
    /** What the HMI Team Attendance holds as saved: present (lead included) out of every member it lists. */
    private static int hmiPresent;
    private static int hmiMembers;

    private HmiTeamAttendancePage teamAttendance;
    private HmiIdlePage idle;
    private MachineTeamAttendancePage attendance;

    private List<String> notedTeams;
    private List<String> notedMembers;
    private List<String> notedLogoutReasons;
    private int newestBefore;
    private String openTeam;
    private int notedSessions;

    // ═══════════════════════════════════════════════════════
    //  PAGES
    // ═══════════════════════════════════════════════════════

    private HmiTeamAttendancePage teamAttendance() {
        if (teamAttendance == null) teamAttendance = new HmiTeamAttendancePage();
        return teamAttendance;
    }

    private HmiIdlePage idle() {
        if (idle == null) idle = new HmiIdlePage();
        return idle;
    }

    private HmiReasonPage logoutReasons() {
        return new HmiReasonPage(HmiReasonPage.LOGOUT);
    }

    private MachineTeamAttendancePage attendance() {
        if (attendance == null || !attendance.isOn(AppHooks.getDriver())) attendance = new MachineTeamAttendancePage(AppHooks.getDriver());
        return attendance;
    }

    // ═══════════════════════════════════════════════════════
    //  WHERE THE CUSTOMER APP IS
    // ═══════════════════════════════════════════════════════

    @Given("the customer app shows the Information of {string}")
    public void theCustomerAppShowsTheInformationOf(String machineRaw) {
        final String machine = HmiRunData.resolve(machineRaw);
        // the journey's first steps (the machine's Control Plan, its job sheet) run before the HMI names the machine
        if (!HmiRunData.has("machine")) HmiRunData.put("machine", machine);
        openMachineView(machine);
    }

    /** Opens the machine's Notifications if needed; returns true when it was just opened (its list is fresh then). */
    private boolean showNotifications() {
        if (notifications().isOpenFor(machine())) return false;
        showInformation();
        notifications().open();
        Assert.assertTrue(notifications().isOpenFor(machine()), "Customer app: the Notifications of " + machine() + " did not open");
        return true;
    }

    private AttendanceCard showAttendanceCard(String team) {
        showInformation();
        // The shift is read again, from a refreshed card, every time (a run can cross into the next shift); while nobody
        // is signed in the card shows none. The team's card for that shift is taken; failing that, its newest card
        // (listed first), with a note.
        info().refresh();
        String shift = info().statusCard().shift();
        machineShift = shift.isEmpty() ? null : shift;
        info().openMenuItem("Team Attendance");
        Assert.assertTrue(attendance().isOpen(15), "Customer app: Team Attendance did not open from the machine view menu");
        AttendanceCard[] found = {null};
        ElementUtils.waitFor("the attendance card of " + team, Duration.ofSeconds(15), Duration.ofMillis(500), () -> {
            List<AttendanceCard> cards = attendance().cards();
            for (AttendanceCard card : cards) {
                if (card.team().equals(team) && (machineShift == null || MachineTeamAttendancePage.sameShift(card.shift(), machineShift))) {
                    found[0] = card;
                    return card;
                }
            }
            return null;
        });
        if (found[0] == null && machineShift != null) {
            AttendanceCard newest = attendance().cards().stream().filter(c -> c.team().equals(team)).findFirst().orElse(null);
            if (newest != null) {
                System.out.println("[App] FINDING: the machine view's shift line reads \"" + machineShift + "\" but the newest attendance card of "
                        + team + " is for \"" + newest.shift() + "\" - using the newest card");
                found[0] = newest;
            }
        }
        Assert.assertNotNull(found[0], "Customer app Team Attendance (" + attendance().selectedRange() + "): no card for " + team
                + (machineShift == null ? "" : " in the shift " + machineShift) + ". Cards: " + attendance().cards());
        attendance().openCard(found[0]);
        openTeam = team;
        openShift = found[0].shift();
        return found[0];
    }

    /** Attendance Details reflect the HMI a few seconds late: the card is opened again until the member reads as expected. */
    private Member waitForMember(String name, Predicate<Member> expected) {
        Member[] last = {null};
        ElementUtils.waitFor(name + " on Attendance Details", Duration.ofSeconds(APP_WAIT_SECS), Duration.ofSeconds(1), () -> {
            last[0] = attendance().member(name);
            if (expected.test(last[0])) return last[0];
            showAttendanceCard(openTeam);
            last[0] = attendance().member(name);
            return expected.test(last[0]) ? last[0] : null;
        });
        return last[0];
    }

    // ═══════════════════════════════════════════════════════
    //  HMI PRECONDITIONS
    // ═══════════════════════════════════════════════════════

    @Given("no team is signed in on the HMI")
    public void noTeamIsSignedInOnTheHmi() {
        Assert.assertTrue(new ProductSetupSteps().returnHmiToLogoff(), "HMI: could not get back to LOGOFF with its own controls (Log out, Cancel, Back)." + hmiSeen());
        Assert.assertTrue(login().onOperatorLogin(machine(), 15), "HMI: expected LOGOFF with TEAM LOGIN and PLC & MQTT connected." + hmiSeen());
    }

    @Given("the team {string} is signed in on the HMI with only its lead")
    public void theTeamIsSignedInOnTheHmiWithOnlyItsLead(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        noTeamIsSignedInOnTheHmi();
        userTapsTheTeamOnTheHmiTeamLogin(team);
        Assert.assertTrue(teamAttendance().isOpen(10), "HMI: Team Attendance did not open after tapping " + team + "." + hmiSeen());
        rememberSavedAttendance();
        teamAttendance().confirm();
        Assert.assertTrue(idle().isOpen(15), "HMI: expected IDLE after signing " + team + " in." + hmiSeen());
        Assert.assertEquals(idle().signedInTeams(), List.of(team), "HMI IDLE: the teams signed in " + idle().signedInTeams() + ", expected [" + team + "]");
    }

    private void rememberSavedAttendance() {
        Matcher m = Pattern.compile("(\\d+) / (\\d+) present").matcher(teamAttendance().counter());
        Assert.assertTrue(m.matches(), "HMI Team Attendance counter is not \"n / m present\"");
        hmiPresent = Integer.parseInt(m.group(1));
        hmiMembers = Integer.parseInt(m.group(2));
    }

    // ═══════════════════════════════════════════════════════
    //  HMI ACTIONS
    // ═══════════════════════════════════════════════════════

    @When("User taps the team {string} on the HMI TEAM LOGIN")
    public void userTapsTheTeamOnTheHmiTeamLogin(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        login().tapTeam(team);
        if (teamAttendance().isOpen(10)) rememberSavedAttendance();
    }

    @When("User opens the HMI Team Attendance from the IDLE team chip")
    public void userOpensTheHmiTeamAttendanceFromTheIdleTeamChip() {
        Assert.assertTrue(idle().isOpen(10), "HMI: expected IDLE before tapping its team chip." + hmiSeen());
        idle().openTeamAttendance();
        Assert.assertTrue(teamAttendance().isOpen(10), "HMI: the IDLE team chip did not open Team Attendance." + hmiSeen());
        rememberSavedAttendance();
    }

    @When("User notes the team members the HMI Team Attendance lists")
    public void userNotesTheTeamMembersTheHmiTeamAttendanceLists() {
        List<String> members = new ArrayList<>();
        members.add(teamAttendance().leadName());
        members.addAll(teamAttendance().notPresentMembers());
        teamAttendance().presentMembers().forEach(m -> members.add(m.name()));
        Assert.assertFalse(members.get(0).isEmpty(), "HMI Team Attendance shows no team lead name");
        Assert.assertEquals(members.size(), hmiMembers, "HMI Team Attendance: members listed (lead included) " + members + " vs the counter's total");
        notedMembers = members;
    }

    @When("User marks {string} present on the HMI Team Attendance")
    public void userMarksPresentOnTheHmiTeamAttendance(String memberRaw) {
        final String member = HmiRunData.resolve(memberRaw);
        teamAttendance().markPresent(member);
    }

    @When("User marks {string} absent on the HMI Team Attendance")
    public void userMarksAbsentOnTheHmiTeamAttendance(String memberRaw) {
        final String member = HmiRunData.resolve(memberRaw);
        teamAttendance().markAbsent(member);
    }

    @When("User marks all members present on the HMI Team Attendance")
    public void userMarksAllMembersPresentOnTheHmiTeamAttendance() {
        teamAttendance().markAllPresent();
    }

    @When("User confirms the HMI Team Attendance with {string}")
    public void userConfirmsTheHmiTeamAttendanceWith(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertEquals(teamAttendance().confirmButton(), button, "HMI Team Attendance: the confirm button before tapping it");
        rememberSavedAttendance();
        teamAttendance().confirm();
    }

    @When("User cancels the HMI Team Attendance")
    public void userCancelsTheHmiTeamAttendance() {
        teamAttendance().cancel();
    }

    @When("User closes the HMI Team Attendance with its X")
    public void userClosesTheHmiTeamAttendanceWithItsX() {
        teamAttendance().close();
    }

    @When("User picks the logout reason {string} on the HMI")
    public void userPicksTheLogoutReasonOnTheHmi(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        Assert.assertTrue(logoutReasons().isOpen(10), "HMI: the logout reasons did not open." + hmiSeen());
        logoutReasons().pick(reason);
        Assert.assertTrue(logoutReasons().isClosed(15), "HMI: the logout reasons stayed open after picking " + reason + "." + hmiSeen());
    }

    @When("User notes the HMI logout reasons")
    public void userNotesTheHmiLogoutReasons() {
        notedLogoutReasons = logoutReasons().reasons();
        Assert.assertFalse(notedLogoutReasons.isEmpty(), "HMI: the logout reasons list no reason." + hmiSeen());
    }

    @When("User searches the HMI logout reasons for {string}")
    public void userSearchesTheHmiLogoutReasonsFor(String textRaw) {
        final String text = HmiRunData.resolve(textRaw);
        Assert.assertTrue(logoutReasons().isOpen(10), "HMI: the logout reasons did not open." + hmiSeen());
        logoutReasons().search(text);
    }

    @When("User taps the HMI logout reasons refresh button")
    public void userTapsTheHmiLogoutReasonsRefreshButton() {
        logoutReasons().refresh();
    }

    // ═══════════════════════════════════════════════════════
    //  HMI CHECKS
    // ═══════════════════════════════════════════════════════

    @Then("the HMI status should change to {string}")
    public void theHmiStatusShouldChangeTo(String statusRaw) {
        final String status = HmiRunData.resolve(statusRaw);
        Assert.assertTrue(login().waitUntilShown(status, 20) && login().status().equals(status),
                "HMI top bar: expected the status " + status + " within 20 s, it reads " + login().status() + "." + hmiSeen());
    }

    @Then("the HMI TEAM LOGIN should list exactly the noted operator teams")
    public void theHmiTeamLoginShouldListExactlyTheNotedOperatorTeams() {
        Assert.assertEquals(new TreeSet<>(login().teamNames()), new TreeSet<>(notedTeams),
                "HMI TEAM LOGIN teams " + login().teamNames() + " vs the machine's Operator Team subscription in the customer app " + notedTeams);
    }

    @Then("the HMI Team Attendance should be open for the team {string}")
    public void theHmiTeamAttendanceShouldBeOpenForTheTeam(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        Assert.assertTrue(teamAttendance().isOpen(10), "HMI: Team Attendance is not open." + hmiSeen());
        String shown = teamAttendance().team();
        Assert.assertTrue(shown.equals(team) || shown.matches(Pattern.quote(team) + " " + DOT + " \\S+"),
                "HMI Team Attendance: the line under the title should be the team \"" + team + "\" (with its code, if it has one), it reads \"" + shown + "\"");
    }

    @Then("the HMI Team Attendance lead should be {string} tagged {string}")
    public void theHmiTeamAttendanceLeadShouldBeTagged(String leadRaw, String tagsRaw) {
        final String lead = HmiRunData.resolve(leadRaw);
        final String tags = HmiRunData.resolve(tagsRaw);
        Assert.assertEquals(teamAttendance().leadName(), lead, "HMI Team Attendance: the team lead's name");
        Assert.assertEquals(teamAttendance().leadTags(), Arrays.asList(tags.split(",\\s*")), "HMI Team Attendance: the tags next to the lead " + teamAttendance().leadTags() + ", expected " + tags);
    }

    @Then("the HMI Team Attendance lead should be present since a sign-in time")
    public void theHmiTeamAttendanceLeadShouldBePresentSinceASignInTime() {
        String status = teamAttendance().leadStatus();
        Assert.assertTrue(status.matches("Present " + DOT + " signed in at \\d{1,2}:\\d{2} [AP]M"),
                "HMI Team Attendance: the lead's status should be \"Present · signed in at h:mm AM/PM\", it reads \"" + status + "\"");
    }

    @Then("the HMI Team Attendance should list {string} as not marked present")
    public void theHmiTeamAttendanceShouldListAsNotMarkedPresent(String memberRaw) {
        final String member = HmiRunData.resolve(memberRaw);
        Assert.assertTrue(teamAttendance().notPresentMembers().contains(member),
                "HMI Team Attendance: expected " + member + " under Team members, the list is " + teamAttendance().notPresentMembers()
                        + " and Present is " + teamAttendance().presentMembers());
    }

    @Then("the HMI Team Attendance should list {string} as present with {string}")
    public void theHmiTeamAttendanceShouldListAsPresentWith(String memberRaw, String statusRaw) {
        final String member = HmiRunData.resolve(memberRaw);
        final String status = HmiRunData.resolve(statusRaw);
        String regex = Pattern.quote(status).replace("<time>", HMI_TIME);
        String shown = teamAttendance().presentStatusOf(member);
        Assert.assertTrue(shown.matches(regex), "HMI Team Attendance: " + member + " under Present should read \"" + status + "\", it reads \"" + shown + "\"");
    }

    @Then("the HMI Team Attendance should show nobody else present")
    public void theHmiTeamAttendanceShouldShowNobodyElsePresent() {
        Assert.assertTrue(teamAttendance().presentMembers().isEmpty(), "HMI Team Attendance: expected nobody under Present, it lists " + teamAttendance().presentMembers());
    }

    @Then("the HMI Team Attendance should count {int} present out of every member it lists")
    public void theHmiTeamAttendanceShouldCountPresentOutOfEveryMemberItLists(int present) {
        int listed = 1 + teamAttendance().notPresentMembers().size() + teamAttendance().presentMembers().size();
        Assert.assertEquals(teamAttendance().counter(), present + " / " + listed + " present", "HMI Team Attendance counter (lead + members listed = " + listed + ")");
    }

    @Then("the HMI Team Attendance should count every member it lists as present")
    public void theHmiTeamAttendanceShouldCountEveryMemberItListsAsPresent() {
        Assert.assertTrue(teamAttendance().notPresentMembers().isEmpty(), "HMI Team Attendance: members still not marked " + teamAttendance().notPresentMembers());
        int listed = 1 + teamAttendance().presentMembers().size();
        Assert.assertEquals(teamAttendance().counter(), listed + " / " + listed + " present", "HMI Team Attendance counter with everyone present");
    }

    @Then("the HMI Team Attendance headings should count the members listed under them")
    public void theHmiTeamAttendanceHeadingsShouldCountTheMembersListedUnderThem() {
        Assert.assertEquals(teamAttendance().notPresentCount(), String.valueOf(teamAttendance().notPresentMembers().size()),
                "HMI Team Attendance: \"Team members · n\" vs the rows under it " + teamAttendance().notPresentMembers());
        Assert.assertEquals(teamAttendance().presentCount(), String.valueOf(teamAttendance().presentMembers().size()),
                "HMI Team Attendance: \"Present · n\" vs the rows under it " + teamAttendance().presentMembers());
    }

    @Then("the HMI Team Attendance footer should read {string}")
    public void theHmiTeamAttendanceFooterShouldRead(String footerRaw) {
        final String footer = HmiRunData.resolve(footerRaw);
        Assert.assertEquals(teamAttendance().footer(), footer, "HMI Team Attendance: the line left of Cancel");
    }

    @Then("the HMI Team Attendance button should read {string}")
    public void theHmiTeamAttendanceButtonShouldRead(String buttonRaw) {
        final String button = HmiRunData.resolve(buttonRaw);
        Assert.assertEquals(teamAttendance().confirmButton(), button, "HMI Team Attendance: the button right of Cancel");
    }

    @Then("the HMI Team Attendance should offer the exit icon only to members present")
    public void theHmiTeamAttendanceShouldOfferTheExitIconOnlyToMembersPresent() {
        Assert.assertEquals(teamAttendance().markAbsentIcons(), teamAttendance().presentMembers().size(),
                "HMI Team Attendance: exit icons (\"Mark absent\") vs members under Present " + teamAttendance().presentMembers() + " - the lead must have none");
    }

    @Then("the HMI IDLE auto-logout countdown should be running")
    public void theHmiIdleAutoLogoutCountdownShouldBeRunning() {
        int first = idle().autoLogoutSeconds();
        Integer later = ElementUtils.waitFor("the auto-logout countdown to go down", Duration.ofSeconds(6), Duration.ofMillis(500),
                () -> idle().autoLogoutSeconds() < first ? idle().autoLogoutSeconds() : null);
        Assert.assertNotNull(later, "HMI IDLE: auto-logout stayed at " + idle().autoLogout() + " for 6 s without a touch");
        Assert.assertTrue(first - later <= 6, "HMI IDLE: auto-logout went from " + first + " s to " + later + " s within 6 s");
    }

    @Then("the HMI IDLE greeting should read {string} and the part of the day")
    public void theHmiIdleGreetingShouldReadAndThePartOfTheDay(String startRaw) {
        final String start = HmiRunData.resolve(startRaw);
        String greeting = idle().greeting();
        Assert.assertTrue(greeting.matches(Pattern.quote(start) + " (Morning|Afternoon|Evening)!"), "HMI IDLE greeting: \"" + greeting + "\"");
    }

    @Then("the HMI IDLE should show the team {string}")
    public void theHmiIdleShouldShowTheTeam(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        Assert.assertTrue(idle().isOpen(15), "HMI: expected IDLE." + hmiSeen());
        Assert.assertEquals(idle().signedInTeams(), List.of(team), "HMI IDLE: TEAMS SIGNED IN " + idle().signedInTeams() + ", expected [" + team + "]");
    }

    @Then("the HMI IDLE should show the operator {string}")
    public void theHmiIdleShouldShowTheOperator(String operatorRaw) {
        final String operator = HmiRunData.resolve(operatorRaw);
        Assert.assertEquals(idle().operatorName(), operator, "HMI IDLE: the signed-in operator");
    }

    @Then("the HMI IDLE operator code should be the code the customer app shows for {string} in the attendance of {string}")
    public void theHmiIdleOperatorCodeShouldBeTheCodeTheCustomerAppShowsFor(String operatorRaw, String teamRaw) {
        final String operator = HmiRunData.resolve(operatorRaw);
        final String team = HmiRunData.resolve(teamRaw);
        String hmiCode = idle().operatorCode();
        showAttendanceCard(team);
        Assert.assertEquals(hmiCode, attendance().member(operator).code(), "HMI IDLE operator code vs the customer app's Attendance Details of " + team);
    }

    @Then("the HMI IDLE operator rating should be the rating on the customer app operator tile")
    public void theHmiIdleOperatorRatingShouldBeTheRatingOnTheCustomerAppOperatorTile() {
        String rating = idle().operatorRating();
        showInformation();
        List<String> tile = ElementUtils.waitFor("the operator tile", Duration.ofSeconds(APP_WAIT_SECS), Duration.ofSeconds(1), () -> {
            List<String> now = info().operatorTile();
            if (now.size() > 1) return now;
            info().refresh();
            return null;
        });
        Assert.assertNotNull(tile, "Customer app machine view: no operator tile while a team is signed in");
        Assert.assertEquals(rating, tile.get(1), "HMI IDLE operator rating vs the customer app operator tile " + tile);
    }

    @Then("the HMI IDLE should show a phone number for the operator")
    public void theHmiIdleShouldShowAPhoneNumberForTheOperator() {
        Assert.assertTrue(idle().operatorPhone().matches("\\d{10}"), "HMI IDLE: the operator's phone number reads \"" + idle().operatorPhone() + "\"");
    }

    @Then("the HMI IDLE should offer the tiles {string}")
    public void theHmiIdleShouldOfferTheTiles(String tilesRaw) {
        final String tiles = HmiRunData.resolve(tilesRaw);
        Assert.assertEquals(idle().tiles(), Arrays.asList(tiles.split(",\\s*")), "HMI IDLE: the tiles, left to right " + idle().tiles() + ", expected " + tiles);
    }

    @Then("the HMI logout reasons should be open")
    public void theHmiLogoutReasonsShouldBeOpen() {
        Assert.assertTrue(logoutReasons().isOpen(10), "HMI: expected \"" + HmiReasonPage.LOGOUT + "\" with reason cards." + hmiSeen());
    }

    @Then("the HMI logout reasons subtitle should read {string}")
    public void theHmiLogoutReasonsSubtitleShouldRead(String subtitleRaw) {
        final String subtitle = HmiRunData.resolve(subtitleRaw);
        Assert.assertEquals(logoutReasons().subtitle(), subtitle, "HMI logout reasons: the line under the title");
    }

    @Then("the HMI logout reasons should offer a search field and a refresh button")
    public void theHmiLogoutReasonsShouldOfferASearchFieldAndARefreshButton() {
        Assert.assertTrue(logoutReasons().hasSearchField(), "HMI logout reasons: no search field." + hmiSeen());
        Assert.assertTrue(logoutReasons().hasRefresh(), "HMI logout reasons: no refresh button (\"Refresh Reasons\")." + hmiSeen());
    }

    @Then("the HMI logout reasons should list {string}")
    public void theHmiLogoutReasonsShouldList(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        List<String> reasons = logoutReasons().waitForReasons("logout reasons with " + reason, 10, r -> r.contains(reason));
        Assert.assertTrue(reasons.contains(reason), "HMI logout reasons: expected " + reason + " among " + reasons);
    }

    @Then("the HMI logout reasons should list only {string}")
    public void theHmiLogoutReasonsShouldListOnly(String reasonRaw) {
        final String reason = HmiRunData.resolve(reasonRaw);
        List<String> reasons = logoutReasons().waitForReasons("only " + reason, 10, r -> r.equals(List.of(reason)));
        Assert.assertEquals(reasons, List.of(reason), "HMI logout reasons after the search (all reasons: " + notedLogoutReasons + ")");
    }

    @Then("the HMI logout reasons should list no reason")
    public void theHmiLogoutReasonsShouldListNoReason() {
        List<String> reasons = logoutReasons().waitForReasons("no reason", 10, List::isEmpty);
        Assert.assertTrue(reasons.isEmpty(), "HMI logout reasons after a search with no match still list " + reasons + "." + hmiSeen());
        System.out.println("[HMI] logout reasons with no match show: " + login().visibleTexts());
    }

    @Then("the HMI logout reasons should offer a visible Cancel")
    public void theHmiLogoutReasonsShouldOfferAVisibleCancel() {
        Assert.assertTrue(logoutReasons().hasVisibleCancel(), "HMI logout reasons: Cancel has no height, so there is no way back to IDLE (finding F12)." + hmiSeen());
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOMER APP: NOTIFICATIONS
    // ═══════════════════════════════════════════════════════

    @When("User notes the newest notification of the machine in the customer app")
    public void userNotesTheNewestNotificationOfTheMachineInTheCustomerApp() {
        if (!showNotifications()) notifications().refresh();
        newestBefore = notifications().newestCardId();
        HmiRunData.put("noted notification", String.valueOf(newestBefore));
        Assert.assertTrue(newestBefore > 0, "Customer app Notifications of " + machine() + ": no card to start from");
    }

    private static String regexOf(String expected) {
        return Pattern.quote(expected).replace("<time>", TIME).replace("<duration>", DURATION)
                .replace("<date>", "\\E\\d{4}-\\d{2}-\\d{2}\\Q").replace("<clock>", "\\E\\d{2}:\\d{2}\\Q");
    }

    /** A resumed run (tools/resume_hmi_scenario.py) goes on from the notification the stopped run had read up to. */
    @Given("User continues from the notifications the stopped run had noted")
    public void userContinuesFromTheNotificationsTheStoppedRunHadNoted() {
        Assert.assertTrue(HmiRunData.has("noted notification"), "The stopped run's data has no noted notification to continue from");
        newestBefore = Integer.parseInt(HmiRunData.get("noted notification"));
        System.out.println("[App] notifications continue after #" + newestBefore + ", as the stopped run had noted");
    }

    @Then("a new {string} notification should arrive in the customer app reading {string}")
    public void aNewNotificationShouldArriveInTheCustomerAppReading(String titleRaw, String textRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        final String text = HmiRunData.resolve(textRaw);
        showNotifications();
        Card card = notifications().waitForCardAfterLoaded(newestBefore, title, NOTIFICATION_WAIT_SECS);
        Assert.assertNotNull(card, "Customer app Notifications: no new \"" + title + "\" after #" + newestBefore + " within " + NOTIFICATION_WAIT_SECS
                + " s. Newer cards: " + notifications().allCardsAfter(newestBefore));
        Assert.assertTrue(card.text().matches(regexOf(text)), "Customer app \"" + title + "\" #" + card.id() + ": expected \"" + text + "\", it reads \"" + card.text() + "\"");
    }

    /**
     * Several notifications one HMI action sends, checked together (user, 2026-11-12): the Notifications screen is opened
     * once from the machine view (opening it loads the list from the server, no pull to refresh) and every card since the
     * noted one is read. Only while some are still missing is it closed and opened again, within 60 s. Each title must
     * arrive exactly as often as the table lists it, with its text; other notifications in between are left alone.
     */
    @Then("the customer app should receive these new notifications:")
    public void theCustomerAppShouldReceiveTheseNewNotifications(io.cucumber.datatable.DataTable table) {
        List<List<String>> expected = new ArrayList<>();
        for (List<String> row : table.asLists()) expected.add(List.of(HmiRunData.resolve(row.get(0)), HmiRunData.resolve(row.get(1))));
        Function<List<Card>, List<String>> missing = cards -> expected.stream().map(r -> r.get(0)).distinct()
                .filter(t -> cards.stream().filter(c -> c.title().equals(t)).count() < expected.stream().filter(r -> r.get(0).equals(t)).count())
                .toList();
        // user, 2026-11-18: "check 2 times, if not appear make it app defect and proceed next step" - two looks; between
        // them back to the machine view, as opening Notifications again loads the list again
        List<Card> since = List.of();
        for (int look = 0; look < 2; look++) {
            if (look > 0) showInformation();
            showNotifications();
            since = notifications().loadedCardsSince(newestBefore);
            if (missing.apply(since).isEmpty()) break;
        }
        final List<Card> arrived = since;
        System.out.println("[App] notifications since #" + newestBefore + ": " + arrived.stream().map(c -> "#" + c.id() + " " + c.title()).toList());
        // user, 2026-11-18: "if not getting make it app defect and move" - the server sent notifications minutes late
        // that day (an In-Process Quality Check Approved of 11:26 listed as "3m ago" at 11:43); what did not come in
        // time is recorded as an app defect and the run goes on
        List<String> notArrived = missing.apply(arrived);
        if (!notArrived.isEmpty()) {
            reporting.SoftFailures.record("Customer app Notifications of " + machine() + ": after two looks no " + notArrived
                    + " after #" + newestBefore + " although the HMI action was done. Arrived: " + arrived.stream().map(c -> "#" + c.id() + " " + c.title()).toList());
        }
        for (String title : expected.stream().map(r -> r.get(0)).distinct().toList()) {
            List<Card> cards = arrived.stream().filter(c -> c.title().equals(title)).toList();
            List<List<String>> rows = expected.stream().filter(r -> r.get(0).equals(title)).toList();
            if (cards.size() < rows.size()) continue;   // recorded above
            if (cards.size() > rows.size()) {
                // an earlier action's notification arriving late lands in this batch: the newest ones are this action's
                System.out.println("[App] " + (cards.size() - rows.size()) + " more \"" + title + "\" than this action sends (an earlier one arriving late): "
                        + cards.subList(0, cards.size() - rows.size()));
                cards = cards.subList(cards.size() - rows.size(), cards.size());
            }
            for (int i = 0; i < rows.size(); i++) {
                Card card = cards.get(i);
                Assert.assertTrue(card.text().matches(regexOf(rows.get(i).get(1))),
                        "Customer app \"" + title + "\" #" + card.id() + ": expected \"" + rows.get(i).get(1) + "\", it reads \"" + card.text() + "\"");
            }
        }
        // the next batch starts after the newest card read here, so it reads only what comes later
        newestBefore = Math.max(newestBefore, arrived.stream().mapToInt(Card::id).max().orElse(newestBefore));
        HmiRunData.put("noted notification", String.valueOf(newestBefore));
        lastBatch = arrived;
    }

    /** The cards the last "should receive these new notifications" read: a "no new" check right after looks in them too. */
    private List<Card> lastBatch = List.of();

    @Then("exactly one new {string} notification should be in the customer app")
    public void exactlyOneNewNotificationShouldBeInTheCustomerApp(String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        showNotifications();
        Card first = notifications().waitForCardAfterLoaded(newestBefore, title, NOTIFICATION_WAIT_SECS);
        Assert.assertNotNull(first, "Customer app Notifications: no new \"" + title + "\" after #" + newestBefore);
        // The list on screen was loaded after the first card arrived; no extra refresh to count it.
        List<Card> all = notifications().loadedCardsAfter(newestBefore, title);
        Assert.assertEquals(all.size(), 1, "Customer app Notifications: \"" + title + "\" cards after #" + newestBefore + ": " + all);
    }

    @Then("no new {string} notification should be in the customer app")
    @Then("the customer app should receive no new {string} notification")
    public void noNewNotificationShouldBeInTheCustomerApp(String titleRaw) {
        final String title = HmiRunData.resolve(titleRaw);
        if (!showNotifications()) notifications().refresh();
        // after the newest one read so far, and among the batch the check before read: one that came in between the
        // expected notifications of the same action has a lower number than the newest of them
        List<Card> found = new ArrayList<>(notifications().loadedCardsAfter(newestBefore, title));
        lastBatch.stream().filter(c -> c.title().equals(title)).forEach(found::add);
        Card card = found.isEmpty() ? null : found.get(0);
        Assert.assertNull(card, "Customer app Notifications: an unexpected \"" + title + "\" #" + (card == null ? 0 : card.id()) + ": " + (card == null ? "" : card.text()));
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOMER APP: machine() INFORMATION
    // ═══════════════════════════════════════════════════════

    @When("User notes the operator teams subscribed to the machine in the customer app")
    public void userNotesTheOperatorTeamsSubscribedToTheMachineInTheCustomerApp() {
        showInformation();
        notedTeams = info().subscribedOperatorTeams();
        Assert.assertFalse(notedTeams.isEmpty(), "Customer app: the machine's Operator Team subscription lists no team");
        showInformation();
    }

    @Then("the customer app machine status should change to {string}")
    public void theCustomerAppMachineStatusShouldChangeTo(String statusRaw) {
        final String status = HmiRunData.resolve(statusRaw);
        showInformation();
        StatusCard card = info().waitForStatus(status, APP_WAIT_SECS);
        Assert.assertEquals(card.status(), status, "Customer app machine view: status (card " + card + ")");
        if (!card.shift().isEmpty()) machineShift = card.shift();
    }

    @Then("the customer app machine status reason should read {string} {string}")
    public void theCustomerAppMachineStatusReasonShouldRead(String labelRaw, String reasonRaw) {
        final String label = HmiRunData.resolve(labelRaw);
        final String reason = HmiRunData.resolve(reasonRaw);
        StatusCard card = info().statusCard();
        Assert.assertEquals(card.reasonLabel(), label, "Customer app machine view: the reason's label (card " + card + ")");
        Assert.assertEquals(card.reason(), reason, "Customer app machine view: the reason (card " + card + ")");
    }

    @Then("the customer app operator tile should show {string}")
    public void theCustomerAppOperatorTileShouldShow(String operatorRaw) {
        final String operator = HmiRunData.resolve(operatorRaw);
        showInformation();
        List<String> tile = ElementUtils.waitFor("the operator tile to show " + operator, Duration.ofSeconds(APP_WAIT_SECS), Duration.ofSeconds(1), () -> {
            List<String> now = info().operatorTile();
            if (!now.isEmpty() && now.get(0).equals(operator)) return now;
            info().refresh();
            return null;
        });
        Assert.assertNotNull(tile, "Customer app machine view: the operator tile should show " + operator + ", it shows " + info().operatorTile());
    }

    @Then("the customer app team chip should show {string} with the HMI's present count out of every member it listed")
    public void theCustomerAppTeamChipShouldShowWithTheHmisPresentCount(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        showInformation();
        String expected = team + " " + hmiPresent + "/" + hmiMembers;
        TeamChip chip = ElementUtils.waitFor("the team chip " + expected, Duration.ofSeconds(APP_WAIT_SECS), Duration.ofSeconds(1), () -> {
            TeamChip now = info().teamChip();
            if (now != null && (now.team() + " " + now.present() + "/" + now.members()).equals(expected)) return now;
            info().refresh();
            return null;
        });
        Assert.assertNotNull(chip, "Customer app machine view team chip: expected " + expected + " (the HMI's Team Attendance), it shows " + info().teamChip());
    }

    /** Team and member total only: what the chip counts as present is open (finding F16, the @needsanswer scenario). */
    @Then("the customer app team chip should show {string} out of every member the HMI listed")
    public void theCustomerAppTeamChipShouldShowOutOfEveryMemberTheHmiListed(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        showInformation();
        TeamChip chip = ElementUtils.waitFor("the team chip of " + team, Duration.ofSeconds(APP_WAIT_SECS), Duration.ofSeconds(1), () -> {
            TeamChip now = info().teamChip();
            if (now != null && now.team().equals(team) && now.members() == hmiMembers) return now;
            info().refresh();
            return null;
        });
        Assert.assertNotNull(chip, "Customer app machine view team chip: expected " + team + " out of " + hmiMembers
                + " members (the HMI's Team Attendance), it shows " + info().teamChip());
    }

    @Then("the customer app should show no operator tile and no team chip")
    public void theCustomerAppShouldShowNoOperatorTileAndNoTeamChip() {
        Assert.assertTrue(info().operatorTile().isEmpty(), "Customer app machine view after logout: operator tile " + info().operatorTile());
        Assert.assertNull(info().teamChip(), "Customer app machine view after logout: team chip " + info().teamChip());
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOMER APP: TEAM ATTENDANCE
    // ═══════════════════════════════════════════════════════

    @Then("the customer app Team Attendance should show the card of {string} for the machine's shift")
    public void theCustomerAppTeamAttendanceShouldShowTheCardOfForTheMachinesShift(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        AttendanceCard card = showAttendanceCard(team);
        Assert.assertTrue(card.teamCode().matches("#OPTA\\d{4}"), "Customer app attendance card: the team code reads " + card.teamCode());
    }

    @Then("the customer app Attendance Details of {string} should list exactly the noted team members")
    public void theCustomerAppAttendanceDetailsOfShouldListExactlyTheNotedTeamMembers(String teamRaw) {
        final String team = HmiRunData.resolve(teamRaw);
        Assert.assertEquals(openTeam, team, "Customer app: the Attendance Details open");
        Set<String> app = attendance().members().stream().map(Member::name).collect(Collectors.toCollection(TreeSet::new));
        Assert.assertEquals(app, new TreeSet<>(notedMembers), "Customer app Attendance Details members " + app + " vs the HMI Team Attendance " + notedMembers);
        Assert.assertEquals(attendance().detailsMemberCount(), String.valueOf(notedMembers.size()), "Customer app Attendance Details: \"Team Members n\"");
    }

    @Then("the customer app Attendance Details should show {string} as {string} with Last Out {string}")
    public void theCustomerAppAttendanceDetailsShouldShowAsWithLastOut(String nameRaw, String stateRaw, String lastOutRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        final String state = HmiRunData.resolve(stateRaw);
        final String lastOut = HmiRunData.resolve(lastOutRaw);
        Member m = waitForMember(name, member -> member.state().equals(state) && member.lastOut().equals(lastOut));
        Assert.assertEquals(m.state(), state, "Customer app Attendance Details of " + openTeam + ": " + name + " (" + m + ")");
        Assert.assertEquals(m.lastOut(), lastOut, "Customer app Attendance Details of " + openTeam + ": Last Out of " + name + " (" + m + ")");
    }

    @Then("the customer app Attendance Details should show {string} as {string}")
    public void theCustomerAppAttendanceDetailsShouldShowAs(String nameRaw, String stateRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        final String state = HmiRunData.resolve(stateRaw);
        Member m = waitForMember(name, member -> member.state().equals(state));
        Assert.assertEquals(m.state(), state, "Customer app Attendance Details of " + openTeam + ": " + name + " (" + m + ")");
        if (state.equals("OUT") && !m.noSessions()) {
            Assert.assertNotEquals(m.lastOut(), "Active", "Customer app Attendance Details: " + name + " is OUT but Last Out reads Active");
        }
    }

    @When("User notes the sessions of {string} in the customer app Attendance Details")
    public void userNotesTheSessionsOfInTheCustomerAppAttendanceDetails(String nameRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        notedSessions = sessionCount(name);
    }

    private int sessionCount(String name) {
        Matcher m = Pattern.compile("Sessions? \\((\\d+)\\)").matcher(attendance().sessionsToggle(name));
        return m.matches() ? Integer.parseInt(m.group(1)) : 0;
    }

    @Then("the customer app Attendance Details should show one more session for {string} than noted")
    public void theCustomerAppAttendanceDetailsShouldShowOneMoreSessionForThanNoted(String nameRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        Integer now = ElementUtils.waitFor(name + " with one more session", Duration.ofSeconds(APP_WAIT_SECS), Duration.ofSeconds(1), () -> {
            if (sessionCount(name) == notedSessions + 1) return notedSessions + 1;
            showAttendanceCard(openTeam);
            return sessionCount(name) == notedSessions + 1 ? notedSessions + 1 : null;
        });
        Assert.assertTrue(notedSessions > 0, "Customer app Attendance Details: no session count was noted for " + name);
        Assert.assertNotNull(now, "Customer app Attendance Details: " + name + " shows \"" + attendance().sessionsToggle(name) + "\", expected Sessions (" + (notedSessions + 1) + ")");
    }

    @Then("the customer app Attendance Details last session of {string} should be closed with a duration")
    public void theCustomerAppAttendanceDetailsLastSessionOfShouldBeClosedWithADuration(String nameRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        List<Session> sessions = attendance().sessions(name);
        Assert.assertFalse(sessions.isEmpty(), "Customer app Attendance Details: " + name + " has no session");
        Session last = sessions.stream().max((a, b) -> a.in().compareTo(b.in())).get();
        Assert.assertTrue(last.out().matches("\\d{2}:\\d{2}:\\d{2}") && !last.duration().isEmpty(),
                "Customer app Attendance Details: the last session of " + name + " should have an Out time and a duration: " + last);
    }

    @Then("the customer app First In of {string} should be their first session's In time measured from the shift start")
    public void theCustomerAppFirstInShouldBeTheFirstSessionsInTimeMeasuredFromTheShiftStart(String nameRaw) {
        final String name = HmiRunData.resolve(nameRaw);
        Assert.assertNotNull(openShift, "No attendance card is open to read the shift from");
        Matcher shift = Pattern.compile("\\((\\d{2}):(\\d{2})").matcher(openShift);
        Assert.assertTrue(shift.find(), "Attendance card shift line without a start time: " + openShift);
        LocalTime start = LocalTime.of(Integer.parseInt(shift.group(1)), Integer.parseInt(shift.group(2)));
        Member member = attendance().member(name);
        List<Session> sessions = attendance().sessions(name);
        Assert.assertFalse(sessions.isEmpty(), "Customer app Attendance Details: " + name + " has no session");
        LocalTime firstIn = sessions.stream().map(s -> LocalTime.parse(s.in())).min(LocalTime::compareTo).get();
        long secs = Duration.between(start, firstIn).getSeconds();
        if (secs < -12 * 3600) secs += 24 * 3600;   // a night shift crosses midnight: 00:30 is 4h 30m after a 20:00 start
        String side = secs >= 0 ? " late" : " early";
        long abs = Math.abs(secs);
        Set<String> expected = new TreeSet<>();
        if (abs < 3600) {
            expected.add((abs / 60) + "m " + (abs % 60) + "s" + side);
        } else {
            expected.add((abs / 3600) + "h " + ((abs % 3600) / 60) + "m" + side);
            expected.add((abs / 3600) + "h " + Math.round((abs % 3600) / 60.0) + "m" + side);
        }
        Assert.assertTrue(expected.contains(member.firstIn()), "Customer app Attendance Details: First In of " + name + " reads \"" + member.firstIn()
                + "\"; first session In " + firstIn + " from the shift start " + start + " gives " + expected);
    }
}

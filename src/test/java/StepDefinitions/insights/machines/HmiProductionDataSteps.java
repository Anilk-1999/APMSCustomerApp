package StepDefinitions.insights.machines;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.Assert;

import hmi.HmiRunData;
import hooks.AppHooks;
import io.cucumber.java.en.Given;
import pageObject.configurations.users.UserCreatePage;
import pageObject.hmi.HmiIdlePage;
import pageObject.hmi.HmiLoginPage;
import pageObject.hmi.HmiProductSetupPage;
import pageObject.hmi.HmiReasonPage;
import pageObject.hmi.HmiTeamAttendancePage;
import pageObject.insights.InsightsNavigationPage;
import pageObject.insights.machines.MachineInformationPage;
import pageObject.insights.machines.MachineInformationPage.SetupType;
import pageObject.insights.machines.MachineNotificationsPage;
import pageObject.insights.machines.ProductionPlanControlPlanPage;
import pageObject.insights.machines.ProductionPlanCreatePage;
import pageObject.insights.machines.ProductionPlanViewPage;
import pageObject.insights.machines.ProductionPlanViewPage.HmiJobSheet;
import utilities.ElementUtils;
import utilities.EmulatorCamera;
import utilities.EvidencePhoto;
import utilities.ScreenSnapshot;

/**
 * Finds the run's test data once, at the start (user, 2026-11-11: nothing hard-coded in the HMI features), and keeps it
 * in {@link HmiRunData} for the steps' <placeholders>:
 * <machine> the machine the HMI is registered to (its top bar), or -Dhmi.machine;
 * <unit> the unit the customer app's notifications name ("At <unit>, ...");
 * <team>, <lead>, <member 1>, <member 2> the machine's operator team (Operator Team subscription) with the most members,
 * as its HMI Team Attendance lists them; <other team>, <other lead> another subscribed team;
 * <logout reason>, <logout reason 2>, <logout search> the HMI's logout reasons (first, second, a word only one has);
 * <setup type> the subscribed setup type with the shortest Product Setup time, <setup type time> that time as the HMI
 * writes it; <long setup type> the shortest one of at least 3 minutes (the QR scan in the app needs time);
 * <approver> the user the customer app is logged in as (its profile);
 * <job sheet>, <product>, <serial> a job sheet the run creates in the customer app for the first product it offers.
 */
public class HmiProductionDataSteps {

    private static final int QR_SETUP_SECS = 180;

    @Given("the run's test data is found on the HMI and in the customer app")
    public void theRunsTestDataIsFound() {
        if (HmiRunData.has(DATA_FOUND)) {
            return;
        }
        HmiLoginPage login = new HmiLoginPage();
        // the machine of the loaded settings (hmi.HmiTestData); the HMI's top bar is read only without them - after a logout
        // it shows "Tap To Configure Machine" although the HMI is registered (2026-11-18)
        String machine = HmiRunData.has("machine") ? HmiRunData.get("machine")
                : System.getProperty("hmi.machine", "").isBlank() ? login.machineChip() : System.getProperty("hmi.machine");
        Assert.assertFalse(machine.isBlank() || machine.equals("Tap To Configure Machine"),
                "HMI: its top bar does not name the machine (\"" + machine + "\"); pass -Dhmi.machine=<machine name>");
        HmiRunData.put("machine", machine);

        OperatorLoginSteps app = new OperatorLoginSteps();
        app.theCustomerAppShowsTheInformationOf(machine);
        MachineInformationPage info = new MachineInformationPage(AppHooks.getDriver());

        // User, 2026-11-12: no notification visit and no signing every team in and out on each run - the machine's
        // unit, setup types, teams and logout reasons are found once and kept per machine; -Dhmi.findDataAgain=true
        // finds them again (after the machine's configuration changed)
        if (!rememberedMachineData(machine)) {
            findUnit(info);
            findSetupTypes(info);
            List<String> subscribedTeams = info.subscribedOperatorTeams();
            findTeamsAndLogoutReasons(login, subscribedTeams);
            rememberMachineData(machine);
        }
        // the evidence files and the camera walk are prepared in the background while the run goes on (user, 2026-11-12:
        // no waiting); the first upload or QR scan waits for them only if they are not ready yet
        // The camera walk goes first and on its own: runs 48/50 (2026-11-17) had the evidence photo fail here, which skipped
        // the walk, and the first QR scan then waited 47 s for the camera to reach the poster (9.7 s once it is there).
        BufferedImage hmiScreen = login.screenshotImage();
        CompletableFuture.runAsync(() -> {
            try {
                EmulatorCamera.prepare();
            } catch (RuntimeException e) {
                System.out.println("[Data] walking the emulator camera to the QR poster in the background failed (" + e.getMessage() + "); the first scan walks it");
            }
            try {
                EvidencePhoto.forThisRun(() -> hmiScreen);
                EvidencePhoto.documentForThisRun();
            } catch (RuntimeException e) {
                System.out.println("[Data] preparing the evidence files in the background failed (" + e.getMessage() + "); they are made when needed");
            }
        });
        findSetupApprovalType(info);
        findApprover(machine);
        // the journey creates its job sheet before the HMI part starts; the other HMI features get a new one here
        if (!HmiRunData.has("job sheet")) {
            createJobSheet();
        }
        HmiRunData.put(DATA_FOUND, "yes");
    }

    /** Set once the run's test data has been found, so the step does its work once per run. */
    private static final String DATA_FOUND = "test data found";

    private static void findUnit(MachineInformationPage info) {
        MachineNotificationsPage notifications = new MachineNotificationsPage(AppHooks.getDriver());
        notifications.open();
        Pattern unit = Pattern.compile("^At ([^,]+),");
        String found = null;
        for (MachineNotificationsPage.Card card : notifications.cards()) {
            Matcher m = unit.matcher(card.text());
            if (m.find()) { found = m.group(1).trim(); break; }
        }
        Assert.assertNotNull(found, "Customer app Notifications: no card starts with \"At <unit>,\" to read the unit from");
        HmiRunData.put("unit", found);
        Assert.assertTrue(info.returnToMachineView(), "Customer app: could not get back to the machine view from Notifications");
    }

    /**
     * How the machine's Control Plan lets the approvals be approved: "By Role" in the summary of the first approval that
     * is on ("At Setup Verification · By Role · With evidence"). With every approval off nothing is approved, so nothing
     * is noted.
     */
    private static void findSetupApprovalType(MachineInformationPage info) {
        // one visit to the machine's Control Plan for the whole run (user, 2026-11-12 and 2026-11-17): when the Control
        // Plan steps already read it (the journey checks it before its job sheet), it is not opened again here
        if (SetupToProductionSteps.knownSummaries().isEmpty()) SetupToProductionSteps.readMachineControlPlan(info);
        for (Map.Entry<String, String> check : SetupToProductionSteps.knownSummaries().entrySet()) {
            if (!SetupToProductionSteps.knownOn(check.getKey())) continue;
            Matcher by = Pattern.compile("By (\\w+)").matcher(check.getValue());
            if (by.find()) {
                HmiRunData.put("setup approval type", by.group(1));
                return;
            }
        }
        System.out.println("[Data] no approval of the machine's Control Plan is on: no approver type noted");
    }

    /** "1h 3m", "7m 4s", "1m": a duration as the customer app writes it, in seconds. */
    static int appSeconds(String appDuration) {
        int total = 0;
        Matcher m = Pattern.compile("(\\d+)\\s*([hms])").matcher(appDuration);
        while (m.find()) total += Integer.parseInt(m.group(1)) * (m.group(2).equals("h") ? 3600 : m.group(2).equals("m") ? 60 : 1);
        return total;
    }

    /** The HMI writes times as "1m:00s" (minutes may run past 60). */
    static String hmiTime(int secs) {
        return (secs / 60) + "m:" + String.format("%02d", secs % 60) + "s";
    }

    private static void findSetupTypes(MachineInformationPage info) {
        List<SetupType> types = new ArrayList<>(info.subscribedSetupTypes());
        types.sort(Comparator.comparingInt(t -> appSeconds(t.productSetup())));
        Assert.assertFalse(types.isEmpty(), "Customer app: the machine has no Product Setup Type subscribed");
        SetupType shortest = types.get(0);
        SetupType longer = types.stream().filter(t -> appSeconds(t.productSetup()) >= QR_SETUP_SECS).findFirst()
                .orElseThrow(() -> new AssertionError("Customer app: no subscribed setup type has a Product Setup time of at least "
                        + QR_SETUP_SECS / 60 + " minutes (needed for the QR approval scenarios): " + types));
        HmiRunData.put("setup type", shortest.name());
        HmiRunData.put("setup type time", hmiTime(appSeconds(shortest.productSetup())));
        HmiRunData.put("setup type machine out time", hmiTime(appSeconds(shortest.machineOut())));
        HmiRunData.put("long setup type", longer.name());
        HmiRunData.put("long setup type time", hmiTime(appSeconds(longer.productSetup())));
        // the full flow (setup verification, raw material, evidence, first piece approval) fits in one timer of this length
        SetupType fullFlow = types.stream().filter(t -> appSeconds(t.productSetup()) >= FULL_FLOW_SECS).findFirst()
                .orElseThrow(() -> new AssertionError("Customer app: no subscribed setup type has a Product Setup time of at least "
                        + FULL_FLOW_SECS / 60 + " minutes (the full-flow scenarios need one, so the setup time does not run out): " + types));
        HmiRunData.put("full flow setup type", fullFlow.name());
        HmiRunData.put("full flow setup type time", hmiTime(appSeconds(fullFlow.productSetup())));
    }

    /** Setup verification, raw material, evidence and first piece approval take about 5 minutes; with a margin. */
    private static final int FULL_FLOW_SECS = 6 * 60;

    /**
     * Signs each subscribed team in on the HMI to read its Team Attendance (lead and members), then logs it out again;
     * the first logout also reads the logout reasons. The team with the most members becomes <team>.
     */
    private static void findTeamsAndLogoutReasons(HmiLoginPage login, List<String> subscribed) {
        Assert.assertTrue(new ProductSetupSteps().returnHmiToLogoff(), "HMI: could not get back to LOGOFF to read its teams." + " The HMI showed: " + login.visibleTexts());
        Map<String, List<String>> teams = new LinkedHashMap<>();
        List<String> reasons = null;
        for (String team : login.teamNames()) {
            if (!subscribed.contains(team)) continue;
            login.tapTeam(team);
            HmiTeamAttendancePage attendance = new HmiTeamAttendancePage();
            Assert.assertTrue(attendance.isOpen(10), "HMI: Team Attendance did not open for " + team + ". The HMI showed: " + login.visibleTexts());
            List<String> people = new ArrayList<>();
            people.add(attendance.leadName());
            people.addAll(attendance.notPresentMembers());
            attendance.presentMembers().forEach(m -> people.add(m.name()));
            teams.put(team, people);
            attendance.cancel();
            if (hmiJobSheets == null) hmiJobSheets = readHmiJobSheets(login);
            login.tap("Log out");
            HmiReasonPage logout = new HmiReasonPage(HmiReasonPage.LOGOUT);
            Assert.assertTrue(logout.isOpen(10), "HMI: Log out did not open the logout reasons. The HMI showed: " + login.visibleTexts());
            if (reasons == null) reasons = logout.reasons();
            logout.pick(reasons.get(0));
            Assert.assertTrue(login.onLogoffScreen(15), "HMI: logging " + team + " out did not return to LOGOFF. The HMI showed: " + login.visibleTexts());
        }
        Assert.assertFalse(teams.isEmpty(), "HMI LOGOFF lists none of the machine's subscribed teams " + subscribed + ": " + login.teamNames());
        String team = teams.entrySet().stream().max(Comparator.comparingInt(e -> e.getValue().size())).get().getKey();
        List<String> people = teams.get(team);
        HmiRunData.put("team", team);
        HmiRunData.put("lead", people.get(0));
        Assert.assertTrue(people.size() >= 3, "The machine's teams " + teams + " have no team with a lead and at least two members, which the attendance scenarios need");
        HmiRunData.put("member 1", people.get(1));
        HmiRunData.put("member 2", people.get(2));
        HmiRunData.put("members", String.valueOf(people.size() - 1));
        String other = teams.keySet().stream().filter(t -> !t.equals(team)).findFirst()
                .orElseThrow(() -> new AssertionError("The machine has only one operator team; the operator changeover needs a second: " + teams));
        HmiRunData.put("other team", other);
        HmiRunData.put("other lead", teams.get(other).get(0));
        HmiRunData.put("logout reason", reasons.get(0));
        HmiRunData.put("logout reason 2", reasons.size() > 1 ? reasons.get(1) : reasons.get(0));
        HmiRunData.put("logout search", uniqueWord(reasons));
    }

    private static final Path MACHINE_DATA = Paths.get("target", "hmi-machine-data.properties");
    private static final List<String> MACHINE_KEYS = List.of("unit", "setup type", "setup type time", "setup type machine out time",
            "long setup type", "long setup type time", "full flow setup type", "full flow setup type time", "team", "lead", "member 1",
            "member 2", "members", "other team", "other lead", "logout reason", "logout reason 2", "logout search", "logout search reason");

    /** The machine's data an earlier run found (target/hmi-machine-data.properties), put into the run's data; false when there is none. */
    private static boolean rememberedMachineData(String machine) {
        if (Boolean.getBoolean("hmi.findDataAgain") || !Files.exists(MACHINE_DATA)) return false;
        Properties known = new Properties();
        try (Reader in = Files.newBufferedReader(MACHINE_DATA)) {
            known.load(in);
        } catch (IOException e) {
            return false;
        }
        for (String key : MACHINE_KEYS) if (known.getProperty(machine + "." + key, "").isEmpty()) return false;
        System.out.println("[Data] " + machine + ": unit, setup types, teams and logout reasons as an earlier run found them (" + MACHINE_DATA
                + "; -Dhmi.findDataAgain=true finds them again)");
        for (String key : MACHINE_KEYS) HmiRunData.put(key, known.getProperty(machine + "." + key));
        return true;
    }

    private static void rememberMachineData(String machine) {
        Properties known = new Properties();
        if (Files.exists(MACHINE_DATA)) {
            try (Reader in = Files.newBufferedReader(MACHINE_DATA)) {
                known.load(in);
            } catch (IOException e) {
                System.out.println("[Data] could not read " + MACHINE_DATA + ": " + e.getMessage());
            }
        }
        for (String key : MACHINE_KEYS) known.setProperty(machine + "." + key, HmiRunData.get(key));
        try {
            Files.createDirectories(MACHINE_DATA.getParent());
            try (Writer out = Files.newBufferedWriter(MACHINE_DATA)) {
                known.store(out, "What the HMI production flow found out about each machine (unit, setup types, teams, logout reasons)");
            }
        } catch (IOException e) {
            System.out.println("[Data] could not remember the machine's data: " + e.getMessage());
        }
    }

    /** The job sheets the HMI lists for the machine, read once per run while a team is signed in. */
    private static List<String> hmiJobSheets;

    /** IDLE > Machine Setup > the first setup type > Continue: the job sheet cards; then Back, Cancel, back on IDLE. */
    private static List<String> readHmiJobSheets(HmiLoginPage login) {
        Assert.assertTrue(new HmiIdlePage().isOpen(10), "HMI: expected IDLE to read the job sheets." + " The HMI showed: " + login.visibleTexts());
        HmiProductSetupPage setup = new HmiProductSetupPage();
        login.tap("Machine Setup");
        Assert.assertTrue(setup.setupTypesOpen(10), "HMI: Machine Setup did not open the setup types." + " The HMI showed: " + login.visibleTexts());
        // just after a registration the HMI fills the list a moment after its title
        List<String> types = ElementUtils.waitFor("the HMI setup types", Duration.ofSeconds(15), Duration.ofMillis(500),
                () -> setup.setupTypes().isEmpty() ? null : setup.setupTypes());
        Assert.assertNotNull(types, "HMI: Machine Setup lists no setup type within 15 s." + " The HMI showed: " + login.visibleTexts());
        setup.pickSetupType(types.get(0));
        login.tap("Continue");
        Assert.assertTrue(setup.jobSheetsOpen(10), "HMI: Continue did not open the job sheets." + " The HMI showed: " + login.visibleTexts());
        List<String> sheets = setup.jobSheets();
        login.tap("Back");
        Assert.assertTrue(setup.setupTypesOpen(10), "HMI: Back did not return to the setup types." + " The HMI showed: " + login.visibleTexts());
        login.tap("Cancel");
        Assert.assertTrue(new HmiIdlePage().isOpen(10), "HMI: Cancel on the setup types did not return to IDLE." + " The HMI showed: " + login.visibleTexts());
        System.out.println("[Data] job sheets open on the HMI: " + sheets);
        return sheets;
    }

    /** A word (4+ letters) that only one reason contains, so a search for it must list exactly that reason. */
    private static String uniqueWord(List<String> reasons) {
        for (String reason : reasons) {
            for (String word : reason.split("\\s+")) {
                if (word.length() < 4) continue;
                long holders = reasons.stream().filter(r -> r.toLowerCase().contains(word.toLowerCase())).count();
                if (holders == 1) {
                    HmiRunData.put("logout search reason", reason);
                    return word;
                }
            }
        }
        throw new AssertionError("No logout reason has a word of 4+ letters that the others do not have: " + reasons);
    }

    private static final Path APP_USER = Paths.get("target", "hmi-app-user.properties");

    /**
     * The customer app's logged-in user. User, 2026-11-12: the app should stay on the machine's Information screen, so
     * the name is read from the profile drawer only once per login (the line before its e-mail address) and kept in
     * target/hmi-app-user.properties for the runs after it. Also used by the clean-up after a scenario that failed before
     * the run found it.
     */
    static void findApprover(String machine) {
        Properties known = new Properties();
        if (Files.exists(APP_USER)) {
            try (Reader in = Files.newBufferedReader(APP_USER)) {
                known.load(in);
            } catch (IOException e) {
                System.out.println("[Data] could not read " + APP_USER + ": " + e.getMessage());
            }
        }
        String remembered = known.getProperty(AppHooks.LOGIN_EMAIL, "");
        if (!remembered.isEmpty()) {
            HmiRunData.put("approver", remembered);
            return;
        }
        readApproverFromProfile(machine);
        known.setProperty(AppHooks.LOGIN_EMAIL, HmiRunData.get("approver"));
        try {
            Files.createDirectories(APP_USER.getParent());
            try (Writer out = Files.newBufferedWriter(APP_USER)) {
                known.store(out, "The name of the customer app user each login e-mail belongs to (read from the profile drawer)");
            }
        } catch (IOException e) {
            System.out.println("[Data] could not remember the app user's name: " + e.getMessage());
        }
    }

    /** The profile drawer: the line before the e-mail address. */
    private static void readApproverFromProfile(String machine) {
        InsightsNavigationPage navigation = new InsightsNavigationPage(AppHooks.getDriver());
        navigation.clickMachineViewBack();
        UserCreatePage profile = new UserCreatePage(AppHooks.getDriver());
        profile.clickOnProfileIcon();
        String name = null;
        List<String> seen = new ArrayList<>();
        for (ScreenSnapshot.Node n : ScreenSnapshot.read(AppHooks.getDriver())) {
            if (n.desc().isBlank()) continue;
            List<String> lines = Arrays.stream(n.desc().split("\n")).map(String::trim).toList();
            seen.add(String.join("/", lines));
            for (int i = 1; i < lines.size() && name == null; i++) {
                if (lines.get(i).matches("\\S+@\\S+\\.\\S+")) name = lines.get(i - 1);
            }
        }
        Assert.assertNotNull(name, "Customer app profile drawer: no \"<name>\\n<e-mail>\" to read the logged-in user from. It shows: " + seen);
        HmiRunData.put("approver", name);
        profile.tapScrimToDismissOverlay();
        new OperatorLoginSteps().theCustomerAppShowsTheInformationOf(machine);
    }

    /**
     * The run's own new job sheet, created in the customer app (user, 2026-11-17: every run works on new job sheets; the
     * journey completes them in the customer app at its end, so none is left open for a later run).
     */
    private static void createJobSheet() {
        HmiJobSheet sheet = newJobSheet();
        System.out.println("[Data] the run's job sheet " + sheet.number() + " created in the customer app");
        HmiRunData.put("job sheet", sheet.number());
        HmiRunData.put("product", sheet.product());
        if (!sheet.serial().isEmpty()) HmiRunData.put("serial", sheet.serial());
    }

    /** A new job sheet for the HMI flow, created in the customer app (the app is left on the machine view). */
    static HmiJobSheet newJobSheet() {
        String serial = "AUTO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmm"));
        return new ProductionPlanViewPage(AppHooks.getDriver()).createHmiJobSheet(new ProductionPlanCreatePage(AppHooks.getDriver()), serial);
    }
}

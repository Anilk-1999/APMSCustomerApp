package testRunner;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * The machine's downtime sessions (Insights/Machines/HmiDowntime: HmiSessionSequences.feature - the HMI's status changes read
 * back as sessions - and DowntimeSummary.feature - the screen, today and yesterday, no HMI; docs/feature-notes/HmiSessionSequences.md):
 * each scenario does its HMI actions first, then reads the machine's Downtime Summary in the customer app from the
 * bottom up - the new sessions in order, the allowed status order, no gap, overlap or Data Loss, the changeover and
 * approval icons, the session details, and every status card against the day's sessions of its status.
 *
 * Run it:  mvn test -Dtest=HmiDowntimeRunner -DdevicePin=<the emulator's PIN>
 * One scenario only:  add "-Dcucumber.filter.tags=@fullsequence" (each scenario has its own tag).
 * The Allure report of exactly this run is built at the end: reports/allure-report/index.html.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    // No 01_Login.feature: the customer app is reused as it is (keepAppState) and AppHooks logs in only when it is logged out.
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Machines/HmiDowntime"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines", "hooks"},
    tags = "@downtime and not @appdefect and not @notimplemented and not @manual",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/hmi-downtime.html",
        "json:target/cucumber-reports/hmi-downtime.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class HmiDowntimeRunner {

    /**
     * This run's Allure results. Two runs at once (emulator and phone) each pass their own
     * -Dallure.results.directory=target/allure-results-<name>, so one run's start does not empty the other's.
     */
    private static final Path RESULTS = Paths.get(System.getProperty("allure.results.directory", "target/allure-results"));

    /** Keeps both apps as they are (no restart between scenarios) and empties the Allure results, so the report is this run only. */
    @org.junit.BeforeClass
    public static void prepare() throws IOException {
        if (System.getProperty("keepAppState") == null) {
            System.setProperty("keepAppState", "true");
        }
        if (Files.isDirectory(RESULTS)) {
            try (Stream<Path> old = Files.walk(RESULTS)) {
                old.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
            }
        }
    }

    /** Builds reports/allure-report/index.html from this run's results with the Allure command line under tools/. */
    @org.junit.AfterClass
    public static void buildAllureReport() {
        buildAllureReport("HmiDowntime");
    }

    /** The same, its copy in reports/allure-history named after the run (allure-<name>-yyyyMMdd-HHmm.html). */
    static void buildAllureReport(String name) {
        Path cli = allureCli();
        if (cli == null) {
            System.out.println("[Report] no Allure command line under tools/ (run-tests.ps1 downloads it once): the results are in " + RESULTS.toAbsolutePath());
            return;
        }
        Path report = Paths.get(System.getProperty("allure.report.directory", "reports/allure-report"));
        try {
            // relative paths from the project folder: they hold no spaces, which a .bat run through cmd would split on
            boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
            java.util.List<String> command = new java.util.ArrayList<>(windows ? java.util.List.of("cmd", "/c", cli.toString()) : java.util.List.of(cli.toString()));
            command.addAll(java.util.List.of("generate", RESULTS.toString(), "--clean", "--single-file", "-o", report.toString()));
            ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true).directory(new File(System.getProperty("user.dir")));
            builder.environment().put("JAVA_HOME", System.getProperty("java.home"));
            Process p = builder.start();
            p.getInputStream().transferTo(System.out);
            if (!p.waitFor(180, TimeUnit.SECONDS) || p.exitValue() != 0 || !Files.exists(report.resolve("index.html"))) {
                System.out.println("[Report] allure generate did not finish; the results are in " + RESULTS.toAbsolutePath());
                return;
            }
            Path history = Paths.get("reports", "allure-history");
            Files.createDirectories(history);
            Path copy = history.resolve("allure-" + name + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".html");
            Files.copy(report.resolve("index.html"), copy, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[Report] Allure report: " + report.resolve("index.html").toAbsolutePath() + " (this run also in " + copy + ")");
        } catch (IOException e) {
            System.out.println("[Report] could not build the Allure report: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static Path allureCli() {
        Path tools = Paths.get("tools");
        if (!Files.isDirectory(tools)) return null;
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        try (Stream<Path> dirs = Files.list(tools)) {
            return dirs.filter(d -> d.getFileName().toString().startsWith("allure-"))
                    .map(d -> d.resolve("bin").resolve(windows ? "allure.bat" : "allure"))
                    .filter(Files::isRegularFile).max(Comparator.naturalOrder()).orElse(null);
        } catch (IOException e) {
            return null;
        }
    }
}

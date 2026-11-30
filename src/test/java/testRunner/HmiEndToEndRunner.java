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
 * The whole HMI journey in one run, from scratch, for a demo: the HMI app is reset to its first launch and an engineer
 * registers it to its machine (OTP from the customer app, then the six registration steps, PLC & MQTT connected); then
 * one full product setup with every Control Plan check on - team login, setup, setup verification approved with the
 * customer app's QR code, raw material, evidence, first piece approval (scrap, rejection, conversion value, QR code),
 * WAITING, Exit Production and logout - each step read back in the customer app.
 *
 * Run it:  mvn test -Dtest=HmiEndToEndRunner -DdevicePin=<the emulator's PIN>
 * (the HMI on USB, the emulator started with -camera-back virtualscene for the approval QR scans).
 * The Allure report of exactly this run is built at the end: reports/allure-report/index.html (and a copy in
 * reports/allure-history).
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    // No 01_Login.feature: the customer app is reused as it is (keepAppState) and AppHooks logs in only when it is
    // logged out. One scenario: registration from the first launch, then the full product setup.
    features = {
        "src/test/resources/features/CustomerLogin/Insights/Machines/HmiEndToEnd/RegisterToProductSetup.feature"
    },
    glue = {"StepDefinitions.common", "StepDefinitions.configurations.login", "StepDefinitions.insights.common", "StepDefinitions.insights.machines", "hooks"},
    tags = "@hmidemo and not @appdefect and not @notimplemented and not @manual",
    plugin = {
        "pretty",
        "html:target/cucumber-reports/hmi-end-to-end-demo.html",
        "json:target/cucumber-reports/hmi-end-to-end-demo.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true
)
public class HmiEndToEndRunner {

    private static final Path RESULTS = Paths.get("target", "allure-results");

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
        Path cli = allureCli();
        if (cli == null) {
            System.out.println("[Report] no Allure command line under tools/ (run-tests.ps1 downloads it once): the results are in " + RESULTS.toAbsolutePath());
            return;
        }
        Path report = Paths.get("reports", "allure-report");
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
            Path copy = history.resolve("allure-HmiEndToEnd-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".html");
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

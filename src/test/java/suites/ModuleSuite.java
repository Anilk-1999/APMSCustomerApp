package suites;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * One module of a suite file: suites/smoke.xml, suites/sanity.xml, suites/e2e.xml.
 *
 * Every {@code <test>} of a suite file names this class and gives it its own parameters - cucumber.features,
 * cucumber.glue (the module's step package) and cucumber.filter.tags (the suite's tag and the usual exclusions) -
 * which cucumber-testng reads from the XML. One class therefore runs every module, one module after another, and
 * the modules' step texts never meet in one runtime (they clash: see the module runners' glue).
 *
 * Run: {@code mvn test -Dsuite=sanity} (or smoke, e2e). The suite profile sets -DsuiteSession=true, so all modules
 * share one app session and one login (AppHooks).
 */
@CucumberOptions(monochrome = true, plugin = {"pretty"})
public class ModuleSuite extends AbstractTestNGCucumberTests {
}

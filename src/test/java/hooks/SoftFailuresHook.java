package hooks;

import java.util.List;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import reporting.SoftFailures;

/** Fails a scenario at its end with the app defects it went past (reporting.SoftFailures); runs before the clean-up hooks. */
public class SoftFailuresHook {

    @After(order = 30000)
    public void failForTheDefectsMet(Scenario scenario) {
        List<String> defects = SoftFailures.takeAll();
        if (defects.isEmpty()) return;
        StringBuilder text = new StringBuilder("The scenario went on past " + defects.size() + " app defect(s):");
        for (int i = 0; i < defects.size(); i++) text.append("\n  ").append(i + 1).append(". ").append(defects.get(i));
        scenario.log(text.toString());
        throw new AssertionError(text.toString());
    }
}

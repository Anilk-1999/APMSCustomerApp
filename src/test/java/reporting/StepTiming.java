package reporting;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.TestStepFinished;

/**
 * Step-level timing, so a slow run says WHICH step is slow instead of only which scenario. Only steps over
 * {@code -DslowStepSecs} (default 5 s) are printed, which keeps the log quiet on a healthy run and makes the handful
 * of expensive steps obvious.
 *
 * A plugin rather than @BeforeStep/@AfterStep hooks: Allure shows every step hook as a step of its own, so two
 * timing hooks put two extra lines around each real step and buried the feature file's steps in the report.
 */
public class StepTiming implements ConcurrentEventListener {

    private static final double SLOW_STEP_SECS = Double.parseDouble(System.getProperty("slowStepSecs", "5"));

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        // the action timeline (utilities.ActionTimeline) files every action under the step that made it
        publisher.registerHandlerFor(io.cucumber.plugin.event.TestStepStarted.class, event -> {
            if (event.getTestStep() instanceof PickleStepTestStep step) {
                utilities.ActionTimeline.stepStarted(step.getStep().getKeyword() + step.getStep().getText());
            } else {
                utilities.ActionTimeline.stepStarted("(hook) " + event.getTestStep().getCodeLocation());
            }
        });
        publisher.registerHandlerFor(TestStepFinished.class, event -> {
            utilities.ActionTimeline.stepFinished(event.getTestStep() instanceof PickleStepTestStep step
                    ? step.getStep().getKeyword() + step.getStep().getText() : "(hook) " + event.getTestStep().getCodeLocation());
            if (!(event.getTestStep() instanceof PickleStepTestStep)) {
                return;
            }
            double secs = event.getResult().getDuration().toMillis() / 1000.0;
            if (secs >= SLOW_STEP_SECS) {
                System.out.printf("[Timing]     step %.1fs%n", secs);
            }
        });
        publisher.registerHandlerFor(io.cucumber.plugin.event.TestRunFinished.class, event -> utilities.ActionTimeline.report());
    }
}

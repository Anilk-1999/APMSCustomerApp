package reporting;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import io.cucumber.plugin.event.EmbedEvent;
import io.cucumber.plugin.event.EventHandler;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCase;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestCaseStarted;
import io.cucumber.plugin.event.TestRunStarted;
import io.cucumber.plugin.event.TestStepFinished;
import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm;
import io.qameta.allure.model.Attachment;
import io.qameta.allure.model.Label;

/**
 * The Allure plugin (switched on for every runner in cucumber.properties), plus what the report is read for:
 * <ul>
 *   <li>a failed step carries the screenshot and the element tree of the screen it failed on, under that step, and
 *       with -RecordScreen the failed test carries its video;</li>
 *   <li>scenarios are grouped by module (Suites and Behaviors tabs), and @p1/@p2/@p3 become Allure's severity;</li>
 *   <li>the Categories tab and the Environment panel are filled (AllureEnvironment).</li>
 * </ul>
 * Allure closes a step in the same event that tells it the step finished, so the evidence has to be attached in that
 * event, just before Allure's own handler runs. Wrapping that handler guarantees the order; a separate plugin would
 * depend on the order the plugins happen to be registered in, and an @After hook is too late (the picture lands in
 * "Tear down", and cleanup may already have left the screen). Labels are added right after Allure has started the
 * test case, for the same reason.
 */
public class AllureReport extends AllureCucumber7Jvm {

    private static final Map<String, String> SEVERITY = Map.of("@p1", "critical", "@p2", "normal", "@p3", "minor");

    /** The running test's id in Allure, for evidence that arrives after its steps are closed. */
    private static final ThreadLocal<String> TEST_CASE = new ThreadLocal<>();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        super.setEventPublisher(new WrappedForAllure(publisher));
        publisher.registerHandlerFor(TestRunStarted.class, event -> AllureEnvironment.write());
    }

    /** TestNG's assertEquals message: "<check> expected [<expected>] but found [<actual>]". */
    private static final java.util.regex.Pattern EXPECTED_FOUND = java.util.regex.Pattern.compile("(?s)(.*?)\\s*expected \\[(.*)\\] but found \\[(.*)\\]\\s*");

    /**
     * The failure in the dev team's words, first under the failed step (user, 2026-11-12: "tell them the expected result
     * and the actual result under the failed step with a screenshot"): the step, the check, Expected and Actual - from
     * an assertEquals - or else the failure message, which says what was expected and what the screen showed.
     */
    private static void attachExpectedAndActual(PickleStepTestStep step, Throwable error) {
        String message = error == null ? "" : String.valueOf(error.getMessage()).trim();
        StringBuilder text = new StringBuilder("Step: ").append(step.getStep().getKeyword()).append(step.getStep().getText()).append("\n\n");
        java.util.regex.Matcher m = EXPECTED_FOUND.matcher(message);
        if (m.matches()) {
            text.append("Check: ").append(m.group(1).isEmpty() ? "(see the step)" : m.group(1)).append("\n")
                    .append("Expected: ").append(m.group(2)).append("\n")
                    .append("Actual:   ").append(m.group(3)).append("\n");
        } else {
            text.append("What was expected and what happened:\n").append(message.isEmpty() ? (error == null ? "(no message)" : error.getClass().getSimpleName()) : message).append("\n");
        }
        text.append("\nThe HMI screen and the customer app screen at this moment are attached below, each with its element list.");
        Allure.getLifecycle().addAttachment("Expected and actual result (for the dev team)", "text/plain", "txt", text.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void attachEvidenceIfStepFailed(TestStepFinished event) {
        if (!(event.getTestStep() instanceof PickleStepTestStep) || event.getResult().getStatus() != Status.FAILED) {
            return;
        }
        attachExpectedAndActual((PickleStepTestStep) event.getTestStep(), event.getResult().getError());
        byte[] hmiPng = FailureEvidence.hmiScreenshot();
        String hmiLayout = hmiPng == null ? null : FailureEvidence.hmiLayout();
        if (hmiPng != null) {
            Allure.getLifecycle().addAttachment(FailureEvidence.HMI_SCREENSHOT, "image/png", "png", hmiPng);
        }
        if (hmiLayout != null) {
            Allure.getLifecycle().addAttachment(FailureEvidence.HMI_LAYOUT, "text/plain", "txt", hmiLayout.getBytes(StandardCharsets.UTF_8));
        }
        FailureEvidence.rememberHmiAtStep(hmiPng, hmiLayout);
        byte[] png = FailureEvidence.screenshot();
        if (png == null) {
            return;  // no session: asking for the layout as well would only wait out a second timeout
        }
        Allure.getLifecycle().addAttachment(FailureEvidence.SCREENSHOT, "image/png", "png", png);
        String layout = FailureEvidence.layout();
        if (layout != null) {
            Allure.getLifecycle().addAttachment(FailureEvidence.LAYOUT, "text/xml", "xml", layout.getBytes(StandardCharsets.UTF_8));
        }
        FailureEvidence.rememberAtStep(png, layout);
    }

    /**
     * A step that went past an app defect (SoftFailures) passed for Cucumber, so the journey goes on; in the report it is
     * red with the defect as its message (user, 2026-11-12). The scenario itself fails at its end (SoftFailuresHook).
     */
    private static void markLastStepFailed(java.util.List<String> defects) {
        String testCase = TEST_CASE.get();
        if (testCase == null) return;
        try {
            Allure.getLifecycle().updateTestCase(testCase, result -> {
                java.util.List<io.qameta.allure.model.StepResult> steps = result.getSteps();
                if (steps == null || steps.isEmpty()) return;
                steps.get(steps.size() - 1).setStatus(io.qameta.allure.model.Status.FAILED)
                        .setStatusDetails(new io.qameta.allure.model.StatusDetails().setMessage("App defect: " + String.join("\nApp defect: ", defects)));
            });
        } catch (RuntimeException e) {
            System.out.println("[Report] could not mark the step red: " + e.getMessage());
        }
    }

    /**
     * A failed scenario's video (ScreenRecordingHook) belongs to the whole test, not a step. By the time it exists the
     * steps and the Tear down are closed, so it is written straight to the results folder and added to the test by its
     * id: prepareAttachment would attach it to whatever happens to be open.
     */
    private static void attachRecording() {
        Path video = FailureEvidence.takeRecording();
        String uuid = TEST_CASE.get();
        if (video == null || uuid == null) {
            return;
        }
        AllureLifecycle lifecycle = Allure.getLifecycle();
        String source = UUID.randomUUID() + "-attachment.mp4";
        try (InputStream in = Files.newInputStream(video)) {
            lifecycle.writeAttachment(source, in);
            lifecycle.updateTestCase(uuid, result -> result.getAttachments().add(
                    new Attachment().setName(FailureEvidence.RECORDING).setType("video/mp4").setSource(source)));
        } catch (IOException e) {
            System.out.println("[Allure] screen recording not attached: " + e.getMessage());
        }
    }

    private static void addLabels(TestCase testCase) {
        String module = moduleOf(testCase.getUri().toString());
        String severity = testCase.getTags().stream().map(SEVERITY::get).filter(s -> s != null).findFirst().orElse(null);
        Allure.getLifecycle().updateTestCase(result -> {
            List<Label> labels = result.getLabels();
            labels.add(new Label().setName("parentSuite").setValue(module));
            labels.add(new Label().setName("epic").setValue(module));
            if (severity != null && labels.stream().noneMatch(l -> "severity".equals(l.getName()))) {
                labels.add(new Label().setName("severity").setValue(severity));
            }
        });
    }

    /** ".../Configurations/Holidays/HolidayList.feature" is Holidays; the login feature sits in CustomerLogin itself. */
    static String moduleOf(String featureUri) {
        String[] parts = featureUri.replace('\\', '/').split("/");
        if (parts.length < 2) {
            return "Other";
        }
        String folder = parts[parts.length - 2];
        return "CustomerLogin".equals(folder) ? "Login" : folder;
    }

    /** Hands Allure's handlers to Cucumber, with the step-finished and case-started ones doing their extra part. */
    private static final class WrappedForAllure implements EventPublisher {

        private final EventPublisher publisher;
        private final Map<EventHandler<?>, EventHandler<?>> wrapped = new IdentityHashMap<>();

        WrappedForAllure(EventPublisher publisher) {
            this.publisher = publisher;
        }

        @Override
        public <T> void registerHandlerFor(Class<T> eventType, EventHandler<T> handler) {
            EventHandler<T> actual = wrap(eventType, handler);
            wrapped.put(handler, actual);
            publisher.registerHandlerFor(eventType, actual);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> void removeHandlerFor(Class<T> eventType, EventHandler<T> handler) {
            EventHandler<T> actual = (EventHandler<T>) wrapped.remove(handler);
            publisher.removeHandlerFor(eventType, actual == null ? handler : actual);
        }

        private static <T> EventHandler<T> wrap(Class<T> eventType, EventHandler<T> allure) {
            if (eventType == TestStepFinished.class) {
                return event -> {
                    attachEvidenceIfStepFailed((TestStepFinished) event);
                    java.util.List<String> defects = ((TestStepFinished) event).getTestStep() instanceof PickleStepTestStep
                            ? SoftFailures.takeForStep() : java.util.List.of();
                    allure.receive(event);
                    if (!defects.isEmpty()) markLastStepFailed(defects);
                };
            }
            if (eventType == TestCaseStarted.class) {
                return event -> {
                    // evidence left over from a scenario whose @After never collected it must not reach the next one
                    FailureEvidence.forget();
                    allure.receive(event);
                    TEST_CASE.set(Allure.getLifecycle().getCurrentTestCase().orElse(null));
                    addLabels(((TestCaseStarted) event).getTestCase());
                };
            }
            if (eventType == TestCaseFinished.class) {
                return event -> {
                    attachRecording();
                    allure.receive(event);
                    TEST_CASE.remove();
                };
            }
            if (eventType == EmbedEvent.class) {
                // ScreenshotHook and ScreenRecordingHook embed the same evidence again for the Cucumber JSON report
                return event -> {
                    if (!FailureEvidence.NAMES.contains(((EmbedEvent) event).getName())) {
                        allure.receive(event);
                    }
                };
            }
            return allure;
        }
    }
}

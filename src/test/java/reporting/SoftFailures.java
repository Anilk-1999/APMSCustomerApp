package reporting;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;

/**
 * An app defect found on the way that must not stop an end-to-end scenario (user, 2026-11-12): it shows as a red step
 * in the Allure report, with the HMI and customer app screens at that moment, the scenario goes on, and at its end
 * SoftFailuresHook fails it with every defect it met. Only for known app defects the flow can get past; a screen that
 * does not open, or a value that is wrong in what the scenario checks, still fails at once.
 */
public final class SoftFailures {

    private static final ThreadLocal<List<String>> FOUND = ThreadLocal.withInitial(ArrayList::new);
    /** The defects of the step running now: AllureReport turns that step red when it finishes. */
    private static final ThreadLocal<List<String>> IN_STEP = ThreadLocal.withInitial(ArrayList::new);

    private SoftFailures() {
    }

    /** The defects recorded during the step that just finished, handed out once. */
    static List<String> takeForStep() {
        List<String> step = new ArrayList<>(IN_STEP.get());
        IN_STEP.get().clear();
        return step;
    }

    public static void record(String defect) {
        if (FOUND.get().contains(defect)) {
            // the same defect met again in this scenario (run 2026-11-18: the Verify data walk and the rows check both
            // meet the Approvers defect) is listed once
            System.out.println("[Defect] met again, already listed: " + defect);
            return;
        }
        FOUND.get().add(defect);
        IN_STEP.get().add(defect);
        System.out.println("[Defect] " + defect + " - the scenario goes on and fails at its end");
        try {
            String uuid = UUID.randomUUID().toString();
            Allure.getLifecycle().startStep(uuid, new StepResult().setName("App defect: " + defect).setStatus(Status.FAILED));
            byte[] hmi = FailureEvidence.hmiScreenshot();
            if (hmi != null) Allure.addAttachment("HMI screen at the defect", "image/png", new ByteArrayInputStream(hmi), "png");
            byte[] app = FailureEvidence.screenshot();
            if (app != null) Allure.addAttachment("Customer app screen at the defect", "image/png", new ByteArrayInputStream(app), "png");
            Allure.getLifecycle().stopStep(uuid);
        } catch (RuntimeException e) {
            System.out.println("[Defect] could not add it to the report: " + e.getMessage());
        }
    }

    /** The defects this scenario met, handed out once (the hook clears them for the next scenario). */
    public static List<String> takeAll() {
        List<String> all = new ArrayList<>(FOUND.get());
        FOUND.get().clear();
        return all;
    }
}

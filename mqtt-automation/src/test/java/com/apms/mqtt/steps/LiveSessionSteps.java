package com.apms.mqtt.steps;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.context.ScenarioContext;
import com.apms.mqtt.payload.MachineStatus;
import com.apms.mqtt.verify.LiveSessionVerifier;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import org.junit.Assert;

public class LiveSessionSteps {

    private static final String APPROVAL_FIELD = "is_approval";

    private final ScenarioContext context;

    public LiveSessionSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the live session status should be {string}")
    public void liveSessionStatusShouldBe(String status) {
        MachineStatus expected = MachineStatus.fromLabel(status);
        LiveSessionVerifier.Result result = context.liveSessionVerifier().awaitStatus(expected, Environment.machineId(),
                context.bearerToken(), Environment.verifyTimeout(), Environment.verifyPollInterval());
        Assert.assertTrue("Expected the live session to show '" + status + "' within " + Environment.verifyTimeout().toSeconds()
                + " s, but " + result.describeMiss(), result.found());
        context.verifiedLiveSession(result.matched());
    }

    @Then("the live session approval flag should be {string}")
    public void liveSessionApprovalFlagShouldBe(String expected) {
        JsonNode session = context.verifiedLiveSession();
        Assert.assertTrue("The live session has no '" + APPROVAL_FIELD + "' field: " + session, session.has(APPROVAL_FIELD));
        boolean expectedFlag = Boolean.parseBoolean(expected);
        boolean actualFlag = session.get(APPROVAL_FIELD).asBoolean();
        Assert.assertEquals("Approval flag of the live session " + session, expectedFlag, actualFlag);
    }
}

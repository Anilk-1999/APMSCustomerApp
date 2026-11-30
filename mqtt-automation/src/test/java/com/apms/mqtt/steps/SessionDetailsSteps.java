package com.apms.mqtt.steps;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.context.ScenarioContext;
import com.apms.mqtt.http.Json;
import com.apms.mqtt.payload.MachineStatus;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Then;
import org.junit.Assert;

public class SessionDetailsSteps {

    private static final int LIVE_SESSION = 0;

    private final ScenarioContext context;

    public SessionDetailsSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the session-details for {string} field {string} should be {string}")
    public void fieldShouldBe(String status, String field, String expected) {
        JsonNode details = liveSessionDetails(status);
        String actual = Json.textOrNull(details, field);
        Assert.assertEquals("Field '" + field + "' of the live session details " + details, expected, actual);
    }

    @Then("the session-details for {string} field {string} should be null")
    public void fieldShouldBeNull(String status, String field) {
        JsonNode details = liveSessionDetails(status);
        Assert.assertNull("Field '" + field + "' should be null in the live session details " + details, Json.textOrNull(details, field));
    }

    private JsonNode liveSessionDetails(String status) {
        return context.sessionApi().sessionDetails(Environment.machineId(), LIVE_SESSION, MachineStatus.fromLabel(status).code,
                context.bearerToken());
    }
}

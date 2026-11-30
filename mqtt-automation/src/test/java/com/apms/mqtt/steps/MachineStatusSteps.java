package com.apms.mqtt.steps;

import com.apms.mqtt.context.ScenarioContext;
import com.apms.mqtt.payload.MachineStatus;
import io.cucumber.java.en.When;

/** Publishes a status's own payload, by the status's name: "the client publishes the "waiting" status payload". */
public class MachineStatusSteps {

    private final ScenarioContext context;

    public MachineStatusSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client publishes the {string} status payload")
    public void publishStatus(String status) {
        context.published(context.publisher().publish(MachineStatus.fromLabel(status).template()));
    }

    @When("the client publishes the {string} status payload with approval")
    public void publishStatusWithApproval(String status) {
        context.published(context.publisher().publish(MachineStatus.fromLabel(status).templateWithApproval()));
    }

    @When("the client publishes the {string} status payload without approval")
    public void publishStatusWithoutApproval(String status) {
        context.published(context.publisher().publish(MachineStatus.fromLabel(status).templateWithoutApproval()));
    }
}

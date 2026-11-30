package com.apms.mqtt.steps;

import com.apms.mqtt.api.NotificationApi.Notification;
import com.apms.mqtt.context.ScenarioContext;
import io.cucumber.java.en.Then;

import java.time.Duration;
import java.util.List;

/** Not a test: lists what the backend sends for a payload, to learn the notification an event produces. */
public class DiscoverySteps {

    private final ScenarioContext context;

    public DiscoverySteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the notifications that arrive within {int} seconds are listed")
    public void listArrivingNotifications(int seconds) {
        List<Notification> arrived = context.notificationVerifier().collect(context.notedNotificationId(), context.bearerToken(),
                Duration.ofSeconds(seconds));
        System.out.println("[DISCOVERY] published at " + context.publishedAt() + ", " + arrived.size() + " notification(s):");
        arrived.forEach(n -> System.out.println("[DISCOVERY]   " + n));
    }
}

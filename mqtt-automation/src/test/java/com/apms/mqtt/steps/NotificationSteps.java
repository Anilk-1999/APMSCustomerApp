package com.apms.mqtt.steps;

import com.apms.mqtt.api.NotificationApi.Notification;
import com.apms.mqtt.context.ScenarioContext;
import com.apms.mqtt.verify.ExpectedMessage;
import com.apms.mqtt.verify.NotificationVerifier;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

/**
 * The notification flow, each feature line one call and, for a check, one assertion:
 * <ol>
 *   <li>publish a payload: payloads/{status}/{event}.json,</li>
 *   <li>wait until no notification arrives for a while (after a state change),</li>
 *   <li>note the newest notification: the new ones are those after it,</li>
 *   <li>the event's notification for the machine is in the notifications API,</li>
 *   <li>no second one follows it,</li>
 *   <li>its message, and if asked its exact event name.</li>
 * </ol>
 * Whether the machine took the payload is checked by "the live session status should be" (LiveSessionSteps).
 */
public class NotificationSteps {

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ScenarioContext context;

    public NotificationSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client publishes the {string} payload")
    public void publishPayload(String payload) {
        context.published(context.publisher().publish(payload));
    }

    @When("the client waits until no new notification arrives for {int} seconds")
    public void waitUntilNoNewNotificationArrives(int seconds) {
        context.notificationVerifier().awaitQuiet(context.bearerToken(), Duration.ofSeconds(seconds), Duration.ofSeconds(120));
    }

    @When("the client notes the newest notification")
    public void notesTheNewestNotification() {
        context.notedNotificationId(context.notificationApi().newestId(context.bearerToken()));
    }

    @Then("a new {string} notification for {string} should arrive within {int} seconds")
    public void newNotificationShouldArrive(String eventName, String machine, int seconds) {
        NotificationVerifier.Result result = context.notificationVerifier().awaitFirst(eventName, machine,
                context.notedNotificationId(), context.bearerToken(), Duration.ofSeconds(seconds));

        Assert.assertFalse("No \"" + eventName + "\" notification for " + machine + " is in the notifications API " + seconds
                + " s after the publish at " + context.publishedAt().format(CLOCK) + ".\n"
                + "Notifications after the one noted before the publish:\n" + result.arrivals(), result.matched().isEmpty());
        context.receivedNotification(result.first());
    }

    @Then("no second {string} notification for {string} should arrive within {int} seconds")
    public void noSecondNotificationShouldArrive(String eventName, String machine, int seconds) {
        NotificationVerifier.Result result = context.notificationVerifier().awaitNoSecond(eventName, machine,
                context.notedNotificationId(), context.bearerToken(), Duration.ofSeconds(seconds));

        Assert.assertEquals(result.matched().size() + " \"" + eventName + "\" notifications for " + machine
                + " arrived for one publish; exactly one is expected.\n"
                + "Notifications after the one noted before the publish:\n" + result.arrivals(), 1, result.matched().size());
    }

    @Then("the notification message should read {string}")
    public void theNotificationMessageShouldRead(String text) {
        Notification notification = context.receivedNotification();
        ExpectedMessage expected = ExpectedMessage.of(text, context.publishedAt(), context.previousPublishAt());

        Assert.assertTrue("The \"" + notification.eventName().trim() + "\" message (#" + notification.msgLogId() + ") is not the expected one."
                        + "\n  Expected: " + expected.readable()
                        + "\n  Actual:   " + notification.message(),
                expected.matches(notification.message()));
    }

    @Then("the notification event name should be exactly {string}")
    public void theNotificationEventNameShouldBeExactly(String eventName) {
        Notification notification = context.receivedNotification();

        Assert.assertEquals("The event name of notification #" + notification.msgLogId(), eventName, notification.eventName());
    }
}

package com.apms.mqtt.context;

import com.apms.mqtt.api.AuthApi;
import com.apms.mqtt.api.DeviceApi;
import com.apms.mqtt.api.NotificationApi;
import com.apms.mqtt.api.NotificationApi.Notification;
import com.apms.mqtt.api.SessionApi;
import com.apms.mqtt.config.Environment;
import com.apms.mqtt.http.HttpApiClient;
import com.apms.mqtt.mqtt.DevicePublisher;
import com.apms.mqtt.mqtt.MqttConnection;
import com.apms.mqtt.mqtt.MqttCredentials;
import com.apms.mqtt.verify.LiveSessionVerifier;
import com.apms.mqtt.verify.NotificationVerifier;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;

/** One per scenario, shared by the hooks and every step class through PicoContainer. */
public class ScenarioContext {

    private final HttpApiClient http = new HttpApiClient();
    private final AuthApi authApi = new AuthApi(http);
    private final DeviceApi deviceApi = new DeviceApi(http);
    private final SessionApi sessionApi = new SessionApi(http);
    private final LiveSessionVerifier liveSessionVerifier = new LiveSessionVerifier(sessionApi);
    private final NotificationApi notificationApi = new NotificationApi(http);
    private final NotificationVerifier notificationVerifier = new NotificationVerifier(notificationApi, Environment.verifyPollInterval());

    private String bearerToken;
    private MqttConnection mqtt;
    private DevicePublisher publisher;
    private JsonNode verifiedLiveSession;
    private Long notedNotificationId;
    private DevicePublisher.Published lastPublish;
    private DevicePublisher.Published previousPublish;
    private Notification receivedNotification;

    public AuthApi authApi()                         { return authApi; }
    public DeviceApi deviceApi()                     { return deviceApi; }
    public SessionApi sessionApi()                   { return sessionApi; }
    public LiveSessionVerifier liveSessionVerifier() { return liveSessionVerifier; }
    public NotificationApi notificationApi()         { return notificationApi; }
    public NotificationVerifier notificationVerifier() { return notificationVerifier; }

    public String bearerToken() {
        return require(bearerToken, "No dashboard login was made for this scenario");
    }

    public void bearerToken(String token) {
        this.bearerToken = token;
    }

    public MqttConnection mqtt() {
        return require(mqtt, "No MQTT connection is open for this scenario");
    }

    public DevicePublisher publisher() {
        return require(publisher, "No MQTT connection is open for this scenario");
    }

    /** The connection the device's payloads go out on, to the topic the reissued token allows. */
    public void connected(MqttCredentials credentials, MqttConnection connection) {
        this.mqtt = connection;
        this.publisher = new DevicePublisher(connection, credentials.publishTo(), Environment.mqttQos(), Environment.licenseToken());
    }

    public boolean isConnected() {
        return mqtt != null;
    }

    public JsonNode verifiedLiveSession() {
        return require(verifiedLiveSession, "No live session was verified yet: a 'live session status should be' step must come first");
    }

    public void verifiedLiveSession(JsonNode session) {
        this.verifiedLiveSession = session;
    }

    public long notedNotificationId() {
        return require(notedNotificationId, "The newest notification was not noted before publishing");
    }

    public void notedNotificationId(long id) {
        this.notedNotificationId = id;
    }

    /** Keeps the publish before it too: a message's {previous publish time} is checked against that one. */
    public void published(DevicePublisher.Published publish) {
        this.previousPublish = lastPublish;
        this.lastPublish = publish;
    }

    public LocalDateTime publishedAt() {
        return require(lastPublish, "Nothing was published in this scenario").at();
    }

    /** The publish before the last one, or null when there was none. */
    public LocalDateTime previousPublishAt() {
        return previousPublish == null ? null : previousPublish.at();
    }

    public Notification receivedNotification() {
        return require(receivedNotification, "No notification was received yet: a 'notification ... should arrive' step must come first");
    }

    public void receivedNotification(Notification notification) {
        this.receivedNotification = notification;
    }

    private static <T> T require(T value, String message) {
        if (value == null) throw new IllegalStateException(message);
        return value;
    }
}

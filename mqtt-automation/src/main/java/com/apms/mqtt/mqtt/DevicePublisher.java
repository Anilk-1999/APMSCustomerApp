package com.apms.mqtt.mqtt;

import com.apms.mqtt.payload.MachinePayload;

import java.time.LocalDateTime;

/**
 * Publishes payloads as the machine's device does: payloads/{status}/{event}.json with a fresh capture id where it says
 * NEW_UID, the license token and the current terminal time, to the topic the device publishes to.
 */
public class DevicePublisher {

    /** What was published and when: the time a message's {time} is checked against. */
    public record Published(String payload, LocalDateTime at) {
    }

    private final MqttConnection connection;
    private final String topic;
    private final int qos;
    private final String licenseToken;

    public DevicePublisher(MqttConnection connection, String topic, int qos, String licenseToken) {
        this.connection = connection;
        this.topic = topic;
        this.qos = qos;
        this.licenseToken = licenseToken;
    }

    public Published publish(String payload) {
        String json = MachinePayload.fromTemplate(payload).withLicenseToken(licenseToken).withCapturedTimesMovedToNow()
                .withTerminalTimeNow().toJson();
        LocalDateTime at = LocalDateTime.now();
        connection.publish(topic, json, qos);
        return new Published(payload, at);
    }
}

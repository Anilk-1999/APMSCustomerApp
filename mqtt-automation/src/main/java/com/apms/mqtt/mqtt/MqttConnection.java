package com.apms.mqtt.mqtt;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

/** A TLS connection to the APMS broker, opened with reissued credentials. It makes no HTTP calls. */
public final class MqttConnection implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(MqttConnection.class);

    private final MqttClient client;
    private final String brokerUrl;

    private MqttConnection(MqttClient client, String brokerUrl) {
        this.client = client;
        this.brokerUrl = brokerUrl;
    }

    public static MqttConnection open(MqttCredentials credentials, byte[] caCertPem) {
        String brokerUrl = "ssl://" + credentials.host() + ":" + credentials.port();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setUserName(credentials.username());
        options.setPassword(credentials.password().toCharArray());
        options.setCleanSession(true);
        options.setAutomaticReconnect(false);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(credentials.keepAliveSecs());
        options.setSocketFactory(TlsSocketFactories.trusting(caCertPem));
        try {
            MqttClient client = new MqttClient(brokerUrl, MqttClient.generateClientId(), new MemoryPersistence());
            client.connect(options);
            LOG.info("Connected to {}", brokerUrl);
            return new MqttConnection(client, brokerUrl);
        } catch (MqttException e) {
            throw new IllegalStateException("MQTT connect to " + brokerUrl + " failed: " + e.getMessage(), e);
        }
    }

    public void publish(String topic, String json, int qos) {
        MqttMessage message = new MqttMessage(json.getBytes(StandardCharsets.UTF_8));
        message.setQos(qos);
        try {
            client.publish(topic, message);
            LOG.info("Published {} bytes to {} (qos {})", json.length(), topic, qos);
        } catch (MqttException e) {
            throw new IllegalStateException("MQTT publish to '" + topic + "' on " + brokerUrl + " failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void close() {
        try {
            if (client.isConnected()) client.disconnect();
            client.close();
        } catch (MqttException e) {
            LOG.warn("Closing the MQTT connection to {} failed: {}", brokerUrl, e.getMessage());
        }
    }
}

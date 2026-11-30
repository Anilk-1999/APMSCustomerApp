package com.apms.mqtt.mqtt;

/** What a token reissue hands out: the 5-minute MQTT login, the broker, the CA cert to trust and the two topics. */
public record MqttCredentials(String username, String password, String host, int port, String caCertUrl,
                              String publishTo, String subscribeTo, int keepAliveSecs) {
}

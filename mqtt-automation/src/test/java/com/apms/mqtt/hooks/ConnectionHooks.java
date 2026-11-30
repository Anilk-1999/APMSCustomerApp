package com.apms.mqtt.hooks;

import com.apms.mqtt.config.Environment;
import com.apms.mqtt.context.ScenarioContext;
import com.apms.mqtt.mqtt.MqttConnection;
import com.apms.mqtt.mqtt.MqttCredentials;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class ConnectionHooks {

    private final ScenarioContext context;

    public ConnectionHooks(ScenarioContext context) {
        this.context = context;
    }

    @Before
    public void loginAndConnect() {
        context.bearerToken(context.authApi().login(Environment.loginEmail(), Environment.loginPassword()));
        MqttCredentials credentials = context.deviceApi().reissueMqttToken(Environment.deviceUuid());
        byte[] caCert = context.deviceApi().downloadCaCert(credentials.caCertUrl());
        context.connected(credentials, MqttConnection.open(credentials, caCert));
    }

    @After
    public void disconnect() {
        if (context.isConnected()) context.mqtt().close();
    }
}

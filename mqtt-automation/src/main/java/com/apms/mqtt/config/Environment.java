package com.apms.mqtt.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Settings for one environment: config/{env}.properties (committed, no secrets) plus the git-ignored secrets:
 * config/secrets-{env}.properties when it exists, else config/secrets.properties. The files are never mixed, so one
 * environment's password or license token is never sent to another. A -Dkey=value system property or a KEY_NAME
 * environment variable overrides any file.
 */
public final class Environment {

    /** Stage since 2026-11-03: the new server with the Linux HMI; the payload templates are in its format. */
    private static final String ENV = System.getProperty("env", "stage");
    private static final Properties PROPS = load();

    private Environment() {
    }

    public static String name()               { return ENV; }

    public static String deviceUuid()         { return required("device.uuid"); }
    public static String machineId()          { return required("machine.id"); }
    public static String machineName()        { return required("machine.name"); }
    public static String licenseToken()       { return required("license.token"); }

    public static String loginEmail()         { return required("login.email"); }
    public static String loginPassword()      { return required("login.password"); }
    public static String processorUsername()  { return required("processor.username"); }
    public static String processorPassword()  { return required("processor.password"); }

    public static String loginUrl()           { return required("api.login.url"); }
    public static String tokenReissueUrl()    { return required("api.token.reissue.url"); }
    public static String sessionsListUrl()    { return required("api.sessions.list.url"); }
    public static String sessionDetailsUrl()  { return required("api.session.details.url"); }
    public static String notificationsUrl()   { return required("api.notifications.url"); }

    public static int mqttQos()               { return Integer.parseInt(required("mqtt.qos")); }
    public static Duration verifyTimeout()    { return Duration.ofSeconds(Long.parseLong(required("verify.timeout.seconds"))); }
    public static Duration verifyPollInterval() { return Duration.ofMillis(Long.parseLong(required("verify.poll.millis"))); }

    private static String required(String key) {
        String envName = key.toUpperCase().replace('.', '_');
        String value = System.getProperty(key, System.getenv(envName));
        if (value == null) value = PROPS.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting '" + key + "' for environment '" + ENV + "'. Put it in "
                    + "src/test/resources/config/" + ENV + ".properties or secrets-" + ENV + ".properties "
                    + "(see secrets.example.properties), pass -D" + key
                    + "=..., or set the environment variable " + envName + ".");
        }
        return value.trim();
    }

    private static Properties load() {
        Properties props = new Properties();
        if (!loadInto(props, "config/" + ENV + ".properties")) {
            throw new IllegalStateException("No config/" + ENV + ".properties on the classpath");
        }
        if (!loadInto(props, "config/secrets-" + ENV + ".properties")) {
            loadInto(props, "config/secrets.properties");
        }
        return props;
    }

    private static boolean loadInto(Properties props, String resource) {
        try (InputStream in = Environment.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) return false;
            props.load(in);
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + resource, e);
        }
    }
}

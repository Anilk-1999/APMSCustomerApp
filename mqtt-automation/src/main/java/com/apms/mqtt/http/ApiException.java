package com.apms.mqtt.http;

public class ApiException extends RuntimeException {

    private final int status;
    private final String body;

    public ApiException(String method, String url, int status, String body) {
        super(method + " " + url + " returned " + status + ": " + body);
        this.status = status;
        this.body = body;
    }

    public ApiException(String method, String url, Throwable cause) {
        super(method + " " + url + " failed: " + cause.getMessage(), cause);
        this.status = -1;
        this.body = "";
    }

    public int status() { return status; }

    public String body() { return body; }
}

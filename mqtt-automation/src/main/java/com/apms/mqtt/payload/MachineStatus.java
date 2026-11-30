package com.apms.mqtt.payload;

import java.util.Arrays;

/**
 * The machine statuses: the label the features use, the mc_status code a payload carries, and the code(s) the live
 * session shows for it. Each status has its folder of payloads, payloads/{name}/, and its own payload in it,
 * payloads/{name}/{name}.json (e.g. product_setup/product_setup).
 */
public enum MachineStatus {
    STOPPED("stopped", 0),
    RUNNING("running", 1),
    WAITING("waiting", 2),
    LOGOFF("logoff", 3),
    MAINTENANCE("maintenance", 4),
    IDLE("idle", 5),
    PRODUCT_SETUP("product setup", 6),
    BYPASS("bypass", 7);

    public final String label;
    public final int code;
    private final int[] liveCodes;

    MachineStatus(String label, int code, int... liveCodes) {
        this.label = label;
        this.code = code;
        this.liveCodes = liveCodes.length == 0 ? new int[] {code} : liveCodes;
    }

    public boolean matchesLive(int liveStatusCode) {
        return Arrays.stream(liveCodes).anyMatch(code -> code == liveStatusCode);
    }

    /** The status's folder of payloads, e.g. "product_setup". */
    public String folder() {
        return name().toLowerCase();
    }

    /** The status's own payload, e.g. "product_setup/product_setup". */
    public String template() {
        return folder() + "/" + folder();
    }

    /** Product setup with its setup approval, or waiting with the first piece approval. */
    public String templateWithApproval() {
        return switch (this) {
            case PRODUCT_SETUP -> "product_setup/setup_with_approval";
            case WAITING -> "waiting/waiting_with_first_approval";
            default -> throw new IllegalArgumentException("No payload with approval for the status '" + label + "'");
        };
    }

    public String templateWithoutApproval() {
        if (this != PRODUCT_SETUP) {
            throw new IllegalArgumentException("No payload without approval for the status '" + label + "'");
        }
        return "product_setup/setup_without_approval";
    }

    public static MachineStatus fromLabel(String label) {
        return Arrays.stream(values())
                .filter(status -> status.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown machine status '" + label + "'. Known: "
                        + Arrays.stream(values()).map(s -> s.label).toList()));
    }
}

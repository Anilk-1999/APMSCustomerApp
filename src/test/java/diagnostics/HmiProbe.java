package diagnostics;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import hmi.HmiDevice;
import hmi.HmiNode;

public final class HmiProbe {

    private HmiProbe() {
    }

    public static void main(String[] args) throws Exception {
        HmiDevice hmi = HmiDevice.get();
        for (String arg : args) {
            int colon = arg.indexOf(':');
            String command = colon < 0 ? arg : arg.substring(0, colon);
            String value = colon < 0 ? "" : arg.substring(colon + 1);
            long startedAt = System.currentTimeMillis();
            switch (command) {
                case "tree" -> print(hmi.tree(), value);
                case "tap" -> hmi.tap(find(hmi.tree(), value));
                case "tapxy" -> hmi.tap(Integer.parseInt(value.split(",")[0]), Integer.parseInt(value.split(",")[1]));
                case "keys" -> {
                    for (char digit : value.toCharArray()) {
                        hmi.tap(key(hmi.tree(), String.valueOf(digit)));
                    }
                }
                case "pkeys" -> {
                    for (char key : value.toCharArray()) {
                        hmi.tap(popupKey(hmi.tree(), String.valueOf(key)));
                    }
                }
                // the journey's own keypad typing (HmiPage.typeOnKeypad: one xdotool chain for all keys)
                case "padkeys" -> new pageObject.hmi.HmiLoginPage().typeOnKeypad(value);
                case "bs" -> {
                    for (int i = 0; i < Integer.parseInt(value); i++) {
                        hmi.tap(find(hmi.tree(), "backspace"));
                    }
                }
                case "setfield" -> new pageObject.hmi.HmiRegistrationPage().setPlcField(value.split("=", 2)[0], value.split("=", 2)[1]);
                case "scroll" -> hmi.scroll(Integer.parseInt(value.split(",")[0]), Integer.parseInt(value.split(",")[1]), Integer.parseInt(value.split(",")[2]));
                case "shot" -> Files.write(Paths.get(value), hmi.screenshot());
                case "reset" -> hmi.resetToFirstLaunch();
                case "logoff" -> System.out.println("logoff=" + new pageObject.hmi.HmiLoginPage().returnToLogoff(Integer.parseInt(value)));
                case "stop" -> hmi.stopApp();
                case "start" -> hmi.startApp();
                case "port" -> System.out.println(value + " answers=" + hmi.portAnswers(value.split(",")[0], Integer.parseInt(value.split(",")[1])));
                case "version" -> System.out.println("version=" + hmi.installedVersion());
                case "pause" -> java.util.concurrent.locks.LockSupport.parkNanos(Long.parseLong(value) * 1_000_000L);
                default -> throw new IllegalArgumentException("unknown probe command " + arg);
            }
            System.out.printf("[probe] %s done in %d ms%n", command.equals("keys") || command.equals("padkeys") ? command + ":" + "*".repeat(value.length()) : arg, System.currentTimeMillis() - startedAt);
        }
    }

    private static void print(List<HmiNode> nodes, String filter) {
        for (HmiNode node : nodes) {
            if (filter.isEmpty() || node.toString().contains(filter)) {
                System.out.println("  ".repeat(node.depth()) + node);
            }
        }
        System.out.println("(" + nodes.size() + " nodes)");
    }

    private static HmiNode find(List<HmiNode> nodes, String text) {
        HmiNode found = null;
        for (HmiNode node : nodes) {
            if (node.text().equals(text) || node.description().equals(text)) {
                found = node;
            }
        }
        if (found == null) {
            throw new IllegalStateException("No HMI node named " + text);
        }
        return found;
    }

    private static HmiNode popupKey(List<HmiNode> nodes, String key) {
        for (HmiNode node : nodes) {
            if (node.text().equals(key) && node.width() < 30 && node.y() > 400) {
                return node;
            }
        }
        throw new IllegalStateException("No HMI popup keypad key " + key);
    }

    private static HmiNode key(List<HmiNode> nodes, String digit) {
        HmiNode found = null;
        for (HmiNode node : nodes) {
            if (node.text().equals(digit) && node.enabled() && node.width() > 90 && node.height() > 40) {
                found = node;
            }
        }
        if (found == null) {
            throw new IllegalStateException("No HMI keypad key " + digit);
        }
        return found;
    }
}

package hmi;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public record HmiNode(int index, int depth, String role, String name, String desc, Set<String> states,
                      int x, int y, int width, int height, String type) {

    static HmiNode parse(int index, String line) {
        String[] f = line.split("\t", -1);
        if (f.length < 10) {
            throw new IllegalStateException("HMI screen agent sent a malformed line: " + line);
        }
        Set<String> states = f[4].isEmpty() ? Set.of()
                : Arrays.stream(f[4].split(",")).map(String::trim).collect(Collectors.toUnmodifiableSet());
        return new HmiNode(index, Integer.parseInt(f[0]), f[1], unescape(f[2]), unescape(f[3]), states,
                Integer.parseInt(f[5]), Integer.parseInt(f[6]), Integer.parseInt(f[7]), Integer.parseInt(f[8]), f[9]);
    }

    private static String unescape(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                out.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    public boolean isCompose() {
        return type.startsWith("ComposeAccessible");
    }

    public boolean enabled() {
        return states.contains("enabled");
    }

    public boolean onScreen() {
        return x >= 0 && y >= 0 && width > 0 && height > 0 && states.contains("showing");
    }

    public int centerX() {
        return x + width / 2;
    }

    public int centerY() {
        return y + height / 2;
    }

    public String text() {
        return normalize(name);
    }

    public String description() {
        return normalize(desc);
    }

    public static String normalize(String text) {
        return text == null ? "" : text.replace(' ', ' ').replaceAll("\\s+", " ").trim();
    }

    @Override
    public String toString() {
        String label = name.isEmpty() ? "" : " \"" + text() + "\"";
        String described = desc.isEmpty() ? "" : " desc=\"" + description() + "\"";
        return role + label + described + (enabled() ? "" : " (disabled)") + " at " + x + "," + y + " " + width + "x" + height;
    }
}

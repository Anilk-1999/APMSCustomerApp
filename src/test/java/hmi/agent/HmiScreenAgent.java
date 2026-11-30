package hmi.agent;

import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Point;
import java.awt.Window;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.instrument.Instrumentation;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import javax.accessibility.Accessible;
import javax.accessibility.AccessibleComponent;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;

public final class HmiScreenAgent {

    public static final int DEFAULT_PORT = 47613;
    private static final int MAX_DEPTH = 80;
    private static ServerSocket server;

    private HmiScreenAgent() {
    }

    public static void agentmain(String args, Instrumentation inst) {
        start(args);
    }

    public static void premain(String args, Instrumentation inst) {
        start(args);
    }

    private static synchronized void start(String args) {
        if (server != null && !server.isClosed()) {
            return;
        }
        int port = args == null || args.isBlank() ? DEFAULT_PORT : Integer.parseInt(args.trim());
        try {
            server = new ServerSocket(port, 8, InetAddress.getLoopbackAddress());
        } catch (IOException e) {
            throw new UncheckedIOException("HMI screen agent could not listen on 127.0.0.1:" + port, e);
        }
        Thread thread = new Thread(HmiScreenAgent::serve, "apms-hmi-screen-agent");
        thread.setDaemon(true);
        thread.start();
    }

    private static void serve() {
        while (!server.isClosed()) {
            try (Socket socket = server.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 Writer out = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)) {
                socket.setSoTimeout(15_000);
                out.write(answer(in.readLine()));
                out.flush();
            } catch (IOException | RuntimeException e) {
                System.err.println("[apms-hmi-screen-agent] request failed: " + e);
            }
        }
    }

    private static String answer(String command) {
        if ("PING".equals(command)) {
            return "PONG\n";
        }
        if (!"TREE".equals(command)) {
            return "ERROR unknown command " + command + "\n";
        }
        StringBuilder tree = new StringBuilder();
        try {
            EventQueue.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) {
                    if (window.isShowing()) {
                        walk(window.getAccessibleContext(), 0, tree);
                    }
                }
            });
        } catch (Exception e) {
            return "ERROR " + e + "\n";
        }
        return tree.append("END\n").toString();
    }

    private static void walk(AccessibleContext context, int depth, StringBuilder tree) {
        if (context == null || depth > MAX_DEPTH) {
            return;
        }
        Point at = null;
        Dimension size = null;
        AccessibleComponent component = context.getAccessibleComponent();
        if (component != null) {
            try {
                at = component.getLocationOnScreen();
                size = component.getSize();
            } catch (RuntimeException notOnScreen) {
                at = null;
            }
        }
        tree.append(depth).append('\t')
                .append(clean(String.valueOf(context.getAccessibleRole()))).append('\t')
                .append(clean(context.getAccessibleName())).append('\t')
                .append(clean(context.getAccessibleDescription())).append('\t')
                .append(states(context.getAccessibleStateSet())).append('\t')
                .append(at == null ? -1 : at.x).append('\t')
                .append(at == null ? -1 : at.y).append('\t')
                .append(size == null ? 0 : size.width).append('\t')
                .append(size == null ? 0 : size.height).append('\t')
                .append(context.getClass().getSimpleName()).append('\n');
        int children = context.getAccessibleChildrenCount();
        for (int i = 0; i < children; i++) {
            Accessible child = context.getAccessibleChild(i);
            if (child != null) {
                walk(child.getAccessibleContext(), depth + 1, tree);
            }
        }
    }

    private static String states(AccessibleStateSet set) {
        if (set == null) {
            return "";
        }
        StringBuilder states = new StringBuilder();
        for (AccessibleState state : set.toArray()) {
            states.append(states.length() == 0 ? "" : ",").append(state.toDisplayString(Locale.ENGLISH));
        }
        return states.toString();
    }

    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "").replace("\n", "\\n");
    }
}

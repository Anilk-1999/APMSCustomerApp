package utilities;

/**
 * Remembers that the UiAutomator2 server has died, so the rest of the scenario stops talking to it.
 *
 * When the instrumentation process crashes, every Appium command still waits the full client read
 * timeout before failing. Our polling helpers swallow that failure and the next call pays the same
 * price, so a single scenario can grind for hours against a server that is already gone — one run
 * spent 9 hours 40 minutes inside ONE scenario this way. Once a command comes back with a
 * "server is not running" style error there is nothing left to wait for: the flag is raised, the
 * remaining calls in that scenario fail immediately, and the hooks clear it after restarting the
 * session for the next scenario.
 */
public final class SessionHealth {

    private static volatile boolean wedged;

    private SessionHealth() { }

    /** True once a command has proved the UiAutomator2 server is gone. */
    public static boolean isWedged() { return wedged; }

    /** Called by the hooks after a fresh session is up. */
    public static void reset() { wedged = false; }

    /**
     * Records a failure. Raises the flag only for errors that mean the server itself is gone —
     * an ordinary "element not found" or stale element says nothing about the session.
     */
    public static void note(Throwable failure) {
        for (Throwable t = failure; t != null; t = t.getCause()) {
            String message = t.getMessage();
            if (message == null) continue;
            if (message.contains("cannot be proxied")
                    || message.contains("socket hang up")
                    || message.contains("instrumentation process is not running")
                    || message.contains("Could not proxy command")) {
                if (!wedged) {
                    System.out.println("[SessionHealth] UiAutomator2 server is gone — failing the "
                            + "rest of this scenario fast instead of waiting on every command");
                }
                wedged = true;
                return;
            }
        }
    }

    /** Throws at once when the server is known to be gone. */
    public static void failFastIfWedged() {
        if (wedged) {
            throw new IllegalStateException(
                    "UiAutomator2 server is not running — skipping the rest of this scenario");
        }
    }
}

package utilities;

import java.util.List;

/**
 * Whether names are in the order the app's lists show for a sort "by Name".
 *
 * The app's rule, read off 1.0.25 (26 Nov): case is ignored, and character by character a space comes first, then a
 * symbol such as "_", then a digit, then a letter - the usual database / ICU default. Seen: "   User_705671   " (saved
 * with its spaces) before "admin"; "admin" before "Ajith"; "User_995563" before "user1". Names are compared AS SHOWN,
 * spaces kept: trimmed, the spaced names looked out of place in a list the app had sorted correctly.
 * (java.text.Collator does not fit: it skips spaces.)
 */
public final class NameOrder {

    private NameOrder() { }

    private static int rank(char ch) {
        if (Character.isWhitespace(ch)) return 0;
        if (Character.isLetter(ch)) return 3;
        if (Character.isDigit(ch)) return 2;
        return 1;
    }

    /** Negative when {@code a} comes first by the app's rule. */
    public static int compare(String a, String b) {
        int n = Math.min(a.length(), b.length());
        for (int i = 0; i < n; i++) {
            char x = Character.toLowerCase(a.charAt(i));
            char y = Character.toLowerCase(b.charAt(i));
            if (x == y) continue;
            int rx = rank(x), ry = rank(y);
            return rx != ry ? Integer.compare(rx, ry) : Character.compare(x, y);
        }
        return Integer.compare(a.length(), b.length());
    }

    /** The index of the first name that is out of order against the next one, or -1 when all are in order. */
    public static int firstOutOfOrder(List<String> names, boolean ascending) {
        for (int i = 1; i < names.size(); i++) {
            int order = compare(names.get(i - 1), names.get(i));
            if (ascending ? order > 0 : order < 0) return i - 1;
        }
        return -1;
    }
}

package util;

/** Makes text safe to print inside HTML (stops script injection / XSS). */
public class Html {

    public static String esc(Object value) {
        if (value == null) {
            return "";
        }
        String s = String.valueOf(value);
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '&':  sb.append("&amp;");  break;
                case '<':  sb.append("&lt;");   break;
                case '>':  sb.append("&gt;");   break;
                case '"':  sb.append("&quot;"); break;
                case '\'': sb.append("&#39;");  break;
                default:   sb.append(ch);
            }
        }
        return sb.toString();
    }

    /** Friendly text for the payment status stored in the database. */
    public static String payText(String status) {
        if ("TEST_PAID".equals(status)) return "Paid";
        if ("TEST_REFUNDED".equals(status)) return "Refunded";
        return status == null ? "" : status;
    }

    /** CSS class of the small coloured label for a status. */
    public static String badge(String status) {
        if ("CONFIRMED".equals(status) || "ACTIVE".equals(status) || "TEST_PAID".equals(status)) return "badge-ok";
        if ("CANCELLED".equals(status)) return "badge-bad";
        return "badge-muted";   // EXPIRED, TEST_REFUNDED, archived ...
    }
}

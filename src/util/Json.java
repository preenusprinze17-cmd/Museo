package util;

/** Tiny helper that builds the JSON answers sent to the login/registration pages. */
public class Json {

    public static String quote(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.append("\"").toString();
    }

    public static String result(boolean ok, String message) {
        return "{\"ok\":" + ok + ",\"message\":" + quote(message) + "}";
    }

    public static String result(boolean ok, String message, String redirect) {
        return "{\"ok\":" + ok + ",\"message\":" + quote(message)
                + ",\"redirect\":" + quote(redirect) + "}";
    }
}

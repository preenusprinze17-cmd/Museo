package util;

import javax.servlet.http.HttpSession;

/** One-time message shown at the top of the next page ("flash message"). */
public class Flash {

    public static void set(HttpSession session, String type, String message) {
        session.setAttribute("flashType", type);   // "success" or "error"
        session.setAttribute("flash", message);
    }
}

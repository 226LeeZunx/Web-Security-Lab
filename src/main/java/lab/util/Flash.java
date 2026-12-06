package lab.util;

import jakarta.servlet.http.HttpSession;

/** Thông báo hiển thị 1 lần sau khi upload (Post-Redirect-Get). type: ok | warn | error. */
public final class Flash {

    private static final String KEY = "lab.flash";

    private final String type;
    private final String message;

    private Flash(String type, String message) {
        this.type = type;
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public static void ok(HttpSession s, String msg) {
        s.setAttribute(KEY, new Flash("ok", msg));
    }

    public static void warn(HttpSession s, String msg) {
        s.setAttribute(KEY, new Flash("warn", msg));
    }

    public static void error(HttpSession s, String msg) {
        s.setAttribute(KEY, new Flash("error", msg));
    }

    /** Lấy thông báo rồi xoá khỏi session. */
    public static Flash take(HttpSession s) {
        Flash f = (Flash) s.getAttribute(KEY);
        s.removeAttribute(KEY);
        return f;
    }
}

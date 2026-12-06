package lab.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cho tải các file mẫu dùng trong demo (evil.html, proof.jsp, ...).
 * Cố ý KHÔNG để chúng trong webroot - nếu không proof.jsp sẽ bị Tomcat chạy ngay khi bấm tải.
 * Luôn trả về dạng attachment + octet-stream.
 */
@WebServlet("/sample")
public class SampleServlet extends HttpServlet {

    private static final Set<String> NAMES = Set.of(
            "evil.html", "evil.svg", "proof.jsp", "proof.jspx",
            "hello.txt", "fake.png", "polyglot.gif", "ok.png", "ok.pdf");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String f = req.getParameter("f");
        if (f == null || !NAMES.contains(f)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try (InputStream in = getClass().getResourceAsStream("/samples/" + f)) {
            if (in == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            resp.setContentType("application/octet-stream");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + f + "\"");
            resp.setHeader("X-Content-Type-Options", "nosniff");
            try (OutputStream out = resp.getOutputStream()) {
                in.transferTo(out);
            }
        }
    }
}

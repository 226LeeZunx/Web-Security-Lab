package lab.servlet;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lab.util.UploadStore;

/**
 * LEVEL 5 - "Đọc file" an toàn: chỉ nhận id (UUID), tự tra metadata, tự đặt Content-Type,
 * luôn ép tải về (attachment) và gắn các header chống thực thi trong trình duyệt.
 */
@WebServlet("/download/level5")
public class Level5DownloadServlet extends HttpServlet {

    private static final Pattern UUID_RE =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("id");
        if (id == null || !UUID_RE.matcher(id).matches()) {            // không cho "../" lọt vào
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "id không hợp lệ");
            return;
        }
        try {
            Path dir = UploadStore.secureDir();
            Properties meta = UploadStore.readMeta(dir, id);
            Path file = dir.resolve(id + meta.getProperty("ext")).normalize();
            if (!file.startsWith(dir) || !Files.isRegularFile(file)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            // Tên hiển thị: bỏ ký tự có thể phá header (CR, LF, ", \)
            String safeName = meta.getProperty("name", "file").replaceAll("[\\r\\n\"\\\\]", "_");
            String encoded = URLEncoder.encode(safeName, StandardCharsets.UTF_8).replace("+", "%20");

            resp.setContentType(meta.getProperty("type"));                       // loại đã xác minh lúc upload
            resp.setContentLengthLong(Files.size(file));
            resp.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
            resp.setHeader("X-Content-Type-Options", "nosniff");
            resp.setHeader("Content-Security-Policy", "default-src 'none'; sandbox");
            resp.setHeader("Cache-Control", "private, no-store");
            try (OutputStream out = resp.getOutputStream()) {
                Files.copy(file, out);
            }
        } catch (NoSuchFileException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}

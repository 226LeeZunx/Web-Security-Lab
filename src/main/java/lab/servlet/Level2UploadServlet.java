package lab.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import lab.util.FileRules;
import lab.util.Flash;
import lab.util.UploadStore;

/**
 * LEVEL 2 - DANH SÁCH ĐEN (blacklist) theo đuôi file.
 * Fix được: upload .jsp. Vẫn lỗi: .jspx lọt qua, .html vẫn render, path traversal, ghi đè, không giới hạn dung lượng.
 */
@WebServlet("/upload/level2")
@MultipartConfig
public class Level2UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession();
        try {
            Part part = req.getPart("file");
            String name = part == null ? null : part.getSubmittedFileName();
            if (name == null || name.isEmpty()) {
                Flash.error(session, "Chưa chọn file.");
            } else if (FileRules.BLACKLIST.contains(FileRules.extension(name))) {
                // Chỉ chặn những đuôi "nghĩ ra được" - quên .jspx, .jspf, .html, .svg ...
                Flash.error(session, "Bị chặn: đuôi " + FileRules.extension(name) + " nằm trong danh sách đen.");
            } else {
                Path dir = UploadStore.webDir(getServletContext(), 2);
                Path target = UploadStore.labGuard(getServletContext(), dir.resolve(name));
                boolean existed = Files.exists(target);
                try (InputStream in = part.getInputStream()) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                if (existed) {
                    Flash.warn(session, "Đã GHI ĐÈ file cũ: " + target.getFileName());
                } else {
                    Flash.ok(session, "Đã lưu: " + target.getFileName() + " (qua được blacklist)");
                }
            }
        } catch (IOException e) {
            Flash.error(session, "Lỗi: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/level?n=2");
    }
}

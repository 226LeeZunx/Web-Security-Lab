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
import lab.util.Flash;
import lab.util.UploadStore;

/**
 * LEVEL 1 - KHÔNG KIỂM TRA GÌ CẢ.
 * Lỗi: tin tên file, đuôi file, nội dung và dung lượng do client gửi lên.
 */
@WebServlet("/upload/level1")
@MultipartConfig // không đặt maxFileSize => không giới hạn dung lượng
public class Level1UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession();
        try {
            Part part = req.getPart("file");
            String name = part == null ? null : part.getSubmittedFileName();   // (1) tin tên file từ client
            if (name == null || name.isEmpty()) {
                Flash.error(session, "Chưa chọn file.");
            } else {
                Path dir = UploadStore.webDir(getServletContext(), 1);
                Path target = UploadStore.labGuard(getServletContext(), dir.resolve(name)); // (2) ghép thẳng tên file
                boolean existed = Files.exists(target);
                try (InputStream in = part.getInputStream()) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);           // (3) ghi đè không hỏi
                }
                if (existed) {
                    Flash.warn(session, "Đã GHI ĐÈ file cũ: " + target.getFileName());
                } else {
                    Flash.ok(session, "Đã lưu: " + target.getFileName() + " (không kiểm tra gì)");
                }
            }
        } catch (IOException e) {
            Flash.error(session, "Lỗi: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/level?n=1");
    }
}

package lab.servlet;

import java.io.IOException;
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
 * LEVEL 4 - Whitelist chặt (bỏ .svg) + kiểm tra magic bytes + chỉ lấy basename + giới hạn 2 MB/file.
 * Fix được: SVG, giả mạo kiểu file, path traversal, file quá lớn.
 * Vẫn lỗi: còn dùng tên gốc (ghi đè), file nằm trong webroot, thiếu security headers, chưa có hạn mức tổng.
 */
@WebServlet("/upload/level4")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class Level4UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession();
        try {
            Part part = req.getPart("file");   // vượt 2 MB => Tomcat ném IllegalStateException
            String name = part == null ? "" : FileRules.basename(part.getSubmittedFileName()); // bỏ ../ và đường dẫn
            String ext = FileRules.extension(name);
            if (name.isEmpty()) {
                Flash.error(session, "Chưa chọn file.");
            } else if (!FileRules.WHITELIST.contains(ext)) {
                Flash.error(session, "Bị chặn: đuôi " + ext + " không nằm trong whitelist.");
            } else {
                byte[] data = part.getInputStream().readAllBytes();           // tối đa 2 MB nhờ @MultipartConfig
                String type = FileRules.verifiedType(ext, data);              // so khớp magic bytes với đuôi
                if (type == null) {
                    Flash.error(session, "Bị chặn: nội dung (magic bytes) không khớp với đuôi " + ext);
                } else {
                    Path dir = UploadStore.webDir(getServletContext(), 4);
                    Path target = dir.resolve(name).normalize();
                    if (!target.startsWith(dir)) {                            // lớp phòng thủ thứ hai
                        Flash.error(session, "Bị chặn: tên file không hợp lệ.");
                    } else {
                        boolean existed = Files.exists(target);
                        Files.write(target, data);
                        if (existed) {
                            Flash.warn(session, "Đã GHI ĐÈ file cũ: " + name + " (Level 4 vẫn dùng tên gốc)");
                        } else {
                            Flash.ok(session, "Đã lưu: " + name + " (đã xác minh " + type + ")");
                        }
                    }
                }
            }
        } catch (IllegalStateException e) {
            Flash.error(session, "Bị chặn: file vượt quá giới hạn 2 MB.");
        } catch (IOException e) {
            Flash.error(session, "Lỗi: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/level?n=4");
    }
}

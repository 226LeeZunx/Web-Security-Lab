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
 * LEVEL 3 - DANH SÁCH TRẮNG theo đuôi file + kiểm tra header Content-Type của client.
 * Fix được: .jsp/.jspx/.html. Vẫn lỗi: .svg chạy JavaScript, header Content-Type giả được,
 * không kiểm tra nội dung thật, path traversal, ghi đè, không giới hạn dung lượng.
 */
@WebServlet("/upload/level3")
@MultipartConfig
public class Level3UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession();
        try {
            Part part = req.getPart("file");
            String name = part == null ? null : part.getSubmittedFileName();
            if (name == null || name.isEmpty()) {
                Flash.error(session, "Chưa chọn file.");
            } else if (!FileRules.WHITELIST_WITH_SVG.contains(FileRules.extension(name))) {
                Flash.error(session, "Bị chặn: đuôi " + FileRules.extension(name) + " không nằm trong whitelist.");
            } else if (!FileRules.clientTypeLooksOk(part.getContentType())) {
                // Content-Type do CLIENT tự khai => kẻ tấn công đặt tuỳ ý
                Flash.error(session, "Bị chặn: Content-Type '" + part.getContentType() + "' không hợp lệ.");
            } else {
                Path dir = UploadStore.webDir(getServletContext(), 3);
                Path target = UploadStore.labGuard(getServletContext(), dir.resolve(name)); // vẫn dùng tên gốc
                boolean existed = Files.exists(target);
                try (InputStream in = part.getInputStream()) {                              // không nhìn vào nội dung
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                if (existed) {
                    Flash.warn(session, "Đã GHI ĐÈ file cũ: " + target.getFileName());
                } else {
                    Flash.ok(session, "Đã lưu: " + target.getFileName() + " (qua whitelist + Content-Type)");
                }
            }
        } catch (IOException e) {
            Flash.error(session, "Lỗi: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/level?n=3");
    }
}

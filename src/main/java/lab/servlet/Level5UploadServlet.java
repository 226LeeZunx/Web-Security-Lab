package lab.servlet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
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
 * LEVEL 5 - ĐÃ FIX TOÀN BỘ.
 * Whitelist + magic bytes + giới hạn dung lượng + hạn mức số file
 * + đổi tên UUID (đuôi do SERVER quyết định) + lưu NGOÀI webroot
 * + tên gốc chỉ lưu trong file metadata + tải về qua Level5DownloadServlet với header an toàn.
 */
@WebServlet("/upload/level5")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class Level5UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession();
        try {
            Part part = req.getPart("file");
            String original = part == null ? "" : FileRules.basename(part.getSubmittedFileName());
            String ext = FileRules.extension(original);
            if (original.isEmpty()) {
                Flash.error(session, "Chưa chọn file.");
            } else if (!FileRules.WHITELIST.contains(ext)) {
                Flash.error(session, "Bị chặn: đuôi " + ext + " không nằm trong whitelist.");
            } else {
                byte[] data = part.getInputStream().readAllBytes();
                String type = FileRules.verifiedType(ext, data);
                Path dir = UploadStore.secureDir();                        // NGOÀI webroot
                if (type == null) {
                    Flash.error(session, "Bị chặn: nội dung (magic bytes) không khớp với đuôi " + ext);
                } else if (UploadStore.countSecure(dir) >= UploadStore.MAX_FILES_LEVEL5) {
                    Flash.error(session, "Bị chặn: đã đạt hạn mức " + UploadStore.MAX_FILES_LEVEL5 + " file.");
                } else {
                    String id = UUID.randomUUID().toString();             // tên do server sinh
                    String storedExt = FileRules.extForType(type);        // đuôi do server quyết định
                    Files.write(dir.resolve(id + storedExt), data);
                    UploadStore.writeMeta(dir, id, original, type, storedExt);
                    Flash.ok(session, "Đã lưu an toàn: " + id + storedExt + " (tên gốc chỉ lưu trong metadata)");
                }
            }
        } catch (IllegalStateException e) {
            Flash.error(session, "Bị chặn: file vượt quá giới hạn 2 MB.");
        } catch (IOException e) {
            Flash.error(session, "Lỗi: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/level?n=5");
    }
}

package lab.util;

import java.util.Locale;
import java.util.Set;

/**
 * Các quy tắc kiểm tra file dùng chung. Thuần Java (không phụ thuộc servlet)
 * nên dễ đọc và dễ test.
 */
public final class FileRules {

    private FileRules() {
    }

    /** Level 2: danh sách ĐEN - cách làm sai phổ biến (liệt kê cái cấm, quên cái còn lại như .jspx). */
    public static final Set<String> BLACKLIST = Set.of(".jsp", ".php", ".exe", ".sh", ".bat");

    /** Level 3: danh sách TRẮNG nhưng lỡ cho phép .svg (SVG chạy được JavaScript). */
    public static final Set<String> WHITELIST_WITH_SVG =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".svg", ".pdf", ".txt");

    /** Level 4-5: danh sách TRẮNG chặt. */
    public static final Set<String> WHITELIST = Set.of(".jpg", ".jpeg", ".png", ".gif", ".pdf", ".txt");

    /** Phần mở rộng (viết thường, gồm dấu chấm). Trả "" nếu không có. */
    public static String extension(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (dot < 0 || dot < slash) {
            return "";
        }
        return name.substring(dot).toLowerCase(Locale.ROOT);
    }

    /** Chỉ giữ tên file, bỏ mọi đường dẫn (../, C:\...) và ký tự NUL. */
    public static String basename(String name) {
        if (name == null) {
            return "";
        }
        String n = name.replace("\0", "");
        int slash = Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\'));
        if (slash >= 0) {
            n = n.substring(slash + 1);
        }
        return n.trim();
    }

    /** Đoán loại file theo "magic bytes" (vài byte đầu), KHÔNG tin header hay đuôi file. */
    public static String detectType(byte[] b) {
        if (b == null) {
            return null;
        }
        if (startsWith(b, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return "image/png";
        }
        if (startsWith(b, 0xFF, 0xD8, 0xFF)) {
            return "image/jpeg";
        }
        if (startsWith(b, 'G', 'I', 'F', '8') && b.length >= 6
                && (b[4] == '7' || b[4] == '9') && b[5] == 'a') {
            return "image/gif";
        }
        if (startsWith(b, '%', 'P', 'D', 'F', '-')) {
            return "application/pdf";
        }
        return null;
    }

    /** File .txt: không có byte NUL / ký tự điều khiển lạ trong 512 byte đầu. */
    public static boolean looksLikeText(byte[] b) {
        if (b == null || b.length == 0) {
            return false;
        }
        int n = Math.min(b.length, 512);
        for (int i = 0; i < n; i++) {
            int v = b[i] & 0xFF;
            if (v == 0 || (v < 0x20 && v != 0x09 && v != 0x0A && v != 0x0D)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Xác minh NỘI DUNG khớp với đuôi file. Trả về MIME đã xác minh, hoặc null nếu không hợp lệ.
     */
    public static String verifiedType(String ext, byte[] data) {
        if (ext.equals(".txt")) {
            return looksLikeText(data) ? "text/plain" : null;
        }
        String type = detectType(data);
        return (type != null && extMatchesType(ext, type)) ? type : null;
    }

    public static boolean extMatchesType(String ext, String type) {
        switch (type) {
            case "image/png":
                return ext.equals(".png");
            case "image/jpeg":
                return ext.equals(".jpg") || ext.equals(".jpeg");
            case "image/gif":
                return ext.equals(".gif");
            case "application/pdf":
                return ext.equals(".pdf");
            case "text/plain":
                return ext.equals(".txt");
            default:
                return false;
        }
    }

    /** Đuôi file do SERVER quyết định từ loại đã xác minh (không lấy từ client). */
    public static String extForType(String type) {
        switch (type) {
            case "image/png":
                return ".png";
            case "image/jpeg":
                return ".jpg";
            case "image/gif":
                return ".gif";
            case "application/pdf":
                return ".pdf";
            default:
                return ".txt";
        }
    }

    /** Level 3: kiểm tra Content-Type do client gửi lên (rất dễ giả mạo). */
    public static boolean clientTypeLooksOk(String contentType) {
        if (contentType == null) {
            return false;
        }
        String t = contentType.toLowerCase(Locale.ROOT);
        return t.startsWith("image/") || t.equals("application/pdf") || t.equals("text/plain");
    }

    public static String humanSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0);
        }
        return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static boolean startsWith(byte[] b, int... sig) {
        if (b.length < sig.length) {
            return false;
        }
        for (int i = 0; i < sig.length; i++) {
            if ((b[i] & 0xFF) != (sig[i] & 0xFF)) {
                return false;
            }
        }
        return true;
    }
}

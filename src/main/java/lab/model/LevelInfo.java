package lab.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Nội dung mô tả của 5 level (tên, phòng thủ, lỗi còn lại, kịch bản demo).
 * Tách riêng khỏi servlet để servlet chỉ chứa logic upload cần trình bày.
 */
public final class LevelInfo {

    private final int number;
    private final String title;
    private final String tagline;
    private final String code;
    private final List<String> defenses;
    private final List<String> weaknesses;
    private final List<Attack> attacks;
    private final boolean secure;

    private LevelInfo(int number, String title, String tagline, String code, List<String> defenses,
                      List<String> weaknesses, List<Attack> attacks, boolean secure) {
        this.number = number;
        this.title = title;
        this.tagline = tagline;
        this.code = code;
        this.defenses = defenses;
        this.weaknesses = weaknesses;
        this.attacks = attacks;
        this.secure = secure;
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public String getTagline() {
        return tagline;
    }

    public String getCode() {
        return code;
    }

    public List<String> getDefenses() {
        return defenses;
    }

    public List<String> getWeaknesses() {
        return weaknesses;
    }

    public List<Attack> getAttacks() {
        return attacks;
    }

    public boolean isSecure() {
        return secure;
    }

    /** Servlet xử lý upload của level này. */
    public String getServletName() {
        return "Level" + number + "UploadServlet";
    }

    public String getUploadPath() {
        return "/upload/level" + number;
    }

    // ------------------------------------------------------------------

    public static List<LevelInfo> all() {
        List<LevelInfo> list = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list.add(get(i, ""));
        }
        return list;
    }

    public static LevelInfo get(int n, String base) {
        switch (n) {
            case 2:
                return level2(base);
            case 3:
                return level3(base);
            case 4:
                return level4(base);
            case 5:
                return level5(base);
            default:
                return level1(base);
        }
    }

    /** Ma trận: hàng = lỗ hổng, cột = Level 1..5. */
    public static List<Vuln> vulnMatrix() {
        return List.of(
                new Vuln("Chạy code phía server (.jsp / .jspx)", "bad", "part", "ok", "ok", "ok"),
                new Vuln("XSS qua HTML / SVG được render", "bad", "bad", "part", "ok", "ok"),
                new Vuln("Giả mạo kiểu file (không xem nội dung)", "bad", "bad", "bad", "ok", "ok"),
                new Vuln("Path traversal qua tên file (../)", "bad", "bad", "bad", "ok", "ok"),
                new Vuln("Ghi đè file trùng tên", "bad", "bad", "bad", "bad", "ok"),
                new Vuln("Không giới hạn dung lượng / số file", "bad", "bad", "bad", "part", "ok"),
                new Vuln("File nằm trong webroot, truy cập trực tiếp", "bad", "bad", "bad", "bad", "ok"),
                new Vuln("Thiếu header an toàn (nosniff, Content-Disposition)", "bad", "bad", "bad", "bad", "ok"));
    }

    // ------------------------------------------------------------------

    private static LevelInfo level1(String base) {
        String code = """
                String name = part.getSubmittedFileName();   // tên do client gửi
                Path target = dir.resolve(name);             // ghép thẳng, không lọc
                Files.copy(in, target, REPLACE_EXISTING);    // ghi đè, không giới hạn
                """;
        List<Attack> a = List.of(
                new Attack("1. XSS: upload file HTML",
                        "Tải evil.html, upload, rồi bấm \"Mở file\".", null, "evil.html",
                        "Trang HTML của kẻ tấn công được render ngay trên origin của website, script chạy (alert)."),
                new Attack("2. Chạy code phía server: upload JSP",
                        "Tải proof.jsp, upload, rồi bấm \"Mở file\".", null, "proof.jsp",
                        "Tomcat biên dịch và chạy proof.jsp: hiện user đang chạy Tomcat + phiên bản Java "
                                + "(tương đương cmd.py in ra kết quả lệnh id trong lab Flask)."),
                new Attack("3. Ghi đè file trùng tên",
                        "Upload hello.txt, mở file ra xem, sửa nội dung rồi upload lại cùng tên.", null, "hello.txt",
                        "File thứ hai ghi đè file đầu, server chỉ báo \"GHI ĐÈ\" chứ không từ chối."),
                new Attack("4. Path traversal qua tên file",
                        "Trình duyệt không cho sửa tên file, nên dùng curl (hoặc mitmproxy/Burp) để đổi filename. "
                                + "Cần có evil.html trong thư mục hiện tại.",
                        "curl.exe -F \"file=@evil.html;filename=../../pwned.html\" {BASE}/upload/level1", null,
                        "File xuất hiện ở {BASE}/pwned.html, tức là ngoài thư mục upload."),
                new Attack("5. File rất lớn (từ chối dịch vụ)",
                        "Tạo file 50 MB rồi upload. Windows: fsutil file createnew big.bin 52428800 | "
                                + "Linux/macOS: head -c 50M /dev/zero > big.bin", null, null,
                        "Server nhận hết, không có giới hạn nào."));
        return new LevelInfo(1, "Không kiểm tra gì", "Tin hoàn toàn vào client, lưu thẳng vào webroot",
                code.replace("{BASE}", base),
                List.of("Không có"),
                List.of("Upload được HTML/JS (XSS)", "Upload được JSP và Tomcat chạy nó",
                        "Tên file chứa ../ ghi ra ngoài thư mục upload", "Ghi đè file trùng tên",
                        "Không giới hạn dung lượng"),
                withBase(a, base), false);
    }

    private static LevelInfo level2(String base) {
        String code = """
                if (BLACKLIST.contains(extension(name)))     // chỉ chặn .jsp .php .exe .sh .bat
                    error("Bị chặn");
                else
                    Files.copy(in, dir.resolve(name), REPLACE_EXISTING);   // phần còn lại như Level 1
                """;
        List<Attack> a = List.of(
                new Attack("1. Thử lại proof.jsp",
                        "Upload proof.jsp.", null, "proof.jsp",
                        "Bị chặn: .jsp nằm trong danh sách đen. Fix đầu tiên có tác dụng."),
                new Attack("2. Bypass blacklist bằng .jspx",
                        "Upload proof.jspx (cùng là JSP nhưng viết dạng XML) rồi mở file.", null, "proof.jspx",
                        "Qua được vì danh sách đen quên .jspx, Tomcat vẫn biên dịch và chạy nó."),
                new Attack("3. HTML vẫn lọt",
                        "Upload evil.html rồi mở file.", null, "evil.html",
                        "Blacklist không liệt kê .html nên XSS vẫn hoạt động."),
                new Attack("4. Path traversal vẫn còn",
                        "Dùng curl đổi filename.",
                        "curl.exe -F \"file=@evil.html;filename=../../pwned.html\" {BASE}/upload/level2", null,
                        "File vẫn ghi ra ngoài thư mục upload: {BASE}/pwned.html"));
        return new LevelInfo(2, "Danh sách đen (blacklist)", "Chặn vài đuôi nguy hiểm đã biết",
                code,
                List.of("Chặn đuôi .jsp, .php, .exe, .sh, .bat"),
                List.of("Quên .jspx (và .jspf...) nên vẫn chạy được code server", "HTML vẫn render (XSS)",
                        "Path traversal, ghi đè, không giới hạn dung lượng giống Level 1"),
                withBase(a, base), false);
    }

    private static LevelInfo level3(String base) {
        String code = """
                if (!WHITELIST_WITH_SVG.contains(extension(name))) reject;   // .jpg .png .gif .svg .pdf .txt
                if (!part.getContentType().startsWith("image/")) reject;     // header do client tự khai
                Files.copy(in, dir.resolve(name), REPLACE_EXISTING);         // không nhìn vào nội dung
                """;
        List<Attack> a = List.of(
                new Attack("1. Các file cũ bị chặn",
                        "Thử upload proof.jsp, proof.jspx và evil.html.", null, "proof.jspx",
                        "Cả ba bị chặn vì không nằm trong whitelist. Whitelist tốt hơn blacklist."),
                new Attack("2. SVG chứa JavaScript",
                        "Upload evil.svg (whitelist coi SVG là ảnh) rồi mở file.", null, "evil.svg",
                        "Trình duyệt render SVG như trang web và chạy script: XSS vẫn còn."),
                new Attack("3. File giả mạo kiểu",
                        "Upload fake.png (thực chất là HTML đổi đuôi .png).", null, "fake.png",
                        "Qua được vì server chỉ nhìn đuôi và header Content-Type, không nhìn nội dung."),
                new Attack("4. Path traversal vẫn còn",
                        "Dùng curl: đuôi .txt hợp lệ nhưng tên chứa ../",
                        "curl.exe -F \"file=@hello.txt;filename=../../pwned.txt;type=text/plain\" {BASE}/upload/level3",
                        "hello.txt",
                        "File ghi ra webroot: {BASE}/pwned.txt"),
                new Attack("5. File lớn đội lốt ảnh",
                        "Tạo big.png 50 MB (fsutil file createnew big.png 52428800 hoặc head -c 50M /dev/zero > big.png) và upload.",
                        null, null, "Vẫn không có giới hạn dung lượng."));
        return new LevelInfo(3, "Whitelist + Content-Type", "Chỉ cho đuôi an toàn, tin header của client",
                code,
                List.of("Whitelist đuôi file", "Kiểm tra header Content-Type"),
                List.of("SVG chạy được JavaScript", "Content-Type do client khai nên giả được",
                        "Không kiểm tra nội dung thật", "Path traversal, ghi đè, không giới hạn dung lượng"),
                withBase(a, base), false);
    }

    private static LevelInfo level4(String base) {
        String code = """
                String name = basename(part.getSubmittedFileName());   // bỏ ../ và đường dẫn
                if (!WHITELIST.contains(ext)) reject;                  // đã bỏ .svg
                String type = verifiedType(ext, bytes);                // magic bytes phải khớp đuôi
                if (type == null) reject;
                Files.write(dir.resolve(name), bytes);                 // vẫn tên gốc, vẫn trong webroot
                // @MultipartConfig(maxFileSize = 2 MB)
                """;
        List<Attack> a = List.of(
                new Attack("1. Các tấn công cũ đều thất bại",
                        "Thử evil.svg, fake.png, proof.jspx; thử curl với filename=../../pwned.txt.",
                        "curl.exe -F \"file=@hello.txt;filename=../../pwned.txt;type=text/plain\" {BASE}/upload/level4",
                        "fake.png",
                        "SVG bị loại khỏi whitelist, fake.png bị chặn vì magic bytes sai, "
                                + "../ bị cắt nên file chỉ nằm trong thư mục upload."),
                new Attack("2. Magic bytes chưa đủ: polyglot",
                        "Upload polyglot.gif (bắt đầu bằng GIF89a nhưng có kèm HTML phía sau).", null, "polyglot.gif",
                        "Qua được kiểm tra magic bytes. Vì vậy vẫn cần phục vụ file với Content-Type đúng + nosniff (Level 5)."),
                new Attack("3. Ghi đè vẫn còn",
                        "Upload hello.txt hai lần với nội dung khác nhau.", null, "hello.txt",
                        "Vẫn ghi đè vì còn dùng tên gốc."),
                new Attack("4. Xem header trả về",
                        "Upload ok.png rồi chạy lệnh dưới.",
                        "curl.exe -I {BASE}/uploads/level4/ok.png", "ok.png",
                        "Thiếu X-Content-Type-Options và Content-Disposition: file vẫn nằm trong webroot, ai cũng truy cập được."),
                new Attack("5. Giới hạn dung lượng",
                        "Tạo big.png 3 MB (head -c 3M /dev/zero > big.png) và upload.", null, null,
                        "Bị chặn vì vượt 2 MB. Tuy vậy chưa có hạn mức tổng nên vẫn có thể gửi rất nhiều file nhỏ."));
        return new LevelInfo(4, "Whitelist + magic bytes + giới hạn", "Kiểm tra nội dung thật, cắt đường dẫn, giới hạn 2 MB",
                code,
                List.of("Whitelist chặt (bỏ .svg)", "Kiểm tra magic bytes khớp đuôi file",
                        "basename() cắt ../ khỏi tên file", "Giới hạn 2 MB mỗi file"),
                List.of("Vẫn dùng tên gốc nên ghi đè được", "File nằm trong webroot",
                        "Thiếu security headers", "Chưa có hạn mức tổng số file"),
                withBase(a, base), false);
    }

    private static LevelInfo level5(String base) {
        String code = """
                String id = UUID.randomUUID().toString();                    // tên do server sinh
                String ext = extForType(verifiedType(ext, bytes));           // đuôi do server quyết định
                Files.write(secureDir.resolve(id + ext), bytes);             // NGOÀI webroot
                writeMeta(secureDir, id, originalName, type, ext);           // tên gốc chỉ nằm trong metadata
                // Download servlet: attachment + nosniff + CSP sandbox + Content-Type đã xác minh
                """;
        List<Attack> a = List.of(
                new Attack("1. Upload hợp lệ",
                        "Upload ok.png hoặc ok.pdf hai lần.", null, "ok.png",
                        "Hai file lưu thành hai UUID khác nhau, không còn ghi đè. Tên gốc chỉ hiển thị trong danh sách."),
                new Attack("2. Không truy cập trực tiếp được",
                        "Thử mở đường dẫn trực tiếp.",
                        "curl.exe -I {BASE}/uploads/level5/ok.png", null,
                        "404: file không nằm trong webroot, chỉ lấy được qua Level5DownloadServlet."),
                new Attack("3. Xem header của servlet tải về",
                        "Bấm chuột phải vào \"Tải về\" để copy link, rồi chạy lệnh (thay <id>).",
                        "curl.exe -I \"{BASE}/download/level5?id=<id>\"", null,
                        "Có Content-Disposition: attachment, X-Content-Type-Options: nosniff và Content-Security-Policy."),
                new Attack("4. Path traversal qua tham số id",
                        "Thử đọc file ngoài thư mục.",
                        "curl.exe -i \"{BASE}/download/level5?id=../../WEB-INF/web.xml\"", null,
                        "400: id phải đúng định dạng UUID."),
                new Attack("5. Lặp lại mọi tấn công cũ",
                        "Thử evil.html, evil.svg, proof.jsp, proof.jspx, fake.png, polyglot.gif.", null, "polyglot.gif",
                        "Đuôi lạ bị chặn, fake.png bị chặn vì magic bytes. polyglot.gif lưu được nhưng "
                                + "chỉ tải về dạng attachment nên không bị thực thi."));
        return new LevelInfo(5, "Đã fix toàn bộ", "Đổi tên UUID, lưu ngoài webroot, phục vụ qua servlet an toàn",
                code,
                List.of("Whitelist + magic bytes", "Tên file UUID, đuôi do server quyết định",
                        "Lưu ngoài webroot", "Giới hạn 2 MB và tối đa 50 file",
                        "Servlet tải về: attachment, nosniff, CSP sandbox, Content-Type đã xác minh"),
                List.of("Không còn lỗi trong phạm vi lab này. Production nên thêm: quét virus, "
                        + "xác thực người dùng, phục vụ từ domain riêng (Fix 4 trong lab)."),
                withBase(a, base), true);
    }

    private static List<Attack> withBase(List<Attack> in, String base) {
        List<Attack> out = new ArrayList<>();
        for (Attack x : in) {
            out.add(new Attack(x.getTitle(), x.getSteps(),
                    x.getCommand() == null ? null : x.getCommand().replace("{BASE}", base),
                    x.getSample(), x.getExpected().replace("{BASE}", base)));
        }
        return out;
    }
}

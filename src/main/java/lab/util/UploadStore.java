package lab.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;
import jakarta.servlet.ServletContext;

/** Nơi lưu file của từng level + các hàm liệt kê / xoá / metadata. */
public final class UploadStore {

    /** Level 5: tối đa số file lưu được (chống làm đầy ổ đĩa bằng nhiều file nhỏ). */
    public static final int MAX_FILES_LEVEL5 = 50;

    private UploadStore() {
    }

    // ---------- Level 1-4: thư mục NẰM TRONG webroot (/uploads/levelN) ----------

    public static Path webDir(ServletContext ctx, int level) throws IOException {
        String real = ctx.getRealPath("/uploads/level" + level);
        if (real == null) {
            throw new IOException("Không có đường dẫn thật. Hãy deploy dạng exploded WAR (Tomcat mặc định).");
        }
        Path dir = Paths.get(real);
        Files.createDirectories(dir);
        return dir;
    }

    /**
     * Thanh chắn an toàn của LAB (không phải biện pháp bảo mật của app!):
     * ở Level 1-3 tên file chưa được lọc nên path traversal ghi được ra ngoài thư mục upload.
     * Để buổi demo không làm hỏng chính ứng dụng, chỉ cho ghi trong webroot và cấm WEB-INF, META-INF, index.jsp.
     */
    public static Path labGuard(ServletContext ctx, Path target) throws IOException {
        Path root = Paths.get(ctx.getRealPath("/")).toAbsolutePath().normalize();
        Path t = target.toAbsolutePath().normalize();
        boolean bad = !t.startsWith(root)
                || t.startsWith(root.resolve("WEB-INF"))
                || t.startsWith(root.resolve("META-INF"))
                || t.equals(root.resolve("index.jsp"))
                || Files.isDirectory(t);
        if (bad) {
            throw new IOException("Lab safety rail: chỉ cho ghi file trong webroot (không phải WEB-INF/index.jsp).");
        }
        return t;
    }

    /** Xoá file của level (và file pwned.html do demo path traversal tạo ra ở webroot). */
    public static void resetWeb(ServletContext ctx, int level) throws IOException {
        deleteFiles(webDir(ctx, level));
        Files.deleteIfExists(Paths.get(ctx.getRealPath("/")).resolve("pwned.html"));
        Files.deleteIfExists(Paths.get(ctx.getRealPath("/")).resolve("pwned.txt"));
    }

    public static List<FileView> listWeb(ServletContext ctx, int level) throws IOException {
        Path dir = webDir(ctx, level);
        List<FileView> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir)) {
            s.filter(Files::isRegularFile).sorted().forEach(p -> {
                String n = p.getFileName().toString();
                String url = ctx.getContextPath() + "/uploads/level" + level + "/"
                        + java.net.URLEncoder.encode(n, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
                out.add(new FileView(n, sizeOf(p), url, n));
            });
        }
        return out;
    }

    // ---------- Level 5: thư mục NGOÀI webroot ----------

    public static Path secureDir() throws IOException {
        String base = System.getProperty("lab.secureDir",
                System.getProperty("java.io.tmpdir") + java.io.File.separator + "upload-lab-secure");
        Path dir = Paths.get(base).resolve("level5").toAbsolutePath().normalize();
        Files.createDirectories(dir);
        return dir;
    }

    public static void writeMeta(Path dir, String id, String originalName, String type, String storedExt)
            throws IOException {
        Properties p = new Properties();
        p.setProperty("name", originalName);
        p.setProperty("type", type);
        p.setProperty("ext", storedExt);
        try (OutputStream out = Files.newOutputStream(dir.resolve(id + ".meta"))) {
            p.store(out, null);
        }
    }

    public static Properties readMeta(Path dir, String id) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(dir.resolve(id + ".meta"))) {
            p.load(in);
        }
        return p;
    }

    public static int countSecure(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) {
            return (int) s.filter(p -> p.toString().endsWith(".meta")).count();
        }
    }

    public static List<FileView> listSecure(ServletContext ctx) throws IOException {
        Path dir = secureDir();
        List<FileView> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir)) {
            s.filter(p -> p.toString().endsWith(".meta")).sorted().forEach(p -> {
                String fn = p.getFileName().toString();
                String id = fn.substring(0, fn.length() - ".meta".length());
                try {
                    Properties m = readMeta(dir, id);
                    Path data = dir.resolve(id + m.getProperty("ext"));
                    out.add(new FileView(m.getProperty("name"), sizeOf(data),
                            ctx.getContextPath() + "/download/level5?id=" + id, id + m.getProperty("ext")));
                } catch (IOException ignored) {
                    // meta hỏng thì bỏ qua dòng này
                }
            });
        }
        return out;
    }

    public static void resetSecure() throws IOException {
        deleteFiles(secureDir());
    }

    // ---------- helpers ----------

    private static long sizeOf(Path p) {
        try {
            return Files.size(p);
        } catch (IOException e) {
            return 0;
        }
    }

    private static void deleteFiles(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) {
            for (Path p : (Iterable<Path>) s.filter(Files::isRegularFile)::iterator) {
                Files.deleteIfExists(p);
            }
        }
    }
}

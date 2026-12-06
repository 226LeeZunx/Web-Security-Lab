# Lab 06 · Unrestricted File Upload (Java Servlet/JSP)

Web lab minh hoạ lỗ hổng **Unrestricted File Upload** qua **5 level**. Cùng một chức năng upload và xem file, mỗi level vá thêm một lớp lỗi, đến **Level 5 thì fix toàn bộ**. Mỗi level dùng một servlet upload riêng để dễ so sánh code.

> [!WARNING]
> Ứng dụng **cố ý chứa lỗ hổng** (XSS, chạy code JSP trên server, path traversal...).
> Chỉ chạy trên `localhost` cho mục đích học tập. **Không** deploy lên server public hoặc mở port ra mạng LAN/Internet.

---

## Mục lục

- [Công nghệ](#công-nghệ)
- [Yêu cầu](#yêu-cầu)
- [Cài đặt và chạy](#cài-đặt-và-chạy)
  - [Cách 1: Maven + Tomcat (dòng lệnh)](#cách-1-maven--tomcat-dòng-lệnh)
  - [Cách 2: Chạy trong IDE](#cách-2-chạy-trong-ide)
  - [Cách 3: Docker (tuỳ chọn)](#cách-3-docker-tuỳ-chọn)
- [Cấu hình](#cấu-hình)
- [Cách làm lab](#cách-làm-lab)
- [Lỗi nào được fix ở level nào](#lỗi-nào-được-fix-ở-level-nào)
- [Cấu trúc project](#cấu-trúc-project)
- [Xử lý sự cố](#xử-lý-sự-cố)
- [Về an toàn khi demo](#về-an-toàn-khi-demo)

---

## Công nghệ

| Thành phần | Phiên bản |
|---|---|
| Java | 17+ |
| Servlet API | Jakarta Servlet 6.0 (`jakarta.servlet.*`) |
| View | JSP + JSTL 3.0 |
| Build | Maven, đóng gói `.war` |
| Server | Apache Tomcat 10.1 hoặc 11 |

## Yêu cầu

| Công cụ | Ghi chú | Kiểm tra |
|---|---|---|
| **JDK 17+** | Temurin, Oracle JDK hoặc OpenJDK đều được | `java -version` |
| **Maven 3.8+** | Không cần nếu dùng IDE có sẵn Maven | `mvn -v` |
| **Tomcat 10.1 / 11** | ⚠️ Tomcat 9 trở xuống **không chạy được** (dùng `javax.*`), xem [Xử lý sự cố](#xử-lý-sự-cố) | |
| **curl** | Dùng cho một số bước tấn công (đổi filename, xem header) | `curl --version` |

> Trên **Windows PowerShell**, `curl` là alias của `Invoke-WebRequest`. Hãy gõ **`curl.exe`**. Trên Linux/macOS dùng `curl` bình thường.

---

## Cài đặt và chạy

### Clone project

```bash
git clone https://github.com/<username>/<repo>.git
cd <repo>/upload-lab
```

### Cách 1: Maven + Tomcat (dòng lệnh)

**Bước 1: Build file WAR**

```bash
mvn clean package
```

Kết quả: `target/upload-lab.war`

**Bước 2: Deploy vào Tomcat**

Copy file WAR vào thư mục `webapps` của Tomcat:

```bash
# Linux / macOS
cp target/upload-lab.war $CATALINA_HOME/webapps/

# Windows (PowerShell)
Copy-Item target\upload-lab.war C:\path\to\tomcat\webapps\
```

**Bước 3: Khởi động Tomcat**

```bash
# Linux / macOS
$CATALINA_HOME/bin/startup.sh

# Windows
C:\path\to\tomcat\bin\startup.bat
```

**Bước 4: Mở trình duyệt**

```
http://localhost:8080/upload-lab/
```

Tomcat sẽ tự giải nén WAR thành thư mục `webapps/upload-lab/` (deploy dạng **exploded**). Lab cần chế độ này, vì Level 1-4 lưu file vào `webapps/upload-lab/uploads/levelN`.

Dừng Tomcat bằng `shutdown.sh` / `shutdown.bat`.

### Cách 2: Chạy trong IDE

| IDE | Các bước |
|---|---|
| **IntelliJ IDEA (Ultimate)** | `File → Open` chọn thư mục `upload-lab` (nhận diện Maven tự động) → `Run → Edit Configurations → + → Tomcat Server → Local` → chọn Tomcat 10.1/11 → tab **Deployment** thêm artifact **`upload-lab:war exploded`** → đặt Application context là `/upload-lab` → Run |
| **Eclipse (Enterprise Java)** | `File → Import → Existing Maven Projects` → thêm Tomcat 10.1/11 ở tab **Servers** → chuột phải project → `Run As → Run on Server` |
| **NetBeans** | `File → Open Project` chọn `upload-lab` → `Tools → Servers` thêm Tomcat 10.1/11 → chuột phải project → **Run** |

> IntelliJ: chọn artifact **war exploded**, không chọn bản `war` thường, nếu không Level 1-4 sẽ báo lỗi "Không có đường dẫn thật".

### Cách 3: Docker (tuỳ chọn)

Không cần cài Tomcat. Sau khi `mvn clean package`:

```bash
docker run --rm -p 127.0.0.1:8080:8080 \
  -v "$(pwd)/target/upload-lab.war:/usr/local/tomcat/webapps/upload-lab.war" \
  tomcat:10.1-jdk17
```

Mở `http://localhost:8080/upload-lab/`. Đã bind vào `127.0.0.1` để không lộ ra mạng ngoài.

---

## Cấu hình

| Tham số | Mặc định | Ý nghĩa |
|---|---|---|
| `-Dlab.secureDir=<path>` | `<java.io.tmpdir>/upload-lab-secure` | Thư mục lưu file **Level 5** (ngoài webroot). File nằm trong `<path>/level5` |

Cách đặt tham số cho Tomcat: tạo file `bin/setenv.sh` (hoặc `bin/setenv.bat` trên Windows):

```bash
# setenv.sh
export CATALINA_OPTS="$CATALINA_OPTS -Dlab.secureDir=/home/me/upload-lab-data"
```

```bat
:: setenv.bat
set CATALINA_OPTS=%CATALINA_OPTS% -Dlab.secureDir=D:\upload-lab-data
```

Muốn đổi port hoặc context path thì chỉnh `conf/server.xml` của Tomcat, hoặc đổi tên file WAR (vd. `ROOT.war` để chạy ở `/`).

---

## Cách làm lab

1. Mở trang chủ để xem **ma trận lỗ hổng** và danh sách 5 level.
2. Vào từng level. Mỗi trang có sẵn:
   - Form upload
   - Danh sách file đã upload (nút **Mở file** / **Tải về**)
   - Đoạn code chính của level
   - Các bước tấn công, **file mẫu để tải** và **lệnh curl** kèm kết quả mong đợi
3. Bấm **"Xoá hết file"** để reset level và làm lại từ đầu.

### File mẫu

File mẫu được tải ngay trên trang level (qua `/sample?f=<tên>`):

| File | Dùng để |
|---|---|
| `evil.html` | XSS qua file HTML |
| `evil.svg` | XSS qua SVG chứa JavaScript |
| `proof.jsp` | Chứng minh Tomcat chạy code upload lên (in ra phiên bản Java, user, giờ server) |
| `proof.jspx` | Bypass blacklist (JSP dạng XML) |
| `fake.png` | HTML đổi đuôi thành `.png` (giả mạo kiểu file) |
| `polyglot.gif` | Có magic bytes GIF hợp lệ nhưng chứa HTML phía sau |
| `hello.txt` | Test ghi đè file, path traversal |
| `ok.png`, `ok.pdf` | File hợp lệ |

### Kịch bản theo từng level

| Level | Phòng thủ | Thử tấn công | Kết quả |
|---|---|---|---|
| **1** | Không có | `evil.html`, `proof.jsp`, upload `hello.txt` 2 lần, curl đổi filename `../../pwned.html` | Tất cả đều thành công |
| **2** | Blacklist đuôi `.jsp .php .exe .sh .bat` | `proof.jsp` → `proof.jspx`, `evil.html` | `.jsp` bị chặn nhưng `.jspx` vẫn chạy |
| **3** | Whitelist đuôi + kiểm tra `Content-Type` | `evil.svg`, `fake.png` | SVG vẫn XSS, file giả mạo vẫn lọt |
| **4** | Whitelist chặt + magic bytes + `basename()` + giới hạn 2 MB | `polyglot.gif`, upload trùng tên, `curl -I` | Polyglot lọt, vẫn ghi đè, thiếu security header |
| **5** | UUID + lưu ngoài webroot + tối đa 50 file + header an toàn | Lặp lại mọi tấn công | Tất cả thất bại |

Ví dụ lệnh path traversal (Level 1, chạy trong thư mục có `evil.html`):

```bash
curl.exe -F "file=@evil.html;filename=../../pwned.html" http://localhost:8080/upload-lab/upload/level1
# → file xuất hiện tại http://localhost:8080/upload-lab/pwned.html
```

Ví dụ kiểm tra header (Level 4 và Level 5):

```bash
curl.exe -I http://localhost:8080/upload-lab/uploads/level4/ok.png
curl.exe -I "http://localhost:8080/upload-lab/download/level5?id=<uuid>"
```

Tạo file lớn để test giới hạn dung lượng:

```bash
# Windows
fsutil file createnew big.png 3145728
# Linux / macOS
head -c 3M /dev/zero > big.png
```

---

## Lỗi nào được fix ở level nào

| Lỗ hổng | L1 | L2 | L3 | L4 | L5 |
|---|:-:|:-:|:-:|:-:|:-:|
| Chạy code server (`.jsp` / `.jspx`) | ❌ | ⚠️ `.jspx` lọt | ✅ | ✅ | ✅ |
| XSS qua HTML / SVG | ❌ | ❌ | ⚠️ SVG lọt | ✅ | ✅ |
| Giả mạo kiểu file | ❌ | ❌ | ❌ | ✅ | ✅ |
| Path traversal (`../`) | ❌ | ❌ | ❌ | ✅ | ✅ |
| Ghi đè file trùng tên | ❌ | ❌ | ❌ | ❌ | ✅ |
| Không giới hạn dung lượng / số file | ❌ | ❌ | ❌ | ⚠️ | ✅ |
| File nằm trong webroot | ❌ | ❌ | ❌ | ❌ | ✅ |
| Thiếu header an toàn | ❌ | ❌ | ❌ | ❌ | ✅ |

❌ còn lỗi · ⚠️ fix một phần · ✅ đã fix

Tương ứng các fix trong đề lab:

| Fix | Áp dụng ở |
|---|---|
| Fix 1: Whitelist | L2 → L3 |
| Fix 2: Magic bytes | L4 |
| Fix 3: Đổi tên UUID | L5 |
| Fix 4: Domain riêng cho file upload | Mô phỏng bằng header `Content-Security-Policy: sandbox` (localhost không tách origin được) |
| Fix 5: Giới hạn dung lượng | L4 |
| Fix 6: Lưu ngoài webroot + header an toàn | L5 |

---

## Cấu trúc project

```
upload-lab/
├── pom.xml
└── src/main
    ├── java/lab
    │   ├── servlet/
    │   │   ├── Level1UploadServlet.java     POST /upload/level1    không kiểm tra gì
    │   │   ├── Level2UploadServlet.java     POST /upload/level2    blacklist đuôi file
    │   │   ├── Level3UploadServlet.java     POST /upload/level3    whitelist + Content-Type
    │   │   ├── Level4UploadServlet.java     POST /upload/level4    magic bytes + basename + 2 MB
    │   │   ├── Level5UploadServlet.java     POST /upload/level5    UUID + ngoài webroot + hạn mức
    │   │   ├── Level5DownloadServlet.java   GET  /download/level5  tải file an toàn
    │   │   ├── HomeServlet.java             GET  /home             trang chủ
    │   │   ├── LevelPageServlet.java        GET  /level?n=1..5     trang từng level
    │   │   ├── SampleServlet.java           GET  /sample?f=...     tải file mẫu
    │   │   └── ResetServlet.java            POST /reset            xoá file demo
    │   ├── util/
    │   │   ├── FileRules.java     blacklist, whitelist, magic bytes, basename
    │   │   ├── UploadStore.java   nơi lưu file, metadata, lab safety rail
    │   │   ├── Flash.java         thông báo giữa các request
    │   │   └── FileView.java
    │   └── model/
    │       ├── LevelInfo.java     nội dung + kịch bản tấn công từng level
    │       ├── Attack.java
    │       └── Vuln.java
    ├── resources/samples/         file mẫu (evil.html, proof.jsp, ...)
    └── webapp/
        ├── index.jsp              chuyển hướng về /home
        ├── assets/lab.css
        └── WEB-INF/
            ├── web.xml
            └── views/             home.jsp, level.jsp, header.jspf
```

### Nơi lưu file upload

| Level | Thư mục | Truy cập trực tiếp qua URL? |
|---|---|---|
| 1-4 | `<webapp>/uploads/levelN/` (trong webroot) | Có: `/upload-lab/uploads/levelN/<tên>` |
| 5 | `<lab.secureDir>/level5/` (ngoài webroot) | Không, chỉ qua `/download/level5?id=<uuid>` |

---

## Xử lý sự cố

| Triệu chứng | Nguyên nhân / cách sửa |
|---|---|
| `404` khi mở `/upload-lab/` | WAR chưa deploy xong, hoặc sai context path. Kiểm tra `webapps/` và `logs/catalina.*.log` |
| `ClassNotFoundException: jakarta.servlet...` hoặc lỗi servlet không load | Đang dùng **Tomcat 9** trở xuống. Nâng lên Tomcat 10.1/11, hoặc xem mục Tomcat 9 bên dưới |
| `UnsupportedClassVersionError` | Tomcat đang chạy bằng JDK < 17. Đặt `JAVA_HOME` trỏ tới JDK 17+ |
| Level 1-4 báo *"Không có đường dẫn thật. Hãy deploy dạng exploded WAR"* | Server không giải nén WAR. Bật `unpackWARs="true"` trong `server.xml` (mặc định đã bật), hoặc chọn artifact **war exploded** trong IDE |
| Port 8080 bị chiếm | Đổi `port="8080"` trong `conf/server.xml`, hoặc tắt chương trình đang dùng port đó |
| `curl` trên PowerShell báo lỗi tham số `-F` | Dùng `curl.exe` thay vì `curl` |
| `proof.jsp` hiển thị code thay vì chạy | Bạn đang ở Level ≥ 3 (bị chặn), hoặc mở file bằng nút **Tải về** chứ không phải **Mở file** |
| Lab báo *"Lab safety rail..."* | Bình thường: path traversal bị giới hạn trong webroot để demo không phá app. Xem [Về an toàn khi demo](#về-an-toàn-khi-demo) |

### Chạy trên Tomcat 9 (`javax.*`)

Cần sửa 3 chỗ:

1. Trong code: thay `jakarta.servlet` bằng `javax.servlet`.
2. Trong `pom.xml`: đổi dependency sang `javax.servlet:javax.servlet-api:4.0.1` (scope `provided`) và `javax.servlet:jstl:1.2`.
3. Trong JSP: đổi taglib thành `http://java.sun.com/jsp/jstl/core`.

---

## Về an toàn khi demo

- `proof.jsp` chỉ in ra phiên bản Java, tên user và giờ server. **Không** chạy lệnh hệ thống.
- File mẫu được phục vụ qua `SampleServlet` dạng `attachment` và không nằm trong webroot, nên bấm tải sẽ không làm Tomcat chạy file.
- Level 1-3 có **lab safety rail** (`UploadStore.labGuard`): path traversal chỉ ghi được trong webroot, không đụng `WEB-INF`, `META-INF`, `index.jsp`. Đây là lớp bảo vệ cho buổi demo, **không** phải một fix của lab.
- Level 5 vẫn chưa phải giải pháp đầy đủ cho production. Thực tế nên thêm quét virus, xác thực người dùng và phục vụ file từ domain riêng.

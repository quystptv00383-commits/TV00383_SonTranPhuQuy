# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

> Sinh viên: **Sơn Trần Phú Quý — TV00383**. Công cụ AI: **Claude Code (Claude Opus 5.5)**, có quyền đọc repo và chạy Maven. Ngày: 2026-12-11.
> Ghi chú trung thực: các mục ghi **"(SV bổ sung)"** là phần sinh viên tự ghi thêm ảnh chụp/ý kiến riêng khi bảo vệ.

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm chứng hệ thống Library Mini đúng với `BUSINESS_RULES.md`; phát hiện và báo cáo sai lệch (không sửa `src/main/`).
- **Phạm vi kiểm thử:** `AuthService`, `BookService`, `BorrowFeeService` (JUnit 5); `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet` (TestNG + Mockito); Luồng E2E `login.jsp`, `register.jsp`, `books.jsp` (Selenium POM).
- **Ngoài phạm vi:** hiệu năng, bảo mật nâng cao (SQLi/XSS), đa trình duyệt (chỉ Chrome).
- **Công cụ / Môi trường:** Java 17+ (chạy thật với JDK 21), Maven 3.9, Embedded Tomcat 10.1, JUnit 5.11, TestNG 7.10, Mockito 5.14, Selenium 4.27, ExtentReports 5.1, Chrome/Headless Chrome, GitHub Actions.
- **Kỹ thuật thiết kế:** phân vùng tương đương, giá trị biên (6/7, 13/14, 29/30 ngày; 99.999/100.000; mã 3/15 ký tự; title 2/100; price 0/1/1.000.000/1.000.001; copies -1/0/1000/1001), negative test.
- **Chiến lược dữ liệu test:**
  - JUnit/TestNG: `@BeforeEach` / `@BeforeMethod(alwaysRun = true)` gọi `DataStore.getInstance().reset()` → mỗi test độc lập.
  - Selenium: dữ liệu động `se_<6 số>`, mã sách `BK-<6 số>` (đúng `^[A-Z0-9-]{3,15}$`) → chạy lại nhiều lần không trùng dữ liệu RAM; test Sửa/Xóa tự tạo sách riêng.
- **Tiêu chí Pass/Fail:** TC Pass khi kết quả thực tế khớp `BUSINESS_RULES.md`; Fail khi lệch → ghi Bug Report. Hoàn thành khi ≥ 28 TC (đạt 59), đủ report (Surefire, TestNG HTML, Extent + screenshot), CI chạy tự động và upload Artifacts.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  ```text
  https://github.com/tqbinh1268/SourceTest261211C4.git đọc và làm bài cho tôi ... theo yêu cầu và hướng dẫn đầy đủ
  [AI tự nạp ngữ cảnh (RAG): README.md, BUSINESS_RULES.md, testcase.md, AI_EVIDENCE.md, pom.xml, toàn bộ src/main/]
  ```
- **Kết quả AI:** đối chiếu từng quy tắc với code và đặt TC ngay tại điểm khác biệt:
  - BR-FEE-03 tính ngưỡng trên `afterDuration`, code dùng `subtotal` → TC_JU_05/06 chọn `10000 × 10 ngày` (subtotal 100.000 nhưng afterDuration 95.000).
  - BR-BOOK-01 yêu cầu đăng nhập cho cả `POST /books` → TC_NG_15.
  - `books.jsp` gửi `bookId`, servlet đọc `id` → TC_NG_16, TC_SE_12.
- **Hiệu chỉnh:** gom các giá trị biên vào `@ParameterizedTest` (30 TC JUnit, 82 lượt chạy). **(SV bổ sung)** các TC em tự thêm/sửa và lý do.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** "Viết JUnit 5 cho `AuthService`, `BookService`, `BorrowFeeService` theo các TC đã thiết kế, dùng `@ParameterizedTest`, `@BeforeEach` gọi `DataStore.getInstance().reset()`."
- **Kết quả AI & Hiệu chỉnh:** 3 class `BorrowFeeServiceTest`, `AuthServiceTest`, `BookServiceTest`. Theo đặc tả, `login` trả về **`null`** khi sai (không ném lỗi) nên dùng `assertNull`; chỉ tài khoản khóa mới `assertThrows(IllegalStateException)`. Kết quả: 82 lượt chạy, 80 Pass, 2 Fail (BUG-01).

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** "Viết TestNG cho 4 servlet, mock `HttpServletRequest/Response/HttpSession/RequestDispatcher`, ít nhất 3 TC group `smoke`, xuất Extent Report."
- **Kết quả AI & Hiệu chỉnh:**
  - Lớp cha `ServletTestBase` tạo mock + `reset()` chung; 4 class `*ServletTestNG` (16 TC, 6 smoke).
  - **Quyết định quan trọng:** `pom.xml` có profile `testng-groups` — khi chạy `-Dgroups=smoke` nó **bỏ qua `testng.xml`** (`suiteXmlFiles combine.self="override"`). Nếu khai báo listener Extent trong `testng.xml` thì lúc chạy smoke sẽ mất report → dùng `@Listeners(ExtentTestNGListener.class)` trên `ServletTestBase` để cả 2 cách chạy đều có Extent Report.
  - `@BeforeMethod(alwaysRun = true)` để khi lọc group smoke, hàm setup vẫn chạy (nếu không mock bị `null`).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:** "Viết Selenium 4 + JUnit 5 theo POM (`pages/`, `tests/`) dựa trên bảng ID HTML trong BUSINESS_RULES mục 5; screenshot + Extent cho mỗi test; dữ liệu động `BK-<6 số>`."
- **Kết quả AI & Hiệu chỉnh:**
  - `BasePage`, `LoginPage`, `RegisterPage`, `BookPage`; `BaseSeleniumTest` tự gọi `AppServer.createAndStart(8080)` nếu cổng trống, tắt Password Manager của Chrome, chụp screenshot sau mọi test.
  - `#btn-edit-{id}` chỉ chạy JavaScript (không tải lại trang) → `clickEdit` chờ `#book-id` có giá trị, **không** dùng hàm chờ reload như các nút submit.
  - `clickAndWaitReload` bắt mọi `WebDriverException` khi kiểm tra trang cũ (Chrome mới báo "Node does not belong to the document" thay vì StaleElement) rồi chờ `document.readyState == complete`.
  - `uniq()` dùng `String.format("%06d", ...)` để mã luôn đủ 6 số.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Debug thực tế:** lần chạy Selenium đầu, lớp `BookSeleniumTest` mất ~315 s dù từng test chỉ 1–3 s → AI đọc thời gian từng testcase trong `TEST-*.xml`, kết luận chậm ở bước khởi tạo (tải chromedriver lần đầu); chạy lại cả bộ còn 36 s.
- **Debug CI (stack trace/log → AI phân tích):** lần push đầu, job `selenium` đỏ ngay bước *Start AppServer*; log lặp lại `WARNING: Servlet [jsp] is currently unavailable`. AI phân tích: `mvn exec:java` chạy app **chung JVM với Maven** (classloader riêng của plugin) nên Jasper không khởi tạo được servlet JSP → `/login` không bao giờ trả 200. Cách sửa: lấy classpath bằng `dependency:build-classpath` rồi chạy `java -cp ... com.demo.AppServer` ở JVM riêng. Đã thử trên máy (`/login` = 200, Selenium 12/13 như mong đợi) trước khi push lại.
- **GitHub Actions** (`.github/workflows/tests.yml`):

  | Phần | Giải thích |
  | :--- | :--- |
  | `on: push / pull_request / workflow_dispatch` | Tự chạy khi push/PR vào `main`; chạy tay được với tùy chọn `smoke_only` |
  | `setup-java` + `cache: maven` | JDK 17 Temurin, cache thư viện Maven |
  | Job `testng-smoke` | `mvn test -Ptestng -Dgroups=smoke` |
  | Job `selenium` | Khởi chạy nền `AppServer` bằng JVM riêng (`java -cp target/classes:<classpath> com.demo.AppServer &`), chờ `/login` trả 200, rồi `mvn test -Pselenium -Dheadless=true` (Chrome `--headless=new`) |
  | `if: always()` + `upload-artifact@v4` | Luôn upload `target/surefire-reports`, `target/extent-reports`, `target/screenshots` kể cả khi test fail |

- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **BUG-01** — `BorrowFeeService`: điều kiện `STUDENT10`/`VIP20` dùng `subtotal` thay vì `afterDuration` (TC_JU_05: mong đợi 95.000, thực tế 85.500; TC_JU_06: mong đợi 190.000, thực tế 152.000).
  2. **BUG-02** — `BookServlet.doPost` không kiểm tra đăng nhập: người chưa đăng nhập vẫn thêm được sách (TC_NG_15).
  3. **BUG-03** — `books.jsp` gửi `bookId`, servlet đọc `id` → chức năng Sửa bị xử lý thành Thêm mới (TC_NG_16, TC_SE_12).
- **AI Code Review & quyết định tiếp thu:**

  | Đề xuất | Quyết định | Lý do |
  | :--- | :--- | :--- |
  | Sửa 3 bug trong `src/main` cho test xanh | Không | Đề cấm sửa code DEV; chỉ báo cáo |
  | `Thread.sleep` chờ trang | Không | Dễ chập chờn; dùng `WebDriverWait` |
  | `-Dmaven.test.failure.ignore` cho CI xanh | Không | Che mất bug; giữ đỏ để phản ánh đúng |
  | 1 ChromeDriver/class + xóa cookie mỗi test | Có | Nhanh, vẫn tách phiên |
  | `@Listeners` thay vì khai báo trong `testng.xml` | Có | Có Extent cả khi chạy group smoke |

  **(SV bổ sung)** ý kiến riêng về từng đề xuất.

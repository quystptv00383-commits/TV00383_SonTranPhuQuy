# Danh sách Test Case — Library Mini (SOF309)

> Sinh viên: **Sơn Trần Phú Quý — TV00383**. Thiết kế bằng **Gen AI + RAG** (ngữ cảnh `BUSINESS_RULES.md`), áp dụng phân vùng tương đương, giá trị biên, negative test.
> Kết quả là **kết quả chạy thật** (JDK 21, Maven 3.9, Chrome headless). **Không sửa `src/main/`**. Mọi TC `Fail` đều do bug của hệ thống (mục 5).

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Pass | Fail | Ghi chú |
| :--- | :---: | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **30 TC** (82 lượt chạy nhờ `@ParameterizedTest`) | 28 | 2 | Service & Phân vùng/Giá trị biên |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **16 TC** (6 `smoke`) | 14 | 2 | Servlet + Mockito |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **13 TC** (Register 3, Login 5, CRUD + Search 5) | 12 | 1 | E2E UI + Screenshot |
| **Tổng cộng** | **≥ 28** | **59 TC** | **54** | **5** | |

---

## 2. JUnit 5 Test Cases (`AuthService`, `BookService`, `BorrowFeeService`)
*Lệnh: `mvn test -Pjunit`. Class: `BorrowFeeServiceTest`, `AuthServiceTest`, `BookServiceTest`.*

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Giảm theo thời lượng tại biên 6/7/13/14/29/30 ngày | `rate=10000`, `days` = 6, 7, 13, 14, 29, 30 | 60000, 66500, 123500, 126000, 261000, 255000 | Đúng như Expected | Pass |
| TC_JU_02 | `memberCode` null / rỗng / khoảng trắng | `10000, 6, null / "" / "   "` | 60000 (không giảm thêm) | 60000 | Pass |
| TC_JU_03 | STUDENT10 / VIP20 hợp lệ, trần giảm, chuẩn hóa mã | `20000,6,STUDENT10`; `100000,5,STUDENT10`; `50000,5,VIP20`; `200000,5,VIP20`; `20000,6," student10 "` | 108000; 470000 (trần 30k); 200000; 920000 (trần 80k); 108000 | Đúng như Expected | Pass |
| TC_JU_04 | Dưới ngưỡng áp mã | `99999,1,STUDENT10`; `199999,1,VIP20` | 99999; 199999 | Đúng như Expected | Pass |
| TC_JU_05 | STUDENT10: subtotal 100.000 nhưng afterDuration 95.000 | `10000, 10, STUDENT10` | 95000 (không đủ ngưỡng) | **85500** | **Fail – BUG-01** |
| TC_JU_06 | VIP20: subtotal 200.000 nhưng afterDuration 190.000 | `20000, 10, VIP20` | 190000 (không đủ ngưỡng) | **152000** | **Fail – BUG-01** |
| TC_JU_07 | `dailyRate` không hợp lệ | 0, -1, 1000001, NaN | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_08 | `days` không hợp lệ | 0, 366 | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_09 | Biên trên hợp lệ | `1000000,1`; `1000,365` | 1000000; 310250 | Đúng như Expected | Pass |
| TC_JU_10 | Mã thành viên không hợp lệ | `memberCode="ABC"` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_11 | Đăng nhập hợp lệ (username không phân biệt hoa/thường, có trim) | `admin`, `ADMIN`, `"  admin  "` / `Admin123` | Trả về `User` role `ADMIN` | Đúng như Expected | Pass |
| TC_JU_12 | Sai mật khẩu / user không tồn tại | `admin/admin123`, `admin/Admin1234`, `ghost/Ghost123` | `null` | `null` | Pass |
| TC_JU_13 | Username/password null hoặc rỗng | `null`, `""`, `"   "`; password `null`, `""` | `null` | `null` | Pass |
| TC_JU_14 | Tài khoản bị khóa | `locked / Locked123` | `IllegalStateException("Tài khoản đã bị khóa")` | Đúng như Expected | Pass |
| TC_JU_15 | `isValidPassword` biên hợp lệ 6 / 32 ký tự | `abc123`, chuỗi 32 ký tự | `true` | `true` | Pass |
| TC_JU_16 | `isValidPassword` không hợp lệ | 5 ký tự, 33 ký tự, chỉ chữ, chỉ số, có khoảng trắng, `null` | `false` | `false` | Pass |
| TC_JU_17 | Đăng ký hợp lệ (username biên 3 ký tự) | `abc, abc@mail.com, Pass123, Pass123` | User mới `role=USER`, `active=true` | Đúng như Expected | Pass |
| TC_JU_18 | Username sai | `ab`, 21 ký tự, `user-name`, `null` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_19 | Username / email trùng (khác hoa/thường) | `ADMIN`; `ADMIN@LIBRARY.LOCAL` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_20 | Email sai định dạng | `newuser.mail.com` | `"Email không đúng định dạng"` | Đúng như Expected | Pass |
| TC_JU_21 | Mật khẩu yếu / confirm sai / confirm null | `abcdef`; `Pass123/Pass124`; `Pass123/null` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_22 | Thêm sách hợp lệ, chuẩn hóa mã | `" bk-100 ", Domain-Driven Design, 25000, 4, Architecture` | Mã `BK-100`, id `6`, tổng 6 sách | Đúng như Expected | Pass |
| TC_JU_23 | Thêm sách trùng mã (khác hoa/thường) | `bk-001` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_24 | Mã sách không hợp lệ | `null`, `""`, `AB`, 16 ký tự, `BK_01` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_25 | Biên hợp lệ | code 3/15, title 2/100, price 1 / 1.000.000, copies 0 / 1000, category 2/50 | Tạo thành công | Tạo thành công | Pass |
| TC_JU_26 | Biên không hợp lệ | title 1/101, price 0 / 1.000.001, copies -1 / 1001, category 1/51 | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_27 | Cập nhật giữ nguyên mã của chính mình | `id=1, bk-001, Clean Code 2nd, 17000, 12` | Cập nhật thành công | Đúng như Expected | Pass |
| TC_JU_28 | Cập nhật sang mã sách khác / id không tồn tại | `id=1, BK-002`; `id=999` | `IllegalArgumentException` | Ném exception | Pass |
| TC_JU_29 | Xóa id tồn tại / không tồn tại | `delete(4)`; `delete(999)` | Bị xóa; `IllegalArgumentException` | Đúng như Expected | Pass |
| TC_JU_30 | Tìm kiếm code/title/category, không phân biệt hoa/thường | `bk-003`→1, `SOFTWARE`→3, `patterns`→1, `khongco`→0, `"   "`→5 | Đúng số kết quả | Đúng như Expected | Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet`)
*Mock `HttpServletRequest/Response/HttpSession/RequestDispatcher` (Mockito). Lệnh: `mvn test -Ptestng`; chỉ smoke: `mvn test -Ptestng -Dgroups=smoke` (**6/6 Pass**).*

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward `/WEB-INF/views/login.jsp` | Đúng | Pass |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | session có `currentUser` | `sendRedirect("/books")` | Đúng | Pass |
| TC_NG_03 | `smoke` | `LoginServlet.doPost` hợp lệ | `admin / Admin123` | `session.setAttribute("currentUser")`, redirect `/books` | Đúng | Pass |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai mật khẩu | `admin / Sai123` | `error="Tên đăng nhập hoặc mật khẩu không đúng"`, forward | Đúng | Pass |
| TC_NG_05 | `regression` | `LoginServlet.doPost` tài khoản khóa | `locked / Locked123` | `error="Tài khoản đã bị khóa"`, không tạo session | Đúng | Pass |
| TC_NG_06 | `smoke` | `RegisterServlet.doPost` hợp lệ | `tester01, tester01@mail.com, Test123 x2` | `success`, forward `login.jsp`, user được tạo | Đúng | Pass |
| TC_NG_07 | `regression` | `RegisterServlet.doPost` username trùng | `student, khac@mail.com` | `error="Tên đăng nhập đã tồn tại"`, giữ `username`/`email`, forward `register.jsp` | Đúng | Pass |
| TC_NG_08 | `smoke` | `LogoutServlet.doGet` có session | session có `currentUser` | `session.invalidate()`, redirect `/login` | Đúng | Pass |
| TC_NG_09 | `regression` | `LogoutServlet.doPost` không có session | `session == null` | Không invalidate, redirect `/login` | Đúng | Pass |
| TC_NG_10 | `smoke` | `BookServlet.doGet` chưa đăng nhập | `session == null` | `sendRedirect("/login")` | Đúng | Pass |
| TC_NG_11 | `smoke` | `BookServlet.doGet` tìm `testing` khi đã đăng nhập | `keyword=testing` | `books` có 1 phần tử, forward `books.jsp` | Đúng | Pass |
| TC_NG_12 | `regression` | `BookServlet.doPost` thêm sách hợp lệ | `bk-100, Domain-Driven Design, 25000, 4` | `success="Thêm sách mới thành công"`, có `BK-100` | Đúng | Pass |
| TC_NG_13 | `regression` | `BookServlet.doPost` giá không phải số | `price=abc` | `error="Giá mượn và số lượng phải là số hợp lệ"` | Đúng | Pass |
| TC_NG_14 | `regression` | `BookServlet.doPost` xóa id không tồn tại | `action=delete, id=999` | `error="Không tìm thấy sách với ID: 999"` | Đúng | Pass |
| TC_NG_15 | `regression` | `BookServlet.doPost` khi **chưa đăng nhập** (BR-BOOK-01) | `session == null`, form `BK-102` hợp lệ | `sendRedirect("/login")`, không thêm sách | Không redirect, **sách BK-102 bị thêm** | **Fail – BUG-02** |
| TC_NG_16 | `regression` | `BookServlet.doPost` cập nhật với field `bookId` (tên field thật của `books.jsp`) | `bookId=1, BK-001, Clean Code 2nd` | `success="Cập nhật sách thành công"` | Bị coi là thêm mới → `error="Mã sách đã tồn tại: BK-001"` | **Fail – BUG-03** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `books.jsp`)
*POM: `selenium/pages/*Page.java` + `selenium/tests/*SeleniumTest.java`. Test tự bật `AppServer` nếu cổng 8080 trống. Dữ liệu động: username `se_<6 số>`, mã sách `BK-<6 số>`. Lệnh: `mvn test -Pselenium` (`-Dheadless=false` để xem Chrome).*

| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký thành công | Mở `/register`, nhập `se_<6 số>`, email, `Test123` x2, bấm `#btn-register` | Hiện trang đăng nhập, `#success-msg` = "Đăng ký thành công! Vui lòng đăng nhập." | Đúng | Pass |
| TC_SE_02 | Đăng ký – xác nhận mật khẩu sai | `Test123` / `Test999` → `#btn-register` | `#error-msg` = "Xác nhận mật khẩu không khớp" | Đúng | Pass |
| TC_SE_03 | Đăng ký – username trùng | `admin` → `#btn-register` | `#error-msg` = "Tên đăng nhập đã tồn tại" | Đúng | Pass |
| TC_SE_04 | Đăng nhập thành công trên trình duyệt | Nhập `admin` / `Admin123` → bấm `#btn-login` | Chuyển `/books`, `#welcome-user` = "Xin chào, admin" | Đúng | Pass |
| TC_SE_05 | Đăng nhập sai mật khẩu | `admin` / `Sai123` | `#error-msg` = "Tên đăng nhập hoặc mật khẩu không đúng" | Đúng | Pass |
| TC_SE_06 | Đăng nhập tài khoản bị khóa | `locked` / `Locked123` | `#error-msg` = "Tài khoản đã bị khóa" | Đúng | Pass |
| TC_SE_07 | Vào `/books` khi chưa đăng nhập | Xóa cookie, mở `/books` | Bị chuyển về `/login` | Đúng | Pass |
| TC_SE_08 | Đăng xuất | Đăng nhập `student`, bấm `#btn-logout`, mở lại `/books` | Về `/login`, không vào lại được `/books` | Đúng | Pass |
| TC_SE_09 | Thêm sách | Điền `#book-form` (`BK-<6 số>`, tên, 15000, 3, Selenium) → `#btn-save` | `#success-msg` = "Thêm sách mới thành công", có `tr[data-book-code]` mới | Đúng | Pass |
| TC_SE_10 | Thêm sách tên 1 ký tự | Tên `A` → `#btn-save` | `#error-msg` = "Tên sách phải từ 2–100 ký tự", không thêm | Đúng | Pass |
| TC_SE_11 | Tìm kiếm sách | `#search-input` = `testing` → `#btn-search` | Bảng chỉ còn `BK-003` | Đúng | Pass |
| TC_SE_12 | Sửa sách | Tạo sách, bấm `#btn-edit-{id}`, đổi tên → "Ten sau khi sua", `#btn-save` | `#success-msg` = "Cập nhật sách thành công", tên mới trong bảng | Không có `#success-msg`; form bị xử lý như thêm mới | **Fail – BUG-03** |
| TC_SE_13 | Xóa sách | Tạo sách, bấm `#btn-delete-{id}` | `#success-msg` = "Đã xóa sách thành công", dòng biến mất | Đúng | Pass |

Screenshot mọi TC: `target/screenshots/*.png`, đính kèm trong `target/extent-reports/selenium-report.html`.

---

## 5. Bug phát hiện (so với `BUSINESS_RULES.md`)
| Mã | Mức độ | Mô tả | Vị trí | TC phát hiện | Gợi ý sửa (cho DEV) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| BUG-01 | Major | Điều kiện áp `STUDENT10`/`VIP20` dùng `subtotal` thay vì `afterDuration` (sai BR-FEE-03). Mượn 10 ngày × 10.000 vẫn được giảm STUDENT10. | `BorrowFeeService.calculateFee` (`if (subtotal >= MIN_ORDER_...)`) | TC_JU_05, TC_JU_06 | Đổi thành `afterDuration >= MIN_ORDER_STUDENT / MIN_ORDER_VIP` |
| BUG-02 | Critical (bảo mật) | `doPost /books` không kiểm tra đăng nhập (sai BR-BOOK-01): người chưa đăng nhập vẫn thêm/sửa/xóa được sách. | `BookServlet.doPost` | TC_NG_15 | Thêm `if (!isAuthenticated(req)) { resp.sendRedirect(ctx + "/login"); return; }` đầu `doPost` |
| BUG-03 | Major | `books.jsp` gửi ID bằng field `bookId` nhưng servlet đọc `id` → **Sửa** luôn bị xử lý như **Thêm mới** (sai BR-BOOK-04). | `books.jsp` (`name="bookId"`) ↔ `BookServlet.doPost` (`getParameter("id")`) | TC_NG_16, TC_SE_12 | Thống nhất một tên field (servlet đọc `bookId`, hoặc JSP đổi `name="id"`) |

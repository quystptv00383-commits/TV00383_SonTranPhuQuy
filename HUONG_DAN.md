# HƯỚNG DẪN CHẠY & BẢNG BẢO VỆ — Library Mini (SOF309)

Sinh viên: **Sơn Trần Phú Quý — TV00383**

## 1. Mở trong IntelliJ
File → Open → chọn thư mục chứa `pom.xml` → Trust Project → SDK **JDK 17+**.

## 2. Chạy
| Việc | Lệnh | Kết quả thực tế |
| :--- | :--- | :--- |
| Ứng dụng | Chạy `main` trong `AppServer.java` hoặc `mvn compile exec:java` → http://localhost:8080 | — |
| JUnit 5 | `mvn test -Pjunit` | 82 lượt / 30 TC: 80 Pass, 2 Fail (BUG-01) |
| TestNG | `mvn test -Ptestng` | 16 TC: 14 Pass, 2 Fail (BUG-02, BUG-03) |
| TestNG smoke | `mvn test -Ptestng -Dgroups=smoke` | 6/6 Pass |
| Selenium | `mvn test -Pselenium` (thêm `-Dheadless=false` để xem Chrome) | 13 TC: 12 Pass, 1 Fail (BUG-03) |

`BUILD FAILURE` là đúng: test bắt được 3 bug thật của code DEV (xem `testcase.md` mục 5). Không sửa `src/main/`.

## 3. Report
| Bộ | File |
| :--- | :--- |
| JUnit | `target/surefire-reports/*.txt`, `TEST-*.xml` |
| TestNG | `target/surefire-reports/index.html`, `emailable-report.html`, `target/extent-reports/testng-report.html` |
| Selenium | `target/extent-reports/selenium-report.html` + ảnh `target/screenshots/` |
| CI | Tab **Actions** → lần chạy → **Artifacts** |

## 4. Bảng trình bày
| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | 30 TC (TC_JU_01–30) | 16 TC (TC_NG_01–16), 6 `smoke` | 13 TC: Register 3, Login 5, CRUD/Search 5 |
| **Các class đã code** | `BorrowFeeServiceTest`, `AuthServiceTest`, `BookServiceTest` | `ServletTestBase`, `LoginServletTestNG`, `RegisterServletTestNG`, `LogoutServletTestNG`, `BookServletTestNG`, `ExtentTestNGListener` + `testng.xml` | `BasePage`, `LoginPage`, `RegisterPage`, `BookPage` + `BaseSeleniumTest`, `RegisterSeleniumTest`, `LoginSeleniumTest`, `BookSeleniumTest` |
| **Kết quả & Report** | 80/82 Pass, Surefire | 14/16 Pass, smoke 6/6, TestNG HTML + Extent | 12/13 Pass, Extent + screenshot |

## 5. Nộp LMS
Nén project (bỏ `target/`, `.idea/`) thành `SonTranPhuQuy_TV00383_SOF309_Assignment.zip`.

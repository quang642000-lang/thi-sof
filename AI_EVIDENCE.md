# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm thử tự động toàn diện ứng dụng **Library Mini** trên 3 tầng (Service, Servlet, Web UI E2E) bám sát đặc tả chuẩn [BUSINESS_RULES.md](BUSINESS_RULES.md), phát hiện trung thực các lỗi tồn tại trong `src/main/` (tuyệt đối không sửa code DEV) và tích hợp chạy CI/CD trên GitHub Actions.
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5):** `AuthService` (`login`, `isValidPassword`, `register`), `BookService` (`create`, `update`, `delete`, `search`, `findAll`, `findById`), `BorrowFeeService` (`calculateFee`).
  - **Servlet Test (TestNG + Mockito):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet` (gắn nhóm `smoke` và `regression`).
  - **E2E UI Test (Selenium WebDriver POM):** 3 luồng giao diện `/register`, `/login` (`/logout`), `/books` (CRUD + Search + kiểm soát phiên).
- **Công cụ & Môi trường:**
  - **Ngôn ngữ & Build:** Java 17 (`maven.compiler.release=17`; thực thi local trên JDK 21.0.12, CI trên Temurin JDK 17), Apache Maven 3.9+, Embedded Tomcat 10.1.34.
  - **Thư viện Test & Report:** JUnit Jupiter 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium Java 4.27.0 (Chrome / `--headless=new`), ExtentReports 5.1.2, Maven Surefire 3.5.2.
  - **CI/CD:** GitHub Actions (`ubuntu-latest`).
- **Chiến lược dữ liệu test:**
  - **JUnit 5:** Gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập trạng thái RAM giữa các test; dùng `@ParameterizedTest` (`@MethodSource`, `@CsvSource`) cho phân vùng tương đương (EP), giá trị biên (BVA) và negative test.
  - **TestNG:** Mock toàn bộ `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và tầng `Service` bằng Mockito để test độc lập logic điều hướng/session của từng Servlet.
  - **Selenium:** Sinh dữ liệu động theo timestamp + biến đếm tăng dần (`uniqueUsername()`, `uniqueBookCode()` chuẩn `^[A-Z0-9-]{3,15}$`) để bộ test chạy lặp lại nhiều lần không lỗi trùng dữ liệu trên RAM của `AppServer`.
- **Tiêu chí Pass/Fail & Hoàn thành:**
  - Đạt tối thiểu 28 Test Case (thực tế: **36 Test Case** — 16 JUnit, 10 TestNG, 10 Selenium).
  - Một test case chỉ được đánh dấu `Pass` khi hành vi thực tế khớp 100% đặc tả `BUSINESS_RULES.md`. Các test case phát hiện sai khác với đặc tả phải được ghi nhận trung thực là `Fail` kèm bằng chứng (stack trace, Surefire/Extent Report, screenshot) và báo cáo đầy đủ.
  - Bộ `smoke` (`mvn test -Ptestng -Dgroups=smoke`) đạt **4/4 Pass** làm cổng kiểm tra nhanh trên CI.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (`testcase.md`)
- **Prompt đã dùng:**
  > "Đọc toàn bộ `BUSINESS_RULES.md` và mã nguồn `src/main/` (chỉ đọc, tuyệt đối không sửa `src/main/`). Áp dụng kỹ thuật phân vùng tương đương (EP), phân tích giá trị biên (BVA) và kiểm thử phủ định (Negative Test) để thiết kế tối thiểu 28 Test Case chia rõ 3 phần JUnit 5, TestNG (có nhóm `smoke`) và Selenium POM vào `testcase.md`, đồng thời đối soát xem `src/main/` có điểm nào sai khác với `BUSINESS_RULES.md` hay không."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Thiết kế được **36 Test Case** (`TC_JU_01`–`TC_JU_16`, `TC_NG_01`–`TC_NG_10`, `TC_SE_01`–`TC_SE_10`) bám sát từng mã quy tắc `BR-AUTH-*`, `BR-BOOK-*`, `BR-FEE-*` và phát hiện trước 3 vị trí code lệch đặc tả.
  - **Điểm sinh viên hiệu chỉnh:** Rà soát lại các form trên `login.jsp`, `register.jsp`, `books.jsp` đều có thuộc tính HTML5 `required` và `type="email"`/`type="number"`, nên chỉnh input các negative test UI dùng giá trị không rỗng (sai mật khẩu, confirmPassword lệch, mã sách trùng) để đi qua trình duyệt và kích hoạt đúng `#error-msg` từ Servlet; bổ sung dữ liệu động theo timestamp cho các case tạo user và tạo sách.

### Giai đoạn 2: Sinh code Test (JUnit 5, TestNG + Mockito, Selenium Page Object Model)
- **Prompt đã dùng:**
  > "Từ `testcase.md` và bảng selector ID trong `BUSINESS_RULES.md`, sinh các class test JUnit 5 trong `com.demo.junit`, các class TestNG + Mockito kèm `ExtentReportListener` trong `com.demo.testng`, và kiến trúc Selenium Page Object Model (`pages/`, `utils/`, `tests/`) trong `com.demo.selenium` có chụp screenshot cho mọi test case và tự khởi chạy `AppServer` nếu port 8080 chưa bật."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Tách rõ 3 Page Object (`LoginPage`, `RegisterPage`, `BooksPage`), dùng `@ParameterizedTest` cho JUnit 5 (16 TC chạy 54 bộ dữ liệu biên), tách listener TestNG không chứa chữ `Test` trong tên class (`ExtentReportListener`) để Maven Surefire pattern `**/testng/**/*Test*.java` không quét nhầm.
  - **Điểm sinh viên hiệu chỉnh:** Bổ sung class tiện ích `SlowMo.java` để trình duyệt chạy chậm có thể quan sát từng bước (`800ms`/bước) khi bảo vệ trực tiếp nhưng tự động về `0ms` khi chạy `-Dheadless=true` trên CI; kiểm tra và giữ nguyên bản 100% `src/main/` và `pom.xml`.

### Giai đoạn 3: Debug Stack Trace & Xử lý lỗi thực tế
- **Prompt đã dùng:**
  > "Phân tích log lỗi khi chạy Selenium `tcSe04_loginFailureWrongPasswordAndLockedAccount` bị `AssertionFailedError` ở dòng `assertTrue(loginPage.hasErrorMessage())` dù ảnh chụp màn hình vẫn hiện `#error-msg`; và giải thích lỗi `Mockito cannot mock class com.demo.service.AuthService` / `TypeTag :: UNKNOWN` khi chạy trên IntelliJ."
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  1. **Lỗi Race Condition trên `tcSe04`:** Kiểm tra screenshot thấy `#error-msg` thực sự xuất hiện, nguyên nhân là `LoginPage.hasErrorMessage()` gọi `!driver.findElements(errorMessage).isEmpty()` ngay lập tức trước khi response POST render xong. Đã sửa bằng `waitForAlertIfPresent()` dùng `WebDriverWait` + `ExpectedConditions.or(visibilityOf(error), visibilityOf(success))` trên cả `LoginPage` và `BooksPage`.
  2. **Lỗi IntelliJ chạy JDK 27 với Mockito 5.14.2 & Lombok:** Log Run của IntelliJ cho thấy IDE dùng `openjdk-27.0.1.1` nên Mockito không attach được inline agent và annotation processor của Lombok cũ lỗi `TypeTag :: UNKNOWN`. Sinh viên giữ nguyên `pom.xml` gốc (không sửa file đề), chuyển Project SDK / Run Configuration về JDK 21/17 và tắt Annotation Processing trong IntelliJ để chạy xanh cả trên IDE lẫn `mvn`.
  3. **Lỗi PowerShell tách tham số `-Dgroups=smoke`:** Trong Windows PowerShell 5.1 cần bọc ngoặc kép `"-Dgroups=smoke"` và thêm thư mục `bin` của Maven vào `User PATH`.

### Giai đoạn 4: Sinh & Giải thích file YAML GitHub Actions (`.github/workflows/ci.yml`)
- **Prompt đã dùng:**
  > "Tạo file `.github/workflows/ci.yml` cấu hình chuẩn Java 17 để chạy tự động trên GitHub Actions: chạy riêng `smoke` trước, chạy đủ JUnit 5, TestNG full, khởi chạy nền `AppServer` rồi chạy Selenium `--headless=new`, và gom toàn bộ Surefire Report, Extent Report, Screenshot vào GitHub Actions Artifacts không bị ghi đè lẫn nhau."
- **Giải thích kiến trúc workflow do sinh viên kiểm duyệt:**
  - Dùng `actions/setup-java@v4` với **Temurin JDK 17** để khớp `maven.compiler.release=17` và tương thích hoàn toàn với Mockito 5.14.2.
  - Bước `Run TestNG Smoke Group` chạy **nghiêm ngặt (không đặt `continue-on-error`)** để đảm bảo 4/4 `smoke` test luôn phải xanh.
  - Các bước JUnit 5, TestNG Full và Selenium dùng `continue-on-error: true` nhưng vẫn giữ `EXIT_CODE` và sao chép `target/surefire-reports` + `target/reports` ra các thư mục riêng (`ci-artifacts/testng-smoke`, `ci-artifacts/junit`, `ci-artifacts/testng-full`, `ci-artifacts/selenium`) ngay sau mỗi bước để tránh Surefire ghi đè báo cáo của bước trước.
  - Khởi chạy `AppServer` nền (`mvn -B compile exec:java &`), dùng vòng lặp `curl` đợi `/login` sẵn sàng tối đa 60s rồi mới chạy `mvn -B test -Pselenium -Dheadless=true`, kèm `trap "kill $SERVER_PID ..."` để dọn tiến trình sạch sẽ.
  - Bước `Upload Test Reports and Screenshots` gắn `if: always()` để luôn đính kèm đầy đủ báo cáo + ảnh PNG lên Artifact `sof309-test-reports-and-screenshots` ngay cả khi có test Fail do bug trong `src/main/`.

### Giai đoạn 5: AI Code Review, Quyết định tiếp thu & Đối soát Bug thực tế (`src/main/`)
- **Các quyết định tiếp thu & từ chối từ AI Code Review:**
  - **Tiếp thu:** Đưa `SlowMo` ra tiện ích riêng thay vì hardcode `Thread.sleep` trong test; bổ sung `ReportingExtension` dùng `AfterTestExecutionCallback` để chụp screenshot *trước* khi `@AfterEach` đóng trình duyệt (`driver.quit()`), đảm bảo ảnh chụp chính xác tại thời điểm lỗi/kết thúc.
  - **Từ chối:** Không chỉnh sửa `src/main/` để làm test "xanh giả" (tuân thủ nguyên tắc không sửa code DEV) và khôi phục nguyên bản `pom.xml` sau khi thử nghiệm loại trừ Lombok, giữ sạch hoàn toàn mã nguồn gốc.
- **Các bug thực tế phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug 1 — `BR-FEE-03` (`BorrowFeeService.java:31,35`):** Điều kiện áp mã `STUDENT10` (`>= 100_000`) và `VIP20` (`>= 200_000`) trong code đang kiểm tra theo `subtotal` (trước giảm thời lượng) thay vì `afterDuration` (sau giảm thời lượng). Phát hiện bởi `TC_JU_15` (`85_500.0` vs kỳ vọng `95_000.0`) và `TC_JU_16` (`144_000.0` vs kỳ vọng `180_000.0`).
  2. **Bug 2 — `BR-BOOK-01` (`BookServlet.java:46-86`):** Hàm `doPost` thiếu kiểm tra `isAuthenticated(req)`, cho phép request `POST /books` chưa đăng nhập vẫn thực thi xóa/thêm/sửa sách thay vì redirect về `/login`. Phát hiện bởi `TC_NG_10`.
  3. **Bug 3 — `BR-BOOK-04` (`books.jsp:52` & `BookServlet.java:57`):** Form sách trên `books.jsp` đặt `<input type="hidden" id="book-id" name="bookId" .../>`, trong khi `BookServlet.doPost` lại đọc `req.getParameter("id")`. Khi bấm nút Sửa và lưu, `id` luôn `null` nên servlet chạy nhầm vào nhánh `create()`, báo lỗi `#error-msg` *"Mã sách đã tồn tại"*. Phát hiện bởi `TC_SE_10`.

---

## Phần 3: Bảng tổng hợp trình bày / bảo vệ (Yêu cầu 6)

| Báo cáo / Trình bày | JUnit 5 | TestNG | Selenium WebDriver POM |
| :--- | :--- | :--- | :--- |
| **Testcase (`testcase.md`)** | **16 TC** (`TC_JU_01`–`TC_JU_16`, chạy 54 bộ dữ liệu EP/BVA/Negative) | **10 TC** (`TC_NG_01`–`TC_NG_10`: **4 `smoke`**, 6 `regression`) | **10 TC** (`TC_SE_01`–`TC_SE_10`: Register 2, Login/Logout 3, Books CRUD + Search 5) |
| **Các class đã code** | `AuthServiceTest.java`<br>`BookServiceTest.java`<br>`BorrowFeeServiceTest.java` | `LoginServletTestNG.java`<br>`RegisterServletTestNG.java`<br>`LogoutServletTestNG.java`<br>`BookServletTestNG.java`<br>`ExtentReportListener.java`<br>`testng.xml` | Pages: `LoginPage.java`, `RegisterPage.java`, `BooksPage.java`<br>Utils: `SeleniumReportHelper.java`, `SlowMo.java`<br>Tests: `BaseSeleniumSetup.java`, `AuthSeleniumTest.java`, `BookSeleniumTest.java` |
| **Kết quả & Report** | `mvn test -Pjunit`<br>**52 Pass / 2 Fail** (`TC_JU_15`, `TC_JU_16` — Bug 1)<br>Report: `target/surefire-reports/` | • `mvn test -Ptestng -Dgroups=smoke`: **4/4 Pass**<br>• `mvn test -Ptestng`: **9 Pass / 1 Fail** (`TC_NG_10` — Bug 2)<br>Report: `emailable-report.html`, `testng-extent-report.html` | `mvn test -Pselenium -Dheadless=true`<br>**9 Pass / 1 Fail** (`TC_SE_10` — Bug 3)<br>Report: `selenium-extent-report.html` + 10 ảnh PNG trong `target/reports/screenshots/` |

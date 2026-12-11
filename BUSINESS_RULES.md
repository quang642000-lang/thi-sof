# BUSINESS_RULES.md — Đặc tả Nghiệp vụ Chuẩn: Library Mini

> **Nguồn chân lý duy nhất (Single Source of Truth):** Mọi Test Case (JUnit 5, TestNG, Selenium) và minh chứng AI đều phải đối chiếu theo tài liệu này. Nếu phát hiện hành vi của `src/main/` sai khác với tài liệu này, đó là **lỗi của hệ thống (Bug)** — tuyệt đối không sửa `src/main/`.

---

## 1. Tài khoản mẫu (`users.csv`) & Dữ liệu sách mẫu (`books.csv`)
- **Tài khoản mẫu:**
  - `admin` / `Admin123` (role: `ADMIN`, `active = true`)
  - `student` / `Student123` (role: `USER`, `active = true`)
  - `locked` / `Locked123` (role: `USER`, `active = false`)
- **Sách mẫu:** 5 bản ghi (`BK-001`..`BK-005`), trong đó `BK-004` (*Design Patterns*) có `copies = 0` (giá trị biên).

---

## 2. Nghiệp vụ Xác thực (`AuthService`, `LoginServlet`, `RegisterServlet`, `LogoutServlet`)

### `BR-AUTH-01` — Đăng nhập (`AuthService.login(username, password)`)
- Nếu `username` hoặc `password` là `null` hoặc rỗng (sau `trim()` đối với `username`) -> trả về `null`.
- Tìm user theo `username` (không phân biệt hoa/thường). Nếu không tồn tại hoặc `password` không khớp chính xác -> trả về `null`.
- Nếu `user.isActive() == false` -> ném `IllegalStateException("Tài khoản đã bị khóa")`.
- Đăng nhập hợp lệ -> trả về đối tượng `User`.
- Trên `LoginServlet`:
  - `GET /login`: nếu `session.getAttribute("currentUser") != null` -> redirect `/books`; ngược lại forward `/WEB-INF/views/login.jsp`.
  - `POST /login`: thành công -> lưu `currentUser` vào `HttpSession` và redirect `/books`; thất bại -> gán `error` và forward `/WEB-INF/views/login.jsp`.

### `BR-AUTH-02` — Chính sách mật khẩu (`AuthService.isValidPassword(password)`)
- `password` khác `null`, độ dài từ `6` đến `32` ký tự, không chứa khoảng trắng, có ít nhất 1 chữ cái và ít nhất 1 chữ số.

### `BR-AUTH-03` — Đăng ký (`AuthService.register(username, email, password, confirmPassword)`)
- `username` (sau `trim()`): khớp `^[a-zA-Z0-9_]{3,20}$` và chưa tồn tại (không phân biệt hoa/thường).
- `email` (sau `trim()`): khớp `^[^@\s]+@[^@\s]+\.[^@\s]+$` và chưa tồn tại (không phân biệt hoa/thường).
- `password`: thỏa `BR-AUTH-02`.
- `confirmPassword`: khác `null` và khớp chính xác với `password`.
- Vi phạm bất kỳ điều kiện nào -> ném `IllegalArgumentException`.
- Thành công -> tạo `User` với `role = "USER"`, `active = true`.
- Trên `RegisterServlet`: thành công -> gán `success` và forward `/WEB-INF/views/login.jsp`; lỗi -> gán `error`, giữ `username`/`email` và forward `/WEB-INF/views/register.jsp`.

### `BR-AUTH-04` — Đăng xuất (`LogoutServlet`)
- `GET /logout` và `POST /logout`: hủy `HttpSession` hiện tại (nếu có) và redirect `/login`.

---

## 3. Nghiệp vụ Quản lý Sách (`BookService`, `BookServlet`, `books.jsp`)

### `BR-BOOK-01` — Kiểm soát phiên đăng nhập bắt buộc
- **Mọi request `GET /books` và `POST /books`** khi chưa đăng nhập (`session == null` hoặc `session.getAttribute("currentUser") == null`) **đều phải redirect về `/login`** và tuyệt đối không được thực hiện thêm/sửa/xóa dữ liệu.

### `BR-BOOK-02` — Ràng buộc dữ liệu Sách (`BookService.create` / `BookService.update`)
1. **Mã sách (`code`):** khác `null`/rỗng sau `trim()`, chuẩn hóa `toUpperCase()`, khớp `^[A-Z0-9-]{3,15}$`, không trùng với sách khác (không phân biệt hoa/thường).
2. **Tên sách (`title`):** khác `null`/rỗng sau `trim()`, độ dài từ `2` đến `100` ký tự.
3. **Giá mượn/ngày (`price`):** là số hợp lệ, `> 0` và `<= 1_000_000`.
4. **Số bản sao (`copies`):** số nguyên `>= 0` và `<= 1_000`.
5. **Thể loại (`category`):** khác `null`/rỗng sau `trim()`, độ dài từ `2` đến `50` ký tự.
6. **Cập nhật (`update`):** `id` phải tồn tại trong hệ thống; nếu không -> ném `IllegalArgumentException`.

### `BR-BOOK-03` — Tìm kiếm (`BookService.search(keyword)`)
- Nếu `keyword` là `null` hoặc rỗng sau `trim()` -> trả về toàn bộ danh sách.
- Ngược lại -> lọc không phân biệt hoa/thường theo `code`, `title`, hoặc `category`.

### `BR-BOOK-04` — Thêm mới, Cập nhật, Xóa trên giao diện (`books.jsp` + `BookServlet`)
- **Thêm mới:** Nhập form `#book-form` (khi `#book-id` rỗng) -> bấm `#btn-save` -> tạo sách mới và hiển thị `#success-msg`.
- **Cập nhật:** Bấm `#btn-edit-{id}` ở dòng tương ứng để nạp dữ liệu (bao gồm `#book-id`) lên `#book-form` -> chỉnh sửa -> bấm `#btn-save` -> cập nhật đúng bản ghi có `id` đó và hiển thị `#success-msg`.
- **Xóa:** Bấm `#btn-delete-{id}` -> xóa bản ghi đó khỏi `#book-table` và hiển thị `#success-msg`.

---

## 4. Nghiệp vụ Tính Phí Mượn Sách (`BorrowFeeService.calculateFee`)

Chữ ký hàm: `public double calculateFee(double dailyRate, int days, String memberCode)`

### `BR-FEE-01` — Kiểm tra đầu vào
- `dailyRate`: phải là số hợp lệ, `> 0` và `<= 1_000_000`; ngược lại ném `IllegalArgumentException`.
- `days`: số nguyên từ `1` đến `365`; ngược lại ném `IllegalArgumentException`.

### `BR-FEE-02` — Giảm giá theo thời lượng mượn
Tính `subtotal = dailyRate * days`, sau đó áp dụng mức giảm theo `days`:
- `1 – 6` ngày: giảm `0%`
- `7 – 13` ngày: giảm `5%`
- `14 – 29` ngày: giảm `10%`
- `>= 30` ngày: giảm `15%`

Gọi số tiền sau bước này là: `afterDuration = subtotal * (1 - durationDiscountRate)`.

### `BR-FEE-03` — Mã thành viên ưu đãi (`memberCode`)
Nếu `memberCode` là `null` hoặc rỗng sau `trim()` -> không giảm thêm (`memberDiscount = 0`).
Nếu có `memberCode` (chuẩn hóa `trim().toUpperCase()`):
- **`STUDENT10`:**
  - Điều kiện áp dụng: **`afterDuration >= 100_000`**.
  - Mức giảm: `10%` trên `afterDuration`, tối đa **`30_000`**.
- **`VIP20`:**
  - Điều kiện áp dụng: **`afterDuration >= 200_000`**.
  - Mức giảm: `20%` trên `afterDuration`, tối đa **`80_000`**.
- **Mã khác:** Ném `IllegalArgumentException`.

Kết quả cuối cùng: `Math.round(afterDuration - memberDiscount)` (trả về kiểu `double`).

---

## 5. Bảng tra cứu ID HTML phục vụ Selenium POM
- `login.jsp`: `#error-msg`, `#success-msg`, `#login-form`, `#username`, `#password`, `#btn-login`, `#link-register`.
- `register.jsp`: `#error-msg`, `#success-msg`, `#register-form`, `#username`, `#email`, `#password`, `#confirmPassword`, `#btn-register`, `#link-login`.
- `books.jsp`: `#welcome-user`, `#btn-logout`, `#error-msg`, `#success-msg`, `#book-form`, `#book-id`, `#code`, `#title`, `#price`, `#copies`, `#category`, `#btn-save`, `#btn-reset`, `#search-form`, `#search-input`, `#btn-search`, `#book-table`, `tr[data-book-code]`, `#btn-edit-{id}`, `#btn-delete-{id}`.

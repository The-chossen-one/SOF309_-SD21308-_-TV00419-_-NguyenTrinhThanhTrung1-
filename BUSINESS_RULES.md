# Đặc tả Quy tắc Nghiệp vụ — EV Bike Mini (SOF309)

> **Lưu ý quan trọng:** Đây là tài liệu **đặc tả chuẩn duy nhất (Single Source of Truth)** dùng làm ngữ cảnh cho **Gen AI + RAG** để thiết kế Test Case. Khi có sự sai khác giữa code hiện tại trong `src/main/` và tài liệu này, **tài liệu này là chân lý đúng** — Test Case viết theo đặc tả chuẩn nếu phát hiện sai khác phải ghi nhận **Fail (phát hiện Bug)**.

---

## 1. Module Xác thực (`AuthService` & `LoginServlet` / `RegisterServlet` / `LogoutServlet`)

### BR-AUTH-01: Đăng nhập (`AuthService.login(username, password)`)
1. `username` hoặc `password` bị `null` hoặc rỗng (`username.trim().isEmpty()` hoặc `password.isEmpty()`) -> trả về `null`.
2. Tìm `User` theo `username.trim()`:
   - Nếu không tồn tại hoặc sai mật khẩu -> trả về `null`.
   - Nếu `user.isActive() == false` -> ném `IllegalStateException("Tài khoản đã bị khóa")`.
   - Nếu hợp lệ và đang hoạt động -> trả về đối tượng `User`.

### BR-AUTH-02: Quy tắc Mật khẩu (`AuthService.isValidPassword(password)`)
1. Không được `null`.
2. Độ dài hợp lệ từ **6 đến 32 ký tự** (`6 <= length <= 32`).
3. Không được chứa bất kỳ ký tự khoảng trắng nào (`Character.isWhitespace`).
4. Phải chứa ít nhất **1 chữ cái** (`Character.isLetter`) và ít nhất **1 chữ số** (`Character.isDigit`).

### BR-AUTH-03: Đăng ký tài khoản (`AuthService.register(username, email, password, confirmPassword)`)
1. `username` (sau `trim()`):
   - Phải khớp regex `^[a-zA-Z0-9_]{3,20}$`. Nếu sai -> ném `IllegalArgumentException`.
   - Không được trùng với tài khoản đã tồn tại -> ném `IllegalArgumentException`.
2. `email` (sau `trim()`):
   - Phải khớp định dạng cơ bản `^[^@\s]+@[^@\s]+\.[^@\s]+$`. Nếu sai -> ném `IllegalArgumentException`.
   - Không được trùng với email đã tồn tại -> ném `IllegalArgumentException`.
3. `password` phải thỏa `BR-AUTH-02`. Nếu sai -> ném `IllegalArgumentException`.
4. `confirmPassword` phải khớp chính xác với `password`. Nếu sai -> ném `IllegalArgumentException`.
5. Đăng ký thành công: gán `role = "USER"`, `active = true`, lưu vào `DataStore` và trả về `User` mới.

### BR-AUTH-04: Luồng Web Servlet Xác thực
1. `GET /login`: Nếu `session != null && session.getAttribute("currentUser") != null` -> chuyển hướng `/bikes`; ngược lại forward tới `/WEB-INF/views/login.jsp`.
2. `POST /login`:
   - Đăng nhập thành công -> tạo `HttpSession`, lưu `currentUser`, chuyển hướng `/bikes`.
   - Sai thông tin -> gán attribute `error`, forward lại `/WEB-INF/views/login.jsp`.
   - Tài khoản bị khóa (`IllegalStateException`) -> gán attribute `error` thông báo tài khoản bị khóa, forward lại `/WEB-INF/views/login.jsp`.
3. `GET /register`: Forward tới `/WEB-INF/views/register.jsp`.
4. `POST /register`:
   - Hợp lệ -> lưu tài khoản, chuyển hướng `/login?registered=true`.
   - Không hợp lệ (`IllegalArgumentException`) -> gán `error`, forward lại `/WEB-INF/views/register.jsp`.
5. `GET /logout`: Nếu có session thì gọi `session.invalidate()`, chuyển hướng `/login`.

---

## 2. Module Quản lý Xe điện (`BikeService` & `BikeServlet` & `bikes.jsp`)

### BR-BIKE-01: Phân quyền truy cập `/bikes`
- **Mọi thao tác** `GET` và `POST` trên `/bikes` đều **bắt buộc** kiểm tra người dùng đã đăng nhập (`session != null && session.getAttribute("currentUser") != null`).
- Nếu chưa đăng nhập -> chuyển hướng về `/login`, **tuyệt đối không** thực hiện thêm/sửa/xóa dữ liệu.

### BR-BIKE-02: Mã xe (`code`)
- Chuẩn hóa bằng `trim().toUpperCase()`.
- Không được `null`/rỗng và phải khớp regex `^[A-Z0-9-]{3,15}$`. Nếu sai -> ném `IllegalArgumentException`.
- Không được trùng mã với xe khác (**không phân biệt hoa/thường**). Khi cập nhật (`update`), được phép giữ nguyên mã của chính xe đang sửa.

### BR-BIKE-03: Tên xe (`name`)
- Chuẩn hóa bằng `trim()`.
- Độ dài hợp lệ từ **2 đến 100 ký tự** (`2 <= length <= 100`). Nếu sai -> ném `IllegalArgumentException`.

### BR-BIKE-04: Giá thuê theo giờ (`hourlyRate`)
- Phải **lớn hơn 0** (`hourlyRate > 0`) và **không vượt quá 5.000.000 VNĐ** (`hourlyRate <= 5_000_000`). Nếu sai -> ném `IllegalArgumentException`.

### BR-BIKE-05: Mức pin (`batteryLevel`)
- Phải **lớn hơn hoặc bằng 0** (`batteryLevel >= 0`, `0` nghĩa là xe đang sạc/hết pin) và **không vượt quá 100%** (`batteryLevel <= 100`). Nếu sai -> ném `IllegalArgumentException`.

### BR-BIKE-06: Trạm đỗ (`station`)
- Chuẩn hóa bằng `trim()`.
- Không được rỗng và độ dài từ **2 đến 50 ký tự**. Nếu sai -> ném `IllegalArgumentException`.

### BR-BIKE-07: Thao tác CRUD & Tìm kiếm
- `search(keyword)`: Nếu `keyword` là `null` hoặc rỗng -> trả về toàn bộ danh sách. Ngược lại lọc theo `code`, `name`, hoặc `station` (chứa từ khóa, không phân biệt hoa/thường).
- `update(id, ...)`: Nếu không tìm thấy `id` -> ném `IllegalArgumentException`. Trên giao diện `bikes.jsp`, khi bấm nút **Sửa** (`#btn-edit-{id}`), form phải nạp đúng `id` vào `#bike-id` và khi bấm **Lưu xe** (`#btn-save`) phải **cập nhật đúng bản ghi đó** (không tạo mới).
- `delete(id)`: Nếu không tìm thấy `id` -> ném `IllegalArgumentException`.

---

## 3. Module Tính Phí Thuê xe (`TripFeeService.calculateFee`)

Hàm: `double calculateFee(double hourlyRate, int hours, String passCode)`

### BR-FEE-01: Kiểm tra đầu vào cơ bản
1. `hourlyRate <= 0` -> ném `IllegalArgumentException("Giá thuê mỗi giờ phải lớn hơn 0")`.
2. `hours <= 0` hoặc `hours > 72` -> ném `IllegalArgumentException("Số giờ thuê phải từ 1 đến 72 giờ")`.
3. `subtotal = hourlyRate * hours`.

### BR-FEE-02: Giảm giá theo thời lượng thuê (`durationDiscount`)
Tính trên `subtotal`:
- Từ **1 đến 3 giờ**: Giảm **0%**.
- Từ **4 đến 7 giờ**: Giảm **10%**.
- Từ **8 giờ trở lên** (tối đa 72 giờ): Giảm **15%**.
- `afterDuration = subtotal * (1 - durationDiscountRate)`.

### BR-FEE-03: Mã thẻ ưu đãi (`passCode`)
Sau khi trừ giảm giá theo thời lượng (tính trên **`afterDuration`**):
- Nếu `passCode` là `null` hoặc rỗng (sau `trim()`) -> không giảm thêm.
- Chuẩn hóa `code = passCode.trim().toUpperCase()`:
  1. **`GREEN15`**:
     - Điều kiện áp dụng: **`afterDuration >= 500_000`** (sau khi đã trừ giảm giá thời lượng).
     - Nếu đủ điều kiện: giảm thêm **15% trên `afterDuration`**, mức giảm tối đa **`300_000` VNĐ**.
     - Nếu `afterDuration < 500_000`: không giảm thêm (giữ nguyên `afterDuration`).
  2. **`CAMPUS25`**:
     - Không yêu cầu giá trị tối thiểu.
     - Giảm thêm **25% trên `afterDuration`**, mức giảm tối đa **`600_000` VNĐ**.
  3. **Mã khác bất kỳ**:
     - Ném `IllegalArgumentException("Mã thẻ ưu đãi không hợp lệ: " + passCode)`.

### BR-FEE-04: Kết quả trả về
- `total = Math.round(Math.max(0, afterDuration - passDiscount))`.

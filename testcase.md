# Danh sách Test Case — EV Bike Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Trạng thái tổng hợp |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | >= 12 | 14 | 13 Pass / 1 Fail (Bug #1) |
| TestNG (`com.demo.testng`) | >= 8 (>= 3 `smoke`) | 8 (3 `smoke`) | Smoke: 3/3 Pass; Full: 7 Pass / 1 Fail (Bug #2) |
| Selenium POM (`com.demo.selenium`) | >= 8 | 8 | 8 Blocked (Windows 11 error 4551; `TC_SE_07` bắt Bug #3) |
| **Tổng cộng** | **>= 28** | **30** | **20 Pass / 2 Fail / 8 Blocked (môi trường)** |

---

## 2. JUnit 5 Test Cases (`AuthService`, `BikeService`, `TripFeeService`) — 14 TC
| ID | Chức năng | Tác dụng | Trạng thái |
| :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập (`AuthService.login`) | Xác minh phân vùng hợp lệ: tài khoản active trả về đúng `User` quyền `ADMIN` (`BR-AUTH-01`) | Pass |
| TC_JU_02 | Đăng nhập tài khoản bị khóa | Negative test kiểm tra chặn `active=false` bằng `IllegalStateException` (`BR-AUTH-01`) | Pass |
| TC_JU_03 | Đăng ký tài khoản mới | Xác minh tạo user hợp lệ tự gán `role="USER"`, `active=true`, `id > 0` (`BR-AUTH-03`) | Pass |
| TC_JU_04 | Kiểm tra mật khẩu ngắn khi đăng ký | Kiểm thử giá trị biên dưới mật khẩu (`5 < 6` ký tự) ném `IllegalArgumentException` (`BR-AUTH-02`) | Pass |
| TC_JU_05 | Thêm xe mới ở giá trị biên | Kiểm thử biên hợp lệ (`battery=0`, `hourlyRate=5_000_000`) và chuẩn hóa `code` (`BR-BIKE-02..05`) | Pass |
| TC_JU_06 | Chặn trùng mã xe | Negative test đảm bảo không cho tạo mã xe trùng dù khác hoa/thường (`BR-BIKE-02`) | Pass |
| TC_JU_07 | Kiểm tra biên mức pin (`101%`) | Kiểm thử giá trị biên trên mức pin (`101 > 100`) bị từ chối (`BR-BIKE-05`) | Pass |
| TC_JU_08 | Cập nhật xe giữ nguyên mã cũ | Xác minh `update()` cho phép giữ nguyên mã của chính xe đang sửa (`BR-BIKE-02`, `BR-BIKE-07`) | Pass |
| TC_JU_09 | Tìm kiếm xe điện | Xác minh `search()` không phân biệt hoa/thường theo trạm đỗ trả đúng bản ghi (`BR-BIKE-07`) | Pass |
| TC_JU_10 | Tính phí thuê 3 giờ | Kiểm thử biên trên bậc giảm 0% (1–3 giờ) không mã ưu đãi (`BR-FEE-02`) | Pass |
| TC_JU_11 | Tính phí thuê 4 giờ | Kiểm thử biên dưới bậc giảm 10% (4–7 giờ) với `passCode` rỗng (`BR-FEE-02`) | Pass |
| TC_JU_12 | Tính phí thuê 8 giờ + `CAMPUS25` | Xác minh giảm 15% thời lượng + giảm thêm 25% `CAMPUS25` trên `afterDuration` (`BR-FEE-02`, `BR-FEE-03`) | Pass |
| TC_JU_13 | Kiểm tra biên giờ thuê (`73` giờ) | Kiểm thử giá trị biên trên `73 > 72` giờ ném `IllegalArgumentException` (`BR-FEE-01`) | Pass |
| TC_JU_14 | Áp dụng `GREEN15` ở ngưỡng `afterDuration` | **Bắt Bug #1:** Kiểm chứng ngưỡng `afterDuration >= 500_000` (không kiểm trên `subtotal`) (`BR-FEE-03`) | **Fail (Bug #1)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BikeServlet`) — 8 TC
| ID | Group | Chức năng | Tác dụng | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | Mở trang đăng nhập (`GET /login`) | Smoke test xác minh chưa đăng nhập được forward về `login.jsp` (`BR-AUTH-04`) | Pass |
| TC_NG_02 | `smoke`, `regression` | Xử lý đăng nhập (`POST /login`) | Smoke test kiểm tra tạo `HttpSession`, lưu `currentUser` và redirect `/bikes` (`BR-AUTH-04`) | Pass |
| TC_NG_03 | `regression` | Xử lý đăng ký (`POST /register`) | Xác minh gọi `authService.register(...)` và redirect `/login?registered=true` (`BR-AUTH-04`) | Pass |
| TC_NG_04 | `regression` | Đăng xuất (`GET /logout`) | Đảm bảo hủy phiên (`session.invalidate()`) và chuyển hướng `/login` (`BR-AUTH-04`) | Pass |
| TC_NG_05 | `smoke`, `regression` | Xem danh sách xe (`GET /bikes`) | Smoke test xác minh user đã đăng nhập nạp được `bikes` và forward `bikes.jsp` (`BR-BIKE-01`) | Pass |
| TC_NG_06 | `regression` | Bảo vệ `GET /bikes` | Kiểm thử phân quyền: chưa đăng nhập phải redirect `/login` và không gọi `bikeService` (`BR-BIKE-01`) | Pass |
| TC_NG_07 | `regression` | Thêm xe qua `POST /bikes` | Xác minh user đã đăng nhập tạo xe mới thành công và forward về `bikes.jsp` (`BR-BIKE-07`) | Pass |
| TC_NG_08 | `regression` | Bảo vệ thao tác ghi `POST /bikes` | **Bắt Bug #2:** Kiểm chứng chưa đăng nhập gửi `POST /bikes` phải redirect `/login` và cấm gọi `delete()` (`BR-BIKE-01`) | **Fail (Bug #2)** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `bikes.jsp`) — 8 TC
> **Ghi chú môi trường cục bộ:** Toàn bộ 8 test case Selenium đã biên dịch thành công (`javac release 17`), nhưng trên Windows 11 hiện tại bị chính sách **Windows Application Control** (`error=4551`) chặn `chromedriver.exe` chưa ký số. Chạy trên GitHub Actions (`.github/workflows/ci.yml`) hoặc với `msedgedriver.exe` đã ký số của Microsoft (`-Dbrowser=edge -Dwebdriver.edge.driver=...`) sẽ chạy đầy đủ trình duyệt, Screenshot và Extent Report.

| ID | Chức năng | Tác dụng | Trạng thái |
| :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký hợp lệ trên UI (`/register`) | E2E xác minh luồng đăng ký dùng dữ liệu timestamp động chuyển về `/login?registered=true` | Blocked (Môi trường) |
| TC_SE_02 | Báo lỗi sai mật khẩu xác nhận (`/register`) | E2E negative test xác minh giữ lại trang `/register` và hiển thị `#error-msg` | Blocked (Môi trường) |
| TC_SE_03 | Đăng nhập thành công trên UI (`/login`) | E2E xác minh `admin` đăng nhập được vào `/bikes` và hiển thị `#welcome-user` | Blocked (Môi trường) |
| TC_SE_04 | Đăng nhập tài khoản bị khóa (`/login`) | E2E negative test đảm bảo `locked` bị chặn và hiển thị thông báo `"bị khóa"` | Blocked (Môi trường) |
| TC_SE_05 | Thêm xe mới trên UI (`/bikes`) | E2E CRUD (Create): xác minh thêm xe mã `BK-<6 số>` hiển thị trong `#bike-table` | Blocked (Môi trường) |
| TC_SE_06 | Tìm kiếm xe trên UI (`/bikes`) | E2E CRUD (Read/Search): xác minh `#search-input` lọc đúng 1 dòng `BK-001` | Blocked (Môi trường) |
| TC_SE_07 | Sửa xe qua nút Sửa (`/bikes`) | **Bắt Bug #3 (Update UI):** Kiểm chứng bấm Sửa -> Lưu phải cập nhật đúng bản ghi cũ, không tạo mới / báo trùng mã (`BR-BIKE-07`) | Blocked (Môi trường / **Bắt Bug #3**) |
| TC_SE_08 | Xóa xe trên UI (`/bikes`) | E2E CRUD (Delete): xác minh bấm nút Xóa xóa đúng xe vừa tạo khỏi `#bike-table` | Blocked (Môi trường) |

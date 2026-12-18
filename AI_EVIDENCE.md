# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm thử tự động toàn diện hệ thống **EV Bike Mini** ở cả 3 tầng (Unit Test Service, Servlet Test với Mock, E2E UI Test với POM) bám sát đặc tả `BUSINESS_RULES.md`, không chỉnh sửa mã nguồn DEV (`src/main/`) và phát hiện trung thực các bug nghiệp vụ/bảo mật.
- **Phạm vi kiểm thử (30 Test Cases):**
  - **JUnit 5 (14 TC):** `AuthService` (4 TC), `BikeService` (5 TC), `TripFeeService` (5 TC).
  - **TestNG + Mockito (8 TC, 3 `smoke`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BikeServlet`.
  - **Selenium POM (8 TC):** Luồng Đăng ký (`/register`, 2 TC), Đăng nhập (`/login`, 2 TC), CRUD + Tìm kiếm Xe điện (`/bikes`, 4 TC).
- **Công cụ & Môi trường:** Java 17+ (compile `--release 17`), Maven 3.9+, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0, ExtentReports 5.1.2, Embedded Tomcat 10.1.34, Chrome/Edge Headless.
- **Chiến lược dữ liệu test:**
  - JUnit 5: gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập trạng thái giữa các test case.
  - TestNG: mock hoàn toàn `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và tầng Service.
  - Selenium: sinh dữ liệu động gắn 6 chữ số cuối của `System.currentTimeMillis()` (`user_<6 số>`, `BK-<6 số>`) giúp chạy lặp nhiều lần không trùng dữ liệu trên RAM của `AppServer`.
- **Tiêu chí Pass/Fail:** Test Case bám sát `BUSINESS_RULES.md`; trường hợp code DEV trả kết quả sai khác đặc tả phải giữ nguyên assertion chuẩn để ghi nhận `Fail` (bằng chứng phát hiện Bug).

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:** Nạp `README.md` và `BUSINESS_RULES.md` làm ngữ cảnh, yêu cầu thiết kế đúng 30 test case cơ bản áp dụng phân vùng tương đương, giá trị biên và negative test cho 3 nhóm JUnit 5 (14 TC), TestNG (8 TC, có >= 3 `smoke`), Selenium POM (8 TC).
- **Kết quả AI & Hiệu chỉnh:** AI phân tách rõ từng quy tắc (`BR-AUTH-01..04`, `BR-BIKE-01..07`, `BR-FEE-01..04`) và bổ sung trực tiếp các case giá trị biên (pin `0%`/`101%`, giờ thuê `3`/`4`/`8`/`73`, ngưỡng `afterDuration < 500.000` với `GREEN15`, phân quyền `POST /bikes` chưa đăng nhập, luồng Sửa xe trên `bikes.jsp`).

### Giai đoạn 2: Sinh code JUnit 5 (Service & Giá trị biên)
- **Prompt đã dùng:** Sinh 3 lớp `AuthServiceTest`, `BikeServiceTest`, `TripFeeServiceTest` sử dụng cú pháp JUnit 5 cơ bản (`@BeforeEach`, `@Test`, `Assertions`) tổng 14 TC khớp 1-1 với `testcase.md`.
- **Kết quả AI & Hiệu chỉnh:** Chạy thực tế `mvn test -Pjunit` cho kết quả 13 Pass, 1 Fail tại `TC_JU_14` (`expected: <450000.0> but was: <382500.0>`), xác minh chính xác Bug #1 trong `TripFeeService.java`.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & Group `smoke`)
- **Prompt đã dùng:** Sinh 2 lớp `AuthServletTestNG` và `BikeServletTestNG` tổng 8 TC (3 TC thuộc group `smoke`) dùng Mockito mock Servlet API, chạy được bằng `mvn test -Ptestng` và `mvn test -Ptestng -Dgroups=smoke`.
- **Kết quả AI & Hiệu chỉnh:**
  - Hiệu chỉnh thêm `@BeforeMethod(alwaysRun = true)` để khi lọc `-Dgroups=smoke` không bị bỏ qua hàm khởi tạo mock.
  - Bổ sung `System.setProperty("net.bytebuddy.experimental", "true")` để tương thích khi chạy trên JDK 25 cục bộ.
  - Kết quả thực tế: `mvn test -Ptestng -Dgroups=smoke` đạt 3/3 Pass; `mvn test -Ptestng` đạt 7/8 Pass và 1 Fail tại `TC_NG_08` (bắt đúng Bug #2 tại `BikeServlet.doPost`).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot & Extent Report
- **Prompt đã dùng:** Thiết kế 3 Page Object (`LoginPage`, `RegisterPage`, `BikesPage`), `BaseSeleniumTest` (tích hợp ExtentSparkReporter + chụp ảnh màn hình `.png` + tự kiểm tra/khởi chạy Embedded Tomcat nếu chưa mở sẵn) và `EvBikeSeleniumTest` (8 TC độc lập với dữ liệu timestamp).
- **Kết quả AI & Hiệu chỉnh:**
  - Đã xử lý chế độ headless linh hoạt (`-Dheadless=true` hoặc biến `CI=true`) và hỗ trợ chọn trình duyệt (`-Dbrowser=chrome` mặc định hoặc `-Dbrowser=edge`).
  - Debug lỗi môi trường Windows 11 (`CreateProcess error=4551`): phát hiện chính sách Windows Application Control chặn `chromedriver.exe` chưa ký số; đã ghi nhận trung thực trong báo cáo và hướng dẫn chạy trên CI Linux hoặc với `msedgedriver.exe` đã ký số của Microsoft.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD (GitHub Actions)
- **Workflow CI/CD (`.github/workflows/ci.yml`):**
  - Kích hoạt tự động khi `push` / `pull_request` lên `main`/`master` và hỗ trợ `workflow_dispatch`.
  - Tách 4 job độc lập (`testng-smoke`, `junit-tests`, `testng-full`, `selenium-e2e`) chạy trên JDK 17 (`ubuntu-latest`), tự bật nền `AppServer` trước khi chạy Selenium headless và luôn upload Test Report + Screenshot (`if: always()`) lên GitHub Actions Artifacts.
- **Các bug phát hiện được (đối soát với `BUSINESS_RULES.md`, không sửa code DEV):**
  1. **Bug #1 (`src/main/java/com/demo/service/TripFeeService.java`, dòng 49 — vi phạm `BR-FEE-03`):** Kiểm tra điều kiện áp dụng `GREEN15` trên `subtotal >= 500_000` thay vì `afterDuration >= 500_000`. Với `hourlyRate=100_000, hours=5` (`subtotal=500_000`, `afterDuration=450_000`), code DEV giảm nhầm xuống `382_500` thay vì giữ `450_000`. *(Bắt bởi `TC_JU_14` — JUnit 5).*
  2. **Bug #2 (`src/main/java/com/demo/servlet/BikeServlet.java`, dòng 47 — vi phạm `BR-BIKE-01`):** Phương thức `doPost()` thiếu kiểm tra `isAuthenticated(req)`. Người dùng chưa đăng nhập vẫn có thể gửi `POST /bikes` để thêm/sửa/xóa xe thay vì bị chuyển hướng `/login`. *(Bắt bởi `TC_NG_08` — TestNG).*
  3. **Bug #3 (`src/main/webapp/WEB-INF/views/bikes.jsp`, dòng 54 — vi phạm `BR-BIKE-07`):** Thẻ input ẩn đặt `name="bikeId"` trong khi `BikeServlet.doPost()` đọc `req.getParameter("id")`. Khi bấm nút Sửa rồi Lưu xe, `id` luôn bị `null` khiến hệ thống đi vào nhánh tạo mới (gây lỗi trùng mã xe nếu giữ nguyên mã, hoặc tạo bản ghi trùng nếu đổi mã). *(Thiết kế bắt bởi `TC_SE_07` — Selenium POM).*
  4. *(Ghi chú bảo mật bổ sung)* Tại `bikes.jsp` dòng 113, giá trị `${item.name}` và `${item.station}` được chèn trực tiếp vào thuộc tính `onclick="editBike(...)"` chưa escape ký tự đặc biệt, có nguy cơ lỗi JS hoặc XSS nếu dữ liệu chứa dấu nháy đơn `'`.

---

## Phần 3: Bảng tổng hợp trình bày / bảo vệ (Yêu cầu 6)

| Báo cáo / Trình bày | JUnit 5 | TestNG | Selenium POM |
| :--- | :--- | :--- | :--- |
| **Testcase** | 14 TC (`TC_JU_01` – `TC_JU_14`) trong `testcase.md` | 8 TC (`TC_NG_01` – `TC_NG_08`, gồm 3 `smoke`) trong `testcase.md` | 8 TC (`TC_SE_01` – `TC_SE_08`: 2 Register, 2 Login, 4 CRUD & Search) trong `testcase.md` |
| **Các class đã code** | `AuthServiceTest.java`, `BikeServiceTest.java`, `TripFeeServiceTest.java` | `AuthServletTestNG.java`, `BikeServletTestNG.java`, `testng.xml` | `LoginPage.java`, `RegisterPage.java`, `BikesPage.java`, `BaseSeleniumTest.java`, `EvBikeSeleniumTest.java` |
| **Kết quả & Report** | 13 Pass / 1 Fail (Bug #1) — Surefire Report (`target/surefire-reports/`) | Smoke: 3/3 Pass; Full: 7 Pass / 1 Fail (Bug #2) — TestNG HTML Report (`target/surefire-reports/emailable-report.html`) | Biên dịch OK; `TC_SE_07` bắt Bug #3 — Extent Report & Screenshot (`target/selenium-reports/`) khi chạy với driver được phép |

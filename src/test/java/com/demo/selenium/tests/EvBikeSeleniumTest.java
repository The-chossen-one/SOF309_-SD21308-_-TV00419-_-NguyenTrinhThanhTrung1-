package com.demo.selenium.tests;

import com.demo.selenium.pages.BikesPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EvBikeSeleniumTest extends BaseSeleniumTest {

    private String uniqueSuffix() {
        String ts = String.valueOf(System.currentTimeMillis());
        return ts.substring(ts.length() - 6);
    }

    private BikesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        BikesPage bikesPage = new BikesPage(driver);
        bikesPage.getWelcomeText();
        return bikesPage;
    }

    @Test
    @DisplayName("TC_SE_01: Dang ky tai khoan moi hop le tren giao dien")
    void testRegisterSuccess() {
        String suffix = uniqueSuffix();
        String username = "user_" + suffix;
        String email = username + "@evbike.vn";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass123", "Pass123");

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(driver.getCurrentUrl().contains("/login?registered=true"));
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"));
    }

    @Test
    @DisplayName("TC_SE_02: Dang ky that bai khi xac nhan mat khau khong khop")
    void testRegisterPasswordMismatchShowsError() {
        String suffix = uniqueSuffix();
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("err_" + suffix, "err_" + suffix + "@evbike.vn", "Pass123", "Pass456");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("không khớp"));
    }

    @Test
    @DisplayName("TC_SE_03: Dang nhap thanh cong voi tai khoan admin")
    void testLoginSuccessRedirectsToBikes() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        BikesPage bikesPage = new BikesPage(driver);
        assertTrue(driver.getCurrentUrl().contains("/bikes"));
        assertTrue(bikesPage.getWelcomeText().contains("admin"));
    }

    @Test
    @DisplayName("TC_SE_04: Dang nhap that bai voi tai khoan bi khoa")
    void testLoginLockedAccountShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("bị khóa"));
    }

    @Test
    @DisplayName("TC_SE_05: Them xe dien moi hop le tren trang /bikes")
    void testCreateBikeSuccess() {
        BikesPage bikesPage = loginAsAdmin();
        String code = "BK-" + uniqueSuffix();

        bikesPage.createBike(code, "VinFast Klara Test", "50000", "88", "Trạm Test");

        assertTrue(bikesPage.getSuccessMessage().contains("Thêm xe mới thành công"));
        assertTrue(bikesPage.hasBikeCode(code));
    }

    @Test
    @DisplayName("TC_SE_06: Tim kiem xe dien theo ma BK-001")
    void testSearchBikeByCode() {
        BikesPage bikesPage = loginAsAdmin();

        bikesPage.search("BK-001");

        assertEquals(1, bikesPage.getRowCount());
        assertTrue(bikesPage.hasBikeCode("BK-001"));
    }

    @Test
    @DisplayName("TC_SE_07: Sua thong tin xe dien qua nut Sua (Bat Bug #3)")
    void testUpdateBikeOnUiShouldUpdateExistingRecord() {
        BikesPage bikesPage = loginAsAdmin();
        String code = "BK-" + uniqueSuffix();
        bikesPage.createBike(code, "Xe Truoc Sua", "45000", "80", "Trạm A");
        assertTrue(bikesPage.hasBikeCode(code));

        // Bam Sua -> doi ten xe (giu nguyen ma xe) -> bam Luu xe
        // Theo BR-BIKE-07: phai cap nhat dung ban ghi do, khong tao moi / khong bao trung ma
        bikesPage.clickEditByCode(code);
        bikesPage.updateNameAndSave("Xe Sau Sua");

        assertTrue(
                bikesPage.isSuccessMessageVisible(),
                "Ky vong cap nhat thanh cong nhung gap loi: " + bikesPage.getErrorMessageIfPresent()
        );
        assertTrue(bikesPage.getSuccessMessage().contains("Cập nhật xe thành công"));
        assertTrue(bikesPage.getBikeRowText(code).contains("Xe Sau Sua"));
    }

    @Test
    @DisplayName("TC_SE_08: Xoa xe dien khoi danh sach")
    void testDeleteBikeSuccess() {
        BikesPage bikesPage = loginAsAdmin();
        String code = "BK-" + uniqueSuffix();
        bikesPage.createBike(code, "Xe Can Xoa", "40000", "70", "Trạm B");
        assertTrue(bikesPage.hasBikeCode(code));

        bikesPage.clickDeleteByCode(code);

        assertTrue(bikesPage.getSuccessMessage().contains("Đã xóa xe thành công"));
        assertFalse(bikesPage.hasBikeCode(code));
    }
}

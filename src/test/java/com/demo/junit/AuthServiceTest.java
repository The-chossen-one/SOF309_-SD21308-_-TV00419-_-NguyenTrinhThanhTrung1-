package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthServiceTest {
    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Dang nhap thanh cong voi tai khoan hop le")
    void testLoginSuccess() {
        User user = authService.login("admin", "Admin123");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Dang nhap that bai khi tai khoan bi khoa")
    void testLoginLockedAccountThrowsException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );

        assertTrue(ex.getMessage().contains("khóa"));
    }

    @Test
    @DisplayName("TC_JU_03: Dang ky tai khoan moi hop le")
    void testRegisterSuccess() {
        User created = authService.register("user_test01", "test01@evbike.vn", "Pass123", "Pass123");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("user_test01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @Test
    @DisplayName("TC_JU_04: Dang ky that bai khi mat khau ngan duoi bien 6 ky tu")
    void testRegisterShortPasswordThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("user_test02", "test02@evbike.vn", "Ab123", "Ab123")
        );
    }
}

package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Dang ky hop le -> hien trang dang nhap kem thong bao thanh cong")
    void registerSuccess() {
        String u = "se_" + uniq();
        RegisterPage page = new RegisterPage(driver).open();
        page.register(u, u + "@mail.com", "Test123", "Test123");

        assertEquals("Đăng ký thành công! Vui lòng đăng nhập.", page.successMessage());
        assertTrue(new LoginPage(driver).isDisplayed());
    }

    @Test
    @DisplayName("TC_SE_02: Xac nhan mat khau khong khop -> bao loi")
    void registerConfirmMismatch() {
        RegisterPage page = new RegisterPage(driver).open();
        page.register("se_mismatch", "mismatch@mail.com", "Test123", "Test999");

        assertEquals("Xác nhận mật khẩu không khớp", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_03: Username da ton tai (admin) -> bao loi")
    void registerDuplicateUsername() {
        RegisterPage page = new RegisterPage(driver).open();
        page.register("admin", "admin2@mail.com", "Test123", "Test123");

        assertEquals("Tên đăng nhập đã tồn tại", page.errorMessage());
    }
}

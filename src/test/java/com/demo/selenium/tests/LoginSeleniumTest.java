package com.demo.selenium.tests;

import com.demo.selenium.pages.BookPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_04: Dang nhap thanh cong -> sang /books, thay #welcome-user")
    void loginSuccess() {
        BookPage books = new LoginPage(driver).loginAs("admin", "Admin123");

        assertTrue(books.currentUrl().endsWith("/books"));
        assertEquals("Xin chào, admin", books.welcomeText());
    }

    @Test
    @DisplayName("TC_SE_05: Sai mat khau -> o lai trang login, bao loi")
    void loginWrongPassword() {
        LoginPage page = new LoginPage(driver).open();
        page.login("admin", "Sai123");

        assertEquals("Tên đăng nhập hoặc mật khẩu không đúng", page.errorMessage());
        assertTrue(page.isDisplayed());
    }

    @Test
    @DisplayName("TC_SE_06: Tai khoan bi khoa -> bao loi")
    void loginLocked() {
        LoginPage page = new LoginPage(driver).open();
        page.login("locked", "Locked123");

        assertEquals("Tài khoản đã bị khóa", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_07: Vao /books khi chua dang nhap -> bi chuyen ve /login")
    void booksRequiresLogin() {
        new BookPage(driver).open();

        assertTrue(driver.getCurrentUrl().endsWith("/login"));
        assertTrue(new LoginPage(driver).isDisplayed());
    }

    @Test
    @DisplayName("TC_SE_08: Dang xuat -> ve /login, khong vao lai duoc /books")
    void logout() {
        new LoginPage(driver).loginAs("student", "Student123").logout();
        assertTrue(driver.getCurrentUrl().endsWith("/login"));

        new BookPage(driver).open();
        assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }
}

package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Unit test AuthService theo BR-AUTH-01..03. */
class AuthServiceTest {
    private AuthService service;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        service = new AuthService();
    }

    @ParameterizedTest(name = "TC_JU_11 | username={0}")
    @DisplayName("TC_JU_11: Dang nhap hop le (username khong phan biet hoa/thuong)")
    @ValueSource(strings = {"admin", "ADMIN", "  admin  "})
    void loginValid(String username) {
        User user = service.login(username, "Admin123");
        assertNotNull(user);
        assertEquals("ADMIN", user.getRole());
    }

    @ParameterizedTest(name = "TC_JU_12 | {0} / {1}")
    @DisplayName("TC_JU_12: Sai mat khau (phan biet hoa/thuong) / user khong ton tai -> null")
    @CsvSource({"admin, admin123", "admin, Admin1234", "ghost, Ghost123"})
    void loginWrongCredentials(String username, String password) {
        assertNull(service.login(username, password));
    }

    @ParameterizedTest(name = "TC_JU_13 | [{0}] / [{1}]")
    @DisplayName("TC_JU_13: Username/password null hoac rong -> null")
    @CsvSource(value = {"NULL, Admin123", "'', Admin123", "'   ', Admin123", "admin, NULL", "admin, ''"}, nullValues = "NULL")
    void loginBlank(String username, String password) {
        assertNull(service.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_14: Tai khoan bi khoa -> IllegalStateException")
    void loginLocked() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest(name = "TC_JU_15 | hop le: {0}")
    @DisplayName("TC_JU_15: isValidPassword - bien hop le 6 va 32 ky tu")
    @ValueSource(strings = {"abc123", "abcdefghij1234567890abcdefghij12"})
    void passwordValid(String password) {
        assertTrue(service.isValidPassword(password));
    }

    @ParameterizedTest(name = "TC_JU_16 | khong hop le: [{0}]")
    @DisplayName("TC_JU_16: isValidPassword - 5 ky tu / 33 ky tu / chi chu / chi so / co khoang trang / null")
    @NullSource
    @ValueSource(strings = {"ab12c", "abcdefghij1234567890abcdefghij123", "abcdef", "123456", "abc 123"})
    void passwordInvalid(String password) {
        assertFalse(service.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_17: Dang ky hop le (username bien 3 ky tu) -> role USER, active = true")
    void registerValid() {
        User user = service.register("abc", "abc@mail.com", "Pass123", "Pass123");
        assertTrue(user.getId() > 0);
        assertEquals("USER", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest(name = "TC_JU_18 | username khong hop le: [{0}]")
    @DisplayName("TC_JU_18: Username 2 ky tu / 21 ky tu / co dau '-' / null -> IllegalArgumentException")
    @NullSource
    @ValueSource(strings = {"ab", "abcdefghij_1234567890", "user-name"})
    void registerInvalidUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.register(username, "x@mail.com", "Pass123", "Pass123"));
    }

    @ParameterizedTest(name = "TC_JU_19 | username={0}, email={1}")
    @DisplayName("TC_JU_19: Username / email trung (khong phan biet hoa/thuong) -> IllegalArgumentException")
    @CsvSource({"ADMIN, new@mail.com", "newuser, ADMIN@LIBRARY.LOCAL"})
    void registerDuplicate(String username, String email) {
        assertThrows(IllegalArgumentException.class, () -> service.register(username, email, "Pass123", "Pass123"));
    }

    @Test
    @DisplayName("TC_JU_20: Email sai dinh dang -> IllegalArgumentException")
    void registerInvalidEmail() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register("newuser", "newuser.mail.com", "Pass123", "Pass123"));
        assertEquals("Email không đúng định dạng", ex.getMessage());
    }

    @ParameterizedTest(name = "TC_JU_21 | confirm=[{0}]")
    @DisplayName("TC_JU_21: Mat khau yeu / confirmPassword sai hoac null -> IllegalArgumentException")
    @CsvSource(value = {"abcdef, abcdef", "Pass123, Pass124", "Pass123, NULL"}, nullValues = "NULL")
    void registerBadPassword(String password, String confirm) {
        assertThrows(IllegalArgumentException.class, () -> service.register("newuser", "n@mail.com", password, confirm));
    }
}

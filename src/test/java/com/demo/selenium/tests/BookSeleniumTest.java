package com.demo.selenium.tests;

import com.demo.selenium.pages.BookPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookSeleniumTest extends BaseSeleniumTest {
    private BookPage page;

    @BeforeEach
    void login() {
        page = new LoginPage(driver).loginAs("admin", "Admin123");
    }

    /** Tao 1 sach rieng cho test (ma BK-<6 so>), tra ve ma sach. */
    private String createBook(String title) {
        String code = "BK-" + uniq();
        page.fillAndSave(code, title, "15000", "3", "Selenium");
        return code;
    }

    @Test
    @DisplayName("TC_SE_09: Them sach hop le -> #success-msg, xuat hien trong bang")
    void createBook() {
        String code = createBook("Sach Selenium");

        assertEquals("Thêm sách mới thành công", page.successMessage());
        assertTrue(page.hasBook(code));
    }

    @Test
    @DisplayName("TC_SE_10: Them sach ten 1 ky tu -> bao loi, khong them")
    void createBookInvalidTitle() {
        String code = "BK-" + uniq();
        page.fillAndSave(code, "A", "15000", "3", "Selenium");

        assertEquals("Tên sách phải từ 2–100 ký tự", page.errorMessage());
        assertFalse(page.hasBook(code));
    }

    @Test
    @DisplayName("TC_SE_11: Tim kiem 'testing' -> chi con BK-003")
    void searchBook() {
        page.search("testing");

        assertEquals(1, page.rowCount());
        assertEquals("BK-003", page.allCodes().get(0));
    }

    @Test
    @DisplayName("TC_SE_12: Sua sach (#btn-edit-{id}) -> 'Cap nhat sach thanh cong', ten moi trong bang")
    void editBook() {
        String code = createBook("Ten truoc khi sua");
        page.clickEdit(code);
        page.fillAndSave(code, "Ten sau khi sua", "20000", "5", "Selenium");

        assertEquals("Cập nhật sách thành công", page.successMessage());
        assertEquals("Ten sau khi sua", page.bookTitle(code));
    }

    @Test
    @DisplayName("TC_SE_13: Xoa sach (#btn-delete-{id}) -> #success-msg, bien mat khoi bang")
    void deleteBook() {
        String code = createBook("Sach se bi xoa");
        page.clickDelete(code);

        assertEquals("Đã xóa sách thành công", page.successMessage());
        assertFalse(page.hasBook(code));
    }
}

package com.demo.junit;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Unit test BookService theo BR-BOOK-02, BR-BOOK-03. */
class BookServiceTest {
    private static final String T100 = "a".repeat(100);
    private static final String C50 = "c".repeat(50);
    private BookService service;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        service = new BookService();
    }

    @Test
    @DisplayName("TC_JU_22: Them sach hop le -> ma chuan hoa viet hoa, id = 6")
    void createValid() {
        Book book = service.create(" bk-100 ", "Domain-Driven Design", 25000, 4, "Architecture");
        assertEquals("BK-100", book.getCode());
        assertEquals(6, book.getId());
        assertEquals(6, service.findAll().size());
    }

    @Test
    @DisplayName("TC_JU_23: Them sach trung ma (bk-001, khong phan biet hoa/thuong) -> loi")
    void createDuplicateCode() {
        assertThrows(IllegalArgumentException.class, () -> service.create("bk-001", "Ten sach", 1000, 1, "IT"));
    }

    @ParameterizedTest(name = "TC_JU_24 | code khong hop le: [{0}]")
    @DisplayName("TC_JU_24: Ma sach rong / 2 ky tu / 16 ky tu / co '_' -> loi")
    @NullAndEmptySource
    @ValueSource(strings = {"AB", "ABCDEFGHIJ123456", "BK_01"})
    void createInvalidCode(String code) {
        assertThrows(IllegalArgumentException.class, () -> service.create(code, "Ten sach", 1000, 1, "IT"));
    }

    @ParameterizedTest(name = "TC_JU_25 | bien hop le #{index}")
    @DisplayName("TC_JU_25: Bien hop le (code 3/15, title 2/100, price 1e6, copies 0/1000, category 2/50)")
    @CsvSource({
            "ABC, ab, 1, 0, IT",
            "ABCDEFGHIJ12345, " + "T100" + ", 1000000, 1000, " + "C50"
    })
    void createBoundaryValid(String code, String title, double price, int copies, String category) {
        String t = "T100".equals(title) ? T100 : title;
        String c = "C50".equals(category) ? C50 : category;
        assertNotNull(service.create(code, t, price, copies, c));
    }

    @ParameterizedTest(name = "TC_JU_26 | bien khong hop le #{index}")
    @DisplayName("TC_JU_26: Bien khong hop le (title 1/101, price 0/1e6+1, copies -1/1001, category 1/51)")
    @CsvSource({
            "a, 1000, 1, IT",
            "T101, 1000, 1, IT",
            "Ten sach, 0, 1, IT",
            "Ten sach, 1000001, 1, IT",
            "Ten sach, 1000, -1, IT",
            "Ten sach, 1000, 1001, IT",
            "Ten sach, 1000, 1, I",
            "Ten sach, 1000, 1, C51"
    })
    void createBoundaryInvalid(String title, double price, int copies, String category) {
        String t = "T101".equals(title) ? T100 + "a" : title;
        String c = "C51".equals(category) ? C50 + "c" : category;
        assertThrows(IllegalArgumentException.class, () -> service.create("BK-999", t, price, copies, c));
    }

    @Test
    @DisplayName("TC_JU_27: Cap nhat giu nguyen ma cua chinh minh -> thanh cong")
    void updateKeepOwnCode() {
        Book b = service.update(1, "bk-001", "Clean Code 2nd", 17000, 12, "Software Engineering");
        assertEquals("Clean Code 2nd", b.getTitle());
        assertEquals(12, service.findById(1).getCopies());
    }

    @Test
    @DisplayName("TC_JU_28: Cap nhat sang ma sach khac / id khong ton tai -> loi")
    void updateInvalid() {
        assertThrows(IllegalArgumentException.class, () -> service.update(1, "BK-002", "Clean Code", 15000, 10, "SE"));
        assertThrows(IllegalArgumentException.class, () -> service.update(999, "BK-999", "Khong co", 1000, 1, "IT"));
    }

    @Test
    @DisplayName("TC_JU_29: Xoa id ton tai -> mat khoi danh sach; id khong ton tai -> loi")
    void delete() {
        service.delete(4);
        assertNull(service.findById(4));
        assertThrows(IllegalArgumentException.class, () -> service.delete(999));
    }

    @ParameterizedTest(name = "TC_JU_30 | keyword=[{0}] -> {1}")
    @DisplayName("TC_JU_30: Tim kiem theo code/title/category khong phan biet hoa/thuong; rong -> toan bo")
    @CsvSource({"bk-003, 1", "SOFTWARE, 3", "patterns, 1", "khongco, 0", "'   ', 5"})
    void search(String keyword, int expected) {
        assertEquals(expected, service.search(keyword).size());
    }
}

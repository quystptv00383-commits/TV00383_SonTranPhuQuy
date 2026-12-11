package com.demo.junit;

import com.demo.service.BorrowFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Unit test BorrowFeeService theo BR-FEE-01..03 (phan vung tuong duong + gia tri bien). */
class BorrowFeeServiceTest {
    private BorrowFeeService service;

    @BeforeEach
    void setUp() {
        service = new BorrowFeeService();
    }

    @ParameterizedTest(name = "TC_JU_01 | rate={0}, days={1} -> {2}")
    @DisplayName("TC_JU_01: Giam theo thoi luong tai bien 6/7/13/14/29/30 ngay")
    @CsvSource({
            "10000, 6, 60000",    // 1-6: 0%
            "10000, 7, 66500",    // 7-13: 5%
            "10000, 13, 123500",
            "10000, 14, 126000",  // 14-29: 10%
            "10000, 29, 261000",
            "10000, 30, 255000"   // >=30: 15%
    })
    void durationDiscountBoundaries(double rate, int days, double expected) {
        assertEquals(expected, service.calculateFee(rate, days, null));
    }

    @ParameterizedTest(name = "TC_JU_02 | memberCode=[{0}]")
    @DisplayName("TC_JU_02: memberCode null/rong/khoang trang -> khong giam them")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankMemberCodeNoDiscount(String code) {
        assertEquals(60000, service.calculateFee(10000, 6, code));
    }

    @ParameterizedTest(name = "TC_JU_03 | rate={0}, days={1}, code={2} -> {3}")
    @DisplayName("TC_JU_03: STUDENT10 / VIP20 hop le, tran giam toi da, chuan hoa chu thuong")
    @CsvSource({
            "20000, 6, STUDENT10, 108000",       // 120.000 -> giam 12.000
            "100000, 5, STUDENT10, 470000",      // 10% = 50.000 nhung toi da 30.000
            "50000, 5, VIP20, 200000",           // 250.000 -> giam 50.000
            "200000, 5, VIP20, 920000",          // 20% = 200.000 nhung toi da 80.000
            "20000, 6, ' student10 ', 108000"    // trim + toUpperCase
    })
    void memberCodeApplied(double rate, int days, String code, double expected) {
        assertEquals(expected, service.calculateFee(rate, days, code));
    }

    @ParameterizedTest(name = "TC_JU_04 | rate={0}, code={1} -> khong dat nguong")
    @DisplayName("TC_JU_04: Duoi nguong ap ma (99.999 < 100.000, 199.999 < 200.000) -> khong giam")
    @CsvSource({"99999, STUDENT10", "199999, VIP20"})
    void belowThresholdNoDiscount(double rate, String code) {
        assertEquals(rate, service.calculateFee(rate, 1, code));
    }

    @Test
    @DisplayName("TC_JU_05: STUDENT10 - subtotal 100.000 nhung afterDuration 95.000 < 100.000 -> KHONG giam")
    void student10MustUseAfterDuration() {
        assertEquals(95000, service.calculateFee(10000, 10, "STUDENT10"));
    }

    @Test
    @DisplayName("TC_JU_06: VIP20 - subtotal 200.000 nhung afterDuration 190.000 < 200.000 -> KHONG giam")
    void vip20MustUseAfterDuration() {
        assertEquals(190000, service.calculateFee(20000, 10, "VIP20"));
    }

    @ParameterizedTest(name = "TC_JU_07 | dailyRate khong hop le: {0}")
    @DisplayName("TC_JU_07: dailyRate = 0 / am / > 1.000.000 / NaN -> IllegalArgumentException")
    @ValueSource(doubles = {0, -1, 1_000_001, Double.NaN})
    void invalidDailyRate(double rate) {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFee(rate, 1, null));
    }

    @ParameterizedTest(name = "TC_JU_08 | days khong hop le: {0}")
    @DisplayName("TC_JU_08: days = 0 / 366 -> IllegalArgumentException")
    @ValueSource(ints = {0, 366})
    void invalidDays(int days) {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFee(1000, days, null));
    }

    @Test
    @DisplayName("TC_JU_09: Bien hop le dailyRate = 1.000.000 va days = 365")
    void validUpperBoundaries() {
        assertEquals(1_000_000, service.calculateFee(1_000_000, 1, null));
        assertEquals(310250, service.calculateFee(1000, 365, null)); // 365.000 * 0.85
    }

    @Test
    @DisplayName("TC_JU_10: Ma thanh vien khong hop le -> IllegalArgumentException")
    void invalidMemberCode() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFee(10000, 1, "ABC"));
    }
}

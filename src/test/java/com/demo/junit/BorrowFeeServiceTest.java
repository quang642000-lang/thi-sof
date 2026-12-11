package com.demo.junit;

import com.demo.service.BorrowFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BorrowFeeServiceTest {

    private BorrowFeeService borrowFeeService;

    @BeforeEach
    void setUp() {
        borrowFeeService = new BorrowFeeService();
    }

    static Stream<Arguments> invalidFeeInputsProvider() {
        return Stream.of(
                Arguments.of(0.0, 5, null),
                Arguments.of(-1_000.0, 5, null),
                Arguments.of(1_000_001.0, 5, null),
                Arguments.of(Double.NaN, 5, null),
                Arguments.of(10_000.0, 0, null),
                Arguments.of(10_000.0, 366, null),
                Arguments.of(10_000.0, 5, "INVALID")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidFeeInputsProvider")
    @DisplayName("TC_JU_12: Tính phí mượn thất bại khi đầu vào vi phạm biên hoặc mã thành viên sai")
    void tcJu12_calculateFeeInvalidInputsThrow(double dailyRate, int days, String memberCode) {
        assertThrows(IllegalArgumentException.class,
                () -> borrowFeeService.calculateFee(dailyRate, days, memberCode));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 10000.0",
            "6, 60000.0",
            "7, 66500.0",
            "13, 123500.0",
            "14, 126000.0",
            "29, 261000.0",
            "30, 255000.0",
            "365, 3102500.0"
    })
    @DisplayName("TC_JU_13: Tính phí theo các mốc giảm giá thời lượng tại giá trị biên (BR-FEE-02)")
    void tcJu13_calculateFeeDurationDiscountBoundaries(int days, double expectedFee) {
        assertEquals(expectedFee, borrowFeeService.calculateFee(10_000.0, days, null), 0.01);
    }

    @Test
    @DisplayName("TC_JU_14: Tính phí với STUDENT10 và VIP20 đủ điều kiện và chạm mức giảm tối đa")
    void tcJu14_calculateFeeMemberDiscountQualifiedAndCapped() {
        assertEquals(90_000.0, borrowFeeService.calculateFee(20_000.0, 5, "  student10  "), 0.01);
        assertEquals(470_000.0, borrowFeeService.calculateFee(100_000.0, 5, "STUDENT10"), 0.01);

        assertEquals(160_000.0, borrowFeeService.calculateFee(50_000.0, 4, "  vip20  "), 0.01);
        assertEquals(420_000.0, borrowFeeService.calculateFee(100_000.0, 5, "VIP20"), 0.01);
    }

    @Test
    @DisplayName("TC_JU_15 [Bug BR-FEE-03]: Biên điều kiện STUDENT10 khi subtotal >= 100k nhưng afterDuration < 100k")
    void tcJu15_student10BoundaryAfterDurationBelow100k() {
        double fee = borrowFeeService.calculateFee(10_000.0, 10, "STUDENT10");
        assertEquals(95_000.0, fee, 0.01,
                "Theo BR-FEE-03, điều kiện >= 100_000 xét trên afterDuration (95_000), không được giảm thêm STUDENT10");
    }

    @Test
    @DisplayName("TC_JU_16 [Bug BR-FEE-03]: Biên điều kiện VIP20 khi subtotal >= 200k nhưng afterDuration < 200k")
    void tcJu16_vip20BoundaryAfterDurationBelow200k() {
        double fee = borrowFeeService.calculateFee(10_000.0, 20, "VIP20");
        assertEquals(180_000.0, fee, 0.01,
                "Theo BR-FEE-03, điều kiện >= 200_000 xét trên afterDuration (180_000), không được giảm thêm VIP20");
    }
}

package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.TripFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TripFeeServiceTest {
    private TripFeeService tripFeeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        tripFeeService = new TripFeeService();
    }

    @Test
    @DisplayName("TC_JU_10: Tinh phi thue 3 gio (bien giam 0%, khong ma uu dai)")
    void testCalculateFeeThreeHoursNoDiscount() {
        double fee = tripFeeService.calculateFee(50_000, 3, null);

        assertEquals(150_000, fee);
    }

    @Test
    @DisplayName("TC_JU_11: Tinh phi thue 4 gio (bien giam 10% theo thoi luong)")
    void testCalculateFeeFourHoursTenPercentDiscount() {
        double fee = tripFeeService.calculateFee(50_000, 4, "");

        assertEquals(180_000, fee);
    }

    @Test
    @DisplayName("TC_JU_12: Tinh phi thue 8 gio ap dung giam 15% va ma CAMPUS25")
    void testCalculateFeeEightHoursWithCampus25() {
        double fee = tripFeeService.calculateFee(100_000, 8, "CAMPUS25");

        assertEquals(510_000, fee);
    }

    @Test
    @DisplayName("TC_JU_13: Tinh phi that bai khi so gio thue vuot bien 72 gio")
    void testCalculateFeeHoursOverLimitThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> tripFeeService.calculateFee(50_000, 73, null)
        );
    }

    @Test
    @DisplayName("TC_JU_14: GREEN15 khong duoc ap dung khi afterDuration < 500.000 (Bat Bug #1)")
    void testCalculateFeeGreen15NotAppliedWhenAfterDurationBelowThreshold() {
        // subtotal = 100.000 * 5 = 500.000; giam 10% con afterDuration = 450.000 < 500.000
        // Theo BR-FEE-03, GREEN15 khong duoc ap dung -> ket qua dung phai la 450.000
        double fee = tripFeeService.calculateFee(100_000, 5, "GREEN15");

        assertEquals(450_000, fee);
    }
}

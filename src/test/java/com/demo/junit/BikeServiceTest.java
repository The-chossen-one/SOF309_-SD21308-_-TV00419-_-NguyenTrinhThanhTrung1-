package com.demo.junit;

import com.demo.model.Bike;
import com.demo.repository.DataStore;
import com.demo.service.BikeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BikeServiceTest {
    private BikeService bikeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bikeService = new BikeService();
    }

    @Test
    @DisplayName("TC_JU_05: Them xe hop le o gia tri bien pin 0% va gia 5.000.000")
    void testCreateBikeValidBoundary() {
        Bike bike = bikeService.create(" bk-099 ", "VinFast Test", 5_000_000, 0, "Trạm Test");

        assertNotNull(bike);
        assertEquals("BK-099", bike.getCode());
        assertEquals(5_000_000, bike.getHourlyRate());
        assertEquals(0, bike.getBatteryLevel());
    }

    @Test
    @DisplayName("TC_JU_06: Them xe that bai khi trung ma xe khong phan biet hoa thuong")
    void testCreateBikeDuplicateCodeThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bikeService.create("bk-001", "Xe Trung Ma", 50_000, 80, "Trạm A")
        );
    }

    @Test
    @DisplayName("TC_JU_07: Them xe that bai khi muc pin vuot bien 100%")
    void testCreateBikeBatteryOverLimitThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> bikeService.create("BK-101", "Xe Qua Pin", 50_000, 101, "Trạm A")
        );
    }

    @Test
    @DisplayName("TC_JU_08: Cap nhat xe giu nguyen ma xe cu cua chinh xe dang sua")
    void testUpdateBikeKeepOwnCodeSuccess() {
        Bike updated = bikeService.update(1, "BK-001", "VinFast Evo200 Updated", 48_000, 95, "Trạm Cổng Chính");

        assertEquals(1, updated.getId());
        assertEquals("BK-001", updated.getCode());
        assertEquals("VinFast Evo200 Updated", updated.getName());
        assertEquals(48_000, updated.getHourlyRate());
    }

    @Test
    @DisplayName("TC_JU_09: Tim kiem xe theo tu khoa khong phan biet hoa thuong")
    void testSearchBikeCaseInsensitive() {
        List<Bike> results = bikeService.search("thư viện");

        assertEquals(1, results.size());
        assertEquals("BK-003", results.get(0).getCode());
    }
}

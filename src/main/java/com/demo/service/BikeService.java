package com.demo.service;

import com.demo.model.Bike;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class BikeService {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");
    public static final double MAX_HOURLY_RATE = 5_000_000;
    public static final int MAX_BATTERY_LEVEL = 100;

    private final DataStore dataStore;

    public BikeService() {
        this(DataStore.getInstance());
    }

    public BikeService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Bike> findAll() {
        return dataStore.findAllBikes();
    }

    public List<Bike> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String kw = keyword.trim().toLowerCase();
        List<Bike> result = new ArrayList<>();
        for (Bike b : dataStore.findAllBikes()) {
            if (b.getCode().toLowerCase().contains(kw)
                    || b.getName().toLowerCase().contains(kw)
                    || b.getStation().toLowerCase().contains(kw)) {
                result.add(b);
            }
        }
        return result;
    }

    public Bike findById(int id) {
        return dataStore.findBikeById(id);
    }

    public Bike create(String code, String name, double hourlyRate, int batteryLevel, String station) {
        String normalizedCode = normalizeAndValidateCode(code, null);
        String trimmedName = validateName(name);
        validateHourlyRate(hourlyRate);
        validateBatteryLevel(batteryLevel);
        String trimmedStation = validateStation(station);

        Bike bike = new Bike(0, normalizedCode, trimmedName, hourlyRate, batteryLevel, trimmedStation);
        return dataStore.saveBike(bike);
    }

    public Bike update(int id, String code, String name, double hourlyRate, int batteryLevel, String station) {
        Bike existing = dataStore.findBikeById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy xe với ID: " + id);
        }
        String normalizedCode = normalizeAndValidateCode(code, id);
        String trimmedName = validateName(name);
        validateHourlyRate(hourlyRate);
        validateBatteryLevel(batteryLevel);
        String trimmedStation = validateStation(station);

        existing.setCode(normalizedCode);
        existing.setName(trimmedName);
        existing.setHourlyRate(hourlyRate);
        existing.setBatteryLevel(batteryLevel);
        existing.setStation(trimmedStation);
        return dataStore.saveBike(existing);
    }

    public void delete(int id) {
        if (!dataStore.deleteBike(id)) {
            throw new IllegalArgumentException("Không tìm thấy xe để xóa với ID: " + id);
        }
    }

    private String normalizeAndValidateCode(String code, Integer currentId) {
        String normalized = code == null ? "" : code.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã xe phải từ 3–15 ký tự (chữ in hoa, số, dấu gạch ngang)");
        }
        Bike duplicate = dataStore.findBikeByCode(normalized);
        if (duplicate != null && (currentId == null || duplicate.getId() != currentId)) {
            throw new IllegalArgumentException("Mã xe đã tồn tại: " + normalized);
        }
        return normalized;
    }

    private String validateName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên xe phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validateHourlyRate(double hourlyRate) {
        if (hourlyRate <= 0 || hourlyRate > MAX_HOURLY_RATE) {
            throw new IllegalArgumentException("Giá thuê mỗi giờ phải > 0 và <= 5.000.000 VNĐ");
        }
    }

    private void validateBatteryLevel(int batteryLevel) {
        if (batteryLevel < 0 || batteryLevel > MAX_BATTERY_LEVEL) {
            throw new IllegalArgumentException("Mức pin phải từ 0 đến 100%");
        }
    }

    private String validateStation(String station) {
        String trimmed = station == null ? "" : station.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("Trạm đỗ phải từ 2–50 ký tự");
        }
        return trimmed;
    }
}

package com.demo.service;

import com.demo.repository.DataStore;

public class TripFeeService {
    public static final int MAX_HOURS = 72;
    public static final double MIN_AFTER_DURATION_FOR_GREEN15 = 500_000;
    public static final double MAX_GREEN15_DISCOUNT = 300_000;
    public static final double MAX_CAMPUS25_DISCOUNT = 600_000;

    @SuppressWarnings("unused")
    private final DataStore dataStore;

    public TripFeeService() {
        this(DataStore.getInstance());
    }

    public TripFeeService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public double calculateFee(double hourlyRate, int hours, String passCode) {
        if (hourlyRate <= 0) {
            throw new IllegalArgumentException("Giá thuê mỗi giờ phải lớn hơn 0");
        }
        if (hours <= 0 || hours > MAX_HOURS) {
            throw new IllegalArgumentException("Số giờ thuê phải từ 1 đến 72 giờ");
        }

        double subtotal = hourlyRate * hours;
        double durationDiscountRate;
        if (hours >= 8) {
            durationDiscountRate = 0.15;
        } else if (hours >= 4) {
            durationDiscountRate = 0.10;
        } else {
            durationDiscountRate = 0.0;
        }

        double afterDuration = subtotal * (1.0 - durationDiscountRate);
        double passDiscount = 0.0;

        if (passCode != null && !passCode.trim().isEmpty()) {
            String code = passCode.trim().toUpperCase();
            switch (code) {
                case "GREEN15":
                    // Seeded Bug #1: Kiểm tra ngưỡng trên subtotal thay vì afterDuration
                    if (subtotal >= MIN_AFTER_DURATION_FOR_GREEN15) {
                        passDiscount = Math.min(afterDuration * 0.15, MAX_GREEN15_DISCOUNT);
                    }
                    break;
                case "CAMPUS25":
                    passDiscount = Math.min(afterDuration * 0.25, MAX_CAMPUS25_DISCOUNT);
                    break;
                default:
                    throw new IllegalArgumentException("Mã thẻ ưu đãi không hợp lệ: " + passCode);
            }
        }

        return Math.round(Math.max(0.0, afterDuration - passDiscount));
    }
}

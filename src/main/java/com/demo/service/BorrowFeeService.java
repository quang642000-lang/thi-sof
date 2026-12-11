package com.demo.service;

import java.util.Locale;

public class BorrowFeeService {
    public static final double MAX_DAILY_RATE = 1_000_000.0;
    public static final int MAX_DAYS = 365;

    public static final double MIN_ORDER_STUDENT = 100_000.0;
    public static final double MAX_CAP_STUDENT = 30_000.0;

    public static final double MIN_ORDER_VIP = 200_000.0;
    public static final double MAX_CAP_VIP = 80_000.0;

    public double calculateFee(double dailyRate, int days, String memberCode) {
        if (Double.isNaN(dailyRate) || Double.isInfinite(dailyRate) || dailyRate <= 0 || dailyRate > MAX_DAILY_RATE) {
            throw new IllegalArgumentException("Đơn giá mượn/ngày phải lớn hơn 0 và không vượt quá " + (long) MAX_DAILY_RATE);
        }
        if (days <= 0 || days > MAX_DAYS) {
            throw new IllegalArgumentException("Số ngày mượn phải từ 1 đến " + MAX_DAYS);
        }

        double subtotal = dailyRate * days;
        double durationDiscountRate = getDurationDiscountRate(days);
        double afterDuration = subtotal * (1.0 - durationDiscountRate);

        double memberDiscount = 0.0;
        if (memberCode != null && !memberCode.trim().isEmpty()) {
            String normalized = memberCode.trim().toUpperCase(Locale.ROOT);
            if ("STUDENT10".equals(normalized)) {
                if (subtotal >= MIN_ORDER_STUDENT) {
                    memberDiscount = Math.min(afterDuration * 0.10, MAX_CAP_STUDENT);
                }
            } else if ("VIP20".equals(normalized)) {
                if (subtotal >= MIN_ORDER_VIP) {
                    memberDiscount = Math.min(afterDuration * 0.20, MAX_CAP_VIP);
                }
            } else {
                throw new IllegalArgumentException("Mã thành viên không hợp lệ: " + memberCode);
            }
        }

        return (double) Math.round(afterDuration - memberDiscount);
    }

    private double getDurationDiscountRate(int days) {
        if (days >= 30) {
            return 0.15;
        }
        if (days >= 14) {
            return 0.10;
        }
        if (days >= 7) {
            return 0.05;
        }
        return 0.0;
    }
}

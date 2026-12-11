package com.demo.selenium.utils;

public final class SlowMo {

    public static final long DEFAULT_VISIBLE_DELAY_MS = 800L;

    private SlowMo() {
    }

    public static long getDelayMs() {
        String raw = System.getProperty("slowMoMs", System.getenv("SLOW_MO_MS"));
        if (raw != null && !raw.trim().isEmpty()) {
            try {
                long parsed = Long.parseLong(raw.trim());
                if (parsed >= 0) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        boolean headless = Boolean.parseBoolean(System.getProperty("headless",
                System.getenv().getOrDefault("HEADLESS",
                        System.getenv().getOrDefault("CI", "false"))));
        return headless ? 0L : DEFAULT_VISIBLE_DELAY_MS;
    }

    public static void pause() {
        pause(1);
    }

    public static void pause(int multiplier) {
        long ms = getDelayMs() * Math.max(0, multiplier);
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

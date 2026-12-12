package com.smartcampus.parking.service;

/** Pure logic (no database) so it is easy to unit-test. */
public final class CongestionCalculator {

    private CongestionCalculator() { }

    /** occupancy % = occupied / total * 100 */
    public static int percent(long occupied, long total) {
        if (total == 0) return 0;
        return (int) Math.round(occupied * 100.0 / total);
    }

    /** below 50 = LOW, 50 to 80 = MEDIUM, above 80 = HIGH */
    public static String level(int percent) {
        if (percent < 50) return "LOW";
        if (percent <= 80) return "MEDIUM";
        return "HIGH";
    }
}

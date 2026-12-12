package com.smartcampus.parking.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CongestionCalculatorTest {

    @Test
    void halfFullZoneIsMedium() {
        int p = CongestionCalculator.percent(1, 2);
        assertEquals(50, p);
        assertEquals("MEDIUM", CongestionCalculator.level(p));
    }

    @Test
    void almostEmptyZoneIsLow() {
        assertEquals("LOW", CongestionCalculator.level(CongestionCalculator.percent(4, 10)));
    }

    @Test
    void almostFullZoneIsHigh() {
        assertEquals("HIGH", CongestionCalculator.level(CongestionCalculator.percent(9, 10)));
    }

    @Test
    void eightyPercentIsStillMedium() {
        assertEquals("MEDIUM", CongestionCalculator.level(80));
    }

    @Test
    void zoneWithNoSpotsDoesNotCrash() {
        assertEquals(0, CongestionCalculator.percent(0, 0));
        assertEquals("LOW", CongestionCalculator.level(0));
    }
}

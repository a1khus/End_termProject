package com.team.solar;

import static org.junit.jupiter.api.Assertions.*;

import com.team.solar.estimate.GeoUtil;
import com.team.solar.estimate.LatLng;
import com.team.solar.lead.SpamGuard;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnitTests {

    @Test
    void polygonAreaOfSmallSquareAtEquatorIsAbout12365Sqm() {
        List<LatLng> square = List.of(new LatLng(0.0, 0.0), new LatLng(0.0, 0.001),
                new LatLng(0.001, 0.001), new LatLng(0.001, 0.0));
        double area = GeoUtil.polygonAreaSqm(square);
        assertEquals(12365.0, area, 12365.0 * 0.01);
    }

    @Test
    void rateLimiterBlocksAfterMaxAndIsPerClient() {
        SpamGuard g = new SpamGuard(2, 10);
        assertTrue(g.allow("a"));
        assertTrue(g.allow("a"));
        assertFalse(g.allow("a"));
        assertTrue(g.allow("b"));
    }

    @Test
    void honeypotDetection() {
        SpamGuard g = new SpamGuard(5, 10);
        assertFalse(g.isHoneypotTripped(null));
        assertFalse(g.isHoneypotTripped("  "));
        assertTrue(g.isHoneypotTripped("http://spam"));
    }
}

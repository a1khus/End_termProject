package com.team.solar.estimate;

import java.util.List;

public final class GeoUtil {
    private static final double EARTH_RADIUS_M = 6371008.8;

    private GeoUtil() { }

    /**
     * Planar (equirectangular) shoelace area in square metres. Accurate for roof-sized polygons.
     * Assumes a simple (non self-intersecting) polygon; the points need not be closed.
     */
    public static double polygonAreaSqm(List<LatLng> pts) {
        int n = pts.size();
        double latSum = 0;
        for (LatLng p : pts) latSum += p.lat();
        double cosLat0 = Math.cos(Math.toRadians(latSum / n));
        LatLng origin = pts.get(0);
        double sum = 0;
        for (int i = 0; i < n; i++) {
            LatLng a = pts.get(i);
            LatLng b = pts.get((i + 1) % n);
            double ax = EARTH_RADIUS_M * Math.toRadians(a.lng() - origin.lng()) * cosLat0;
            double ay = EARTH_RADIUS_M * Math.toRadians(a.lat() - origin.lat());
            double bx = EARTH_RADIUS_M * Math.toRadians(b.lng() - origin.lng()) * cosLat0;
            double by = EARTH_RADIUS_M * Math.toRadians(b.lat() - origin.lat());
            sum += ax * by - bx * ay;
        }
        return Math.abs(sum) / 2.0;
    }
}

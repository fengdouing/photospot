package com.photospot.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 地理位置工具：
 * 1) geohash 编码（12 位）；
 * 2) 模糊坐标：按约 500m 网格取中心（0.005 度）。
 */
public final class GeoUtil {

    private static final String BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz";
    private static final double GRID = 0.005;

    private GeoUtil() {
    }

    /** 标准 geohash 编码 */
    public static String encode(double lat, double lng, int precision) {
        double[] latRange = {-90.0, 90.0};
        double[] lngRange = {-180.0, 180.0};
        StringBuilder sb = new StringBuilder();
        boolean isLng = true;
        int bit = 0;
        int ch = 0;
        while (sb.length() < precision) {
            if (isLng) {
                double mid = (lngRange[0] + lngRange[1]) / 2;
                if (lng >= mid) {
                    ch = (ch << 1) | 1;
                    lngRange[0] = mid;
                } else {
                    ch = ch << 1;
                    lngRange[1] = mid;
                }
            } else {
                double mid = (latRange[0] + latRange[1]) / 2;
                if (lat >= mid) {
                    ch = (ch << 1) | 1;
                    latRange[0] = mid;
                } else {
                    ch = ch << 1;
                    latRange[1] = mid;
                }
            }
            isLng = !isLng;
            bit++;
            if (bit == 5) {
                sb.append(BASE32.charAt(ch));
                bit = 0;
                ch = 0;
            }
        }
        return sb.toString();
    }

    /** 模糊坐标：四舍五入到约 500m 网格点（保留 3 位小数，约 500m 精度） */
    public static double mask(double v) {
        double grid = (v >= 0 ? 1 : -1) * (Math.floor(Math.abs(v) / GRID) + 0.5) * GRID;
        return BigDecimal.valueOf(grid).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }
}

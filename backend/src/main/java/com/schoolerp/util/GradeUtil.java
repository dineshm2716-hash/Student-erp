package com.schoolerp.util;

public final class GradeUtil {
    private GradeUtil() {}
    public static String grade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 40) return "D";
        return "F";
    }
    public static double round1(double v) { return Math.round(v * 10.0) / 10.0; }
}

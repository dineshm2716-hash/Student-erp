package com.schoolerp.util;

import java.util.stream.Collectors;
import java.util.Arrays;

public final class CsvUtil {
    private CsvUtil() {}
    public static String row(Object... cols) {
        return Arrays.stream(cols).map(c -> {
            String s = c == null ? "" : c.toString();
            if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;   // block spreadsheet formula injection
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }).collect(Collectors.joining(",")) + "\n";
    }
}

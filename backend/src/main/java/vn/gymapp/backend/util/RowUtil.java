package vn.gymapp.backend.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RowUtil {
    private RowUtil() {}

    public static Map<String, Object> of(Object... fields) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int index = 0; index < fields.length; index += 2) {
            row.put(fields[index].toString(), fields[index + 1]);
        }
        return row;
    }
}

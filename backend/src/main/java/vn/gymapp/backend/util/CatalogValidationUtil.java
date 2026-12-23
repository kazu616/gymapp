package vn.gymapp.backend.util;

import java.util.*;
import java.util.List;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.AccessWindow;

public final class CatalogValidationUtil {
    private CatalogValidationUtil() {}

    public static void requiredFields(Map<String,Object> data,String... fields) {
        for(String field:fields) required(data,field);
    }

    public static void options(String raw,Set<String> options,boolean singletonAllDay) {
        List<String> selected = Arrays.asList(raw.split(",",-1));
        if(!options.containsAll(selected) || new HashSet<>(selected).size()!=selected.size()
                || singletonAllDay && selected.contains(AccessWindow.ALL_DAY.name()) && selected.size()!=1)
            throw Problem.invalid("Danh sách giá trị lựa chọn không hợp lệ.");
    }
}

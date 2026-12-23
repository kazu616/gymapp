package vn.gymapp.backend.util;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.*;
import vn.gymapp.backend.model.enums.FilterOperator;
import vn.gymapp.backend.service.dto.catalog.CatalogFilter;

public final class RowSearchUtil {
    private RowSearchUtil(){}
    public static String normalized(Object value){
        return Normalizer.normalize(Objects.toString(value,""),Normalizer.Form.NFD).replaceAll("\\p{M}","")
                .toLowerCase(Locale.ROOT).replace('đ','d');
    }
    public static boolean matches(Map<String,Object> row,CatalogFilter filter){
        Object raw = row.get(filter.field());
        String text = Objects.toString(raw, "");
        FilterOperator operator = filter.operator();
        if (operator == FilterOperator.EMPTY) return text.isEmpty();
        if (operator == FilterOperator.NOT_EMPTY) return !text.isEmpty();
        if (raw == null) return false;
        if (filter.dateOnly() && text.length() >= 10) text = text.substring(0, 10);
        if (operator == FilterOperator.CONTAINS) return normalized(text).contains(normalized(filter.value()));
        int comparison = compare(text, filter.value(), filter, raw);
        return switch (operator) {
            case EQUAL -> comparison == 0;
            case GREATER_OR_EQUAL -> comparison >= 0;
            case LESS_OR_EQUAL -> comparison <= 0;
            case BETWEEN -> comparison >= 0 && compare(text, filter.end(), filter, raw) <= 0;
            default -> false;
        };
    }
    private static int compare(String a,String b,CatalogFilter filter,Object raw){
        if(filter.numeric())return new BigDecimal(a).compareTo(new BigDecimal(b));
        if(raw instanceof java.time.LocalTime)return java.time.LocalTime.parse(a).compareTo(java.time.LocalTime.parse(b));
        if(raw instanceof java.time.LocalDateTime&&!filter.dateOnly())return java.time.LocalDateTime.parse(a.replace(' ','T')).compareTo(java.time.LocalDateTime.parse(b.replace(' ','T')));
        return normalized(a).compareTo(normalized(b));
    }
}

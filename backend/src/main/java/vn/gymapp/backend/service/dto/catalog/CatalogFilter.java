package vn.gymapp.backend.service.dto.catalog;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import vn.gymapp.backend.model.enums.FilterOperator;
import vn.gymapp.backend.model.enums.Resource;

/** Validated column filters. Identifiers and operators never come directly from SQL input. */
public record CatalogFilter(String field, FilterOperator operator, String value, String end) {
    private static final Set<String> TIMES=Set.of("opens_at","closes_at","shift_starts_at","shift_ends_at");
    public static List<CatalogFilter> validate(Resource resource,List<CatalogFilter> filters) {
        if(filters==null || filters.size()>40) throw new IllegalArgumentException("Bộ lọc không hợp lệ.");
        HashSet<String> allowed = new HashSet<>(resource.fields);
        if (resource == Resource.MEMBER) allowed.remove("cccd");
        allowed.add(resource.key());
        if(resource.scoped()) allowed.add("branch_id");
        if(resource==Resource.MEMBER) allowed.addAll(List.of("access_code","plan_name","plan_ends_at","membership_status"));
        if(resource==Resource.REPAIR) allowed.addAll(List.of("asset_code","equipment_name"));
        if(resource==Resource.DAY_PASS) allowed.addAll(List.of("plan_code","plan_name"));
        if(resource==Resource.STAFF) allowed.addAll(List.of("managed_members","access_code"));
        if(resource==Resource.BRANCH)allowed.add("tenant_name");
        if(resource==Resource.LICENSE)allowed.addAll(List.of("branch_name", "tenant_id", "license_status"));
        HashSet<String> seen = new HashSet<String>();
        for(CatalogFilter filter:filters) {
            if(filter==null || !allowed.contains(filter.field) || !seen.add(filter.field)
                    || filter.operator == null)
                throw new IllegalArgumentException("Cột hoặc điều kiện lọc không hợp lệ.");
            if (filter.operator != FilterOperator.EMPTY && filter.operator != FilterOperator.NOT_EMPTY) {
                if (filter.operator.requiresDate() && !filter.date())
                    throw new IllegalArgumentException("Chỉ cột ngày được tìm theo khoảng.");
                filter.parameter(filter.value);
                if (filter.operator == FilterOperator.BETWEEN) {
                    filter.parameter(filter.end);
                    if(filter.compare(filter.value,filter.end)>0) throw new IllegalArgumentException("Giá trị bắt đầu phải nhỏ hơn hoặc bằng giá trị kết thúc.");
                }
            }
        }
        return List.copyOf(filters);
    }

    public boolean numeric() {
        return field.equals("id") || field.endsWith("_id") || field.endsWith("_vnd")
                || Set.of("duration_value","managed_members","electricity_kwh","water_m3").contains(field);
    }
    public boolean date() {
        return field.endsWith("_on") || field.equals("date_of_birth") || field.equals("period_month") || field.endsWith("_at") && !TIMES.contains(field);
    }
    public boolean dateOnly() { return date() && value!=null && value.matches("\\d{4}-\\d{2}-\\d{2}"); }

    public Object parameter(String text) {
        if(text==null || text.isBlank() || text.length()>500) throw new IllegalArgumentException("Nhập giá trị cho điều kiện lọc.");
        try {
            if (operator == FilterOperator.CONTAINS) return text.strip();
            if(field.equals("is_active")) {
                if(!Set.of("true","false").contains(text)) throw new IllegalArgumentException();
                return text.equals("true")?1:0;
            }
            if(numeric()) return new BigDecimal(text);
            if(date()) {
                if(text.matches("\\d{4}-\\d{2}-\\d{2}")) return LocalDate.parse(text).toString();
                return LocalDateTime.parse(text.replace(' ','T')).toString();
            }
            if(TIMES.contains(field)) return LocalTime.parse(text).toString();
            return text.strip();
        } catch(IllegalArgumentException|DateTimeException e) { throw new IllegalArgumentException("Giá trị lọc không đúng định dạng số hoặc ngày giờ."); }
    }

    private int compare(String a,String b) {
        if(numeric()) return new BigDecimal(a).compareTo(new BigDecimal(b));
        return a.compareTo(b);
    }
}

package vn.gymapp.client.view.common;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

public final class Vietnamese {
    private static final Locale VI=Locale.forLanguageTag("vi-VN");
    private static final Map<String,String> LABELS=Map.ofEntries(
            Map.entry("id","Mã bản ghi"),
            Map.entry("intent","Nội dung thanh toán"),
            Map.entry("payment_status","Trạng thái thanh toán"),
            Map.entry("settled_at","Ngày hoàn tất"),
            Map.entry("provider_transaction_no","Mã giao dịch cũ"),
            Map.entry("upgraded_from_id","Mã kỳ gói trước khi chuyển"),
            Map.entry("credit_amount_vnd","Tiền khấu trừ"),
            Map.entry("superseded_at","Ngừng hiệu lực do chuyển gói"),
            Map.entry("plan_name","Gói tập"),
            Map.entry("plan_starts_at","Ngày bắt đầu gói"),
            Map.entry("plan_ends_at","Hạn sử dụng"),
            Map.entry("membership_status","Tình trạng gói"),
            Map.entry("branch_id","Mã chi nhánh"),
            Map.entry("tenant_id","Mã đại lý"),
            Map.entry("tenant_name","Đại lý"),Map.entry("branch_name","Chi nhánh"),
            Map.entry("code","Mã danh mục"),
            Map.entry("name","Tên"),
            Map.entry("legal_name","Tên đại lý"),
            Map.entry("tax_code","Mã số thuế"),
            Map.entry("billing_address","Địa chỉ xuất hóa đơn"),
            Map.entry("representative_name","Người đại diện"),
            Map.entry("representative_phone","SĐT người đại diện"),
            Map.entry("representative_email","Email người đại diện"),
            Map.entry("is_active","Trạng thái"),
            Map.entry("address","Địa chỉ"),
            Map.entry("opened_on","Ngày khai trương"),
            Map.entry("opens_at","Giờ mở cửa"),
            Map.entry("closes_at","Giờ đóng cửa"),
            Map.entry("bank_name","Ngân hàng"),
            Map.entry("bank_account_no","Số tài khoản"),
            Map.entry("bank_account_holder","Chủ tài khoản"),
            Map.entry("payment_methods","Phương thức thanh toán"),
            Map.entry("payment_method","Phương thức thanh toán"),
            Map.entry("license_uuid","Mã giấy phép"),
            Map.entry("license_status","Trạng thái giấy phép"),
            Map.entry("license_id","Giấy phép"),
            Map.entry("starts_at","Bắt đầu hiệu lực"),
            Map.entry("expires_at","Hết hiệu lực"),
            Map.entry("amount_vnd","Số tiền"),
            Map.entry("paid_at","Ngày thanh toán"),
            Map.entry("issued_at","Ngày cấp"),
            Map.entry("revoked_at","Ngày thu hồi"),
            Map.entry("revocation_note","Lý do thu hồi"),
            Map.entry("created_at","Ngày tạo"),
            Map.entry("full_name","Họ và tên"),
            Map.entry("date_of_birth","Ngày sinh"),
            Map.entry("gender","Giới tính"),
            Map.entry("phone","Số điện thoại"),
            Map.entry("phone_e164","Số điện thoại"),
            Map.entry("cccd","Số CCCD"),
            Map.entry("email","Email"),
            Map.entry("nfc_uid","Mã ra vào"),Map.entry("access_code","Mã vào phòng"),
            Map.entry("coach_staff_id","PT phụ trách"),
            Map.entry("note","Ghi chú"),
            Map.entry("description","Mô tả"),
            Map.entry("kind","Loại gói"),
            Map.entry("duration_value","Thời lượng"),
            Map.entry("duration_unit","Đơn vị thời lượng"),
            Map.entry("access_windows","Khung giờ tập"),
            Map.entry("list_price_vnd","Giá niêm yết"),
            Map.entry("service_ids","Dịch vụ trong gói"),
            Map.entry("membership_id","Mã lượt mua gói"),
            Map.entry("day_pass_id","Mã vé ngày"),
            Map.entry("staff_id","Mã nhân viên"),
            Map.entry("checked_in_at","Giờ vào"),
            Map.entry("checked_out_at","Giờ ra"),
            Map.entry("member_id","Mã hội viên"),
            Map.entry("plan_id","Mã gói tập"),
            Map.entry("renewed_from_id","Mã lượt mua trước"),
            Map.entry("ends_at","Kết thúc hiệu lực"),
            Map.entry("paid_amount_vnd","Số tiền đã trả"),
            Map.entry("voided_at","Ngày hủy"),
            Map.entry("void_reason","Lý do hủy"),
            Map.entry("visit_on","Ngày tập"),
            Map.entry("role","Vai trò"),
            Map.entry("monthly_salary_vnd","Lương tháng"),
            Map.entry("hired_on","Ngày vào làm"),
            Map.entry("shift_starts_at","Bắt đầu ca"),
            Map.entry("shift_ends_at","Kết thúc ca"),
            Map.entry("username","Tên đăng nhập"),
            Map.entry("password","Mật khẩu"),
            Map.entry("managed_members","Hội viên phụ trách"),
            Map.entry("asset_code","Mã thiết bị"),
            Map.entry("equipment_name","Tên thiết bị"),
            Map.entry("plan_code","Mã gói tập"),
            Map.entry("order_code","Mã thanh toán"),
            Map.entry("member_code","Mã hội viên"),
            Map.entry("model_name","Mẫu thiết bị"),
            Map.entry("status","Trạng thái"),
            Map.entry("unit_price_vnd","Đơn giá"),
            Map.entry("purchased_on","Ngày mua"),
            Map.entry("equipment_id","Mã thiết bị"),
            Map.entry("started_at","Bắt đầu sửa"),
            Map.entry("finished_at","Hoàn tất sửa"),
            Map.entry("cost_vnd","Chi phí sửa chữa"),
            Map.entry("period_month","Tháng ghi nhận"),
            Map.entry("electricity_kwh","Điện tiêu thụ (kWh)"),
            Map.entry("electricity_rate_vnd","Đơn giá điện (₫/kWh)"),
            Map.entry("water_m3","Nước tiêu thụ (m³)"),
            Map.entry("water_rate_vnd","Đơn giá nước (₫/m³)"),
            Map.entry("payroll_vnd","Tiền lương"),
            Map.entry("other_operating_vnd","Chi phí vận hành khác"),
            Map.entry("updated_at","Cập nhật lần cuối"),
            Map.entry("quantity","Số lượng"),
            Map.entry("total_vnd","Tổng giá trị"),
            Map.entry("month","Tháng báo cáo"),
            Map.entry("membership_vnd","Doanh thu gói dài hạn"),
            Map.entry("day_pass_vnd","Doanh thu vé tập ngày"),
            Map.entry("repairs_vnd","Chi phí sửa chữa"),
            Map.entry("electricity_vnd","Tiền điện"),
            Map.entry("water_vnd","Tiền nước"),
            Map.entry("other_vnd","Chi phí khác"),
            Map.entry("revenue_vnd","Tổng doanh thu"),
            Map.entry("expenses_vnd","Tổng chi phí"),
            Map.entry("net_vnd","Kết quả sau chi phí"),
            Map.entry("monthly_cost_recorded","Chi phí tháng"),
            Map.entry("renewals_final","Số liệu gia hạn"),
            Map.entry("conversion_final","Số liệu chuyển đổi"),
            Map.entry("renewal_cohort","Lượt mua đến hạn"),
            Map.entry("renewed","Lượt đã gia hạn"),
            Map.entry("renewal_percent","Tỷ lệ gia hạn"),
            Map.entry("conversion_cohort","Khách tập ngày đủ điều kiện"),
            Map.entry("converted","Khách đã mua gói dài hạn"),
            Map.entry("conversion_percent","Tỷ lệ chuyển đổi"),
            Map.entry("unidentified_day_pass_bills","Vé ngày thiếu số điện thoại"),
            Map.entry("license_sales","Giao dịch giấy phép"),
            Map.entry("license_revenue_vnd","Doanh thu giấy phép")
    );
    private static final Map<String,String> VALUES=Map.ofEntries(
            Map.entry("PLATFORM_ADMIN","Quản trị nền tảng"),Map.entry("TENANT_ADMIN","Chủ đại lý"),Map.entry("BRANCH_ADMIN","Quản lý chi nhánh"),
            Map.entry("PT","Huấn luyện viên"),Map.entry("ATTENDANT","Lễ tân"),
            Map.entry("FEMALE","Nữ"),Map.entry("MALE","Nam"),Map.entry("OTHER","Khác"),
            Map.entry("CASH","Tiền mặt"),Map.entry("TRANSFER","Chuyển khoản"),Map.entry("CARD","Thẻ ngân hàng"),
            Map.entry("PURCHASE","Mua gói"),Map.entry("RENEW","Gia hạn"),Map.entry("UPGRADE","Chuyển gói"),
            Map.entry("DAY_PASS","Vé tập ngày"),Map.entry("MEMBERSHIP","Gói dài hạn"),
            Map.entry("DAY","Ngày"),Map.entry("MONTH","Tháng"),
            Map.entry("AM","Sáng (05:00–07:00)"),Map.entry("PM","Tối (18:00–21:00)"),Map.entry("ALL_DAY","Cả ngày"),
            Map.entry("ACTIVE","Đang sử dụng"),Map.entry("OUT_OF_SERVICE","Tạm ngừng"),
            Map.entry("IN_REPAIR","Đang sửa"),Map.entry("RETIRED","Đã thanh lý")
    );
    private static final Map<String,List<String>> OPTIONS=Map.of(
            "is_active",List.of("true","false"),"gender",List.of("","FEMALE","MALE","OTHER"),
            "role",List.of("BRANCH_ADMIN","PT","ATTENDANT"),"payment_method",List.of("CASH","TRANSFER"),
            "kind",List.of("DAY_PASS","MEMBERSHIP"),"duration_unit",List.of("DAY","MONTH"),
            "access_windows",List.of("ALL_DAY","AM","PM","AM,PM"),
            "status",List.of("ACTIVE","OUT_OF_SERVICE","IN_REPAIR","RETIRED"),
            "payment_methods",List.of("CASH","TRANSFER","CASH,TRANSFER")
    );
    private static final Set<String> DATE_FIELDS=Set.of("opened_on","date_of_birth","visit_on","hired_on","purchased_on");
    private static final Set<String> TIME_FIELDS=Set.of("opens_at","closes_at","shift_starts_at","shift_ends_at");
    private static final Set<String> PRECISION_RATES=Set.of("electricity_rate_vnd","water_rate_vnd");
    private static final Pattern FIELD_TOKEN=Pattern.compile("\\b[a-z][a-z0-9]*(?:_[a-z0-9]+)*\\b");
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter DATE_TIME=DateTimeFormatter.ofPattern("HH:mm · dd/MM/uuuu");
    private static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("HH:mm");

    private Vietnamese() {}

    public static String label(String key) {
        return LABELS.getOrDefault(key,"Thông tin");
    }

    public static String label(String page,String key) {
        if ("member".equals(page) && "access_code".equals(key)) return "Mã hội viên";
        if ("day-pass".equals(page) && "nfc_uid".equals(key)) return "Mã hội viên ngày";
        if ("staff".equals(page) && "access_code".equals(key)) return "Mã nhân viên";
        if(key.equals("id") && Set.of("tenant","branch","service","plan").contains(page)) return "Mã bản ghi";
        if (key.equals("name") || key.equals("code") || key.equals("id")) {
            String entity=switch(page) {
                case "tenant" -> "đại lý"; case "branch" -> "chi nhánh"; case "member" -> "hội viên";
                case "staff" -> "nhân viên"; case "service" -> "dịch vụ"; case "plan" -> "gói tập";
                case "license" -> "giao dịch"; case "membership" -> "lượt mua"; case "day-pass" -> "vé ngày";
                case "attendance" -> "lượt ra vào"; case "equipment" -> "thiết bị"; case "repair" -> "phiếu sửa";
                default -> "";
            };
            if (!entity.isEmpty()) return (key.equals("name")?"Tên ":"Mã ")+entity;
        }
        return label(key);
    }

    public static String option(String key,String code) {
        if (key.equals("license_status")) return switch (code) {
            case "SCHEDULED" -> "Chưa có hiệu lực";
            case "ACTIVE" -> "Đang hoạt động";
            case "REVOKED" -> "Đã thu hồi";
            case "EXPIRED" -> "Đã hết hạn";
            default -> "—";
        };
        if(code.isEmpty()) return "Không xác định";
        if(key.equals("is_active")) return code.equals("true")?"Đang hoạt động":"Đã ngừng";
        return String.join(" · ",Arrays.stream(code.split(",")).map(v->VALUES.getOrDefault(v,v)).toList());
    }

    public static List<String> options(String field) { return OPTIONS.getOrDefault(field,List.of()); }

    public static String raw(JsonNode value) {
        if(value==null || value.isNull() || value.isMissingNode()) return "";
        return value.isValueNode()?value.asText():value.toString();
    }

    private static final com.fasterxml.jackson.databind.ObjectMapper JSON = new com.fasterxml.jackson.databind.ObjectMapper();

    public static JsonNode node(Object value) { return JSON.valueToTree(value); }

    public static String format(String key,JsonNode value) {
        String data=raw(value);
        if(data.isEmpty()) return "—";
        if (key.equals("license_status")) return option(key, data);
        if(key.equals("membership_status")) return switch(data) {
            case "CURRENT" -> "Đang tập";
            case "SCHEDULED" -> "Chờ hiệu lực";
            case "RENEWABLE" -> "Còn hạn gia hạn";
            case "EXPIRED" -> "Đã hết hạn";
            default -> "Chưa đăng ký";
        };
        if(key.equals("is_active")) return option(key,value.asBoolean()?"true":"false");
        if(key.equals("monthly_cost_recorded")) return value.asBoolean()?"Đã nhập":"Chưa nhập";
        if(key.equals("renewals_final") || key.equals("conversion_final")) return value.asBoolean()?"Đã chốt":"Tạm tính";
        if(key.endsWith("_vnd") && value.isNumber()) return number(value.decimalValue(),PRECISION_RATES.contains(key)?2:0)+" ₫";
        if(key.endsWith("_percent") && value.isNumber()) return number(value.decimalValue(),2)+"%";
        if (key.equals("month") || key.equals("period_month")) {
            try { return YearMonth.parse(data.substring(0,7)).format(DateTimeFormatter.ofPattern("MM/uuuu")); }
            catch(DateTimeParseException|IndexOutOfBoundsException ignored) {}
        }
        if(DATE_FIELDS.contains(key)) {
            try { return LocalDate.parse(data).format(DATE); }
            catch(DateTimeParseException ignored) {}
        }
        if(TIME_FIELDS.contains(key)) {
            try { return LocalTime.parse(data).format(TIME); }
            catch(DateTimeParseException ignored) {}
        }
        if(key.endsWith("_at")) {
            try { return LocalDateTime.parse(data.replace(' ','T')).format(DATE_TIME); }
            catch(DateTimeParseException ignored) {}
        }
        if(OPTIONS.containsKey(key) || key.equals("role")) return option(key,data);
        if(value.isNumber() && !key.equals("id") && !key.endsWith("_id")) return number(value.decimalValue(),3);
        return data;
    }

    public static String number(BigDecimal value,int decimals) {
        NumberFormat format = NumberFormat.getNumberInstance(VI);
        format.setMaximumFractionDigits(decimals);
        return format.format(value);
    }

    public static String hint(String key) {
        if (key.equals("cccd")) return "12 chữ số, có thể để trống";
        if(DATE_FIELDS.contains(key)) return "dd/mm/yyyy";
        if(TIME_FIELDS.contains(key)) return "hh:mm";
        if(key.endsWith("_at")) return "dd/mm/yyyy  ·  hh:mm";
        return "";
    }

    static boolean calendarDate(String key) {
        return DATE_FIELDS.contains(key) || (key.endsWith("_at") && !TIME_FIELDS.contains(key));
    }

    public static boolean dateOrTime(String key) {
        return DATE_FIELDS.contains(key) || TIME_FIELDS.contains(key) || key.endsWith("_at")
                || key.equals("period_month");
    }

    public static String message(String text) {
        if(!text.startsWith("Cần nhập ")) return text;
        return FIELD_TOKEN.matcher(text).replaceAll(match->LABELS.getOrDefault(match.group(),match.group()));
    }
}

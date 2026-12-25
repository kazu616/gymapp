package vn.gymapp.backend.util;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.time.*;
import java.util.Locale;
import java.util.Map;
import vn.gymapp.backend.exception.Problem;

public final class InputUtil {
    private InputUtil() {}

    public static String catalogText(String field, String value) {
        String normalized = switch (field) {
            case "code", "asset_code", "tax_code" -> Normalizer.normalize(value, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "")
                    .replace('đ', 'd').replace('Đ', 'D')
                    .replaceAll("(?U)\\s", "_");
            default -> value.trim();
        };
        validateLength(field, normalized);
        return normalized.isEmpty() ? null : normalized;
    }

    public static void validateLength(String key, String value) {
        if (value == null) return;
        int limit = switch (key) {
            case "code", "asset_code", "tax_code" -> 100;
            case "note", "description", "revocation_note", "address", "billing_address" -> 500;
            case "phone", "representative_phone", "phone_e164" -> 20;
            case "bank_account_no" -> 34;
            case "name", "full_name", "legal_name", "model_name", "representative_name",
                    "username", "email", "representative_email", "bank_account_holder" -> 200;
            default -> Integer.MAX_VALUE;
        };
        if (value.codePointCount(0, value.length()) > limit)
            throw Problem.invalid("Nội dung vượt quá giới hạn " + limit + " ký tự.");
    }

    public static String text(Map<String,Object> data, String key) {
        Object value=data.get(key);
        if (value==null) return null;
        String text=value.toString().trim();
        return text.isEmpty()?null:text;
    }

    public static String required(String value, String key) {
        if (value == null || value.isBlank()) throw Problem.invalid("Cần nhập " + key + ".");
        validateLength(key, value);
        return value.trim();
    }

    public static long positiveId(Long value, String key) {
        if (value == null || value <= 0) throw Problem.invalid(key + " phải là mã số dương.");
        return value;
    }

    public static String required(Map<String,Object> data, String key) {
        String value=text(data,key);
        if (value==null) throw Problem.invalid("Cần nhập " + key + ".");
        return value;
    }

    public static long id(Map<String,Object> data, String key) {
        try {
            long value=Long.parseLong(required(data,key));
            if (value>0) return value;
        } catch (NumberFormatException ignored) {}
        throw Problem.invalid(key+" phải là mã số dương.");
    }

    public static long number(Map<String,Object> row,String key) { return ((Number) row.get(key)).longValue(); }

    public static LocalDateTime datetime(Object value) {
        if (value instanceof Timestamp timestamp) return timestamp.toLocalDateTime();
        if (value instanceof LocalDateTime datetime) return datetime;
        return LocalDateTime.parse(value.toString().replace(' ','T'));
    }

    public static LocalTime time(Object value) {
        if(value instanceof java.sql.Time time) return time.toLocalTime();
        return LocalTime.parse(value.toString());
    }

    public static boolean active(Object value) {
        return Boolean.TRUE.equals(value) || value instanceof Number n && n.intValue()!=0 || "true".equalsIgnoreCase(String.valueOf(value));
    }

    public static BigDecimal amount(Map<String,Object> data,String key) {
        return amount(new BigDecimal(required(data,key)), key);
    }

    public static BigDecimal amount(BigDecimal value, String key) {
        if (value == null) throw Problem.invalid("Cần nhập " + key + ".");
        if (value.signum()<0 || value.stripTrailingZeros().scale()>0) throw Problem.invalid(key+" phải là số nguyên không âm.");
        return value;
    }

    public static String nfc(String value) {
        if (value==null) return null;
        String card=value.trim().toUpperCase(Locale.ROOT);
        if (!card.matches("[A-Z0-9:_-]{1,64}")) throw Problem.invalid("Mã ra vào không hợp lệ.");
        return card;
    }

    public static String phone(String value) {
        if (value==null) return null;
        String clean=value.replaceAll("[\\s().-]","");
        if (clean.startsWith("0")) clean="+84"+clean.substring(1);
        if(!clean.matches("\\+[1-9][0-9]{7,14}")) throw Problem.invalid("Số điện thoại cần đúng định dạng quốc tế hoặc số Việt Nam.");
        return clean;
    }

    public static LocalDateTime atMillis(LocalDateTime dt) {
        return dt.truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
    }
}

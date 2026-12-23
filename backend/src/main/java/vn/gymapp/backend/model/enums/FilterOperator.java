package vn.gymapp.backend.model.enums;

public enum FilterOperator {
    CONTAINS("contains"),
    EQUAL("eq"),
    GREATER_OR_EQUAL("gte"),
    LESS_OR_EQUAL("lte"),
    BETWEEN("between"),
    EMPTY("empty"),
    NOT_EMPTY("notempty");

    private final String code;

    FilterOperator(String code) {
        this.code = code;
    }

    public static FilterOperator fromCode(String code) {
        for (FilterOperator operator : values()) {
            if (operator.code.equals(code)) return operator;
        }
        throw new IllegalArgumentException("Điều kiện lọc không hợp lệ.");
    }

    public boolean requiresDate() {
        return this == GREATER_OR_EQUAL || this == LESS_OR_EQUAL || this == BETWEEN;
    }
}

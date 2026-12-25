package vn.gymapp.backend.model.enums;

import java.util.List;

/** Public catalog fields. Internal columns such as password hashes are never selectable. */
public enum Resource {
    ATTENDANCE("membership_id", "day_pass_id", "staff_id", "nfc_uid", "checked_in_at", "checked_out_at"),
    BRANCH("tenant_id", "code", "name", "address", "opened_on", "opens_at", "closes_at", "bank_name", "bank_account_no", "bank_account_holder", "payment_methods", "is_active"),
    COST("period_month", "electricity_kwh", "electricity_rate_vnd", "water_m3", "water_rate_vnd", "payroll_vnd", "other_operating_vnd", "note"),
    DAY_PASS("plan_id", "nfc_uid", "visit_on", "paid_at", "paid_amount_vnd", "payment_method", "voided_at", "void_reason"),
    EQUIPMENT("asset_code", "name", "model_name", "status", "unit_price_vnd", "purchased_on", "note"),
    REPAIR("equipment_id", "started_at", "finished_at", "cost_vnd", "note"),
    SERVICE("code", "name", "description", "is_active"),
    LICENSE("license_uuid", "starts_at", "expires_at", "amount_vnd", "payment_method", "paid_at", "issued_at", "revoked_at", "revocation_note"),
    MEMBER("coach_staff_id", "full_name", "date_of_birth", "gender", "phone_e164", "cccd", "email", "address", "note", "is_active"),
    MEMBERSHIP("member_id", "plan_id", "renewed_from_id", "starts_at", "ends_at", "paid_at", "paid_amount_vnd", "payment_method", "voided_at", "void_reason", "upgraded_from_id", "credit_amount_vnd", "superseded_at"),
    PLAN("code", "name", "kind", "duration_value", "duration_unit", "access_windows", "list_price_vnd", "description", "is_active"),
    STAFF("full_name", "date_of_birth", "gender", "phone", "email", "address", "role", "monthly_salary_vnd", "hired_on", "shift_starts_at", "shift_ends_at", "username", "is_active"),
    TENANT("code", "legal_name", "tax_code", "billing_address", "representative_name", "representative_phone", "representative_email", "is_active");

    public final List<String> fields;

    Resource(String... fields) {
        this.fields = List.of(fields);
    }

    public boolean scoped() { return this != TENANT && this != BRANCH; }
    public String key() { return this == COST ? "period_month" : "id"; }
}

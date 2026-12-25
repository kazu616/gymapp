package vn.gymapp.backend.service.mapper;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.Hibernate;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.model.enums.DurationUnit;
import vn.gymapp.backend.model.enums.EquipmentStatus;
import vn.gymapp.backend.model.enums.Gender;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PlanKind;
import vn.gymapp.backend.model.enums.StaffRole;

/** Internal values for dynamic searches and partial updates. Never serialize JPA associations. */
public final class EntityMapper {
    private EntityMapper() {}

    public static Object create(Class<?> type, Map<String, Object> values) {
        Object target;
        if (type == Attendance.class) target = new Attendance();
        else if (type == Branch.class) target = new Branch();
        else if (type == BranchMonthCost.class) target = new BranchMonthCost();
        else if (type == DayPass.class) target = new DayPass();
        else if (type == Equipment.class) target = new Equipment();
        else if (type == EquipmentRepair.class) target = new EquipmentRepair();
        else if (type == GymService.class) target = new GymService();
        else if (type == LicenseSale.class) target = new LicenseSale();
        else if (type == Member.class) target = new Member();
        else if (type == Membership.class) target = new Membership();
        else if (type == Plan.class) target = new Plan();
        else if (type == StaffAccount.class) target = new StaffAccount();
        else if (type == Tenant.class) target = new Tenant();
        else throw new IllegalArgumentException("Loại dữ liệu không hợp lệ.");
        apply(target, values);
        return target;
    }


    public static Map<String, Object> values(Object entity) {
        if (entity == null) return null;
        Object source = Hibernate.unproxy(entity);
        LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
        switch (source) {
            case Attendance e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("membership_id", e.membershipId);
                row.put("day_pass_id", e.dayPassId);
                row.put("staff_id", e.staffId);
                row.put("nfc_uid", e.nfcUid);
                row.put("checked_in_at", e.checkedInAt);
                row.put("checked_out_at", e.checkedOutAt);
                row.put("open_nfc_uid", e.openNfcUid);
            }
            case Branch e -> {
                row.put("id", e.id);
                row.put("tenant_id", e.tenantId);
                row.put("code", e.code);
                row.put("name", e.name);
                row.put("address", e.address);
                row.put("opened_on", e.openedOn);
                row.put("opens_at", e.opensAt);
                row.put("closes_at", e.closesAt);
                row.put("bank_name", e.bankName);
                row.put("bank_account_no", e.bankAccountNo);
                row.put("bank_account_holder", e.bankAccountHolder);
                row.put("payment_methods", e.paymentMethods);
                row.put("is_active", e.isActive);
                row.put("created_at", e.createdAt);
            }
            case BranchMonthCost e -> {
                row.put("branch_id", e.branchId);
                row.put("period_month", e.periodMonth);
                row.put("electricity_kwh", e.electricityKwh);
                row.put("electricity_rate_vnd", e.electricityRateVnd);
                row.put("water_m3", e.waterM3);
                row.put("water_rate_vnd", e.waterRateVnd);
                row.put("payroll_vnd", e.payrollVnd);
                row.put("other_operating_vnd", e.otherOperatingVnd);
                row.put("note", e.note);
                row.put("updated_at", e.updatedAt);
            }
            case DayPass e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("plan_id", e.planId);
                row.put("guest_phone_key", e.guestPhoneKey);
                row.put("nfc_uid", e.nfcUid);
                row.put("visit_on", e.visitOn);
                row.put("paid_at", e.paidAt);
                row.put("paid_amount_vnd", e.paidAmountVnd);
                row.put("payment_method", enumName(e.paymentMethod));
                row.put("voided_at", e.voidedAt);
                row.put("void_reason", e.voidReason);
            }
            case Equipment e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("asset_code", e.assetCode);
                row.put("name", e.name);
                row.put("model_name", e.modelName);
                row.put("status", enumName(e.status));
                row.put("unit_price_vnd", e.unitPriceVnd);
                row.put("purchased_on", e.purchasedOn);
                row.put("note", e.note);
                row.put("created_at", e.createdAt);
            }
            case EquipmentRepair e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("equipment_id", e.equipmentId);
                row.put("started_at", e.startedAt);
                row.put("finished_at", e.finishedAt);
                row.put("cost_vnd", e.costVnd);
                row.put("note", e.note);
            }
            case GymService e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("code", e.code);
                row.put("name", e.name);
                row.put("description", e.description);
                row.put("is_active", e.isActive);
                row.put("created_at", e.createdAt);
            }
            case LicenseSale e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("license_uuid", e.licenseUuid);
                row.put("starts_at", e.startsAt);
                row.put("expires_at", e.expiresAt);
                row.put("amount_vnd", e.amountVnd);
                row.put("payment_method", enumName(e.paymentMethod));
                row.put("paid_at", e.paidAt);
                row.put("issued_at", e.issuedAt);
                row.put("signed_payload", e.signedPayload);
                row.put("revoked_at", e.revokedAt);
                row.put("revocation_note", e.revocationNote);
                row.put("created_at", e.createdAt);
            }
            case Member e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("coach_staff_id", e.coachStaffId);
                row.put("full_name", e.fullName);
                row.put("date_of_birth", e.dateOfBirth);
                row.put("gender", enumName(e.gender));
                row.put("phone_e164", e.phoneE164);
                row.put("cccd", e.cccd);
                row.put("email", e.email);
                row.put("address", e.address);
                row.put("nfc_uid", e.nfcUid);
                row.put("note", e.note);
                row.put("is_active", e.isActive);
                row.put("created_at", e.createdAt);
            }
            case Membership e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("member_id", e.memberId);
                row.put("plan_id", e.planId);
                row.put("renewed_from_id", e.renewedFromId);
                row.put("buyer_phone_key", e.buyerPhoneKey);
                row.put("starts_at", e.startsAt);
                row.put("ends_at", e.endsAt);
                row.put("paid_at", e.paidAt);
                row.put("paid_amount_vnd", e.paidAmountVnd);
                row.put("payment_method", enumName(e.paymentMethod));
                row.put("voided_at", e.voidedAt);
                row.put("void_reason", e.voidReason);
                row.put("live_renewal_id", e.liveRenewalId);
                row.put("upgraded_from_id", e.upgradedFromId);
                row.put("credit_amount_vnd", e.creditAmountVnd);
                row.put("superseded_at", e.supersededAt);
            }
            case PaymentOrder e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("member_id", e.memberId);
                row.put("plan_id", e.planId);
                row.put("previous_membership_id", e.previousMembershipId);
                row.put("intent", enumName(e.intent));
                row.put("payment_method", enumName(e.paymentMethod));
                row.put("provider", enumName(e.provider));
                row.put("request_key", e.requestKey);
                row.put("vnp_txn_ref", e.vnpTxnRef);
                row.put("amount_vnd", e.amountVnd);
                row.put("credit_amount_vnd", e.creditAmountVnd);
                row.put("request_payload", e.requestPayload);
                row.put("status", enumName(e.status));
                row.put("provider_transaction_no", e.providerTransactionNo);
                row.put("provider_response_code", e.providerResponseCode);
                row.put("membership_id", e.membershipId);
                row.put("day_pass_id", e.dayPassId);
                row.put("created_at", e.createdAt);
                row.put("expires_at", e.expiresAt);
                row.put("settled_at", e.settledAt);
            }
            case Plan e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("code", e.code);
                row.put("name", e.name);
                row.put("kind", enumName(e.kind));
                row.put("duration_value", e.durationValue);
                row.put("duration_unit", enumName(e.durationUnit));
                row.put("access_windows", e.accessWindows);
                row.put("list_price_vnd", e.listPriceVnd);
                row.put("description", e.description);
                row.put("is_active", e.isActive);
                row.put("created_at", e.createdAt);
            }
            case StaffAccount e -> {
                row.put("id", e.id);
                row.put("branch_id", e.branchId);
                row.put("tenant_id", e.tenantId);
                row.put("full_name", e.fullName);
                row.put("date_of_birth", e.dateOfBirth);
                row.put("gender", enumName(e.gender));
                row.put("phone", e.phone);
                row.put("email", e.email);
                row.put("address", e.address);
                row.put("role", enumName(e.role));
                row.put("monthly_salary_vnd", e.monthlySalaryVnd);
                row.put("hired_on", e.hiredOn);
                row.put("shift_starts_at", e.shiftStartsAt);
                row.put("shift_ends_at", e.shiftEndsAt);
                row.put("nfc_uid", e.nfcUid);
                row.put("username", e.username);
                row.put("password_hash", e.passwordHash);
                row.put("is_active", e.isActive);
                row.put("created_at", e.createdAt);
            }
            case Tenant e -> {
                row.put("id", e.id);
                row.put("code", e.code);
                row.put("legal_name", e.legalName);
                row.put("tax_code", e.taxCode);
                row.put("billing_address", e.billingAddress);
                row.put("representative_name", e.representativeName);
                row.put("representative_phone", e.representativePhone);
                row.put("representative_email", e.representativeEmail);
                row.put("is_active", e.isActive);
                row.put("created_at", e.createdAt);
            }
            default -> throw new IllegalArgumentException("Loại dữ liệu không hợp lệ.");
        }
        return row;
    }

    public static void apply(Object target, Map<String, Object> fields) {
        Fields input = new Fields(fields);
        switch (target) {
            case Attendance e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.membershipId = input.asLong("membership_id", e.membershipId);
                e.dayPassId = input.asLong("day_pass_id", e.dayPassId);
                e.staffId = input.asLong("staff_id", e.staffId);
                e.nfcUid = input.asString("nfc_uid", e.nfcUid);
                e.checkedInAt = input.asLocalDateTime("checked_in_at", e.checkedInAt);
                e.checkedOutAt = input.asLocalDateTime("checked_out_at", e.checkedOutAt);
            }
            case Branch e -> {
                e.tenantId = input.asLong("tenant_id", e.tenantId);
                e.code = input.asString("code", e.code);
                e.name = input.asString("name", e.name);
                e.address = input.asString("address", e.address);
                e.openedOn = input.asLocalDate("opened_on", e.openedOn);
                e.opensAt = input.asLocalTime("opens_at", e.opensAt);
                e.closesAt = input.asLocalTime("closes_at", e.closesAt);
                e.bankName = input.asString("bank_name", e.bankName);
                e.bankAccountNo = input.asString("bank_account_no", e.bankAccountNo);
                e.bankAccountHolder = input.asString("bank_account_holder", e.bankAccountHolder);
                e.paymentMethods = input.asString("payment_methods", e.paymentMethods);
                e.isActive = input.asBoolean("is_active", e.isActive);
            }
            case BranchMonthCost e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.periodMonth = input.asLocalDate("period_month", e.periodMonth);
                e.electricityKwh = input.asBigDecimal("electricity_kwh", e.electricityKwh);
                e.electricityRateVnd = input.asBigDecimal("electricity_rate_vnd", e.electricityRateVnd);
                e.waterM3 = input.asBigDecimal("water_m3", e.waterM3);
                e.waterRateVnd = input.asBigDecimal("water_rate_vnd", e.waterRateVnd);
                e.payrollVnd = input.asBigDecimal("payroll_vnd", e.payrollVnd);
                e.otherOperatingVnd = input.asBigDecimal("other_operating_vnd", e.otherOperatingVnd);
                e.note = input.asString("note", e.note);
            }
            case DayPass e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.planId = input.asLong("plan_id", e.planId);
                e.guestPhoneKey = input.bytes("guest_phone_key", e.guestPhoneKey);
                e.nfcUid = input.asString("nfc_uid", e.nfcUid);
                e.visitOn = input.asLocalDate("visit_on", e.visitOn);
                e.paidAt = input.asLocalDateTime("paid_at", e.paidAt);
                e.paidAmountVnd = input.asBigDecimal("paid_amount_vnd", e.paidAmountVnd);
                e.paymentMethod = input.asEnum(PaymentMethod.class, "payment_method", e.paymentMethod);
                e.voidedAt = input.asLocalDateTime("voided_at", e.voidedAt);
                e.voidReason = input.asString("void_reason", e.voidReason);
            }
            case Equipment e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.assetCode = input.asString("asset_code", e.assetCode);
                e.name = input.asString("name", e.name);
                e.modelName = input.asString("model_name", e.modelName);
                e.status = input.asEnum(EquipmentStatus.class, "status", e.status);
                e.unitPriceVnd = input.asBigDecimal("unit_price_vnd", e.unitPriceVnd);
                e.purchasedOn = input.asLocalDate("purchased_on", e.purchasedOn);
                e.note = input.asString("note", e.note);
            }
            case EquipmentRepair e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.equipmentId = input.asLong("equipment_id", e.equipmentId);
                e.startedAt = input.asLocalDateTime("started_at", e.startedAt);
                e.finishedAt = input.asLocalDateTime("finished_at", e.finishedAt);
                e.costVnd = input.asBigDecimal("cost_vnd", e.costVnd);
                e.note = input.asString("note", e.note);
            }
            case GymService e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.code = input.asString("code", e.code);
                e.name = input.asString("name", e.name);
                e.description = input.asString("description", e.description);
                e.isActive = input.asBoolean("is_active", e.isActive);
            }
            case LicenseSale e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.licenseUuid = input.asString("license_uuid", e.licenseUuid);
                e.startsAt = input.asLocalDateTime("starts_at", e.startsAt);
                e.expiresAt = input.asLocalDateTime("expires_at", e.expiresAt);
                e.amountVnd = input.asBigDecimal("amount_vnd", e.amountVnd);
                e.paymentMethod = input.asEnum(PaymentMethod.class, "payment_method", e.paymentMethod);
                e.paidAt = input.asLocalDateTime("paid_at", e.paidAt);
                e.issuedAt = input.asLocalDateTime("issued_at", e.issuedAt);
                e.signedPayload = input.bytes("signed_payload", e.signedPayload);
                e.revokedAt = input.asLocalDateTime("revoked_at", e.revokedAt);
                e.revocationNote = input.asString("revocation_note", e.revocationNote);
            }
            case Member e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.coachStaffId = input.asLong("coach_staff_id", e.coachStaffId);
                e.fullName = input.asString("full_name", e.fullName);
                e.dateOfBirth = input.asLocalDate("date_of_birth", e.dateOfBirth);
                e.gender = input.asEnum(Gender.class, "gender", e.gender);
                e.phoneE164 = input.asString("phone_e164", e.phoneE164);
                e.cccd = input.asString("cccd", e.cccd);
                e.email = input.asString("email", e.email);
                e.address = input.asString("address", e.address);
                e.nfcUid = input.asString("nfc_uid", e.nfcUid);
                e.note = input.asString("note", e.note);
                e.isActive = input.asBoolean("is_active", e.isActive);
            }
            case Membership e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.memberId = input.asLong("member_id", e.memberId);
                e.planId = input.asLong("plan_id", e.planId);
                e.renewedFromId = input.asLong("renewed_from_id", e.renewedFromId);
                e.buyerPhoneKey = input.bytes("buyer_phone_key", e.buyerPhoneKey);
                e.startsAt = input.asLocalDateTime("starts_at", e.startsAt);
                e.endsAt = input.asLocalDateTime("ends_at", e.endsAt);
                e.paidAt = input.asLocalDateTime("paid_at", e.paidAt);
                e.paidAmountVnd = input.asBigDecimal("paid_amount_vnd", e.paidAmountVnd);
                e.paymentMethod = input.asEnum(PaymentMethod.class, "payment_method", e.paymentMethod);
                e.voidedAt = input.asLocalDateTime("voided_at", e.voidedAt);
                e.voidReason = input.asString("void_reason", e.voidReason);
                e.upgradedFromId = input.asLong("upgraded_from_id", e.upgradedFromId);
                e.creditAmountVnd = input.asBigDecimal("credit_amount_vnd", e.creditAmountVnd);
                e.supersededAt = input.asLocalDateTime("superseded_at", e.supersededAt);
            }
            case Plan e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.code = input.asString("code", e.code);
                e.name = input.asString("name", e.name);
                e.kind = input.asEnum(PlanKind.class, "kind", e.kind);
                e.durationValue = input.asInteger("duration_value", e.durationValue);
                e.durationUnit = input.asEnum(DurationUnit.class, "duration_unit", e.durationUnit);
                e.accessWindows = input.asString("access_windows", e.accessWindows);
                e.listPriceVnd = input.asBigDecimal("list_price_vnd", e.listPriceVnd);
                e.description = input.asString("description", e.description);
                e.isActive = input.asBoolean("is_active", e.isActive);
            }
            case StaffAccount e -> {
                e.branchId = input.asLong("branch_id", e.branchId);
                e.tenantId = input.asLong("tenant_id", e.tenantId);
                e.fullName = input.asString("full_name", e.fullName);
                e.dateOfBirth = input.asLocalDate("date_of_birth", e.dateOfBirth);
                e.gender = input.asEnum(Gender.class, "gender", e.gender);
                e.phone = input.asString("phone", e.phone);
                e.email = input.asString("email", e.email);
                e.address = input.asString("address", e.address);
                e.role = input.asEnum(StaffRole.class, "role", e.role);
                e.monthlySalaryVnd = input.asBigDecimal("monthly_salary_vnd", e.monthlySalaryVnd);
                e.hiredOn = input.asLocalDate("hired_on", e.hiredOn);
                e.shiftStartsAt = input.asLocalTime("shift_starts_at", e.shiftStartsAt);
                e.shiftEndsAt = input.asLocalTime("shift_ends_at", e.shiftEndsAt);
                e.nfcUid = input.asString("nfc_uid", e.nfcUid);
                e.username = input.asString("username", e.username);
                e.passwordHash = input.asString("password_hash", e.passwordHash);
                e.isActive = input.asBoolean("is_active", e.isActive);
            }
            case Tenant e -> {
                e.code = input.asString("code", e.code);
                e.legalName = input.asString("legal_name", e.legalName);
                e.taxCode = input.asString("tax_code", e.taxCode);
                e.billingAddress = input.asString("billing_address", e.billingAddress);
                e.representativeName = input.asString("representative_name", e.representativeName);
                e.representativePhone = input.asString("representative_phone", e.representativePhone);
                e.representativeEmail = input.asString("representative_email", e.representativeEmail);
                e.isActive = input.asBoolean("is_active", e.isActive);
            }
            default -> throw new IllegalArgumentException("Loại dữ liệu không hợp lệ.");
        }
    }

    private static String enumName(Enum<?> value) {
        return value == null ? null : value.name();
    }

    private record Fields(Map<String, Object> values) {
        <T extends Enum<T>> T asEnum(Class<T> type, String key, T fallback) {
            Object value = values.getOrDefault(key, fallback);
            return value == null ? null : Enum.valueOf(type, value.toString());
        }

        Long asLong(String key, Long fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof Long ? (Long) v : Long.valueOf(v.toString());
        }

        String asString(String key, String fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof String ? (String) v : v.toString();
        }

        LocalDateTime asLocalDateTime(String key, LocalDateTime fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof LocalDateTime ? (LocalDateTime) v : LocalDateTime.parse(v.toString().replace(' ', 'T'));
        }

        LocalDate asLocalDate(String key, LocalDate fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof LocalDate ? (LocalDate) v : LocalDate.parse(v.toString());
        }

        LocalTime asLocalTime(String key, LocalTime fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof LocalTime ? (LocalTime) v : LocalTime.parse(v.toString());
        }

        Boolean asBoolean(String key, Boolean fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof Boolean ? (Boolean) v : v instanceof Number n ? n.intValue() != 0 : Boolean.valueOf(v.toString());
        }

        BigDecimal asBigDecimal(String key, BigDecimal fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof BigDecimal ? (BigDecimal) v : new BigDecimal(v.toString());
        }

        byte[] bytes(String key, byte[] fallback) {
            Object v = values.getOrDefault(key, fallback);
            return (byte[]) v;
        }

        Integer asInteger(String key, Integer fallback) {
            Object v = values.getOrDefault(key, fallback);
            return v == null || v instanceof Integer ? (Integer) v : Integer.valueOf(v.toString());
        }
    }
}

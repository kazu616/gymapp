package vn.gymapp.backend.controller.mapper;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import vn.gymapp.backend.controller.dto.request.catalog.BranchMonthCostRequest;
import vn.gymapp.backend.controller.dto.request.catalog.BranchRequest;
import vn.gymapp.backend.controller.dto.request.catalog.EquipmentRepairRequest;
import vn.gymapp.backend.controller.dto.request.catalog.EquipmentRequest;
import vn.gymapp.backend.controller.dto.request.catalog.GymServiceRequest;
import vn.gymapp.backend.controller.dto.request.catalog.MemberRequest;
import vn.gymapp.backend.controller.dto.request.catalog.PlanRequest;
import vn.gymapp.backend.controller.dto.request.catalog.StaffAccountRequest;
import vn.gymapp.backend.controller.dto.request.catalog.TenantRequest;
import vn.gymapp.backend.controller.dto.response.catalog.AttendanceResponse;
import vn.gymapp.backend.controller.dto.response.catalog.BranchMonthCostResponse;
import vn.gymapp.backend.controller.dto.response.catalog.BranchResponse;
import vn.gymapp.backend.controller.dto.response.catalog.CatalogResponse;
import vn.gymapp.backend.controller.dto.response.catalog.DayPassResponse;
import vn.gymapp.backend.controller.dto.response.catalog.EquipmentRepairResponse;
import vn.gymapp.backend.controller.dto.response.catalog.EquipmentResponse;
import vn.gymapp.backend.controller.dto.response.catalog.GymServiceResponse;
import vn.gymapp.backend.controller.dto.response.catalog.LicenseSaleResponse;
import vn.gymapp.backend.controller.dto.response.catalog.MemberResponse;
import vn.gymapp.backend.controller.dto.response.catalog.MembershipHistoryResponse;
import vn.gymapp.backend.controller.dto.response.catalog.MembershipResponse;
import vn.gymapp.backend.controller.dto.response.catalog.PlanResponse;
import vn.gymapp.backend.controller.dto.response.catalog.StaffAccountResponse;
import vn.gymapp.backend.controller.dto.response.catalog.TenantResponse;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.service.dto.membership.MembershipHistoryItem;

@Component
public class CatalogMapper {
    private final ObjectMapper mapper;

    public CatalogMapper(ObjectMapper mapper) {
        this.mapper = mapper.copy().disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
    }

    // A missing field must preserve the stored value. An explicit null clears it.
    public Map<String, Object> changes(Resource resource, ObjectNode body) {
        LinkedHashMap<String, Object> values = new LinkedHashMap<String, Object>();
        switch (resource) {
            case BRANCH -> {
                BranchRequest dto = mapper.convertValue(body, BranchRequest.class);
                if (body.has("tenant_id")) values.put("tenant_id", dto.tenantId());
                if (body.has("code")) values.put("code", dto.code());
                if (body.has("name")) values.put("name", dto.name());
                if (body.has("address")) values.put("address", dto.address());
                if (body.has("opened_on")) values.put("opened_on", dto.openedOn());
                if (body.has("opens_at")) values.put("opens_at", dto.opensAt());
                if (body.has("closes_at")) values.put("closes_at", dto.closesAt());
                if (body.has("bank_name")) values.put("bank_name", dto.bankName());
                if (body.has("bank_account_no")) values.put("bank_account_no", dto.bankAccountNo());
                if (body.has("bank_account_holder")) values.put("bank_account_holder", dto.bankAccountHolder());
                if (body.has("payment_methods")) values.put("payment_methods", dto.paymentMethods());
                if (body.has("is_active")) values.put("is_active", dto.isActive());
            }
            case COST -> {
                BranchMonthCostRequest dto = mapper.convertValue(body, BranchMonthCostRequest.class);
                if (body.has("period_month")) values.put("period_month", dto.periodMonth());
                if (body.has("electricity_kwh")) values.put("electricity_kwh", dto.electricityKwh());
                if (body.has("electricity_rate_vnd")) values.put("electricity_rate_vnd", dto.electricityRateVnd());
                if (body.has("water_m3")) values.put("water_m3", dto.waterM3());
                if (body.has("water_rate_vnd")) values.put("water_rate_vnd", dto.waterRateVnd());
                if (body.has("payroll_vnd")) values.put("payroll_vnd", dto.payrollVnd());
                if (body.has("other_operating_vnd")) values.put("other_operating_vnd", dto.otherOperatingVnd());
                if (body.has("note")) values.put("note", dto.note());
            }
            case EQUIPMENT -> {
                EquipmentRequest dto = mapper.convertValue(body, EquipmentRequest.class);
                if (body.has("asset_code")) values.put("asset_code", dto.assetCode());
                if (body.has("name")) values.put("name", dto.name());
                if (body.has("model_name")) values.put("model_name", dto.modelName());
                if (body.has("status")) values.put("status", dto.status());
                if (body.has("unit_price_vnd")) values.put("unit_price_vnd", dto.unitPriceVnd());
                if (body.has("purchased_on")) values.put("purchased_on", dto.purchasedOn());
                if (body.has("note")) values.put("note", dto.note());
            }
            case REPAIR -> {
                EquipmentRepairRequest dto = mapper.convertValue(body, EquipmentRepairRequest.class);
                if (body.has("equipment_id")) values.put("equipment_id", dto.equipmentId());
                if (body.has("started_at")) values.put("started_at", dto.startedAt());
                if (body.has("finished_at")) values.put("finished_at", dto.finishedAt());
                if (body.has("cost_vnd")) values.put("cost_vnd", dto.costVnd());
                if (body.has("note")) values.put("note", dto.note());
            }
            case SERVICE -> {
                GymServiceRequest dto = mapper.convertValue(body, GymServiceRequest.class);
                if (body.has("code")) values.put("code", dto.code());
                if (body.has("name")) values.put("name", dto.name());
                if (body.has("description")) values.put("description", dto.description());
                if (body.has("is_active")) values.put("is_active", dto.isActive());
            }
            case MEMBER -> {
                if (body.hasNonNull("cccd") && !body.get("cccd").isTextual())
                    throw Problem.invalid("Số CCCD phải là chuỗi 12 chữ số.");
                MemberRequest dto = mapper.convertValue(body, MemberRequest.class);
                if (body.has("cccd")) values.put("cccd", dto.cccd());
                if (body.has("coach_staff_id")) values.put("coach_staff_id", dto.coachStaffId());
                if (body.has("full_name")) values.put("full_name", dto.fullName());
                if (body.has("date_of_birth")) values.put("date_of_birth", dto.dateOfBirth());
                if (body.has("gender")) values.put("gender", dto.gender());
                if (body.has("phone_e164")) values.put("phone_e164", dto.phoneE164());
                if (body.has("email")) values.put("email", dto.email());
                if (body.has("address")) values.put("address", dto.address());
                if (body.has("note")) values.put("note", dto.note());
                if (body.has("is_active")) values.put("is_active", dto.isActive());
            }
            case PLAN -> {
                PlanRequest dto = mapper.convertValue(body, PlanRequest.class);
                if (body.has("code")) values.put("code", dto.code());
                if (body.has("name")) values.put("name", dto.name());
                if (body.has("kind")) values.put("kind", dto.kind());
                if (body.has("duration_value")) values.put("duration_value", dto.durationValue());
                if (body.has("duration_unit")) values.put("duration_unit", dto.durationUnit());
                if (body.has("access_windows")) values.put("access_windows", dto.accessWindows());
                if (body.has("list_price_vnd")) values.put("list_price_vnd", dto.listPriceVnd());
                if (body.has("description")) values.put("description", dto.description());
                if (body.has("is_active")) values.put("is_active", dto.isActive());
                if (body.has("service_ids")) values.put("service_ids", dto.serviceIds());
            }
            case STAFF -> {
                StaffAccountRequest dto = mapper.convertValue(body, StaffAccountRequest.class);
                if (body.has("full_name")) values.put("full_name", dto.fullName());
                if (body.has("date_of_birth")) values.put("date_of_birth", dto.dateOfBirth());
                if (body.has("gender")) values.put("gender", dto.gender());
                if (body.has("phone")) values.put("phone", dto.phone());
                if (body.has("email")) values.put("email", dto.email());
                if (body.has("address")) values.put("address", dto.address());
                if (body.has("role")) values.put("role", dto.role());
                if (body.has("monthly_salary_vnd")) values.put("monthly_salary_vnd", dto.monthlySalaryVnd());
                if (body.has("hired_on")) values.put("hired_on", dto.hiredOn());
                if (body.has("shift_starts_at")) values.put("shift_starts_at", dto.shiftStartsAt());
                if (body.has("shift_ends_at")) values.put("shift_ends_at", dto.shiftEndsAt());
                if (body.has("username")) values.put("username", dto.username());
                if (body.has("is_active")) values.put("is_active", dto.isActive());
                if (body.has("password")) values.put("password", dto.password());
            }
            case TENANT -> {
                TenantRequest dto = mapper.convertValue(body, TenantRequest.class);
                if (body.has("code")) values.put("code", dto.code());
                if (body.has("legal_name")) values.put("legal_name", dto.legalName());
                if (body.has("tax_code")) values.put("tax_code", dto.taxCode());
                if (body.has("billing_address")) values.put("billing_address", dto.billingAddress());
                if (body.has("representative_name")) values.put("representative_name", dto.representativeName());
                if (body.has("representative_phone")) values.put("representative_phone", dto.representativePhone());
                if (body.has("representative_email")) values.put("representative_email", dto.representativeEmail());
                if (body.has("is_active")) values.put("is_active", dto.isActive());
            }
            default -> throw Problem.forbidden();
        }
        return values;
    }

    public CatalogResponse response(Resource resource, Map<String, Object> row) {
        return switch (resource) {
            case ATTENDANCE -> mapper.convertValue(row, AttendanceResponse.class);
            case BRANCH -> mapper.convertValue(row, BranchResponse.class);
            case COST -> mapper.convertValue(row, BranchMonthCostResponse.class);
            case DAY_PASS -> mapper.convertValue(row, DayPassResponse.class);
            case EQUIPMENT -> mapper.convertValue(row, EquipmentResponse.class);
            case REPAIR -> mapper.convertValue(row, EquipmentRepairResponse.class);
            case SERVICE -> mapper.convertValue(row, GymServiceResponse.class);
            case LICENSE -> mapper.convertValue(row, LicenseSaleResponse.class);
            case MEMBER -> memberResponse(row);
            case MEMBERSHIP -> mapper.convertValue(row, MembershipResponse.class);
            case PLAN -> mapper.convertValue(row, PlanResponse.class);
            case STAFF -> mapper.convertValue(row, StaffAccountResponse.class);
            case TENANT -> mapper.convertValue(row, TenantResponse.class);
        };
    }

    private MemberResponse memberResponse(Map<String, Object> row) {
        if (!(row.get("membership_history") instanceof List<?> history)) {
            return mapper.convertValue(row, MemberResponse.class);
        }
        Map<String, Object> fields = new LinkedHashMap<>(row);
        fields.put("membership_history", history.stream()
                .map(MembershipHistoryItem.class::cast)
                .map(MembershipHistoryResponse::from)
                .toList());
        return mapper.convertValue(fields, MemberResponse.class);
    }
}

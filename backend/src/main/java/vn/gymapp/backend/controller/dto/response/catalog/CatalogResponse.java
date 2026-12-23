package vn.gymapp.backend.controller.dto.response.catalog;

public sealed interface CatalogResponse permits
        AttendanceResponse,
        BranchResponse,
        BranchMonthCostResponse,
        DayPassResponse,
        EquipmentResponse,
        EquipmentRepairResponse,
        GymServiceResponse,
        LicenseSaleResponse,
        MemberResponse,
        MembershipResponse,
        PlanResponse,
        StaffAccountResponse,
        TenantResponse {}

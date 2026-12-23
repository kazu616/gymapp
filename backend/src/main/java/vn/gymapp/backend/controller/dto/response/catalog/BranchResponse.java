package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.time.LocalTime;

public record BranchResponse(
        Long id,
        @JsonProperty("tenant_id") Long tenantId,
        String code,
        String name,
        String address,
        @JsonProperty("opened_on") LocalDate openedOn,
        @JsonProperty("opens_at") LocalTime opensAt,
        @JsonProperty("closes_at") LocalTime closesAt,
        @JsonProperty("bank_name") String bankName,
        @JsonProperty("bank_account_no") String bankAccountNo,
        @JsonProperty("bank_account_holder") String bankAccountHolder,
        @JsonProperty("payment_methods") String paymentMethods,
        @JsonProperty("is_active") Boolean isActive,
        @JsonInclude(JsonInclude.Include.NON_NULL) @JsonProperty("tenant_name") String tenantName
) implements CatalogResponse {}

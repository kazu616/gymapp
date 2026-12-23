package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TenantResponse(
        Long id,
        String code,
        @JsonProperty("legal_name") String legalName,
        @JsonProperty("tax_code") String taxCode,
        @JsonProperty("billing_address") String billingAddress,
        @JsonProperty("representative_name") String representativeName,
        @JsonProperty("representative_phone") String representativePhone,
        @JsonProperty("representative_email") String representativeEmail,
        @JsonProperty("is_active") Boolean isActive
) implements CatalogResponse {}

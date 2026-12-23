package vn.gymapp.backend.controller.dto.response.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GymServiceResponse(
        Long id,
        @JsonProperty("branch_id") Long branchId,
        String code,
        String name,
        String description,
        @JsonProperty("is_active") Boolean isActive
) implements CatalogResponse {}

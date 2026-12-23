package vn.gymapp.backend.controller.dto.request.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GymServiceRequest(
        String code,
        String name,
        String description,
        @JsonProperty("is_active") Boolean isActive
) {}

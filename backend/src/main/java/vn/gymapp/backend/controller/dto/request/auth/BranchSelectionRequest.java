package vn.gymapp.backend.controller.dto.request.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BranchSelectionRequest(
        @JsonProperty("branch_id") Long branchId
) {}

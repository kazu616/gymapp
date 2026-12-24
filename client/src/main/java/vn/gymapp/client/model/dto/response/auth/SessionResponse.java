package vn.gymapp.client.model.dto.response.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import vn.gymapp.client.model.enums.StaffRole;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SessionResponse(long id, String name, StaffRole role, Long branchId, Long tenantId) {}

package vn.gymapp.client.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SessionResponse(long id, String name, String role, Long branchId, Long tenantId) {}

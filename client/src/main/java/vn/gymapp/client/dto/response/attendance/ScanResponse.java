package vn.gymapp.client.dto.response.attendance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ScanResponse(long id, String action, String message) {}

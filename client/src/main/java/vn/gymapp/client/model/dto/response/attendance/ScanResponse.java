package vn.gymapp.client.model.dto.response.attendance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import vn.gymapp.client.model.enums.ScanAction;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ScanResponse(long id, ScanAction action, String message) {}

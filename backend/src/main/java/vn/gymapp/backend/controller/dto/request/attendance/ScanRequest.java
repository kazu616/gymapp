package vn.gymapp.backend.controller.dto.request.attendance;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ScanRequest(
        String code,
        @JsonProperty("nfc_uid") String nfcUid
) {}

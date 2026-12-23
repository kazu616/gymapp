package vn.gymapp.backend.controller.dto.request.platform;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import vn.gymapp.backend.service.dto.license.IssueLicenseCommand;

public record LicenseRequest(
        @JsonProperty("starts_at") String startsAt,
        @JsonProperty("expires_at") String expiresAt,
        @JsonProperty("amount_vnd") BigDecimal amountVnd,
        @JsonProperty("payment_method") String paymentMethod
) {
    public IssueLicenseCommand toCommand() {
        return new IssueLicenseCommand(
                startsAt,
                expiresAt,
                amountVnd,
                paymentMethod);
    }
}

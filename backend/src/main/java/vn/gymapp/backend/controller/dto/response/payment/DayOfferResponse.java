package vn.gymapp.backend.controller.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import vn.gymapp.backend.service.dto.payment.DayOffer;

public record DayOfferResponse(
        @JsonProperty("plan_id") Long planId,
        @JsonProperty("plan_name") String planName,
        @JsonProperty("amount_vnd") BigDecimal amountVnd,
        @JsonProperty("visit_on") LocalDate visitOn,
        @JsonProperty("payment_methods") List<String> paymentMethods
) {
    public static DayOfferResponse from(DayOffer data) {
        if (data == null) return null;
        return new DayOfferResponse(
                data.planId(),
                data.planName(),
                data.amountVnd(),
                data.visitOn(),
                data.paymentMethods());
    }
}

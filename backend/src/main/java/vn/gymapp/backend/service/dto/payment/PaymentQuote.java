package vn.gymapp.backend.service.dto.payment;

import java.math.BigDecimal;
import java.util.Map;

public record PaymentQuote(long branch, boolean dayPass, Map<String, Object> values, Long supersedes) {
    public BigDecimal amount() {
        return new BigDecimal(values.get("paid_amount_vnd").toString());
    }

    public BigDecimal credit() {
        return new BigDecimal(values.getOrDefault("credit_amount_vnd", 0).toString());
    }
}

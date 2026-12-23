package vn.gymapp.backend.service.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DayOffer(
        Long planId,
        String planName,
        BigDecimal amountVnd,
        LocalDate visitOn,
        List<String> paymentMethods
) {}

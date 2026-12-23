package vn.gymapp.backend.service.dto.membership;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import vn.gymapp.backend.model.enums.PaymentMethod;

public record MembershipHistoryItem(
        Long id,
        String planName,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        LocalDateTime paidAt,
        BigDecimal paidAmountVnd,
        PaymentMethod paymentMethod,
        Long renewedFromId,
        LocalDateTime voidedAt,
        Long upgradedFromId,
        BigDecimal creditAmountVnd,
        LocalDateTime supersededAt
) {}

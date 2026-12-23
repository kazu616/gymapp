package vn.gymapp.backend.service.dto.membership;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MembershipData(
        Long id,
        Long memberId,
        Long planId,
        Long renewedFromId,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        LocalDateTime paidAt,
        LocalDateTime voidedAt,
        LocalDateTime supersededAt,
        BigDecimal paidAmountVnd,
        BigDecimal creditAmountVnd
) {}

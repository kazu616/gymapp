package vn.gymapp.backend.service.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PaymentProvider;

public record NewPaymentOrder(
        long branchId,
        Long memberId,
        long planId,
        Long previousMembershipId,
        PaymentIntent intent,
        PaymentMethod paymentMethod,
        PaymentProvider provider,
        String requestKey,
        BigDecimal amountVnd,
        BigDecimal creditAmountVnd,
        String requestPayload,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {}

package vn.gymapp.backend.service.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PaymentProvider;
import vn.gymapp.backend.model.enums.PaymentStatus;

public record PaymentResult(
        Long id,
        Long branchId,
        Long memberId,
        Long planId,
        Long previousMembershipId,
        PaymentIntent intent,
        PaymentMethod paymentMethod,
        PaymentProvider provider,
        String requestKey,
        String vnpTxnRef,
        BigDecimal amountVnd,
        BigDecimal creditAmountVnd,
        PaymentStatus status,
        String providerTransactionNo,
        String providerResponseCode,
        Long membershipId,
        Long dayPassId,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        LocalDateTime settledAt,
        BankQrData bankQr,
        String accessCode,
        LocalDate visitOn
) {}

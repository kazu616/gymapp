package vn.gymapp.backend.service.dto.payment;

public record PaymentCommand(
        String requestKey,
        String paymentMethod,
        String phone,
        Long planId,
        Long memberId,
        Long renewedFromId,
        Long upgradedFromId
) {}

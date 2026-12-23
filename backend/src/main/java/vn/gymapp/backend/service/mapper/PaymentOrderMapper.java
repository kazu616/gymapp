package vn.gymapp.backend.service.mapper;

import java.time.LocalDate;
import vn.gymapp.backend.model.entity.PaymentOrder;
import vn.gymapp.backend.model.enums.PaymentStatus;
import vn.gymapp.backend.service.dto.payment.BankQrData;
import vn.gymapp.backend.service.dto.payment.NewPaymentOrder;
import vn.gymapp.backend.service.dto.payment.PaymentOrderData;
import vn.gymapp.backend.service.dto.payment.PaymentResult;

public final class PaymentOrderMapper {
    private PaymentOrderMapper() {}

    public static PaymentOrder toEntity(NewPaymentOrder input) {
        PaymentOrder order = new PaymentOrder();
        order.branchId = input.branchId();
        order.memberId = input.memberId();
        order.planId = input.planId();
        order.previousMembershipId = input.previousMembershipId();
        order.intent = input.intent();
        order.paymentMethod = input.paymentMethod();
        order.provider = input.provider();
        order.requestKey = input.requestKey();
        order.amountVnd = input.amountVnd();
        order.creditAmountVnd = input.creditAmountVnd();
        order.requestPayload = input.requestPayload();
        order.createdAt = input.createdAt();
        order.expiresAt = input.expiresAt();
        order.status = PaymentStatus.PENDING;
        return order;
    }

    public static PaymentOrderData toData(PaymentOrder order) {
        if (order == null) return null;
        return new PaymentOrderData(
                order.id,
                order.branchId,
                order.memberId,
                order.planId,
                order.previousMembershipId,
                order.intent,
                order.paymentMethod,
                order.provider,
                order.requestKey,
                order.vnpTxnRef,
                order.amountVnd,
                order.creditAmountVnd,
                order.status,
                order.providerTransactionNo,
                order.providerResponseCode,
                order.membershipId,
                order.dayPassId,
                order.createdAt,
                order.expiresAt,
                order.settledAt,
                order.requestPayload);
    }

    public static PaymentResult toResult(PaymentOrderData order, PaymentStatus status, BankQrData bankQr,
                                             String accessCode, LocalDate visitOn) {
        return new PaymentResult(
                order.id(),
                order.branchId(),
                order.memberId(),
                order.planId(),
                order.previousMembershipId(),
                order.intent(),
                order.paymentMethod(),
                order.provider(),
                order.requestKey(),
                order.vnpTxnRef(),
                order.amountVnd(),
                order.creditAmountVnd(),
                status,
                order.providerTransactionNo(),
                order.providerResponseCode(),
                order.membershipId(),
                order.dayPassId(),
                order.createdAt(),
                order.expiresAt(),
                order.settledAt(),
                bankQr, accessCode, visitOn);
    }

    public static PaymentResult toSummary(PaymentOrderData order, PaymentStatus status) {
        return new PaymentResult(order.id(), null, order.memberId(), null, null,
                order.intent(), order.paymentMethod(), null, null, null, order.amountVnd(),
                order.creditAmountVnd(), status, order.providerTransactionNo(), null, order.membershipId(),
                order.dayPassId(), order.createdAt(), order.expiresAt(), order.settledAt(), null, null, null);
    }
}

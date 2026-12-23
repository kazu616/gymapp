package vn.gymapp.backend.service.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import vn.gymapp.backend.controller.dto.response.payment.PaymentResponse;
import vn.gymapp.backend.model.entity.PaymentOrder;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PaymentProvider;
import vn.gymapp.backend.model.enums.PaymentStatus;
import vn.gymapp.backend.service.dto.payment.NewPaymentOrder;
import vn.gymapp.backend.service.dto.payment.PaymentOrderData;

class PaymentOrderMapperTest {
    @Test
    void upgradeKeepsCreditAndPreviousMembershipWithoutExposingInternalPayload() throws Exception {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 8, 0);
        NewPaymentOrder input = new NewPaymentOrder(2L, 71L, 5L, 101L, PaymentIntent.UPGRADE,
                PaymentMethod.TRANSFER, PaymentProvider.BANK_QR, "request-1", BigDecimal.valueOf(650000),
                BigDecimal.valueOf(350000), "{\"_created_by\":8}", createdAt, createdAt.plusMinutes(15));
        PaymentOrder entity = PaymentOrderMapper.toEntity(input);
        entity.id = 331L;
        PaymentOrderData order = PaymentOrderMapper.toData(entity);
        assertEquals(PaymentStatus.PENDING, order.status());
        assertEquals(input.requestPayload(), order.requestPayload());

        PaymentResponse detail = PaymentResponse.from(PaymentOrderMapper.toResult(order, order.status(), null, null, null));
        assertEquals(101L, detail.previousMembershipId());
        assertEquals(input.amountVnd(), detail.amountVnd());
        assertEquals(input.creditAmountVnd(), detail.creditAmountVnd());
        assertEquals(input.expiresAt(), detail.expiresAt());
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        assertFalse(mapper.writeValueAsString(detail).contains("_created_by"));

        PaymentResponse summary = PaymentResponse.from(PaymentOrderMapper.toSummary(order, PaymentStatus.EXPIRED));
        assertEquals(331L, summary.id());
        assertEquals(71L, summary.memberId());
        assertEquals(PaymentStatus.EXPIRED.name(), summary.status());
        assertNull(summary.requestKey());
        assertNull(summary.bankQr());
    }
}

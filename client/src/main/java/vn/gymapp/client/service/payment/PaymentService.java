package vn.gymapp.client.service.payment;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.model.dto.response.payment.BankResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.model.enums.PaymentAction;

public interface PaymentService {
    List<BankResponse> banks() throws IOException;

    List<PaymentResponse> payments() throws IOException;

    PaymentResponse payment(long id) throws IOException;

    PaymentResponse paymentAction(long id, PaymentAction action) throws IOException;
}

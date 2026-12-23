package vn.gymapp.client.service;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.dto.response.payment.BankResponse;
import vn.gymapp.client.dto.response.payment.PaymentResponse;

public interface PaymentService {
    List<BankResponse> banks() throws IOException;

    List<PaymentResponse> payments() throws IOException;

    PaymentResponse payment(long id) throws IOException;

    PaymentResponse paymentAction(long id, String action) throws IOException;
}

package vn.gymapp.client.service.impl;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.response.payment.BankResponse;
import vn.gymapp.client.dto.response.payment.PaymentResponse;
import vn.gymapp.client.service.PaymentService;

public final class PaymentServiceImpl implements PaymentService {
    private final GymApi gymApi;

    public PaymentServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public List<BankResponse> banks() throws IOException {
        return gymApi.banks();
    }

    @Override
    public List<PaymentResponse> payments() throws IOException {
        return gymApi.payments();
    }

    @Override
    public PaymentResponse payment(long id) throws IOException {
        return gymApi.payment(id);
    }

    @Override
    public PaymentResponse paymentAction(long id, String action) throws IOException {
        return gymApi.paymentAction(id, action);
    }
}

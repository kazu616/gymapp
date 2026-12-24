package vn.gymapp.client.service.payment;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.model.dto.response.payment.BankResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.model.enums.PaymentAction;
import vn.gymapp.client.repository.PaymentRepository;

public final class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository repository;

    public PaymentServiceImpl(PaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<BankResponse> banks() throws IOException {
        return repository.banks();
    }

    @Override
    public List<PaymentResponse> payments() throws IOException {
        return repository.payments();
    }

    @Override
    public PaymentResponse payment(long id) throws IOException {
        return repository.payment(id);
    }

    @Override
    public PaymentResponse paymentAction(long id, PaymentAction action) throws IOException {
        return repository.paymentAction(id, action);
    }
}

package vn.gymapp.client.service.plan;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.payment.DayPassRequest;
import vn.gymapp.client.model.dto.response.payment.DayOfferResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.repository.DayPassRepository;

public final class DayPassServiceImpl implements DayPassService {
    private final DayPassRepository repository;

    public DayPassServiceImpl(DayPassRepository repository) {
        this.repository = repository;
    }

    @Override
    public PaymentResponse dayPass(DayPassRequest body) throws IOException {
        return repository.dayPass(body);
    }

    @Override
    public DayOfferResponse dayOffer() throws IOException {
        return repository.dayOffer();
    }
}

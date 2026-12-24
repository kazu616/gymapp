package vn.gymapp.client.service.plan;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.payment.DayPassRequest;
import vn.gymapp.client.model.dto.response.payment.DayOfferResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;

public interface DayPassService {
    PaymentResponse dayPass(DayPassRequest body) throws IOException;

    DayOfferResponse dayOffer() throws IOException;
}

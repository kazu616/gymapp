package vn.gymapp.client.service;

import java.io.IOException;
import vn.gymapp.client.dto.request.payment.DayPassRequest;
import vn.gymapp.client.dto.response.payment.DayOfferResponse;
import vn.gymapp.client.dto.response.payment.PaymentResponse;

public interface DayPassService {
    PaymentResponse dayPass(DayPassRequest body) throws IOException;

    DayOfferResponse dayOffer() throws IOException;
}

package vn.gymapp.client.service.impl;

import java.io.IOException;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.request.payment.DayPassRequest;
import vn.gymapp.client.dto.response.payment.DayOfferResponse;
import vn.gymapp.client.dto.response.payment.PaymentResponse;
import vn.gymapp.client.service.DayPassService;

public final class DayPassServiceImpl implements DayPassService {
    private final GymApi gymApi;

    public DayPassServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public PaymentResponse dayPass(DayPassRequest body) throws IOException {
        return gymApi.dayPass(body);
    }

    @Override
    public DayOfferResponse dayOffer() throws IOException {
        return gymApi.dayOffer();
    }
}

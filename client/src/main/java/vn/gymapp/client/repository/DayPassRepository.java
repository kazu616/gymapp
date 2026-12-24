package vn.gymapp.client.repository;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.payment.DayPassRequest;
import vn.gymapp.client.model.dto.response.payment.DayOfferResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class DayPassRepository {
    private final ApiClient apiClient;

    public DayPassRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public PaymentResponse dayPass(DayPassRequest request) throws IOException {
        return apiClient.post("day-passes", request, PaymentResponse.class);
    }

    public DayOfferResponse dayOffer() throws IOException {
        return apiClient.get("day-passes/offer", DayOfferResponse.class);
    }
}

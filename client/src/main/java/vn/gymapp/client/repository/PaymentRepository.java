package vn.gymapp.client.repository;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import vn.gymapp.client.model.dto.response.payment.BankResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.model.enums.PaymentAction;
import vn.gymapp.client.repository.http.ApiClient;

public final class PaymentRepository {
    private final ApiClient apiClient;

    public PaymentRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<BankResponse> banks() throws IOException {
        BankResponse[] banks = apiClient.get("banks", BankResponse[].class);
        return Arrays.asList(banks);
    }

    public List<PaymentResponse> payments() throws IOException {
        PaymentResponse[] payments = apiClient.get("payments", PaymentResponse[].class);
        return Arrays.asList(payments);
    }

    public PaymentResponse payment(long paymentId) throws IOException {
        String path = "payments/" + paymentId;
        return apiClient.get(path, PaymentResponse.class);
    }

    public PaymentResponse paymentAction(long paymentId, PaymentAction action) throws IOException {
        String path = "payments/" + paymentId + "/" + action.name().toLowerCase(java.util.Locale.ROOT);
        return apiClient.postWithoutBody(path, PaymentResponse.class);
    }
}

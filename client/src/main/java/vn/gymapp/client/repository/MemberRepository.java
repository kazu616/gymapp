package vn.gymapp.client.repository;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.payment.MembershipRequest;
import vn.gymapp.client.model.dto.request.payment.UpgradeRequest;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class MemberRepository {
    private final ApiClient apiClient;

    public MemberRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public PaymentResponse membership(MembershipRequest request) throws IOException {
        return apiClient.post("memberships", request, PaymentResponse.class);
    }

    public PaymentResponse upgrade(UpgradeRequest request) throws IOException {
        return apiClient.post("memberships/upgrade", request, PaymentResponse.class);
    }
}

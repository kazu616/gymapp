package vn.gymapp.client.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.List;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.request.payment.MembershipRequest;
import vn.gymapp.client.dto.request.payment.UpgradeRequest;
import vn.gymapp.client.dto.response.payment.PaymentResponse;
import vn.gymapp.client.service.CatalogService;
import vn.gymapp.client.service.MemberService;

public final class MemberServiceImpl implements MemberService {
    private final GymApi gymApi;
    private final CatalogService catalog;

    public MemberServiceImpl(GymApi gymApi, CatalogService catalog) {
        this.gymApi = gymApi;
        this.catalog = catalog;
    }

    @Override
    public PaymentResponse membership(MembershipRequest body) throws IOException {
        return gymApi.membership(body);
    }

    @Override
    public PaymentResponse upgrade(UpgradeRequest body) throws IOException {
        return gymApi.upgrade(body);
    }

    @Override
    public List<JsonNode> availablePlans() throws IOException {
        return catalog.all("plan").stream()
                .filter(plan -> plan.path("is_active").asBoolean())
                .filter(plan -> "MEMBERSHIP".equals(plan.path("kind").asText()))
                .toList();
    }

    @Override
    public JsonNode member(String id) throws IOException {
        return catalog.get("member", id);
    }

    @Override
    public JsonNode branch(String id) throws IOException {
        return catalog.get("branch", id);
    }
}

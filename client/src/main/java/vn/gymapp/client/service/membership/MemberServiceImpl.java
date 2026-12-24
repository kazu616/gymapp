package vn.gymapp.client.service.membership;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.List;
import vn.gymapp.client.model.dto.request.payment.MembershipRequest;
import vn.gymapp.client.model.dto.request.payment.UpgradeRequest;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.repository.MemberRepository;
import vn.gymapp.client.service.catalog.CatalogService;

public final class MemberServiceImpl implements MemberService {
    private final MemberRepository repository;
    private final CatalogService catalog;

    public MemberServiceImpl(MemberRepository repository, CatalogService catalog) {
        this.repository = repository;
        this.catalog = catalog;
    }

    @Override
    public PaymentResponse membership(MembershipRequest body) throws IOException {
        return repository.membership(body);
    }

    @Override
    public PaymentResponse upgrade(UpgradeRequest body) throws IOException {
        return repository.upgrade(body);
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

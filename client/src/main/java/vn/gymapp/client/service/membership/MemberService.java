package vn.gymapp.client.service.membership;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.List;
import vn.gymapp.client.model.dto.request.payment.MembershipRequest;
import vn.gymapp.client.model.dto.request.payment.UpgradeRequest;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;

public interface MemberService {
    PaymentResponse membership(MembershipRequest body) throws IOException;

    PaymentResponse upgrade(UpgradeRequest body) throws IOException;

    List<JsonNode> availablePlans() throws IOException;

    JsonNode member(String id) throws IOException;

    JsonNode branch(String id) throws IOException;
}

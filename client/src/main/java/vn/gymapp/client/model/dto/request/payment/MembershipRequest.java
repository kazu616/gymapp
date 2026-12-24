package vn.gymapp.client.model.dto.request.payment;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record MembershipRequest(
        long memberId,
        long planId,
        String paymentMethod,
        String requestKey,
        Long renewedFromId) {}

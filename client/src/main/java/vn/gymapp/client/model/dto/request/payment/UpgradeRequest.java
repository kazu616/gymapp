package vn.gymapp.client.model.dto.request.payment;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record UpgradeRequest(
        long memberId,
        long planId,
        String paymentMethod,
        String requestKey,
        long upgradedFromId) {}

package vn.gymapp.client.model.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record BankQrResponse(
        String bankName,
        String bankBin,
        String bankAccountNo,
        String bankAccountHolder,
        String content,
        String payload) {}

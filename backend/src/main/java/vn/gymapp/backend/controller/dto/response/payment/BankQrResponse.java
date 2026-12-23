package vn.gymapp.backend.controller.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonProperty;
import vn.gymapp.backend.service.dto.payment.BankQrData;

public record BankQrResponse(
        @JsonProperty("bank_name") String bankName,
        @JsonProperty("bank_bin") String bankBin,
        @JsonProperty("bank_account_no") String bankAccountNo,
        @JsonProperty("bank_account_holder") String bankAccountHolder,
        String content,
        String payload
) {
    public static BankQrResponse from(BankQrData data) {
        if (data == null) return null;
        return new BankQrResponse(
                data.bankName(),
                data.bankBin(),
                data.bankAccountNo(),
                data.bankAccountHolder(),
                data.content(),
                data.payload());
    }
}

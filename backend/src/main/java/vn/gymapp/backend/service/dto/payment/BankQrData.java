package vn.gymapp.backend.service.dto.payment;

public record BankQrData(
        String bankName,
        String bankBin,
        String bankAccountNo,
        String bankAccountHolder,
        String content,
        String payload
) {}

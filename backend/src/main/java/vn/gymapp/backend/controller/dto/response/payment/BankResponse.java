package vn.gymapp.backend.controller.dto.response.payment;

import vn.gymapp.backend.config.BankCatalog;

public record BankResponse(String code, String bin, String shortName, String name) {
    public static BankResponse from(BankCatalog.Bank bank) {
        return new BankResponse(bank.code(), bank.bin(), bank.shortName(), bank.name());
    }
}

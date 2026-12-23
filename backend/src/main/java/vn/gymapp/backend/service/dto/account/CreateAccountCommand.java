package vn.gymapp.backend.service.dto.account;

public record CreateAccountCommand(
        String fullName,
        String username,
        String password
) {}

package vn.gymapp.backend.controller.dto.request.auth;

public record LoginRequest(
        String username,
        String password
) {}

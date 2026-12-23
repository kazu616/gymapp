package vn.gymapp.backend.controller.dto.response.common;

public record ErrorResponse(
        String code,
        String message
) {}

package vn.gymapp.backend.controller.dto.request.platform;

import com.fasterxml.jackson.annotation.JsonProperty;
import vn.gymapp.backend.service.dto.account.CreateAccountCommand;

public record AccountRequest(
        @JsonProperty("full_name") String fullName,
        String username,
        String password
) {
    public CreateAccountCommand toCommand() {
        return new CreateAccountCommand(
                fullName,
                username,
                password);
    }
}

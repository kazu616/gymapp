package vn.gymapp.client.model.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BankResponse(String code, String bin, String shortName, String name) {}

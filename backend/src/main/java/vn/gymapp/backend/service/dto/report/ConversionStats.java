package vn.gymapp.backend.service.dto.report;

public record ConversionStats(
        long eligible,
        long converted,
        long unidentifiedBills
) {}

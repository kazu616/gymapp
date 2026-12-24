package vn.gymapp.backend.service.dto.branch;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CostDefaults(LocalDate periodMonth, BigDecimal payrollVnd) {}

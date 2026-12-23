package vn.gymapp.backend.util;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TenantReportCalculatorTest {
    @Test void aggregatesMoneyAndWeightsRatesByTheirDenominators() {
        Map<String, Object> first = Map.<String,Object>of("revenue_vnd",1000,"expenses_vnd",200,"renewal_cohort",1,"renewed",1,
                "conversion_cohort",2,"converted",1,"monthly_cost_recorded",true);
        Map<String, Object> second = Map.<String,Object>of("revenue_vnd",2000,"expenses_vnd",500,"renewal_cohort",9,"renewed",0,
                "conversion_cohort",10,"converted",1,"monthly_cost_recorded",false);
        Map<String, Object> total = TenantReportCalculator.combine("2026-12",List.of(first,second));
        assertEquals(new BigDecimal("3000"),total.get("revenue_vnd"));
        assertEquals(new BigDecimal("2300"),total.get("net_vnd"));
        assertEquals(new BigDecimal("10.00"),total.get("renewal_percent"));
        assertEquals(new BigDecimal("16.67"),total.get("conversion_percent"));
        assertEquals(1L,total.get("missing_cost_branches"));assertEquals(false,total.get("monthly_cost_recorded"));
    }
    @Test void emptyChainHasZeroTotalsAndUndefinedRates() {
        Map<String, Object> total = TenantReportCalculator.combine("2026-12",List.of());
        assertEquals(BigDecimal.ZERO,total.get("revenue_vnd"));
        assertNull(total.get("renewal_percent"));assertNull(total.get("conversion_percent"));
        assertEquals(false,total.get("monthly_cost_recorded"));
    }
}

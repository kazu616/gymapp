package vn.gymapp.backend.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DemoOperatingCostsTest {
    @Test void includesCurrentMonthAndTwelvePreviousMonthsWithoutFuturePeriods() {
        var current=YearMonth.of(2026,1);
        var periods=DemoOperatingCosts.periods(current);
        assertEquals(13,periods.size());assertEquals(current,periods.get(0));
        assertEquals(YearMonth.of(2025,1),periods.get(12));
        assertTrue(periods.stream().noneMatch(p->p.isAfter(current)));
    }
    @Test void keepsPayrollSnapshotAndProvidesPositiveItemizedOperatingCosts() {
        var salary=new BigDecimal("54000000");
        var fields=DemoOperatingCosts.fields(0,YearMonth.of(2026,12),salary,true);
        assertEquals(salary,fields.get("payroll_vnd"));
        assertTrue(((Number)fields.get("electricity_kwh")).intValue()>0);
        assertTrue(((Number)fields.get("water_m3")).intValue()>0);
        assertTrue(((Number)fields.get("other_operating_vnd")).longValue()>30_000_000L);
        assertTrue(fields.get("note").toString().contains("dự kiến"));
        assertTrue(fields.get("note").toString().length()<=500);
    }
    @Test void isDeterministicAndVariesByBranchAndSeason() {
        var month=YearMonth.of(2026,12);var salary=new BigDecimal("54000000");
        var first=DemoOperatingCosts.fields(0,month,salary,true);
        assertEquals(first,DemoOperatingCosts.fields(0,month,salary,true));
        assertNotEquals(first.get("other_operating_vnd"),DemoOperatingCosts.fields(6,month,salary,true).get("other_operating_vnd"));
        assertNotEquals(first.get("electricity_kwh"),DemoOperatingCosts.fields(0,month.minusMonths(6),salary,false).get("electricity_kwh"));
        assertFalse(DemoOperatingCosts.fields(0,month.minusMonths(1),salary,false).get("note").toString().contains("dự kiến"));
    }
}

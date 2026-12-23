package vn.gymapp.backend.seed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import vn.gymapp.backend.model.enums.StaffRole;
import vn.gymapp.backend.service.catalog.CatalogDataService;

/** Demo fixtures only: the ordinary application never invents operating expenses. */
@Component
public class DemoOperatingCosts {
    private static final String MAINTENANCE="[DEMO_COST_MAINTENANCE] Bảo dưỡng định kỳ thiết bị";
    private static final int[] SEASON={1,0,2,4,6,7,6,5,4,3,2,1};
    private final CatalogDataService catalog;
    private final DemoDataQueryService demoQueries;

    public DemoOperatingCosts(CatalogDataService catalog,DemoDataQueryService demoQueries){this.catalog=catalog;this.demoQueries=demoQueries;}

    @Transactional
    public void seed(long branch,int index,String managerUsername,LocalDateTime now) {
        Map<String, Object> manager = demoQueries.user(managerUsername);
        if(manager!=null && StaffRole.BRANCH_ADMIN.name().equals(manager.get("role"))
                && Long.valueOf(branch).equals(manager.get("branch_id")) && manager.get("monthly_salary_vnd")==null)
            catalog.update(STAFF,branch,manager.get("id"),Map.of("monthly_salary_vnd",12_000_000));
        BigDecimal payroll=demoQueries.monthlyPayroll(branch);
        YearMonth current = YearMonth.from(now);
        for(YearMonth period:periods(current)) {
            Map<String, Object> values = fields(index,period,payroll,period.equals(current));
            if(demoQueries.cost(branch,period.atDay(1))==null)catalog.create(COST,branch,values);
            else catalog.update(COST,branch,period.atDay(1),values);
        }
        LocalDateTime from = current.atDay(1).atStartOfDay();
        LocalDateTime to = current.plusMonths(1).atDay(1).atStartOfDay();
        Map<String, Object> machine = demoQueries.firstActiveEquipment(branch);
        if(machine!=null && !demoQueries.maintenanceRecorded(branch,MAINTENANCE,from,to)) {
            LocalDateTime finished = now.minusDays(Math.min(now.getDayOfMonth()-1,2+index));
            LocalDateTime started = finished.minusHours(3);
            if(started.isBefore(from))started=from;
            catalog.create(REPAIR,branch,Map.of("equipment_id",machine.get("id"),"started_at",started,
                    "finished_at",finished,"cost_vnd",650_000+index*150_000,"note",MAINTENANCE));
        }
    }

    static List<YearMonth> periods(YearMonth current) {
        return IntStream.rangeClosed(0,12).mapToObj(current::minusMonths).toList();
    }

    static Map<String,Object> fields(int index,YearMonth period,BigDecimal payroll,boolean provisional) {
        int season=SEASON[period.getMonthValue()-1];
        long rent=30_000_000L+index*4_000_000L;
        long cleaning=2_200_000L+index*120_000L;
        long internet=600_000L+index*50_000L;
        long supplies=900_000L+index*80_000L;
        long marketing=1_500_000L+(period.getMonthValue()%3)*250_000L;
        LinkedHashMap<String, Object> result = new LinkedHashMap<String,Object>();
        result.put("period_month",period.atDay(1));
        result.put("electricity_kwh",3200+index*420+season*140);
        result.put("electricity_rate_vnd",3000);
        result.put("water_m3",68+index*9+season*3);
        result.put("water_rate_vnd",15000);
        result.put("payroll_vnd",payroll);
        result.put("other_operating_vnd",rent+cleaning+internet+supplies+marketing);
        result.put("note","[DEMO_COST] Chi phí mô phỏng (VND): thuê mặt bằng "+rent+", vệ sinh "+cleaning+
                ", internet "+internet+", vật tư "+supplies+", tiếp thị "+marketing+
                ". Lương theo tổng mức lương nhân viên hiện tại; đơn giá điện/nước giả lập."+
                (provisional?" Tháng hiện tại là số liệu dự kiến.":""));
        return result;
    }
}

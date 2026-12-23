package vn.gymapp.backend.service;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.data.Operations;

@Service
public class WorkAttendance {
    private final Access access;
    private final Operations operations;
    private final Visits visits;

    public WorkAttendance(Access access,Operations operations,Visits visits) {
        this.access=access;this.operations=operations;this.visits=visits;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> month(Access.User user,String month) {
        if(user.tenantAdmin())throw Problem.forbidden();
        long branch=access.branch(user);
        var period=month==null?YearMonth.from(access.now()):YearMonth.parse(month);
        var staff=operations.account(user.id());
        var result=new LinkedHashMap<String,Object>();
        result.put("month",period.toString());
        result.put("staff_name",user.name());
        result.put("access_code","NV"+user.id());
        result.put("shift_starts_at",staff.get("shift_starts_at"));
        result.put("shift_ends_at",staff.get("shift_ends_at"));
        result.put("checked_in",operations.identityVisit(branch,"NV"+user.id(),null,user.id(),true)!=null);
        result.put("records",operations.staffAttendance(branch,user.id(),period.atDay(1).atStartOfDay(),period.plusMonths(1).atDay(1).atStartOfDay()));
        return result;
    }

    public Map<String,Object> clock(Access.User user) {
        if(user.tenantAdmin())throw Problem.forbidden();
        access.branch(user);
        return visits.scan(user,"NV"+user.id());
    }
}

package vn.gymapp.backend.service.branch;

import java.time.LocalDate;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.entity.BranchMonthCostId;
import vn.gymapp.backend.repository.BranchMonthCostRepository;
import vn.gymapp.backend.repository.StaffAccountRepository;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.dto.branch.CostDefaults;

@Service
public class BranchCostService {
    private final AccessService access;
    private final StaffAccountRepository staff;
    private final BranchMonthCostRepository costs;

    public BranchCostService(AccessService access, StaffAccountRepository staff, BranchMonthCostRepository costs) {
        this.access = access;
        this.staff = staff;
        this.costs = costs;
    }

    @Transactional(readOnly = true)
    public CostDefaults defaults(SessionUser user) {
        access.manage(user);
        long branch = access.branch(user);
        return new CostDefaults(currentMonth(), staff.monthlyPayroll(branch));
    }

    public void prepareNewCost(long branch, Map<String, Object> changes) {
        changes.putIfAbsent("period_month", currentMonth());
        LocalDate month = (LocalDate) changes.get("period_month");
        if (month.getDayOfMonth() != 1) throw Problem.invalid("Kỳ chi phí phải bắt đầu từ ngày đầu tháng.");
        if (costs.existsById(new BranchMonthCostId(branch, month))) {
            throw Problem.conflict("Tháng này đã có chi phí. Hãy chọn tháng khác hoặc sửa bản ghi hiện có.");
        }
        changes.computeIfAbsent("payroll_vnd", field -> staff.monthlyPayroll(branch));
    }

    private LocalDate currentMonth() {
        return access.now().toLocalDate().withDayOfMonth(1);
    }
}

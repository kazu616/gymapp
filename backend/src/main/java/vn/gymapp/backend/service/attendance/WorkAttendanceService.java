package vn.gymapp.backend.service.attendance;

import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.account.StaffQueryService;
import vn.gymapp.backend.service.dto.account.AccountData;
import vn.gymapp.backend.service.dto.attendance.ScanResult;
import vn.gymapp.backend.service.dto.attendance.WorkAttendanceData;
import vn.gymapp.backend.service.dto.attendance.WorkRecord;

@Service
public class WorkAttendanceService {
    private final AccessService access;
    private final StaffQueryService staffQueries;
    private final AttendanceRecordService attendanceRecords;
    private final AttendanceService attendance;

    public WorkAttendanceService(
            AccessService access,
            StaffQueryService staffQueries,
            AttendanceRecordService attendanceRecords,
            AttendanceService attendance) {
        this.access = access;
        this.staffQueries = staffQueries;
        this.attendanceRecords = attendanceRecords;
        this.attendance = attendance;
    }

    @Transactional(readOnly=true)
    public WorkAttendanceData month(SessionUser user,String month) {
        if(user.tenantAdmin())throw Problem.forbidden();
        long branch=access.branch(user);
        YearMonth period = month==null?YearMonth.from(access.now()):YearMonth.parse(month);
        AccountData staff = staffQueries.account(user.id());
        String code = "NV" + user.id();
        boolean checkedIn = attendanceRecords.identityVisit(branch, code, null, user.id(), true) != null;
        List<WorkRecord> records = attendanceRecords.staffAttendance(branch, user.id(), period.atDay(1).atStartOfDay(),
                period.plusMonths(1).atDay(1).atStartOfDay());
        return new WorkAttendanceData(period.toString(), user.name(), code,
                staff.shiftStartsAt(), staff.shiftEndsAt(), checkedIn, records);
    }

    public ScanResult clock(SessionUser user) {
        if(user.tenantAdmin())throw Problem.forbidden();
        access.branch(user);
        return attendance.scan(user,"NV"+user.id());
    }
}

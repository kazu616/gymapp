package vn.gymapp.backend.service.attendance;

import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.attendance.VisitData;
import vn.gymapp.backend.service.dto.attendance.WorkRecord;

@Service
@Transactional(readOnly=true)
public class AttendanceRecordService {
    private final EntityRepository entityRepository;
    private final AttendanceRepository attendanceRepository;

    public AttendanceRecordService(
            EntityRepository entityRepository,
            AttendanceRepository attendanceRepository) {
        this.entityRepository = entityRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public List<WorkRecord> staffAttendance(long branch,long staff,LocalDateTime from,LocalDateTime to){
        return entityRepository.unwrap(attendanceRepository.staffHistory(branch, staff, from, to), Attendance.class)
                .stream().map(a->new WorkRecord(a.id, a.checkedInAt, a.checkedOutAt)).toList();
    }

    public VisitData identityVisit(long branch,String code,Long member,Long staff,boolean open){
        List<Attendance> visits = attendanceRepository.latestVisit(branch, member, member == null ? staff : null,
                member == null && staff == null ? code : null, open, PageRequest.of(0, 1));
        if (visits.isEmpty()) return null;
        Attendance visit = entityRepository.unwrap(visits.getFirst(), Attendance.class);
        return new VisitData(visit.id, visit.dayPassId, visit.checkedInAt, visit.checkedOutAt);
    }

    @Transactional
    public void checkout(long branch,long id,LocalDateTime now){
        Attendance visit = entityRepository.get(Attendance.class, id);
        if (visit != null && visit.branchId == branch && visit.checkedOutAt == null) {
            visit.checkedOutAt = now;
            entityRepository.save(visit);
        }
    }
}

package vn.gymapp.backend.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance,Long>, JpaSpecificationExecutor<Attendance> {
    @Query("""
            select a from Attendance a
            where a.branchId = :branch
            and a.staffId = :staff
            and a.checkedInAt >= :from
            and a.checkedInAt < :to
            order by a.checkedInAt desc,a.id desc
            """)
    List<Attendance> staffHistory(long branch, long staff, LocalDateTime from, LocalDateTime to);

    @Query("""
            select count(a) from Attendance a
            left join a.membership m
            left join a.dayPass d
            where a.branchId = :branch
            and a.checkedOutAt is null
            and (m.planId = :plan or d.planId = :plan)
            """)
    long countOpenForPlan(long branch, long plan);

    long countByBranchIdAndNfcUidAndCheckedOutAtIsNull(long branch, String card);

    @Query("""
            select a.dayPassId from Attendance a
            join a.dayPass d
            where a.branchId = :branch
            and a.checkedOutAt is not null
            and d.visitOn = :date
            """)
    List<Long> checkedOutPassIds(long branch, LocalDate date);

    List<Attendance> findByBranchIdAndCheckedOutAtIsNull(long branch);

    Attendance findByDayPassId(long dayPassId);

    @Query("""
            select a from Attendance a left join a.membership m
            where a.branchId = :branch and (:openOnly = false or a.checkedOutAt is null)
              and (m.memberId = :member or a.staffId = :staff
                   or (a.dayPassId is not null and a.nfcUid = :code))
            order by a.checkedInAt desc, a.id desc
            """)
    List<Attendance> latestVisit(long branch, Long member, Long staff, String code,
                                 boolean openOnly, Pageable page);
}

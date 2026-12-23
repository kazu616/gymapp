package vn.gymapp.backend.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.DayPass;

public interface DayPassRepository extends JpaRepository<DayPass,Long>, JpaSpecificationExecutor<DayPass> {
    long countByBranchIdAndPlanId(long branch, long plan);

    @Query("""
            select count(d) from DayPass d
            where d.branchId = :branch
            and d.planId = :plan
            and d.voidedAt is null
            and (d.visitOn > :date or (d.visitOn = :date
            and :canUseToday=true))
            and not exists(select a.id from Attendance a
            where a.dayPassId=d.id)
            """)
    long countUnusedPasses(long branch, long plan, LocalDate date, boolean canUseToday);

    @Query("""
            select count(d) from DayPass d
            where d.branchId = :branch
            and d.nfcUid = :card
            and d.visitOn = :today
            and (exists(select a.id from Attendance a
            where a.dayPassId=d.id
            and a.checkedOutAt is null) or (d.voidedAt is null
            and not exists(select a.id from Attendance a
            where a.dayPassId=d.id)))
            """)
    long countReservedCards(long branch, String card, LocalDate today);

    List<DayPass> findByBranchId(long branch);

    DayPass findFirstByBranchIdAndNfcUidAndVisitOnAndVoidedAtIsNullOrderByIdDesc(long branch, String card, LocalDate date);

    @Query("""
            select d from DayPass d
            where d.branchId = :branch
            and d.paidAt >= :from
            and d.paidAt < :to
            and d.voidedAt is null
            """)
    List<DayPass> paidBetween(long branch, LocalDateTime from, LocalDateTime to);

    List<DayPass> findByBranchIdAndVoidedAtIsNull(long branch);
}

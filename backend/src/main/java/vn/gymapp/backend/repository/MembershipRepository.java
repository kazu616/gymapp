package vn.gymapp.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.Membership;

public interface MembershipRepository extends JpaRepository<Membership,Long>, JpaSpecificationExecutor<Membership> {
    List<Membership> findByBranchId(long branch);

    List<Membership> findByBranchIdAndMemberIdOrderByStartsAtDescIdDesc(long branch, long member);

    long countByBranchIdAndPlanId(long branch, long plan);

    @Query("""
            select count(m) from Membership m
            where m.branchId = :branch
            and m.memberId = :member
            and m.voidedAt is null
            and m.startsAt < :ends
            and coalesce(m.supersededAt,m.endsAt) > :starts
            """)
    long countOverlaps(long branch, long member, LocalDateTime ends, LocalDateTime starts);

    @Query("""
            select m from Membership m
            where m.branchId = :branch
            and m.memberId = :member
            and m.voidedAt is null
            and m.supersededAt is null
            and m.startsAt <= :now
            and m.endsAt > :now
            order by m.endsAt desc
            """)
    List<Membership> currentMembership(long branch, long member, LocalDateTime now, Pageable page);

    @Query("""
            select count(m) from Membership m
            where m.branchId = :branch
            and m.memberId = :member
            and m.voidedAt is null
            and m.supersededAt is null
            and m.endsAt > :now
            """)
    long countRemaining(long branch, long member, LocalDateTime now);

    @Query("""
            select count(m) from Membership m
            where m.branchId = :branch
            and m.memberId = :member
            and m.voidedAt is null
            and m.supersededAt is null
            and m.startsAt > :now
            """)
    long countScheduled(long branch, long member, LocalDateTime now);

    @Query("""
            select m from Membership m
            where m.branchId = :branch
            and m.paidAt >= :from
            and m.paidAt < :to
            and m.voidedAt is null
            """)
    List<Membership> paidBetween(long branch, LocalDateTime from, LocalDateTime to);

    @Query("""
            select m from Membership m
            where m.branchId = :branch
            and m.voidedAt is null
            and m.supersededAt is null
            and m.endsAt > :from
            and m.endsAt <= :to
            """)
    List<Membership> renewalCohort(long branch, LocalDateTime from, LocalDateTime to);

    List<Membership> findByBranchIdAndVoidedAtIsNullAndRenewedFromIdIsNotNull(long branch);

    List<Membership> findByBranchIdAndVoidedAtIsNull(long branch);
}

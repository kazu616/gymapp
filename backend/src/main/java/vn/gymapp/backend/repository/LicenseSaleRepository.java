package vn.gymapp.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.LicenseSale;

public interface LicenseSaleRepository extends JpaRepository<LicenseSale,Long>, JpaSpecificationExecutor<LicenseSale> {
    @Query("""
            select l from LicenseSale l
            join l.branch b
            join b.tenant t
            where l.branchId = :branch
            and l.startsAt <= :now
            and l.expiresAt > :now
            and l.issuedAt is not null
            and b.isActive=true
            and t.isActive=true
            order by l.expiresAt desc
            """)
    List<LicenseSale> activeLicenses(long branch, LocalDateTime now);

    @Query("""
            select count(l) from LicenseSale l
            where l.branchId = :branch
            and l.revokedAt is null
            and l.issuedAt is not null
            and l.startsAt < :end
            and l.expiresAt > :start
            """)
    long countOverlaps(long branch, LocalDateTime end, LocalDateTime start);

    @Query("select l from LicenseSale l where l.paidAt >= :from and l.paidAt < :to")
    List<LicenseSale> paidBetween(LocalDateTime from, LocalDateTime to);

    List<LicenseSale> findByBranch_TenantId(long tenantId);
}

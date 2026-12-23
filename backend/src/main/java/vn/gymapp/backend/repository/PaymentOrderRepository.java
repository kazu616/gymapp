package vn.gymapp.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.PaymentOrder;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder,Long>, JpaSpecificationExecutor<PaymentOrder> {
    @Query("""
            select count(o) from PaymentOrder o
            where o.branchId = :branch
            and o.planId = :plan
            and o.status = PENDING
            and o.expiresAt > :now
            """)
    long countPendingForPlan(long branch, long plan, LocalDateTime now);

    @Query("select o from PaymentOrder o where o.branchId = :branch and o.intent = DAY_PASS")
    List<PaymentOrder> dayOrders(long branch);

    PaymentOrder findByRequestKey(String key);

    PaymentOrder findByVnpTxnRef(String ref);

    @Query("""
            select o from PaymentOrder o
            where o.branchId = :branch
            and o.status = PENDING
            and o.expiresAt <= :now
            """)
    List<PaymentOrder> expiredOrders(long branch, LocalDateTime now);

    @Query("""
            select o from PaymentOrder o
            where o.branchId = :branch
            and o.status = PENDING
            and o.expiresAt > :now
            order by o.id
            """)
    List<PaymentOrder> pendingOrders(long branch, LocalDateTime now);

    @Query("""
            select o from PaymentOrder o
            where o.branchId = :branch
            and o.memberId = :member
            and o.status = PENDING
            and o.expiresAt > :now
            order by o.id
            """)
    List<PaymentOrder> pendingForMember(long branch, long member, LocalDateTime now, Pageable page);

    List<PaymentOrder> findTop100ByBranchIdOrderByIdDesc(long branch);
}

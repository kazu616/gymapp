package vn.gymapp.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.PlanService;
import vn.gymapp.backend.model.entity.PlanServiceId;

public interface PlanServiceRepository extends JpaRepository<PlanService, PlanServiceId>, JpaSpecificationExecutor<PlanService> {
    @Query("""
            select count(s) from PlanService s
            join s.plan p
            where s.branchId = :branch
            and s.serviceId = :service
            and p.isActive=true
            """)
    long countActivePlans(long branch, long service);

    List<PlanService> findByBranchIdAndPlanIdOrderByServiceIdAsc(long branchId, long planId);
}

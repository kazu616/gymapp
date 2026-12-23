package vn.gymapp.backend.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.Plan;

public interface PlanRepository extends JpaRepository<Plan,Long>, JpaSpecificationExecutor<Plan> {
    List<Plan> findByBranchId(long branch);

    @Query("""
            select p from Plan p
            where p.branchId = :branch
            and p.kind = DAY_PASS
            and p.isActive=true
            and p.durationUnit = DAY
            and p.durationValue=1
            order by case when p.code='GT0' then 0 else 1 end,p.id
            """)
    List<Plan> defaultDayPlan(long branch, Pageable page);
}

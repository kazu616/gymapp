package vn.gymapp.backend.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment,Long>, JpaSpecificationExecutor<Equipment> {
    @Query("""
            select e from Equipment e
            where e.branchId = :branch
            and e.status = ACTIVE
            order by e.assetCode,e.id
            """)
    List<Equipment> firstActive(long branch, Pageable page);

    List<Equipment> findByBranchIdOrderByNameAscStatusAsc(long branch);
}

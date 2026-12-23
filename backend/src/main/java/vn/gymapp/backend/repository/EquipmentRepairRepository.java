package vn.gymapp.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.EquipmentRepair;

public interface EquipmentRepairRepository extends JpaRepository<EquipmentRepair,Long>, JpaSpecificationExecutor<EquipmentRepair> {
    @Query("""
            select count(r) from EquipmentRepair r
            where r.branchId = :branch
            and r.note = :note
            and r.finishedAt >= :from
            and r.finishedAt < :to
            """)
    long countMaintenance(long branch, String note, LocalDateTime from, LocalDateTime to);

    @Query("""
            select count(r) from EquipmentRepair r
            where r.branchId = :branch
            and r.equipmentId = :equipment
            and r.id <> :excluded
            and r.finishedAt is null
            """)
    long countOpenRepairs(long branch, long equipment, long excluded);

    @Query("""
            select r from EquipmentRepair r
            where r.branchId = :branch
            and r.finishedAt >= :from
            and r.finishedAt < :to
            """)
    List<EquipmentRepair> finishedBetween(long branch, LocalDateTime from, LocalDateTime to);
}

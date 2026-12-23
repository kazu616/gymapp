package vn.gymapp.backend.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.Branch;

public interface BranchRepository extends JpaRepository<Branch,Long>, JpaSpecificationExecutor<Branch> {
    Branch findByTenantIdAndCode(long tenant, String code);

    long countByIdAndTenantId(long branch, long tenant);

    List<Branch> findByTenantIdOrderByIdAsc(long tenant);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Branch b where b.id = :id")
    Branch lockById(long id);
}

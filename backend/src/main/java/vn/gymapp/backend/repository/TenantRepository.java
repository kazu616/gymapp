package vn.gymapp.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.Tenant;

public interface TenantRepository extends JpaRepository<Tenant,Long>, JpaSpecificationExecutor<Tenant> {
    Tenant findByCode(String code);

    long countByIdAndIsActiveTrue(long tenant);

    @Query("select t.legalName from Tenant t where t.id = :tenant")
    String legalName(long tenant);
}

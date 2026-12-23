package vn.gymapp.backend.repository;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.gymapp.backend.model.entity.StaffAccount;

public interface StaffAccountRepository extends JpaRepository<StaffAccount,Long>, JpaSpecificationExecutor<StaffAccount> {
    StaffAccount findByUsername(String name);

    @Query("""
            select coalesce(sum(s.monthlySalaryVnd),0) from StaffAccount s
            where s.branchId = :branch
            and s.isActive=true
            """)
    BigDecimal monthlyPayroll(long branch);

    StaffAccount findByUsernameAndIsActiveTrue(String username);

    StaffAccount findByIdAndIsActiveTrue(long id);

    @Query("select s.fullName from StaffAccount s where s.branchId = :branch and s.id = :staff")
    String staffName(long branch, long staff);
}

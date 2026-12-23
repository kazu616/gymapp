package vn.gymapp.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.gymapp.backend.model.entity.Member;

public interface MemberRepository extends JpaRepository<Member,Long>, JpaSpecificationExecutor<Member> {
    List<Member> findByBranchIdAndIsActiveTrue(long branchId);
}

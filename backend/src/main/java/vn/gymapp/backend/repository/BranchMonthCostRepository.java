package vn.gymapp.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.gymapp.backend.model.entity.BranchMonthCost;
import vn.gymapp.backend.model.entity.BranchMonthCostId;

public interface BranchMonthCostRepository extends JpaRepository<BranchMonthCost, BranchMonthCostId>, JpaSpecificationExecutor<BranchMonthCost> {}

package vn.gymapp.backend.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.gymapp.backend.data.entity.*;

public interface DayPassRepository extends JpaRepository<DayPass,Long>, JpaSpecificationExecutor<DayPass> {}

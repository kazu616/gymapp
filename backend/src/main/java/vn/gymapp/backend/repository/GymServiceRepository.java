package vn.gymapp.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.gymapp.backend.model.entity.GymService;

public interface GymServiceRepository extends JpaRepository<GymService,Long>, JpaSpecificationExecutor<GymService> {}

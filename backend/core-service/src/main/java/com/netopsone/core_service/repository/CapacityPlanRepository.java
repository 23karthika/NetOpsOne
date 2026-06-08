package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.CapacityPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CapacityPlanRepository extends JpaRepository<CapacityPlan, Long> {
    List<CapacityPlan> findByStatus(CapacityPlan.PlanStatus status);
    List<CapacityPlan> findByRequestedById(Long requestedById);
}
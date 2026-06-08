package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.ChangeEvidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChangeEvidenceRepository extends JpaRepository<ChangeEvidence, Long> {
    List<ChangeEvidence> findByPlanPlanId(Long planId);
}

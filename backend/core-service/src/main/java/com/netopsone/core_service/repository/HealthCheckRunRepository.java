package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.HealthCheckRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HealthCheckRunRepository extends JpaRepository<HealthCheckRun, Long> {
    List<HealthCheckRun> findByHealthCheck_CheckId(Long checkId);
    List<HealthCheckRun> findByRunById(Integer runById); 
}
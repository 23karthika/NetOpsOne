package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.FaultReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FaultReportRepository extends JpaRepository<FaultReport, Long> {
}

package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByType(Report.ReportType type);
    List<Report> findByGeneratedById(Integer generatedById); // FIX: was findByGeneratedBy_UserId
}
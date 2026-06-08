package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AuditLogRepo extends JpaRepository<AuditLog, Integer> {
    List<AuditLog> findByUserId(Long userId);
    List<AuditLog> findByResourceType(String resourceType);
    List<AuditLog> findByAction(String action);
}

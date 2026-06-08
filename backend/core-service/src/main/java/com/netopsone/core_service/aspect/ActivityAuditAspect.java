package com.netopsone.core_service.aspect;

import com.netopsone.core_service.model.AuditLog;
import com.netopsone.core_service.repository.AuditLogRepo;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class ActivityAuditAspect {

    private final AuditLogRepo auditLogRepository;
    private final AuditorAware<Long> auditorAware;

    @AfterReturning(value = "@annotation(auditable)")
    public void logActivity(JoinPoint jp, Auditable auditable) {

        Long currentUserId = auditorAware.getCurrentAuditor().orElse(1L);

        Long resourceId = null;
        Object[] args = jp.getArgs();
        if (args != null && args.length > 0 && args[0] instanceof Long) {
            resourceId = (Long) args[0];
        }

        AuditLog auditLog = AuditLog.builder()
                .userId(currentUserId)
                .action(auditable.action())
                .resourceType(auditable.resourceType())
                .resourceId(resourceId != null ? resourceId.toString() : null)
                .details("Executed backend method: " + jp.getSignature().getName())
                .timestamp(LocalDateTime.now())
                .build();

        auditLogRepository.save(auditLog);

        System.out.println("Log after: " + jp.getSignature() + " - Saved to Database successfully.");
    }
}
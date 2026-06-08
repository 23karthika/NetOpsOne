package com.netopsone.core_service.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.netopsone.core_service.dto.request.AuditLogRequestDto;
import com.netopsone.core_service.dto.response.AuditLogResponseDto;
import com.netopsone.core_service.mapper.AuditLogMapper;
import com.netopsone.core_service.model.AuditLog;
import com.netopsone.core_service.repository.AuditLogRepo;
import com.netopsone.core_service.service.AuditLogService;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    @Autowired
    private AuditLogRepo auditLogRepo;

    @Override
    public void log(AuditLogRequestDto requestDto) {
        AuditLog log = new AuditLog();
        log.setUserId(requestDto.getUserId().longValue());
        log.setAction(requestDto.getAction());
        log.setResourceType(requestDto.getResourceType());
        log.setResourceId(requestDto.getResourceId());
        log.setDetails(requestDto.getDetails());
        log.setTimestamp(LocalDateTime.now());
        auditLogRepo.save(log);
    }

    @Override
    public void logAction(Long userId, String action, String resourceType, Long resourceId, String details) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId != null ? resourceId.toString() : null);
        log.setDetails(details);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepo.save(log);
    }

    @Override
    public List<AuditLogResponseDto> getAllLogs() {
        return auditLogRepo.findAll().stream().map(AuditLogMapper::mapToDto).toList();
    }

    @Override
    public List<AuditLogResponseDto> getLogsByUser(Integer userId) {
        return auditLogRepo.findByUserId(userId.longValue()).stream().map(AuditLogMapper::mapToDto).toList();
    }

    @Override
    public List<AuditLogResponseDto> getLogsByResourceType(String resourceType) {
        return auditLogRepo.findByResourceType(resourceType).stream().map(AuditLogMapper::mapToDto).toList();
    }

    @Override
    public List<AuditLogResponseDto> getLogsByAction(String action) {
        return auditLogRepo.findByAction(action).stream().map(AuditLogMapper::mapToDto).toList();
    }
}

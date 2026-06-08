package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.AuditLogResponseDto;
import com.netopsone.core_service.model.AuditLog;

public class AuditLogMapper {
    public static AuditLogResponseDto mapToDto(AuditLog log) {
        AuditLogResponseDto dto = new AuditLogResponseDto();
        dto.setAuditId(log.getAuditId());
        dto.setUserId(log.getUserId().intValue());
        dto.setAction(log.getAction());
        dto.setResourceType(log.getResourceType());
        dto.setResourceId(log.getResourceId());
        dto.setDetails(log.getDetails());
        dto.setTimestamp(log.getTimestamp());
        return dto;
    }
}

package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.CapacityRecordResponse;
import com.netopsone.core_service.model.CapacityRecord;
import org.springframework.stereotype.Component;

@Component
public class CapacityRecordMapper {
    public CapacityRecordResponse toResponse(CapacityRecord record) {
        return CapacityRecordResponse.builder()
                .capacityId(record.getCapacityId())
                .siteId(record.getSite() != null ? record.getSite().getSiteId() : null)
                .siteName(record.getSite() != null ? record.getSite().getName() : null)
                .interfaceId(record.getIface() != null ? record.getIface().getInterfaceId() : null)
                .interfaceName(record.getIface() != null ? record.getIface().getName() : null)
                .measuredCapacityMbps(record.getMeasuredCapacityMbps())
                .measuredAt(record.getMeasuredAt())
                .recordedBy(record.getRecordedById())
                .build();
    }
}
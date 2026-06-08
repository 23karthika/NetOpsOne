package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.response.CapacityRecordResponse;
import java.util.List;

public interface CapacityRecordService {
    CapacityRecordResponse recordMeasurement(Long siteId, Long interfaceId,
                                             Double measuredCapacityMbps, Long recordedById);
    List<CapacityRecordResponse> listRecords(Long siteId, Long interfaceId);
}

package com.netopsone.core_service.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CapacityRecordResponse {
    private Long capacityId;
    private Long siteId;
    private String siteName;
    private Long interfaceId;
    private String interfaceName;
    private Double measuredCapacityMbps;
    private LocalDateTime measuredAt;
    private Long recordedBy;
}
package com.netopsone.core_service.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class CapacityPlanResponse {
    private Long planId;
    private Long siteId;
    private String siteName;
    private String siteCode;
    private Long interfaceId;
    private String interfaceName;
    private Double currentCapacity;
    private Double proposedCapacity;
    private String reason;
    private Long requestedBy;
    private LocalDateTime requestedAt;
    private String status;
}
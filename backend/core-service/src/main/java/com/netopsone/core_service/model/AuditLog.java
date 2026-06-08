package com.netopsone.core_service.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer auditId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private String action;
    private String resourceType;
    private String resourceId;

    @Column(columnDefinition = "TEXT")
    private String details;

    private LocalDateTime timestamp;
}

package com.netopsone.core_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "capacity_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CapacityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "capacity_id")
    private Long capacityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interface_id")
    private Interface iface;

    @Column(name = "measured_capacity_mbps", nullable = false)
    private Double measuredCapacityMbps;

    @Column(name = "measured_at", nullable = false, updatable = false)
    private LocalDateTime measuredAt;

    @Column(name = "recorded_by", nullable = false)
    private Long recordedById;

    @PrePersist
    protected void onCreate() { this.measuredAt = LocalDateTime.now(); }
}

package com.netopsone.core_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "change_evidence")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChangeEvidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "evidence_id")
    private Long evidenceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private CapacityPlan plan;

    @Column(name = "file_uri", nullable = false)
    private String fileUri;

    @Column(name = "checksum", length = 64)
    private String fileHash;

    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "uploaded_by", nullable = false)
    private Long uploadedById;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "notes", length = 500)
    private String notes;

    @PrePersist
    protected void onCreate() { this.uploadedAt = LocalDateTime.now(); }
}

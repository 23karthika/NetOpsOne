package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.ChangeEvidenceResponse;
import com.netopsone.core_service.model.ChangeEvidence;
import org.springframework.stereotype.Component;

@Component
public class ChangeEvidenceMapper {
    public ChangeEvidenceResponse toResponse(ChangeEvidence evidence) {
        return ChangeEvidenceResponse.builder()
                .evidenceId(evidence.getEvidenceId())
                .planId(evidence.getPlan().getPlanId())
                .fileUri(evidence.getFileUri())
                .fileHash(evidence.getFileHash())
                .originalFilename(evidence.getOriginalFilename())
                .uploadedBy(evidence.getUploadedById())
                .uploadedAt(evidence.getUploadedAt())
                .notes(evidence.getNotes())
                .build();
    }
}

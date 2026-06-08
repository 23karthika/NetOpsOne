package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.VendorResponseDTO;
import com.netopsone.core_service.model.VendorRecord;
import org.springframework.stereotype.Component;

@Component
public class VendorMapper {

    // Entity → ResponseDTO (Vendor is read-only, no RequestDTO needed)
    public VendorResponseDTO toResponseDTO(VendorRecord vendor) {
        VendorResponseDTO dto = new VendorResponseDTO();
        dto.setVendorId(vendor.getVendorId());
        dto.setName(vendor.getName());
        dto.setContactInfo(vendor.getContactInfo());
        dto.setContractRef(vendor.getContractRef());
        dto.setStatus(vendor.getStatus().name());
        return dto;
    }
}

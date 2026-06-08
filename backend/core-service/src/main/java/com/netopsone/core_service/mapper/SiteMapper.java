package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.request.SiteRequestDTO;
import com.netopsone.core_service.dto.response.SiteResponseDTO;
import com.netopsone.core_service.model.Site;
import org.springframework.stereotype.Component;

@Component
public class SiteMapper {

    public Site toEntity(SiteRequestDTO dto) {
        Site site = new Site();
        site.setSiteCode(dto.getSiteCode());
        site.setName(dto.getName());
        site.setRegion(dto.getRegion());
        site.setAddress(dto.getAddress());
        site.setLatitude(dto.getLatitude());
        site.setLongitude(dto.getLongitude());
        String status = (dto.getStatus() != null && !dto.getStatus().isEmpty())
                ? dto.getStatus()
                : "ACTIVE";
        site.setStatus(Site.Status.valueOf(status.toUpperCase()));
        return site;
    }

    public SiteResponseDTO toResponseDTO(Site site) {
        SiteResponseDTO dto = new SiteResponseDTO();
        dto.setSiteId(site.getSiteId());
        dto.setSiteCode(site.getSiteCode());
        dto.setName(site.getName());
        dto.setRegion(site.getRegion());
        dto.setAddress(site.getAddress());
        dto.setLatitude(site.getLatitude());
        dto.setLongitude(site.getLongitude());
        dto.setStatus(site.getStatus().name());
        return dto;
    }

    public void updateEntityFromRequest(SiteRequestDTO dto, Site site) {
        if (dto.getSiteCode() != null)
            site.setSiteCode(dto.getSiteCode());
        if (dto.getName() != null)
            site.setName(dto.getName());
        if (dto.getRegion() != null)
            site.setRegion(dto.getRegion());
        if (dto.getAddress() != null)
            site.setAddress(dto.getAddress());
        if (dto.getLatitude() != null)
            site.setLatitude(dto.getLatitude());
        if (dto.getLongitude() != null)
            site.setLongitude(dto.getLongitude());
        if (dto.getStatus() != null && !dto.getStatus().isEmpty())
            site.setStatus(Site.Status.valueOf(dto.getStatus().toUpperCase()));
    }
}
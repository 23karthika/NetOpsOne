package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.InterfaceRequestDTO;
import com.netopsone.core_service.dto.response.InterfaceResponseDTO;
import java.util.List;

public interface InterfaceService {
    
    List<InterfaceResponseDTO> getInterfacesByNode(Long nodeID);
    InterfaceResponseDTO updateInterface(Long id, InterfaceRequestDTO dto);
    InterfaceResponseDTO createInterface(Long nodeID, InterfaceRequestDTO dto);
}
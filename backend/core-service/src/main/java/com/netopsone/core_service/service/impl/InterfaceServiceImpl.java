package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.InterfaceRequestDTO;
import com.netopsone.core_service.dto.response.InterfaceResponseDTO;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.InterfaceMapper;
import com.netopsone.core_service.model.EdgeNode;
import com.netopsone.core_service.model.Interface;
import com.netopsone.core_service.repository.EdgeNodeRepository;
import com.netopsone.core_service.repository.InterfaceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.netopsone.core_service.service.InterfaceService;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class InterfaceServiceImpl implements InterfaceService {

    @Autowired
    private InterfaceRepository interfaceRepository;

    @Autowired
    private EdgeNodeRepository nodeRepository;

    @Autowired
    private InterfaceMapper interfaceMapper;

    @Override
    public List<InterfaceResponseDTO> getInterfacesByNode(Long nodeID) {
        if (!nodeRepository.existsById(nodeID)) {
            throw new ResourceNotFoundException("Node not found with ID: " + nodeID);
        }
        return interfaceRepository.findByNode_NodeId(nodeID)
                .stream()
                .map(interfaceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public InterfaceResponseDTO updateInterface(Long id, InterfaceRequestDTO dto) {
        Interface existing = interfaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interface not found with ID: " + id));
        interfaceMapper.updateEntityFromRequest(dto, existing);
        return interfaceMapper.toResponseDTO(interfaceRepository.save(existing));
    }

    @Override
    public InterfaceResponseDTO createInterface(Long nodeID, InterfaceRequestDTO dto) 
    {
        EdgeNode node = nodeRepository.findById(nodeID).orElseThrow(() -> new ResourceNotFoundException("Node not found with ID: " + nodeID));
        Interface iface = interfaceMapper.toEntity(dto);
        iface.setNode(node);
        return interfaceMapper.toResponseDTO(interfaceRepository.save(iface));
    }
}

package com.netopsone.core_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.netopsone.core_service.model.IncidentTicket;


@Repository
public interface IncidentTicketRepository extends JpaRepository<IncidentTicket, Long> {
}

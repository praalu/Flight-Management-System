package org.example.repository;

import org.example.model.Ticket;

import java.util.List;

public interface TicketRepo extends IRepository<Long, Ticket> {
    List<Ticket> findByFlightId(Long flightId);
}

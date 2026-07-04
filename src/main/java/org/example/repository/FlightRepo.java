package org.example.repository;

import org.example.model.Flight;

import java.time.LocalDate;
import java.util.List;

public interface FlightRepo extends IRepository<Long, Flight> {
    List<Flight> findByDestinationAndDate(String destination, LocalDate date);
}
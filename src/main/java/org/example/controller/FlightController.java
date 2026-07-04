package org.example.controller;

import org.example.model.Flight;
import org.example.repository.FlightDBrepo;
import org.example.service.FlightSseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightDBrepo flightRepo;
    private final FlightSseService flightSseService;

    public FlightController(FlightSseService flightSseService) {
        this.flightRepo = new FlightDBrepo();
        this.flightSseService = flightSseService;
    }

    @GetMapping
    public List<Flight> getAllFlights() {
        return flightRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(@PathVariable Long id) {
        Optional<Flight> flight = flightRepo.findOne(id);
        return flight.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Flight> createFlight(@RequestBody Flight flight) {
        flight.setId(null);

        flightRepo.save(flight);
        flightSseService.broadcastFlightChanged("created", flight.getId());
        return new ResponseEntity<>(flight, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Flight> updateFlight(@PathVariable Long id, @RequestBody Flight newFlightData) {
        Optional<Flight> existingFlight = flightRepo.findOne(id);
        if (existingFlight.isPresent()) {
            newFlightData.setId(id.intValue());
            flightRepo.update(newFlightData);
            flightSseService.broadcastFlightChanged("updated", newFlightData.getId());
            return ResponseEntity.ok(newFlightData);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        Optional<Flight> existingFlight = flightRepo.findOne(id);
        if (existingFlight.isPresent()) {
            flightRepo.delete(id);
            flightSseService.broadcastFlightChanged("deleted", id.intValue());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/stream")
    public SseEmitter streamFlightEvents() {
        return flightSseService.subscribe();
    }
}

package org.example.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "Flights") // Matches the table name in Flights.DB
public class Flight implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "destination")
    private String destination;

    @Column(name = "departure_time") // Corrected field name
    private LocalDateTime departureTime;

    @Column(name = "airport") // Added airport field
    private String airport;

    @Column(name = "available_seats") // Corrected field name
    private Integer availableSeats;

    // Hibernate REQUIRES a no-argument constructor
    public Flight() {}

    public Flight(Integer id, String destination, LocalDateTime departureTime, String airport, Integer availableSeats) {
        this.id = id;
        this.destination = destination;
        this.departureTime = departureTime;
        this.airport = airport;
        this.availableSeats = availableSeats;
    }

    // Standard Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public String getAirport() { return airport; }
    public void setAirport(String airport) { this.airport = airport; }
    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }

    @Override
    public String toString() {
        return "Flight{" + "id=" + id + ", destination='" + destination + '\'' + ", departureTime='" + departureTime + '\'' +
                ", airport='" + airport + '\'' + ", availableSeats=" + availableSeats + '}';
    }
}
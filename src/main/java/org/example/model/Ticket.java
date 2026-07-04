package org.example.model;

public class Ticket {
    private Long id;
    private Long flightId;
    private Long customerId;
    private int numberOfSeats;

    public Ticket() {}

    public Ticket(Long id, Long flightId, Long customerId, int numberOfSeats) {
        this.id = id;
        this.flightId = flightId;
        this.customerId = customerId;
        this.numberOfSeats = numberOfSeats;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public int getNumberOfSeats() { return numberOfSeats; }
    public void setNumberOfSeats(int numberOfSeats) { this.numberOfSeats = numberOfSeats; }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", flightId=" + flightId +
                ", customerId=" + customerId +
                ", numberOfSeats=" + numberOfSeats +
                '}';
    }
}

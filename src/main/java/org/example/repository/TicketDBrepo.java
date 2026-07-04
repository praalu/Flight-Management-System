package org.example.repository;

import org.example.model.Ticket;
import org.example.utils.DBUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketDBrepo implements TicketRepo {

    // Passing the class explicitly for accurate log origin tracking
    private static final Logger logger = LogManager.getLogger(TicketDBrepo.class);
    private final Connection connection;

    public TicketDBrepo() {
        logger.info("Initializing TicketDBrepo");
        this.connection = DBUtils.getConnection();
    }

    @Override
    public Optional<Ticket> findOne(Long id) {
        logger.traceEntry("Searching ticket with id: {}", id);
        String sql = "SELECT * FROM tickets WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Optional<Ticket> result = Optional.of(mapResultToTicket(rs));
                return logger.traceExit(result);
            }
        } catch (SQLException e) {
            logger.error("Error finding ticket with id: {}", id, e);
        }
        return logger.traceExit(Optional.empty());
    }

    @Override
    public List<Ticket> findAll() {
        logger.traceEntry("Retrieving all tickets");
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(mapResultToTicket(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all tickets", e);
        }
        return logger.traceExit(tickets);
    }

    @Override
    public void save(Ticket entity) {
        logger.traceEntry("Saving ticket: {}", entity);
        String sql = "INSERT INTO tickets(flight_id, customer_id, number_of_seats) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, entity.getFlightId());
            stmt.setLong(2, entity.getCustomerId());
            stmt.setInt(3, entity.getNumberOfSeats());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error saving ticket: {}", entity, e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Ticket entity) {
        logger.traceEntry("Updating ticket: {}", entity);
        String sql = "UPDATE tickets SET flight_id=?, customer_id=?, number_of_seats=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, entity.getFlightId());
            stmt.setLong(2, entity.getCustomerId());
            stmt.setInt(3, entity.getNumberOfSeats());
            stmt.setLong(4, entity.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating ticket: {}", entity, e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting ticket with id: {}", id);
        String sql = "DELETE FROM tickets WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting ticket with id: {}", id, e);
        }
        logger.traceExit();
    }

    @Override
    public List<Ticket> findByFlightId(Long flightId) {
        logger.traceEntry("Searching tickets by flight id: {}", flightId);
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE flight_id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, flightId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(mapResultToTicket(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding tickets by flight id: {}", flightId, e);
        }
        return logger.traceExit(tickets);
    }

    private Ticket mapResultToTicket(ResultSet rs) throws SQLException {
        // Kept clean of logs so we don't spam the console during list retrievals
        Long id = rs.getLong("id");
        Long flightId = rs.getLong("flight_id");
        Long customerId = rs.getLong("customer_id");
        int numberSeats = rs.getInt("number_of_seats");
        return new Ticket(id, flightId, customerId, numberSeats);
    }
}
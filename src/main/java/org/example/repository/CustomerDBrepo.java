package org.example.repository;

import org.example.model.Customer;
import org.example.utils.DBUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDBrepo implements CustomerRepo {

    // Passing the class explicitly so logs clearly identify where they are coming from
    private static final Logger logger = LogManager.getLogger(CustomerDBrepo.class);
    private final Connection connection;

    public CustomerDBrepo() {
        logger.info("Initializing CustomerDBrepo");
        this.connection = DBUtils.getConnection();
    }

    @Override
    public Optional<Customer> findOne(Long id) {
        logger.traceEntry("Searching customer with id: {}", id);
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Optional<Customer> result = Optional.of(mapResultToCustomer(rs));
                return logger.traceExit(result); // Automatically logs the returned object
            }
        } catch (SQLException e) {
            // Passing 'e' ensures the full stack trace is logged properly
            logger.error("Error finding customer with id: {}", id, e);
        }
        return logger.traceExit(Optional.empty());
    }

    @Override
    public List<Customer> findAll() {
        logger.traceEntry("Retrieving all customers");
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customers.add(mapResultToCustomer(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all customers", e);
        }
        return logger.traceExit(customers);
    }

    @Override
    public void save(Customer entity) {
        logger.traceEntry("Saving customer: {}", entity);
        String sql = "INSERT INTO customers(name, address) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, entity.getName());
            stmt.setString(2, entity.getAddress());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error saving customer: {}", entity, e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Customer entity) {
        logger.traceEntry("Updating customer: {}", entity);
        String sql = "UPDATE customers SET name=?, address=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, entity.getName());
            stmt.setString(2, entity.getAddress());
            stmt.setLong(3, entity.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating customer: {}", entity, e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting customer with id: {}", id);
        String sql = "DELETE FROM customers WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting customer with id: {}", id, e);
        }
        logger.traceExit();
    }

    private Customer mapResultToCustomer(ResultSet rs) throws SQLException {
        // Kept as a clean helper method without logging, to avoid log spam during findAll()
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String address = rs.getString("address");
        return new Customer(id, name, address);
    }
}
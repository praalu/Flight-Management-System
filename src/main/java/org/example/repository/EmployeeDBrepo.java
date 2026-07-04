package org.example.repository;

import org.example.model.Employee;
import org.example.utils.DBUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeDBrepo implements EmployeeRepo {

    // Passing the class explicitly for accurate log origin tracking
    private static final Logger logger = LogManager.getLogger(EmployeeDBrepo.class);
    private final Connection connection;

    public EmployeeDBrepo() {
        logger.info("Initializing EmployeeDBrepo");
        this.connection = DBUtils.getConnection();
    }

    @Override
    public Optional<Employee> findByUsernameAndPassword(String username, String password) {
        // SECURITY: We intentionally do NOT log the password variable here.
        logger.traceEntry("Authenticating employee with username: {}", username);
        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM employees WHERE username=? AND password=?")) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Optional<Employee> result = Optional.of(mapResultToEmployee(rs));
                return logger.traceExit(result);
            }
        } catch (SQLException e) {
            logger.error("Database error while authenticating username: {}", username, e);
        }
        return logger.traceExit(Optional.empty());
    }

    @Override
    public Optional<Employee> findOne(Long id) {
        logger.traceEntry("Searching employee with id: {}", id);
        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM employees WHERE id=?")) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Optional<Employee> result = Optional.of(mapResultToEmployee(rs));
                return logger.traceExit(result);
            }
        } catch (SQLException e) {
            logger.error("Error finding employee with id: {}", id, e);
        }
        return logger.traceExit(Optional.empty());
    }

    @Override
    public List<Employee> findAll() {
        logger.traceEntry("Retrieving all employees");
        List<Employee> employees = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM employees")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                employees.add(mapResultToEmployee(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all employees", e);
        }
        return logger.traceExit(employees);
    }

    @Override
    public void save(Employee entity) {
        // Log just the username to avoid dumping the whole entity if the toString() includes the password
        logger.traceEntry("Saving new employee with username: {}", entity.getUsername());
        String sql = "INSERT INTO employees(username, password) VALUES(?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, entity.getUsername());
            stmt.setString(2, entity.getPassword());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error saving employee with username: {}", entity.getUsername(), e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Employee entity) {
        logger.traceEntry("Updating employee with id: {} and username: {}", entity.getId(), entity.getUsername());
        String sql = "UPDATE employees SET username=?, password=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, entity.getUsername());
            stmt.setString(2, entity.getPassword());
            stmt.setLong(3, entity.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating employee with id: {}", entity.getId(), e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Long id) {
        logger.traceEntry("Deleting employee with id: {}", id);
        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM employees WHERE id=?")) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting employee with id: {}", id, e);
        }
        logger.traceExit();
    }

    private Employee mapResultToEmployee(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        return new Employee(id, username, password);
    }
}
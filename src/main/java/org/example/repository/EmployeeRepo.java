package org.example.repository;

import org.example.model.Employee;

import java.util.Optional;

public interface EmployeeRepo extends IRepository<Long, Employee> {
    Optional<Employee> findByUsernameAndPassword(String username, String password);
}

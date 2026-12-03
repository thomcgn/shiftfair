package de.shiftfair.employee;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Collection<Employee> getAllEmployees() {
        return Collections.unmodifiableCollection(employeeRepository.findAll());
    }

    public Employee getEmployeeById(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));
    }

    public Optional<Employee> deactivateEmployee(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee id cannot be null.");
        }
        return employeeRepository.deactivateEmployee(id);
    }

    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        if (employeeRepository.findById(employee.getId()).isPresent()) {
            throw new IllegalArgumentException("Employee with id " + employee.getId() + " already exists.");
        }
        employeeRepository.save(employee);
    }

    public Employee updateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        return employeeRepository.update(employee)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found with id: " + employee.getId()));
    }
}

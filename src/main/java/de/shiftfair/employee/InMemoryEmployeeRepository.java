package de.shiftfair.employee;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryEmployeeRepository implements EmployeeRepository {

    private final Map<UUID, Employee> employees = new HashMap<>();

    @Override
    public Collection<Employee> findAll() {
        return employees.values().stream()
                .sorted(Comparator.comparing(Employee::getId))
                .map(Employee::new)
                .toList();
    }

    @Override
    public Optional<Employee> findById(UUID id) {
        return Optional.ofNullable(employees.get(id))
                .map(Employee::new);
    }

    @Override
    public Optional<Employee> deactivateEmployee(UUID id) {
        Employee employee = employees.get(id);
        if (employee != null) {
            employee.deactivate();
            return Optional.of(employee).map(Employee::new);
        }
        return Optional.empty();
    }

    @Override
    public Employee save(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("employee darf nicht null sein");
        }

        Employee copy = new Employee(employee);
        employees.put(copy.getId(), copy);
        return new Employee(copy);
    }

    @Override
    public Optional<Employee> update(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("employee darf nicht null sein");
        }
        if (!employees.containsKey(employee.getId())) {
            return Optional.empty();
        }
        employees.put(employee.getId(), new Employee(employee));
        return Optional.of(new Employee(employees.get(employee.getId())));
    }
}
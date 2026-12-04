package de.shiftfair.planning;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.EmployeeRepository;

/** In-memory Bestand manueller Schichtzuordnungen. */
public class AssignmentRegistry {

    private final EmployeeRepository employees;
    private final AvailabilityRegistry availability;
    private final AssignmentValidator validator;
    private final List<ShiftAssignment> assignments = new ArrayList<>();

    public AssignmentRegistry(EmployeeRepository employees, AvailabilityRegistry availability) {
        if (employees == null || availability == null) {
            throw new IllegalArgumentException("employees and availability must not be null");
        }
        this.employees = employees;
        this.availability = availability;
        this.validator = new AssignmentValidator();
    }

    public void add(ShiftAssignment assignment) {
        validator.validate(assignment, employees, availability, List.copyOf(assignments));
        assignments.add(assignment);
    }

    public List<ShiftAssignment> findByEmployee(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("employeeId must not be null");
        }
        return assignments.stream()
                .filter(a -> a.employeeId().equals(employeeId))
                .sorted(Comparator.comparing((ShiftAssignment a) -> a.interval().start()))
                .toList();
    }

    public List<ShiftAssignment> findAll() {
        return assignments.stream()
                .sorted(Comparator.comparing((ShiftAssignment a) -> a.employeeId())
                        .thenComparing(a -> a.interval().start()))
                .toList();
    }
}

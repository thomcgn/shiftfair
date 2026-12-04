package de.shiftfair.planning;

import java.util.List;

import de.shiftfair.employee.Employee;
import de.shiftfair.employee.EmployeeRepository;
import de.shiftfair.employee.EmploymentStatus;

/** Prüft die harten Regeln einer manuellen Zuordnung. */
public class AssignmentValidator {

    public void validate(ShiftAssignment assignment,
                         EmployeeRepository employees,
                         AvailabilityRegistry availability,
                         List<ShiftAssignment> existing) {
        if (assignment == null || employees == null || availability == null || existing == null) {
            throw new IllegalArgumentException("all inputs must not be null");
        }

        Employee employee = employees.findById(assignment.employeeId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown employee: " + assignment.employeeId()));

        if (employee.getStatus() != EmploymentStatus.ACTIVE) {
            throw new IllegalArgumentException("employee is inactive: " + assignment.employeeId());
        }
        if (!employee.getQualifications().contains(assignment.role())) {
            throw new IllegalArgumentException(
                    "employee not qualified for " + assignment.role());
        }
        if (availability.findByEmployee(assignment.employeeId()).stream()
                .noneMatch(a -> a.interval().contains(assignment.interval()))) {
            throw new IllegalArgumentException("assignment outside availability");
        }
        for (ShiftAssignment current : existing) {
            if (current.status() == AssignmentStatus.PLANNED
                    && current.employeeId().equals(assignment.employeeId())
                    && current.interval().overlaps(assignment.interval())) {
                throw new IllegalArgumentException(
                        "overlapping assignment for employee " + assignment.employeeId());
            }
        }
    }
}

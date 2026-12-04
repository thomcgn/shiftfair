package de.shiftfair.planning;

import java.util.UUID;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/** Geplante Zuordnung: eine Person, eine Rolle, ein Intervall, ein Zustand. */
public record ShiftAssignment(UUID employeeId,
                              Qualification role,
                              TimeInterval interval,
                              AssignmentStatus status) {

    public ShiftAssignment {
        if (employeeId == null || role == null || interval == null || status == null) {
            throw new IllegalArgumentException("all components must not be null");
        }
    }
}

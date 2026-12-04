package de.shiftfair.planning;

import java.util.UUID;

import de.shiftfair.time.TimeInterval;

/** Zeitfenster, in dem eine bestimmte Person eingeplant werden kann. */
public record Availability(UUID employeeId, TimeInterval interval) {

    public Availability {
        if (employeeId == null || interval == null) {
            throw new IllegalArgumentException("employeeId and interval must not be null");
        }
    }
}

package de.shiftfair.planning;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/** Bedarf: für eine Rolle werden im Zeitintervall n Personen benötigt. */
public record ShiftDemand(TimeInterval interval, Qualification role, int requiredCount) {

    public ShiftDemand {
        if (interval == null || role == null) {
            throw new IllegalArgumentException("interval and role must not be null");
        }
        if (requiredCount <= 0) {
            throw new IllegalArgumentException("requiredCount must be positive");
        }
    }
}

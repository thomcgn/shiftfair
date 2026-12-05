package de.shiftfair.tracking;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/**
* Tatsächlich geleistete Schicht mit Pausen und eigenen Korrekturen.
* Die Nettozeit wird nie stillschweigend nach unten korrigiert.
*/
public record ActualShift(UUID employeeId,
                          Qualification role,
                          TimeInterval interval,
                          List<Break> breaks,
                          List<ShiftCorrection> corrections) {

    public ActualShift {
        if (employeeId == null || role == null || interval == null
                || breaks == null || corrections == null) {
            throw new IllegalArgumentException("all components must not be null");
        }
        for (Break pause : breaks) {
            if (pause == null) {
                throw new IllegalArgumentException("breaks must not contain null");
            }
        }
        for (ShiftCorrection correction : corrections) {
            if (correction == null) {
                throw new IllegalArgumentException("corrections must not contain null");
            }
        }

        List<Break> breakCopy = List.copyOf(breaks);
        for (Break pause : breakCopy) {
            if (!interval.contains(pause.interval())) {
                throw new IllegalArgumentException("break must be fully inside the shift");
            }
        }
        for (int i = 0; i < breakCopy.size(); i++) {
            for (int j = i + 1; j < breakCopy.size(); j++) {
                if (breakCopy.get(i).interval().overlaps(breakCopy.get(j).interval())) {
                    throw new IllegalArgumentException("breaks must not overlap");
                }
            }
        }

        Duration net = interval.getDuration();
        for (Break pause : breakCopy) {
            net = net.minus(pause.interval().getDuration());
        }
        List<ShiftCorrection> correctionCopy = List.copyOf(corrections);
        for (ShiftCorrection correction : correctionCopy) {
            net = net.plus(correction.delta());
        }
        if (net.isNegative()) {
            throw new IllegalArgumentException("net duration must not be negative");
        }

        breaks = breakCopy;
        corrections = correctionCopy;
    }

    public Duration grossDuration() {
        return interval.getDuration();
    }

    public Duration breakDuration() {
        Duration total = Duration.ZERO;
        for (Break pause : breaks) {
            total = total.plus(pause.interval().getDuration());
        }
        return total;
    }

    public Duration correctionDuration() {
        Duration total = Duration.ZERO;
        for (ShiftCorrection correction : corrections) {
            total = total.plus(correction.delta());
        }
        return total;
    }

    public Duration netDuration() {
        return grossDuration().minus(breakDuration()).plus(correctionDuration());
    }

    public long netMinutes() {
        return netDuration().toMinutes();
    }
}

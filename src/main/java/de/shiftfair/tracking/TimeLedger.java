package de.shiftfair.tracking;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Aggregiert Ist-Schichten pro Person — die Basis für die spätere Abrechnung. */
public class TimeLedger {

    private final List<ActualShift> shifts = new ArrayList<>();

    public void add(ActualShift shift) {
        if (shift == null) {
            throw new IllegalArgumentException("shift must not be null");
        }
        for (ActualShift existing : shifts) {
            if (existing.employeeId().equals(shift.employeeId())
                    && existing.interval().overlaps(shift.interval())) {
                throw new IllegalArgumentException(
                        "overlapping actual shift for " + shift.employeeId());
            }
        }
        shifts.add(shift);
    }

    public List<ActualShift> findByEmployee(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("employeeId must not be null");
        }
        return shifts.stream()
                .filter(s -> s.employeeId().equals(employeeId))
                .sorted(Comparator.comparing(s -> s.interval().start()))
                .toList();
    }

    public List<ActualShift> findAll() {
        return shifts.stream()
                .sorted(Comparator.comparing((ActualShift s) -> s.employeeId())
                        .thenComparing(s -> s.interval().start()))
                .toList();
    }

    public Duration netDurationFor(UUID employeeId) {
        Duration total = Duration.ZERO;
        for (ActualShift shift : findByEmployee(employeeId)) {
            total = total.plus(shift.netDuration());
        }
        return total;
    }

    public long netMinutesFor(UUID employeeId) {
        return netDurationFor(employeeId).toMinutes();
    }
}

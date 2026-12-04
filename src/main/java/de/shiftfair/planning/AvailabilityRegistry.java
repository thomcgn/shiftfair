package de.shiftfair.planning;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** In-memory Bestand von Verfügbarkeiten, gruppiert nach Mitarbeiter. */
public class AvailabilityRegistry {

    private final Map<UUID, List<Availability>> byEmployee = new HashMap<>();

    public void add(Availability availability) {
        if (availability == null) {
            throw new IllegalArgumentException("availability must not be null");
        }
        List<Availability> existing = byEmployee.computeIfAbsent(
                availability.employeeId(), id -> new ArrayList<>());
        for (Availability candidate : existing) {
            if (candidate.interval().overlaps(availability.interval())) {
                throw new IllegalArgumentException(
                        "overlapping availability for employee " + availability.employeeId());
            }
        }
        existing.add(availability);
    }

    /** Unbekannte Mitarbeiter liefern eine leere, unveränderliche Liste. */
    public List<Availability> findByEmployee(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("employeeId must not be null");
        }
        return byEmployee.getOrDefault(employeeId, List.of()).stream()
                .sorted(Comparator.comparing(a -> a.interval().start()))
                .toList();
    }

    public List<Availability> findAll() {
        return byEmployee.values().stream()
                .flatMap(List::stream)
                .sorted(Comparator.comparing(Availability::employeeId)
                        .thenComparing(a -> a.interval().start()))
                .toList();
    }
}

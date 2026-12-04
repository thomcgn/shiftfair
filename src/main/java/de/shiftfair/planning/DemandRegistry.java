package de.shiftfair.planning;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/** In-memory Bestand von Schichtbedarf, abfragbar pro Zeitpunkt und Rolle. */
public class DemandRegistry {

    private final List<ShiftDemand> demands = new ArrayList<>();

    public void add(ShiftDemand demand) {
        if (demand == null) {
            throw new IllegalArgumentException("demand must not be null");
        }
        demands.add(demand);
    }

    /** Anzahl pro Rolle zu einem Zeitpunkt — Rolle ist der Schlüssel, kein Listenindex. */
    public Map<Qualification, Integer> countsAt(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("instant must not be null");
        }
        EnumMap<Qualification, Integer> counts = new EnumMap<>(Qualification.class);
        for (ShiftDemand demand : demands) {
            if (demand.interval().contains(instant)) {
                counts.merge(demand.role(), demand.requiredCount(), Integer::sum);
            }
        }
        return Collections.unmodifiableMap(counts);
    }

    public int requiredCount(Qualification role, Instant instant) {
        if (role == null) {
            throw new IllegalArgumentException("role must not be null");
        }
        return countsAt(instant).getOrDefault(role, 0);
    }

    public List<ShiftDemand> findAll() {
        return demands.stream()
                .sorted(Comparator.comparing((ShiftDemand d) -> d.interval().start())
                        .thenComparing(ShiftDemand::role))
                .toList();
    }
}

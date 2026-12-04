package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T11;
import static de.shiftfair.planning.PlanningTestData.T12;
import static de.shiftfair.planning.PlanningTestData.T13;
import static de.shiftfair.planning.PlanningTestData.T14;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

@DisplayName("Schichtbedarf – Bestand")
class DemandRegistryTest {

    @Test
    @DisplayName("Anzahl pro Rolle wird zum Zeitpunkt aus dem Bedarf summiert")
    void countsPerRoleAreSummed() {
        DemandRegistry registry = new DemandRegistry();
        registry.add(new ShiftDemand(new TimeInterval(T10, T12), Qualification.SERVICE, 3));
        registry.add(new ShiftDemand(new TimeInterval(T11, T13), Qualification.SERVICE, 1));
        registry.add(new ShiftDemand(new TimeInterval(T10, T12), Qualification.BAR, 2));
        registry.add(new ShiftDemand(new TimeInterval(T13, T14), Qualification.KITCHEN, 1));

        Map<Qualification, Integer> counts = registry.countsAt(T11);
        assertAll(
                () -> assertEquals(4, counts.get(Qualification.SERVICE)),
                () -> assertEquals(2, counts.get(Qualification.BAR)),
                () -> assertFalse(counts.containsKey(Qualification.KITCHEN)),
                () -> assertEquals(4, registry.requiredCount(Qualification.SERVICE, T11)),
                () -> assertEquals(0, registry.requiredCount(Qualification.SERVICE, T14))
        );
    }

    @Test
    @DisplayName("zurückgegebene Mengen sind unveränderlich")
    void returnedViewsAreUnmodifiable() {
        DemandRegistry registry = new DemandRegistry();
        registry.add(new ShiftDemand(new TimeInterval(T10, T12), Qualification.SERVICE, 3));
        Map<Qualification, Integer> counts = registry.countsAt(T11);

        assertAll(
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> counts.put(Qualification.BAR, 9)),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> registry.findAll().clear())
        );
    }

    @Test
    @DisplayName("null wird abgelehnt")
    void nullIsRejected() {
        DemandRegistry registry = new DemandRegistry();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> registry.add(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> registry.countsAt(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> registry.requiredCount(null, T11))
        );
    }
}

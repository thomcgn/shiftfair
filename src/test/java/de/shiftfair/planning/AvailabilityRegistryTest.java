package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.ANNA;
import static de.shiftfair.planning.PlanningTestData.BERTI;
import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T11;
import static de.shiftfair.planning.PlanningTestData.T12;
import static de.shiftfair.planning.PlanningTestData.T13;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.time.TimeInterval;

@DisplayName("Verfügbarkeit – Bestand")
class AvailabilityRegistryTest {

    @Test
    @DisplayName("unbekannter Mitarbeiter liefert eine leere unveränderliche Liste")
    void unknownEmployeeReturnsEmptyList() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        List<Availability> result = registry.findByEmployee(ANNA);
        assertAll(
                () -> assertTrue(result.isEmpty()),
                () -> assertThrows(UnsupportedOperationException.class, () -> result.add(null))
        );
    }

    @Test
    @DisplayName("mehrere Fenster werden nach Beginn sortiert ausgegeben")
    void multipleWindowsAreSorted() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        Availability later = new Availability(ANNA, new TimeInterval(T12, T13));
        Availability earlier = new Availability(ANNA, new TimeInterval(T10, T12));
        registry.add(later);
        registry.add(earlier);

        assertEquals(List.of(earlier, later), registry.findByEmployee(ANNA));
    }

    @Test
    @DisplayName("überlappende Fenster derselben Person werden abgelehnt")
    void overlappingWindowsAreRejected() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        registry.add(new Availability(ANNA, new TimeInterval(T10, T12)));
        Availability overlapping = new Availability(ANNA, new TimeInterval(T11, T13));
        assertThrows(IllegalArgumentException.class, () -> registry.add(overlapping));
    }

    @Test
    @DisplayName("gleiche Zeit bei anderer Person ist erlaubt")
    void sameTimeForDifferentEmployeeIsAllowed() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        registry.add(new Availability(ANNA, new TimeInterval(T10, T12)));
        registry.add(new Availability(BERTI, new TimeInterval(T10, T12)));

        assertEquals(2, registry.findAll().size());
    }

    @Test
    @DisplayName("findAll ist nach Mitarbeiter und Beginn sortiert")
    void findAllHasDeterministicOrder() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        Availability annaLate = new Availability(ANNA, new TimeInterval(T12, T13));
        Availability annaEarly = new Availability(ANNA, new TimeInterval(T10, T12));
        Availability berti = new Availability(BERTI, new TimeInterval(T10, T12));
        registry.add(annaLate);
        registry.add(berti);
        registry.add(annaEarly);

        assertEquals(List.of(annaEarly, annaLate, berti), registry.findAll());
    }

    @Test
    @DisplayName("null wird abgelehnt")
    void nullIsRejected() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.add(null));
        assertThrows(IllegalArgumentException.class, () -> registry.findByEmployee(null));
    }
}

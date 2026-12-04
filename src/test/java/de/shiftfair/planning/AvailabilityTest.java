package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.ANNA;
import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T12;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.time.TimeInterval;

@DisplayName("Verfügbarkeit – Werte")
class AvailabilityTest {

    @Test
    @DisplayName("null-Werte werden abgelehnt")
    void nullValuesAreRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Availability(null, interval)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Availability(ANNA, null))
        );
    }

    @Test
    @DisplayName("Gleichheit hängt an Person und Intervall")
    void equalityUsesBothComponents() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertEquals(new Availability(ANNA, interval), new Availability(ANNA, interval));
    }
}

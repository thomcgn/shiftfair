package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T12;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

@DisplayName("Schichtbedarf – Werte")
class ShiftDemandTest {

    @Test
    @DisplayName("Anzahl muss positiv sein")
    void countMustBePositive() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class,
                () -> new ShiftDemand(interval, Qualification.SERVICE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ShiftDemand(interval, Qualification.SERVICE, -1));
    }

    @Test
    @DisplayName("null-Werte werden abgelehnt")
    void nullValuesAreRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> new ShiftDemand(null, Qualification.SERVICE, 1));
        assertThrows(IllegalArgumentException.class, () -> new ShiftDemand(interval, null, 1));
    }

    @Test
    @DisplayName("gültiger Bedarf wird als Wert angenommen")
    void validDemandIsAccepted() {
        TimeInterval interval = new TimeInterval(T10, T12);
        ShiftDemand demand = new ShiftDemand(interval, Qualification.SERVICE, 3);
        assertAll(
                () -> assertEquals(new ShiftDemand(interval, Qualification.SERVICE, 3), demand),
                () -> assertEquals(3, demand.requiredCount())
        );
    }
}

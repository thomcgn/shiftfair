package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.CONCERT;
import static de.shiftfair.operation.OperationTestData.MONDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("No-Show-Prognose")
class NoShowForecastTest {

    @Test
    @DisplayName("verkaufte Tickets werden um die No-Show-Rate reduziert")
    void ticketsAreReducedByNoShowRate() {
        Event event = new Event(MONDAY, CONCERT, true, false, 120);
        assertAll(
                () -> assertEquals(108, new NoShowForecast(10).expectedGuests(event, 120)),
                () -> assertEquals(120, new NoShowForecast(0).expectedGuests(event, 120)),
                () -> assertEquals(0, new NoShowForecast(100).expectedGuests(event, 120))
        );
    }

    @Test
    @DisplayName("Prognose wird auf die Kapazität begrenzt")
    void forecastIsCappedByCapacity() {
        Event event = new Event(MONDAY, CONCERT, true, false, 120);
        assertEquals(80, new NoShowForecast(0).expectedGuests(event, 80));
    }

    @Test
    @DisplayName("freier Eintritt und null liefern keine Prognose")
    void freeEntryAndNullYieldNoForecast() {
        Event free = new Event(MONDAY, CONCERT, true, true, 0);
        assertAll(
                () -> assertEquals(0, new NoShowForecast(10).expectedGuests(free, 120)),
                () -> assertEquals(0, new NoShowForecast(10).expectedGuests(null, 120))
        );
    }

    @Test
    @DisplayName("No-Show-Rate muss zwischen 0 und 100 liegen")
    void rateMustBeInRange() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new NoShowForecast(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new NoShowForecast(101))
        );
    }
}

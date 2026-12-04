package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.CONCERT;
import static de.shiftfair.operation.OperationTestData.MONDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Event – Validierung")
class EventTest {

    @Test
    @DisplayName("Ticketzahlen dürfen nicht negativ sein")
    void ticketsMustNotBeNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(MONDAY, CONCERT, true, false, -1));
    }

    @Test
    @DisplayName("freier Eintritt darf keine verkauften Tickets haben")
    void freeEntryMustNotHaveTickets() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(MONDAY, CONCERT, true, true, 5));
    }

    @Test
    @DisplayName("Datum und Intervall dürfen nicht null sein")
    void dateAndIntervalMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Event(null, CONCERT, true, false, 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Event(MONDAY, null, true, false, 0))
        );
    }
}

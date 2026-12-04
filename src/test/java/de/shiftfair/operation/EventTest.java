package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.MONDAY;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Event – Validierung")
class EventTest {

    @Test
    @DisplayName("Ticketzahlen dürfen nicht negativ sein")
    void ticketsMustNotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> new Event(MONDAY, true, false, -1));
    }

    @Test
    @DisplayName("freier Eintritt darf keine verkauften Tickets haben")
    void freeEntryMustNotHaveTickets() {
        assertThrows(IllegalArgumentException.class, () -> new Event(MONDAY, true, true, 5));
    }

    @Test
    @DisplayName("null als Datum wird abgelehnt")
    void nullDateIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Event(null, true, false, 0));
    }
}

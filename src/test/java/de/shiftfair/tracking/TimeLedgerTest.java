package de.shiftfair.tracking;

import static de.shiftfair.tracking.TrackingTestData.ANNA;
import static de.shiftfair.tracking.TrackingTestData.BERTI;
import static de.shiftfair.tracking.TrackingTestData.BREAK;
import static de.shiftfair.tracking.TrackingTestData.OVERLAPPING_SHIFT;
import static de.shiftfair.tracking.TrackingTestData.SECOND_SHIFT;
import static de.shiftfair.tracking.TrackingTestData.SHIFT;
import static de.shiftfair.tracking.TrackingTestData.shift;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ist-Zeiten – Aggregation")
class TimeLedgerTest {

    @Test
    @DisplayName("mehrere Ist-Schichten derselben Person aggregieren korrekt")
    void multipleShiftsAreAggregated() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(new Break(BREAK)), List.of()));
        ledger.add(shift(ANNA, SECOND_SHIFT, List.of(), List.of()));

        assertAll(
                () -> assertEquals(Duration.ofMinutes(150), ledger.netDurationFor(ANNA)),
                () -> assertEquals(150, ledger.netMinutesFor(ANNA)),
                () -> assertEquals(2, ledger.findByEmployee(ANNA).size())
        );
    }

    @Test
    @DisplayName("andere Personen werden getrennt aggregiert")
    void differentEmployeesAreSeparate() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(new Break(BREAK)), List.of()));
        ledger.add(shift(BERTI, SHIFT, List.of(), List.of()));

        assertAll(
                () -> assertEquals(90, ledger.netMinutesFor(ANNA)),
                () -> assertEquals(120, ledger.netMinutesFor(BERTI))
        );
    }

    @Test
    @DisplayName("überlappende Ist-Schichten derselben Person werden abgelehnt")
    void overlappingActualShiftsAreRejected() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> ledger.add(shift(ANNA, OVERLAPPING_SHIFT, List.of(), List.of())));
    }

    @Test
    @DisplayName("unbekannte Person liefert null, Ausgaben sind unveränderlich")
    void unknownEmployeeAndUnmodifiableOutputs() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(), List.of()));
        assertAll(
                () -> assertTrue(ledger.findByEmployee(BERTI).isEmpty()),
                () -> assertEquals(Duration.ZERO, ledger.netDurationFor(BERTI)),
                () -> assertThrows(UnsupportedOperationException.class, () -> ledger.findAll().clear())
        );
    }

    @Test
    @DisplayName("null wird abgelehnt")
    void nullIsRejected() {
        TimeLedger ledger = new TimeLedger();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.add(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.findByEmployee(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.netDurationFor(null))
        );
    }
}

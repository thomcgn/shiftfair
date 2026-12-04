package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.BERLIN;
import static de.shiftfair.operation.OperationTestData.GAP_SUNDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Öffnungszeiten – Validierung")
class OpeningHoursTest {

    @Test
    @DisplayName("Ende muss nach Beginn liegen")
    void endMustBeAfterStart() {
        LocalTime ten = LocalTime.of(10, 0);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, ten, ten)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, ten, LocalTime.of(9, 0)))
        );
    }

    @Test
    @DisplayName("Wochentag und Zeiten dürfen nicht null sein")
    void componentsMustBePresent() {
        LocalTime ten = LocalTime.of(10, 0);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(null, ten, ten.plusHours(1))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, null, ten)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, ten, null))
        );
    }

    @Test
    @DisplayName("Öffnungszeit in der Sommerzeitlücke wird abgelehnt")
    void dstGapIsRejected() {
        OpeningHours hours = new OpeningHours(DayOfWeek.SUNDAY,
                LocalTime.of(2, 30), LocalTime.of(3, 30));
        assertThrows(IllegalArgumentException.class, () -> hours.intervalFor(GAP_SUNDAY, BERLIN));
    }
}

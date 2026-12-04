package de.shiftfair.time;

import static de.shiftfair.time.TimeInterval.AmbiguousResolution.REJECT;
import static de.shiftfair.time.TimeIntervalTestData.T10;
import static de.shiftfair.time.TimeIntervalTestData.T12;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Erzeugung und Grenzwerte des halboffenen Intervalls. */
@DisplayName("Zeitintervall – Erzeugung")
class TimeIntervalCreationTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    @Test
    @DisplayName("null-Parameter der Ortszeit-Erzeugung werden abgelehnt")
    void nullParametersOfFactoryAreRejected() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 7, 10, 0);
        LocalDateTime end = start.plusHours(2);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(null, end, BERLIN, REJECT)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(start, null, BERLIN, REJECT)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(start, end, null, REJECT)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(start, end, BERLIN, null))
        );
    }

    @Test
    @DisplayName("null-Grenzen werden abgelehnt")
    void nullBoundariesAreRejected() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TimeInterval(null, T12)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TimeInterval(T10, null))
        );
    }

    @Test
    @DisplayName("gleiche Grenzen werden abgelehnt")
    void equalBoundariesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TimeInterval(T10, T10));
    }

    @Test
    @DisplayName("Ende vor Beginn wird abgelehnt")
    void reversedBoundariesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TimeInterval(T12, T10));
    }

    @Test
    @DisplayName("gültiges Intervall liefert die echte Dauer")
    void validIntervalHasDuration() {
        assertEquals(Duration.ofHours(2), new TimeInterval(T10, T12).getDuration());
    }
}

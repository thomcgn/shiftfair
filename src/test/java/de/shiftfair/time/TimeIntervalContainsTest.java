package de.shiftfair.time;

import static de.shiftfair.time.TimeIntervalTestData.T10;
import static de.shiftfair.time.TimeIntervalTestData.T11;
import static de.shiftfair.time.TimeIntervalTestData.T12;
import static de.shiftfair.time.TimeIntervalTestData.T13;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Halboffene Membership: unten inklusiv, oben exklusiv. */
@DisplayName("Zeitintervall – Contains")
class TimeIntervalContainsTest {

    @Test
    @DisplayName("Beginn ist enthalten")
    void startIsIncluded() {
        assertTrue(new TimeInterval(T10, T12).contains(T10));
    }

    @Test
    @DisplayName("Ende ist nicht enthalten")
    void endIsExcluded() {
        assertFalse(new TimeInterval(T10, T12).contains(T12));
    }

    @Test
    @DisplayName("ein Zeitpunkt dazwischen ist enthalten")
    void middleIsIncluded() {
        assertTrue(new TimeInterval(T10, T12).contains(T11));
    }

    @Test
    @DisplayName("null als Zeitpunkt wird abgelehnt")
    void nullInstantIsRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> interval.contains((Instant) null));
    }

    @Test
    @DisplayName("ein Intervall liegt vollständig im anderen")
    void containedIntervalIsDetected() {
        TimeInterval outer = new TimeInterval(T10, T12);
        assertAll(
                () -> assertTrue(outer.contains(new TimeInterval(T10, T12))),
                () -> assertTrue(outer.contains(new TimeInterval(T10, T11))),
                () -> assertFalse(outer.contains(new TimeInterval(T11, T13)))
        );
    }

    @Test
    @DisplayName("null als Intervall wird abgelehnt")
    void nullIntervalIsRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> interval.contains((TimeInterval) null));
    }
}

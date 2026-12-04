package de.shiftfair.time;

import static de.shiftfair.time.TimeIntervalTestData.T10;
import static de.shiftfair.time.TimeIntervalTestData.T11;
import static de.shiftfair.time.TimeIntervalTestData.T12;
import static de.shiftfair.time.TimeIntervalTestData.T13;
import static de.shiftfair.time.TimeIntervalTestData.T14;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Überlappung bei halboffenen Intervallen: Angrenzen ist kein Überlappen. */
@DisplayName("Zeitintervall – Überlappung")
class TimeIntervalOverlapTest {

    @Test
    @DisplayName("angrenzende Intervalle überlappen nicht")
    void adjacentIntervalsDoNotOverlap() {
        TimeInterval first = new TimeInterval(T10, T12);
        TimeInterval second = new TimeInterval(T12, T13);
        assertFalse(first.overlaps(second));
    }

    @Test
    @DisplayName("echte Überschneidung wird erkannt")
    void realOverlapIsDetected() {
        TimeInterval first = new TimeInterval(T10, T12);
        TimeInterval second = new TimeInterval(T11, T13);
        assertTrue(first.overlaps(second));
    }

    @Test
    @DisplayName("identische Intervalle überlappen")
    void identicalIntervalsOverlap() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertTrue(interval.overlaps(interval));
    }

    @Test
    @DisplayName("getrennte Intervalle überlappen nicht")
    void disjointIntervalsDoNotOverlap() {
        TimeInterval first = new TimeInterval(T10, T12);
        TimeInterval second = new TimeInterval(T13, T14);
        assertFalse(first.overlaps(second));
    }

    @Test
    @DisplayName("null als anderes Intervall wird abgelehnt")
    void nullOtherIsRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> interval.overlaps(null));
    }
}

package de.shiftfair.time;

import static de.shiftfair.time.TimeInterval.AmbiguousResolution.EARLIER;
import static de.shiftfair.time.TimeInterval.AmbiguousResolution.LATER;
import static de.shiftfair.time.TimeInterval.AmbiguousResolution.REJECT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Ortszeit + ZoneId → Instant, inklusive Sommerzeitlücke und doppelter Zeit. */
@DisplayName("Zeitintervall – Sommerzeit")
class TimeIntervalDstTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    @Test
    @DisplayName("Ortszeit in der Sommerzeitlücke wird abgelehnt")
    void localTimeInDstGapIsRejected() {
        LocalDateTime gap = LocalDateTime.of(2026, 3, 29, 2, 30);
        assertThrows(IllegalArgumentException.class,
                () -> TimeInterval.of(gap, gap.plusHours(1), BERLIN, REJECT));
    }

    @Test
    @DisplayName("doppelte Ortszeit wird ohne Auflösung abgelehnt")
    void ambiguousLocalTimeIsRejectedWithoutResolution() {
        LocalDateTime ambiguous = LocalDateTime.of(2026, 10, 25, 2, 30);
        assertThrows(IllegalArgumentException.class,
                () -> TimeInterval.of(ambiguous, ambiguous.plusMinutes(30), BERLIN, REJECT));
    }

    @Test
    @DisplayName("doppelte Ortszeit wird mit frühem oder spätem Offset aufgelöst")
    void ambiguousLocalTimeIsResolvedExplicitly() {
        LocalDateTime ambiguous = LocalDateTime.of(2026, 10, 25, 2, 30);
        LocalDateTime end = ambiguous.plusMinutes(30);

        TimeInterval earlier = TimeInterval.of(ambiguous, end, BERLIN, EARLIER);
        TimeInterval later = TimeInterval.of(ambiguous, end, BERLIN, LATER);

        assertNotEquals(earlier.start(), later.start());
        assertEquals(Instant.parse("2026-10-25T00:30:00Z"), earlier.start());
        assertEquals(Instant.parse("2026-10-25T01:30:00Z"), later.start());
    }

    @Test
    @DisplayName("normale Winterzeit wird korrekt nach UTC umgerechnet")
    void normalWinterTimeIsConverted() {
        TimeInterval interval = TimeInterval.of(
                LocalDateTime.of(2026, 12, 7, 10, 0),
                LocalDateTime.of(2026, 12, 7, 12, 0),
                BERLIN,
                REJECT);

        assertEquals(Instant.parse("2026-12-07T09:00:00Z"), interval.start());
        assertEquals(Duration.ofHours(2), interval.getDuration());
    }
}

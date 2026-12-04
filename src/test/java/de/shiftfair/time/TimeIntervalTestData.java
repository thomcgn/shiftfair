package de.shiftfair.time;

import java.time.Instant;

/** Feste Zeitpunkte — keine now()-Abhängigkeit, damit Reihenfolge behauptbar bleibt. */
final class TimeIntervalTestData {

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");
    static final Instant T14 = Instant.parse("2026-12-07T14:00:00Z");

    private TimeIntervalTestData() {
    }
}

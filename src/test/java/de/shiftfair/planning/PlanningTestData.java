package de.shiftfair.planning;

import java.time.Instant;
import java.util.UUID;

/** Feste Zeitpunkte und IDs — keine Zufallswerte in fachlichen Behauptungen. */
final class PlanningTestData {

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");
    static final Instant T14 = Instant.parse("2026-12-07T14:00:00Z");

    static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BERTI = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private PlanningTestData() {
    }
}

package de.shiftfair.operation;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import de.shiftfair.time.TimeInterval;

final class OperationTestData {

    static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    static final LocalDate TUESDAY = LocalDate.of(2026, 12, 8);
    static final LocalDate THURSDAY = LocalDate.of(2026, 12, 17);
    static final LocalDate GAP_SUNDAY = LocalDate.of(2026, 3, 29);

    static final Instant T18 = Instant.parse("2026-12-07T17:00:00Z");
    static final Instant T22 = Instant.parse("2026-12-07T21:00:00Z");
    static final Instant T23 = Instant.parse("2026-12-07T22:00:00Z");

    static final OpeningHours MONDAY_EVENING =
            new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(23, 0));
    static final OpeningHours THURSDAY_EVENING =
            new OpeningHours(DayOfWeek.THURSDAY, LocalTime.of(18, 0), LocalTime.of(23, 0));

    static final TimeInterval CONCERT = new TimeInterval(T18, T22);
    static final TimeInterval QUIZ = new TimeInterval(T22, T23);
    static final TimeInterval LONG_EVENT = new TimeInterval(T18, T23);
    static final TimeInterval OUTSIDE = new TimeInterval(
            Instant.parse("2026-12-07T16:00:00Z"), Instant.parse("2026-12-07T18:00:00Z"));
    static final TimeInterval RESERVATION = new TimeInterval(
            Instant.parse("2026-12-17T17:00:00Z"), Instant.parse("2026-12-17T22:00:00Z"));

    static final Location RESTAURANT =
            new Location(VenueType.RESTAURANT, 120, true, true, BERLIN);
    static final Location BAR =
            new Location(VenueType.BAR, 120, false, true, BERLIN);

    private OperationTestData() {
    }
}

package de.shiftfair.operation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

final class OperationTestData {

    static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    static final LocalDate TUESDAY = LocalDate.of(2026, 12, 8);
    static final LocalDate GAP_SUNDAY = LocalDate.of(2026, 3, 29);

    static final OpeningHours MONDAY_EVENING =
            new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(23, 0));

    static final Location RESTAURANT =
            new Location(VenueType.RESTAURANT, 120, true, true, BERLIN);
    static final Location BAR =
            new Location(VenueType.BAR, 120, false, true, BERLIN);

    private OperationTestData() {
    }
}

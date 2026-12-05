package de.shiftfair.tracking;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

final class TrackingTestData {

    static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BERTI = UUID.fromString("00000000-0000-0000-0000-000000000002");

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T1030 = Instant.parse("2026-12-07T10:30:00Z");
    static final Instant T1045 = Instant.parse("2026-12-07T10:45:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T1130 = Instant.parse("2026-12-07T11:30:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");

    static final TimeInterval SHIFT = new TimeInterval(T10, T12);
    static final TimeInterval SECOND_SHIFT = new TimeInterval(T12, T13);
    static final TimeInterval OVERLAPPING_SHIFT = new TimeInterval(T11, T13);
    static final TimeInterval BREAK = new TimeInterval(T1030, T11);
    static final TimeInterval OVERLAPPING_BREAK = new TimeInterval(T1045, T1130);
    static final TimeInterval ADJACENT_BREAK = new TimeInterval(T11, T1130);
    static final TimeInterval OUTSIDE_BREAK = new TimeInterval(T12, T13);

    private TrackingTestData() {
    }

    static ActualShift shift(UUID employeeId,
                             TimeInterval interval,
                             List<Break> breaks,
                             List<ShiftCorrection> corrections) {
        return new ActualShift(employeeId, Qualification.SERVICE, interval, breaks, corrections);
    }

    static ShiftCorrection correction(Duration delta) {
        return new ShiftCorrection(delta, delta.isZero() ? "" : "Korrektur");
    }
}

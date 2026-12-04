package de.shiftfair.operation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import de.shiftfair.time.TimeInterval;

/** Wiederkehrendes Zeitfenster pro Wochentag; Ende liegt immer am selben Tag. */
public record OpeningHours(DayOfWeek dayOfWeek, LocalTime start, LocalTime end) {

    public OpeningHours {
        if (dayOfWeek == null || start == null || end == null) {
            throw new IllegalArgumentException("dayOfWeek, start and end must not be null");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("end must be strictly after start");
        }
    }

    /** Explizites Datum + Zone erzeugen den eindeutigen Zeitpunkt (DST wird geprüft). */
    public TimeInterval intervalFor(LocalDate date, ZoneId zone) {
        if (date == null || zone == null) {
            throw new IllegalArgumentException("date and zone must not be null");
        }
        return TimeInterval.of(date.atTime(start), date.atTime(end), zone,
                TimeInterval.AmbiguousResolution.REJECT);
    }
}

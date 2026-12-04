package de.shiftfair.operation;

import java.time.LocalDate;

import de.shiftfair.time.TimeInterval;

/**
* Tages-Tatsache mit eigenem Zeitfenster.
* Prognosequelle ist entweder eine Reservierung, ein Ticketverkauf oder freier Eintritt.
*/
public record Event(LocalDate date,
                    TimeInterval interval,
                    boolean liveMusic,
                    boolean freeEntry,
                    int ticketsSold,
                    int reservedGuests) {

    /** Kompakte Form für Events ohne Reservierung. */
    public Event(LocalDate date, TimeInterval interval, boolean liveMusic,
                 boolean freeEntry, int ticketsSold) {
        this(date, interval, liveMusic, freeEntry, ticketsSold, 0);
    }

    public Event {
        if (date == null || interval == null) {
            throw new IllegalArgumentException("date and interval must not be null");
        }
        if (ticketsSold < 0 || reservedGuests < 0) {
            throw new IllegalArgumentException("guest counts must not be negative");
        }
        if (freeEntry && ticketsSold > 0) {
            throw new IllegalArgumentException("free entry must not have sold tickets");
        }
        if (ticketsSold > 0 && reservedGuests > 0) {
            throw new IllegalArgumentException("tickets and reservations are ambiguous — choose one");
        }
    }
}

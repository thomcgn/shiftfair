package de.shiftfair.operation;

import java.time.LocalDate;

/** Tagesbezogene Tatsache: Live-Musik und ggf. verkaufte Tickets. */
public record Event(LocalDate date, boolean liveMusic, boolean freeEntry, int ticketsSold) {

    public Event {
        if (date == null) {
            throw new IllegalArgumentException("date must not be null");
        }
        if (ticketsSold < 0) {
            throw new IllegalArgumentException("ticketsSold must not be negative");
        }
        if (freeEntry && ticketsSold > 0) {
            throw new IllegalArgumentException("free entry must not have sold tickets");
        }
    }
}

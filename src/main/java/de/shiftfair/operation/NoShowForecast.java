package de.shiftfair.operation;

/** Einfache Beispielregel: ein fester Prozentsatz der Tickets erscheint nicht. */
public record NoShowForecast(int noShowPercent) implements AttendanceForecast {

    public NoShowForecast {
        if (noShowPercent < 0 || noShowPercent > 100) {
            throw new IllegalArgumentException("noShowPercent must be between 0 and 100");
        }
    }

    @Override
    public int expectedGuests(Event event, int capacity) {
        if (event == null || event.freeEntry()) {
            return 0;
        }
        int kept = event.ticketsSold() * (100 - noShowPercent) / 100;
        return Math.min(capacity, kept);
    }
}

package de.shiftfair.operation;

/** Austauschbare Beispielregel: aus Tickets eine erwartete Gästezahl schätzen. */
public interface AttendanceForecast {

    int expectedGuests(Event event, int capacity);
}

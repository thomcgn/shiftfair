package de.shiftfair.operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import de.shiftfair.employee.Qualification;
import de.shiftfair.planning.ShiftDemand;
import de.shiftfair.time.TimeInterval;

/**
* Ableitungsregel: Location + Öffnungszeiten + Betriebstage + optionale Events
* ergeben Bedarf. Mehrere Events pro Tag werden in Segmente zerlegt; Reservierung,
* Ticketverkauf und freier Eintritt sind priorisierte Prognosequellen.
* Die Regeln sind austauschbar und bewusst Beispiele.
*/
public class DemandDerivation {

    private record Segment(TimeInterval interval, Event event) {
    }

    public List<ShiftDemand> derive(Location location,
                                    Collection<OpeningHours> openingHours,
                                    Collection<LocalDate> operatingDays,
                                    Collection<Event> events,
                                    AttendanceForecast forecast,
                                    StaffingPolicy staffing) {
        validateInputs(location, openingHours, operatingDays, events, forecast, staffing);

        List<ShiftDemand> result = new ArrayList<>();
        for (LocalDate day : operatingDays) {
            List<Event> dayEvents = events.stream()
                    .filter(e -> e.date().equals(day))
                    .sorted(Comparator.comparing(e -> e.interval().start()))
                    .toList();
            validateEvents(dayEvents, day, location);

            for (OpeningHours hours : openingHours) {
                if (hours.dayOfWeek() != day.getDayOfWeek()) {
                    continue;
                }
                TimeInterval window = hours.intervalFor(day, location.zone());
                for (Segment segment : segments(window, dayEvents)) {
                    int guests = expectedGuests(location, segment.event(), forecast);
                    Map<Qualification, Integer> roles = staffing.requiredRoles(location, guests);
                    for (Map.Entry<Qualification, Integer> entry : roles.entrySet()) {
                        result.add(new ShiftDemand(segment.interval(), entry.getKey(), entry.getValue()));
                    }
                }
            }
        }
        return List.copyOf(result);
    }

    private static void validateInputs(Location location,
                                       Collection<OpeningHours> openingHours,
                                       Collection<LocalDate> operatingDays,
                                       Collection<Event> events,
                                       AttendanceForecast forecast,
                                       StaffingPolicy staffing) {
        if (location == null || openingHours == null || operatingDays == null
                || events == null || forecast == null || staffing == null) {
            throw new IllegalArgumentException("all inputs must not be null");
        }
        for (OpeningHours hours : openingHours) {
            if (hours == null) {
                throw new IllegalArgumentException("openingHours must not contain null");
            }
        }
        for (LocalDate day : operatingDays) {
            if (day == null) {
                throw new IllegalArgumentException("operatingDays must not contain null");
            }
        }
        for (Event event : events) {
            if (event == null) {
                throw new IllegalArgumentException("events must not contain null");
            }
        }
    }

    private static void validateEvents(List<Event> dayEvents, LocalDate day, Location location) {
        for (Event event : dayEvents) {
            if (!event.freeEntry() && event.ticketsSold() > location.capacity()) {
                throw new IllegalArgumentException("ticketsSold exceeds capacity on " + day);
            }
            if (event.reservedGuests() > location.capacity()) {
                throw new IllegalArgumentException("reservedGuests exceeds capacity on " + day);
            }
        }
        for (int i = 0; i < dayEvents.size(); i++) {
            for (int j = i + 1; j < dayEvents.size(); j++) {
                if (dayEvents.get(i).interval().overlaps(dayEvents.get(j).interval())) {
                    throw new IllegalArgumentException("overlapping events on " + day);
                }
            }
        }
    }

    /** Zerlegt ein Öffnungsfenster in Segmente ohne Event und Segmente mit genau einem Event. */
    private static List<Segment> segments(TimeInterval window, List<Event> dayEvents) {
        List<Event> relevant = dayEvents.stream()
                .filter(e -> e.interval().overlaps(window))
                .toList();
        for (Event event : relevant) {
            if (event.interval().start().isBefore(window.start())
                    || event.interval().end().isAfter(window.end())) {
                throw new IllegalArgumentException("event outside opening hours: " + event.date());
            }
        }

        List<Segment> result = new ArrayList<>();
        Instant cursor = window.start();
        for (Event event : relevant) {
            if (event.interval().start().isAfter(cursor)) {
                result.add(new Segment(new TimeInterval(cursor, event.interval().start()), null));
            }
            result.add(new Segment(event.interval(), event));
            cursor = event.interval().end();
        }
        if (cursor.isBefore(window.end())) {
            result.add(new Segment(new TimeInterval(cursor, window.end()), null));
        }
        return result;
    }

    /** Reservierung > Ticketprognose > freier Eintritt/kein Event = Beispielannahme halbe Kapazität. */
    private static int expectedGuests(Location location, Event event, AttendanceForecast forecast) {
        if (event == null) {
            return defaultGuests(location);
        }
        if (event.reservedGuests() > 0) {
            return event.reservedGuests();
        }
        if (event.freeEntry()) {
            return defaultGuests(location);
        }
        return forecast.expectedGuests(event, location.capacity());
    }

    private static int defaultGuests(Location location) {
        return Math.min(location.capacity(), Math.max(1, location.capacity() / 2));
    }
}

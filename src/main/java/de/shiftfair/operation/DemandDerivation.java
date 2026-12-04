package de.shiftfair.operation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import de.shiftfair.employee.Qualification;
import de.shiftfair.planning.ShiftDemand;
import de.shiftfair.time.TimeInterval;

/**
* Ableitungsregel: Location + Öffnungszeiten + Betriebstage + optionales Event
* ergeben Bedarf. Die Regeln sind austauschbar und bewusst Beispiele.
*/
public class DemandDerivation {

    public List<ShiftDemand> derive(Location location,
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

        List<ShiftDemand> result = new ArrayList<>();
        for (LocalDate day : operatingDays) {
            List<Event> dayEvents = events.stream().filter(e -> e.date().equals(day)).toList();
            if (dayEvents.size() > 1) {
                throw new IllegalArgumentException("more than one event for " + day);
            }
            Event event = dayEvents.isEmpty() ? null : dayEvents.get(0);
            if (event != null && !event.freeEntry() && event.ticketsSold() > location.capacity()) {
                throw new IllegalArgumentException(
                        "ticketsSold exceeds capacity on " + day);
            }
            int guests = expectedGuests(location, event, forecast);

            for (OpeningHours hours : openingHours) {
                if (hours.dayOfWeek() != day.getDayOfWeek()) {
                    continue;
                }
                TimeInterval interval = hours.intervalFor(day, location.zone());
                Map<Qualification, Integer> roles = staffing.requiredRoles(location, guests);
                for (Map.Entry<Qualification, Integer> entry : roles.entrySet()) {
                    result.add(new ShiftDemand(interval, entry.getKey(), entry.getValue()));
                }
            }
        }
        return List.copyOf(result);
    }

    /** Ohne Event gilt die dokumentierte Beispielannahme „halbe Kapazität". */
    private static int expectedGuests(Location location, Event event, AttendanceForecast forecast) {
        if (event == null || event.freeEntry()) {
            return Math.min(location.capacity(), Math.max(1, location.capacity() / 2));
        }
        return forecast.expectedGuests(event, location.capacity());
    }
}

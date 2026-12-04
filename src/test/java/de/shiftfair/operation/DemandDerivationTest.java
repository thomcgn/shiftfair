package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.BAR;
import static de.shiftfair.operation.OperationTestData.MONDAY;
import static de.shiftfair.operation.OperationTestData.MONDAY_EVENING;
import static de.shiftfair.operation.OperationTestData.RESTAURANT;
import static de.shiftfair.operation.OperationTestData.TUESDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;
import de.shiftfair.planning.ShiftDemand;

@DisplayName("Bedarfsableitung")
class DemandDerivationTest {

    private static List<ShiftDemand> derive(Location location,
                                            Collection<LocalDate> days,
                                            Collection<Event> events,
                                            AttendanceForecast forecast) {
        return new DemandDerivation().derive(location, List.of(MONDAY_EVENING), days, events,
                forecast, new SimpleStaffingPolicy());
    }

    private static int countFor(List<ShiftDemand> demands, Qualification role) {
        return demands.stream()
                .filter(d -> d.role() == role)
                .mapToInt(ShiftDemand::requiredCount)
                .sum();
    }

    @Test
    @DisplayName("geschlossener Tag erzeugt keinen Bedarf")
    void closedDayProducesNoDemand() {
        assertTrue(derive(RESTAURANT, List.of(TUESDAY), List.of(), new NoShowForecast(10)).isEmpty());
    }

    @Test
    @DisplayName("Restaurant mit Küche erzeugt SERVICE und KÜCHE")
    void restaurantDerivesServiceAndKitchen() {
        List<ShiftDemand> demands = derive(RESTAURANT, List.of(MONDAY), List.of(), new NoShowForecast(10));
        assertAll(
                () -> assertEquals(2, countFor(demands, Qualification.SERVICE)),
                () -> assertEquals(1, countFor(demands, Qualification.KITCHEN)),
                () -> assertEquals(0, countFor(demands, Qualification.BAR))
        );
    }

    @Test
    @DisplayName("Bar ohne Küche erzeugt keinen KÜCHE-Bedarf")
    void barWithoutKitchenHasNoKitchenDemand() {
        List<ShiftDemand> demands = derive(BAR, List.of(MONDAY), List.of(), new NoShowForecast(10));
        assertAll(
                () -> assertEquals(2, countFor(demands, Qualification.SERVICE)),
                () -> assertEquals(2, countFor(demands, Qualification.BAR)),
                () -> assertEquals(0, countFor(demands, Qualification.KITCHEN))
        );
    }

    @Test
    @DisplayName("No-Shows reduzieren den abgeleiteten Bedarf")
    void noShowsReduceDemand() {
        Event tickets = new Event(MONDAY, true, false, 120);
        List<ShiftDemand> withNoShows = derive(RESTAURANT, List.of(MONDAY),
                List.of(tickets), new NoShowForecast(10));
        List<ShiftDemand> withoutNoShows = derive(RESTAURANT, List.of(MONDAY),
                List.of(tickets), new NoShowForecast(0));
        assertAll(
                () -> assertEquals(4, countFor(withNoShows, Qualification.SERVICE)),
                () -> assertEquals(2, countFor(withNoShows, Qualification.KITCHEN)),
                () -> assertEquals(3, countFor(withoutNoShows, Qualification.KITCHEN))
        );
    }

    @Test
    @DisplayName("mehr Tickets als Plätze werden abgelehnt")
    void ticketsAboveCapacityAreRejected() {
        Event tooMany = new Event(MONDAY, true, false, 200);
        assertThrows(IllegalArgumentException.class,
                () -> derive(RESTAURANT, List.of(MONDAY), List.of(tooMany), new NoShowForecast(10)));
    }

    @Test
    @DisplayName("null-Eingaben und null-Elemente werden abgelehnt")
    void invalidInputsAreRejected() {
        DemandDerivation derivation = new DemandDerivation();
        AttendanceForecast forecast = new NoShowForecast(10);
        StaffingPolicy staffing = new SimpleStaffingPolicy();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(null, List.of(MONDAY_EVENING), List.of(MONDAY),
                                List.of(), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, Arrays.asList((OpeningHours) null),
                                List.of(MONDAY), List.of(), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING),
                                Arrays.asList((LocalDate) null), List.of(), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING), List.of(MONDAY),
                                Arrays.asList((Event) null), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING), List.of(MONDAY),
                                List.of(), null, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING), List.of(MONDAY),
                                List.of(), forecast, null))
        );
    }

    @Test
    @DisplayName("gleiche Eingaben liefern gleichen Bedarf, die Ausgabe ist unveränderlich")
    void derivationIsDeterministicAndUnmodifiable() {
        List<ShiftDemand> first = derive(RESTAURANT, List.of(MONDAY), List.of(), new NoShowForecast(10));
        List<ShiftDemand> second = derive(RESTAURANT, List.of(MONDAY), List.of(), new NoShowForecast(10));
        assertAll(
                () -> assertEquals(first, second),
                () -> assertThrows(UnsupportedOperationException.class, first::clear)
        );
    }
}

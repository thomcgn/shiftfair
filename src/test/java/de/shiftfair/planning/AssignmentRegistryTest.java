package de.shiftfair.planning;

import static de.shiftfair.planning.AssignmentTestData.ANNA;
import static de.shiftfair.planning.AssignmentTestData.AVAILABILITY;
import static de.shiftfair.planning.AssignmentTestData.BERTI;
import static de.shiftfair.planning.AssignmentTestData.INACTIVE;
import static de.shiftfair.planning.AssignmentTestData.SHIFT;
import static de.shiftfair.planning.AssignmentTestData.T11;
import static de.shiftfair.planning.AssignmentTestData.T12;
import static de.shiftfair.planning.AssignmentTestData.T13;
import static de.shiftfair.planning.AssignmentTestData.T14;
import static de.shiftfair.planning.AssignmentTestData.UNKNOWN;
import static de.shiftfair.planning.AssignmentTestData.assignment;
import static de.shiftfair.planning.AssignmentTestData.employee;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.EmployeeRepository;
import de.shiftfair.employee.InMemoryEmployeeRepository;
import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

@DisplayName("Manuelle Schichtzuordnung")
class AssignmentRegistryTest {

    private EmployeeRepository employees;
    private AvailabilityRegistry availability;
    private AssignmentRegistry registry;

    @BeforeEach
    void setUp() {
        employees = new InMemoryEmployeeRepository();
        availability = new AvailabilityRegistry();
        registry = new AssignmentRegistry(employees, availability);

        employees.save(employee(ANNA, true, Qualification.SERVICE, Qualification.BAR));
        employees.save(employee(BERTI, true, Qualification.SERVICE));
        availability.add(new Availability(ANNA, AVAILABILITY));
        availability.add(new Availability(BERTI, AVAILABILITY));
    }

    @Test
    @DisplayName("gültige Zuordnung wird angenommen")
    void validAssignmentIsAccepted() {
        ShiftAssignment assignment = assignment(ANNA, Qualification.SERVICE, SHIFT);
        registry.add(assignment);
        assertEquals(List.of(assignment), registry.findByEmployee(ANNA));
    }

    @Test
    @DisplayName("fehlende Qualifikation wird abgelehnt")
    void missingQualificationIsRejected() {
        ShiftAssignment assignment = assignment(ANNA, Qualification.KITCHEN, SHIFT);
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("inaktiver Mitarbeiter wird abgelehnt")
    void inactiveEmployeeIsRejected() {
        employees.save(employee(INACTIVE, false, Qualification.SERVICE));
        availability.add(new Availability(INACTIVE, AVAILABILITY));
        ShiftAssignment assignment = assignment(INACTIVE, Qualification.SERVICE, SHIFT);
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("unbekannter Mitarbeiter wird abgelehnt")
    void unknownEmployeeIsRejected() {
        ShiftAssignment assignment = assignment(UNKNOWN, Qualification.SERVICE, SHIFT);
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("Zuordnung außerhalb der Verfügbarkeit wird abgelehnt")
    void assignmentOutsideAvailabilityIsRejected() {
        ShiftAssignment assignment = assignment(ANNA, Qualification.SERVICE,
                new TimeInterval(T13, T14));
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("überlappende Einsätze derselben Person werden abgelehnt")
    void overlappingAssignmentsAreRejected() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        ShiftAssignment overlapping = assignment(ANNA, Qualification.BAR,
                new TimeInterval(T11, T13));
        assertThrows(IllegalArgumentException.class, () -> registry.add(overlapping));
    }

    @Test
    @DisplayName("angrenzende Einsätze sind erlaubt")
    void adjacentAssignmentsAreAllowed() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        registry.add(assignment(ANNA, Qualification.BAR, new TimeInterval(T12, T13)));
        assertEquals(2, registry.findByEmployee(ANNA).size());
    }

    @Test
    @DisplayName("zwei Personen zur gleichen Zeit sind erlaubt")
    void sameTimeForDifferentEmployeesIsAllowed() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        registry.add(assignment(BERTI, Qualification.SERVICE, SHIFT));
        assertEquals(2, registry.findAll().size());
    }

    @Test
    @DisplayName("abgesagte Zuordnung blockiert nicht")
    void cancelledAssignmentDoesNotBlock() {
        registry.add(new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT,
                AssignmentStatus.CANCELLED));
        registry.add(assignment(ANNA, Qualification.SERVICE, new TimeInterval(T11, T13)));
        assertEquals(2, registry.findByEmployee(ANNA).size());
    }

    @Test
    @DisplayName("Ausgaben sind unveränderlich und null wird abgelehnt")
    void outputsAreUnmodifiableAndNullIsRejected() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        assertAll(
                () -> assertTrue(registry.findByEmployee(BERTI).isEmpty()),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> registry.findAll().clear()),
                () -> assertThrows(IllegalArgumentException.class, () -> registry.add(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> registry.findByEmployee(null))
        );
    }
}

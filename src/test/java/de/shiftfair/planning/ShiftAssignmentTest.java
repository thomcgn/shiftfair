package de.shiftfair.planning;

import static de.shiftfair.planning.AssignmentTestData.ANNA;
import static de.shiftfair.planning.AssignmentTestData.SHIFT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;

@DisplayName("Schichtzuordnung – Wert")
class ShiftAssignmentTest {

    @Test
    @DisplayName("alle Komponenten müssen gesetzt sein")
    void allComponentsMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(null, Qualification.SERVICE, SHIFT,
                                AssignmentStatus.PLANNED)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(ANNA, null, SHIFT, AssignmentStatus.PLANNED)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(ANNA, Qualification.SERVICE, null,
                                AssignmentStatus.PLANNED)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT, null))
        );
    }

    @Test
    @DisplayName("Gleichheit hängt an allen vier Komponenten")
    void equalityUsesAllComponents() {
        ShiftAssignment a = new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT,
                AssignmentStatus.PLANNED);
        ShiftAssignment b = new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT,
                AssignmentStatus.PLANNED);
        assertEquals(a, b);
    }
}

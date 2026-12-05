package de.shiftfair.tracking;

import static de.shiftfair.tracking.TrackingTestData.ADJACENT_BREAK;
import static de.shiftfair.tracking.TrackingTestData.ANNA;
import static de.shiftfair.tracking.TrackingTestData.BREAK;
import static de.shiftfair.tracking.TrackingTestData.OVERLAPPING_BREAK;
import static de.shiftfair.tracking.TrackingTestData.OUTSIDE_BREAK;
import static de.shiftfair.tracking.TrackingTestData.SHIFT;
import static de.shiftfair.tracking.TrackingTestData.correction;
import static de.shiftfair.tracking.TrackingTestData.shift;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;

@DisplayName("Ist-Schicht – Nettozeit")
class ActualShiftTest {

    @Test
    @DisplayName("alle Komponenten müssen gesetzt sein")
    void allComponentsMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(null, Qualification.SERVICE,
                                SHIFT, List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, null, SHIFT, List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, Qualification.SERVICE,
                                null, List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, Qualification.SERVICE,
                                SHIFT, null, List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, Qualification.SERVICE,
                                SHIFT, List.of(), null))
        );
    }

    @Test
    @DisplayName("Pause außerhalb der Schicht wird abgelehnt")
    void breakOutsideShiftIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> shift(ANNA, SHIFT, List.of(new Break(OUTSIDE_BREAK)), List.of()));
    }

    @Test
    @DisplayName("überlappende Pausen werden abgelehnt")
    void overlappingBreaksAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> shift(ANNA, SHIFT,
                        List.of(new Break(BREAK), new Break(OVERLAPPING_BREAK)), List.of()));
    }

    @Test
    @DisplayName("angrenzende Pausen werden nur einmal abgezogen")
    void adjacentBreaksAreCountedOnce() {
        ActualShift shift = shift(ANNA, SHIFT,
                List.of(new Break(BREAK), new Break(ADJACENT_BREAK)), List.of());
        assertAll(
                () -> assertEquals(Duration.ofHours(2), shift.grossDuration()),
                () -> assertEquals(Duration.ofHours(1), shift.breakDuration()),
                () -> assertEquals(Duration.ofHours(1), shift.netDuration()),
                () -> assertEquals(60, shift.netMinutes())
        );
    }

    @Test
    @DisplayName("Korrektur verändert die Nettozeit nachvollziehbar")
    void correctionChangesNetDuration() {
        ActualShift shift = shift(ANNA, SHIFT, List.of(new Break(BREAK)),
                List.of(correction(Duration.ofMinutes(15))));
        assertEquals(105, shift.netMinutes());
    }

    @Test
    @DisplayName("negative Nettozeit wird abgelehnt")
    void negativeNetDurationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> shift(ANNA, SHIFT, List.of(new Break(BREAK)),
                        List.of(correction(Duration.ofHours(-3)))));
    }

    @Test
    @DisplayName("externe Listenänderung verändert die Ist-Schicht nicht")
    void externalListMutationDoesNotChangeShift() {
        List<Break> breaks = new ArrayList<>();
        breaks.add(new Break(BREAK));
        ActualShift shift = shift(ANNA, SHIFT, breaks, List.of());
        breaks.clear();

        assertEquals(90, shift.netMinutes());
    }
}

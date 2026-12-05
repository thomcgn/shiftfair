package de.shiftfair.tracking;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ist-Schicht – Pause")
class BreakTest {

    @Test
    @DisplayName("null als Intervall wird abgelehnt")
    void nullIntervalIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Break(null));
    }
}

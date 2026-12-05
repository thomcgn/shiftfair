package de.shiftfair.tracking;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ist-Schicht – Korrektur")
class ShiftCorrectionTest {

    @Test
    @DisplayName("Delta und Grund werden validiert")
    void deltaAndReasonAreValidated() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftCorrection(null, "Grund")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftCorrection(Duration.ofMinutes(15), "  ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftCorrection(Duration.ofMinutes(15), null))
        );
    }

    @Test
    @DisplayName("eine Null-Korrektur benötigt keinen Grund")
    void zeroCorrectionNeedsNoReason() {
        assertDoesNotThrow(() -> new ShiftCorrection(Duration.ZERO, null));
    }
}

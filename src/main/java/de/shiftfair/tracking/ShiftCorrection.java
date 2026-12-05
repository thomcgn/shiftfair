package de.shiftfair.tracking;

import java.time.Duration;

/** Nachvollziehbare Korrektur: Delta plus Grund, nie ein Überschreiben der Ist-Zeit. */
public record ShiftCorrection(Duration delta, String reason) {

    public ShiftCorrection {
        if (delta == null) {
            throw new IllegalArgumentException("delta must not be null");
        }
        if (!delta.isZero() && (reason == null || reason.isBlank())) {
            throw new IllegalArgumentException("a non-zero correction needs a reason");
        }
    }
}

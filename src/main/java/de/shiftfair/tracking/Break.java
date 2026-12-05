package de.shiftfair.tracking;

import de.shiftfair.time.TimeInterval;

/** Eine Pause als eigenes Wertobjekt — kein Boolean auf der Schicht. */
public record Break(TimeInterval interval) {

    public Break {
        if (interval == null) {
            throw new IllegalArgumentException("interval must not be null");
        }
    }
}

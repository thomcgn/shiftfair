package de.shiftfair.operation;

import java.time.ZoneId;

/** Stammdaten einer Location. Kapazität ist gegeben, nicht aus dem Typ abgeleitet. */
public record Location(VenueType type,
                       int capacity,
                       boolean kitchenAvailable,
                       boolean liveMusicPossible,
                       ZoneId zone) {

    public Location {
        if (type == null || zone == null) {
            throw new IllegalArgumentException("type and zone must not be null");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
    }
}

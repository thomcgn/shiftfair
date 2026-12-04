package de.shiftfair.operation;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import de.shiftfair.employee.Qualification;

/** Konfigurierbare Beispielwerte — keine Rechts- oder Tarifregel. */
public final class SimpleStaffingPolicy implements StaffingPolicy {

    private static final int GUESTS_PER_SERVICE = 25;
    private static final int GUESTS_PER_KITCHEN = 40;
    private static final int GUESTS_PER_BAR = 30;

    @Override
    public Map<Qualification, Integer> requiredRoles(Location location, int expectedGuests) {
        if (location == null) {
            throw new IllegalArgumentException("location must not be null");
        }
        if (expectedGuests < 0) {
            throw new IllegalArgumentException("expectedGuests must not be negative");
        }
        EnumMap<Qualification, Integer> roles = new EnumMap<>(Qualification.class);
        roles.put(Qualification.SERVICE, Math.max(1, expectedGuests / GUESTS_PER_SERVICE));
        if (location.kitchenAvailable()) {
            roles.put(Qualification.KITCHEN, Math.max(1, expectedGuests / GUESTS_PER_KITCHEN));
        }
        if (location.type() == VenueType.BAR || location.type() == VenueType.PUB) {
            roles.put(Qualification.BAR, Math.max(1, expectedGuests / GUESTS_PER_BAR));
        }
        return Collections.unmodifiableMap(roles);
    }
}

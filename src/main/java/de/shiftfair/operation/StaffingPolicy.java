package de.shiftfair.operation;

import java.util.Map;

import de.shiftfair.employee.Qualification;

/** Austauschbare Beispielregel: aus erwarteten Gästen Rollen und Anzahlen ableiten. */
public interface StaffingPolicy {

    Map<Qualification, Integer> requiredRoles(Location location, int expectedGuests);
}

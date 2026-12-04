package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.BERLIN;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Location – Validierung")
class LocationTest {

    @Test
    @DisplayName("Kapazität muss positiv sein")
    void capacityMustBePositive() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Location(VenueType.BAR, 0, false, false, BERLIN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Location(VenueType.BAR, -1, false, false, BERLIN))
        );
    }

    @Test
    @DisplayName("Typ und Zone dürfen nicht null sein")
    void typeAndZoneMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Location(null, 50, false, false, BERLIN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Location(VenueType.BAR, 50, false, false, null))
        );
    }
}

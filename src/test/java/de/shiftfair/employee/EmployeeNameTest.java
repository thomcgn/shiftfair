package de.shiftfair.employee;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Namensregeln des Mitarbeiters. */
@DisplayName("Mitarbeiter – Namen")
class EmployeeNameTest {

    @ParameterizedTest(name = "Vorname [{0}] wird abgelehnt")
    @NullSource
    @EmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    @DisplayName("Vorname ist nicht null und nicht blank")
    void employeeFirstNameIsNotBlank(String firstName) {
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeTestData.employee(firstName, "Müller"));
    }

    @ParameterizedTest(name = "Nachname [{0}] wird abgelehnt")
    @NullSource
    @EmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    @DisplayName("Nachname ist nicht null und nicht blank")
    void employeeLastNameIsNotBlank(String lastName) {
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeTestData.employee("Anna", lastName));
    }

    @Test
    @DisplayName("Namen dürfen Nicht-ASCII-Zeichen enthalten")
    void employeeAcceptsUnicodeNames() {
        Employee employee = EmployeeTestData.employee("Özlem", "李");
        assertAll(
                () -> assertEquals("Özlem", employee.getFirstName()),
                () -> assertEquals("李", employee.getLastName())
        );
    }
}

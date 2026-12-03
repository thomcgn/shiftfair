package de.shiftfair.employee;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.EnumSet;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Identität, Lebenszyklus und Darstellung nach außen. */
@DisplayName("Mitarbeiter – Identität und Lebenszyklus")
class EmployeeIdentityTest {

    @Test
    @DisplayName("Deaktivierung erhält die Identität und ist idempotent")
    void employeeDeactivationKeepsIdentity() {
        Employee employee = EmployeeTestData.employee("Anna", "Müller");
        UUID id = employee.getId();
        employee.deactivate();
        employee.deactivate();

        assertAll(
                () -> assertEquals(id, employee.getId()),
                () -> assertEquals(EmploymentStatus.INACTIVE, employee.getStatus())
        );
    }

    @Test
    @DisplayName("Gleichheit hängt nur an der UUID")
    void employeeEqualityDependsOnlyOnId() {
        UUID id = UUID.randomUUID();
        Employee a = Employee.builder()
                .id(id)
                .firstName("Anna")
                .lastName("Müller")
                .employmentModel(EmploymentModel.FULL_TIME)
                .qualifications(EnumSet.of(Qualification.SERVICE))
                .hourlyWage(EmployeeTestData.WAGE)
                .weeklyContractTime(EmployeeTestData.WEEKLY_TIME)
                .tipEntitled(true)
                .build();
        Employee b = Employee.builder()
                .id(id)
                .firstName("Berta")
                .lastName("Schmidt")
                .employmentModel(EmploymentModel.MINIJOB)
                .qualifications(EnumSet.of(Qualification.BAR))
                .hourlyWage(new BigDecimal("20.00"))
                .weeklyContractTime(Duration.ofHours(10))
                .tipEntitled(false)
                .status(EmploymentStatus.INACTIVE)
                .build();

        assertAll(
                () -> assertEquals(a, b),
                () -> assertEquals(a.hashCode(), b.hashCode()),
                () -> assertNotEquals(EmployeeTestData.employee("Anna", "Müller"), a)
        );
    }

    @Test
    @DisplayName("ToString enthält keine personenbezogenen Daten")
    void employeeToStringHasNoPersonalData() {
        String text = EmployeeTestData.employee("Anna", "Müller").toString();
        assertAll(
                () -> assertTrue(text.contains("Employee[")),
                () -> assertFalse(text.contains("Anna")),
                () -> assertFalse(text.contains("15.00"))
        );
    }
}

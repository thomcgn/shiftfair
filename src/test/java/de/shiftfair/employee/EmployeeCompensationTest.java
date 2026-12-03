package de.shiftfair.employee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Lohn- und Vertragszeitregeln inklusive der Übungsregel für aktive Mitarbeiter. */
@DisplayName("Mitarbeiter – Vergütung und Vertragszeit")
class EmployeeCompensationTest {

    @Test
    @DisplayName("Stundenlohn darf nicht negativ sein")
    void employeeRejectsNegativeWage() {
        BigDecimal wage = new BigDecimal("-0.01");
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeTestData.employeeWith(EmploymentStatus.INACTIVE, wage,
                        EmployeeTestData.WEEKLY_TIME));
    }

    @Test
    @DisplayName("Aktiver Mitarbeiter benötigt positiven Stundenlohn")
    void activeEmployeeRejectsZeroWage() {
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeTestData.employeeWith(EmploymentStatus.ACTIVE, BigDecimal.ZERO,
                        EmployeeTestData.WEEKLY_TIME));
    }

    @Test
    @DisplayName("Aktiver Mitarbeiter benötigt positive Vertragszeit")
    void activeEmployeeRejectsZeroContractTime() {
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeTestData.employeeWith(EmploymentStatus.ACTIVE,
                        EmployeeTestData.WAGE, Duration.ZERO));
    }

    @Test
    @DisplayName("Vertragszeit darf nicht negativ sein")
    void employeeRejectsNegativeContractTime() {
        Duration weeklyTime = Duration.ofHours(-1);
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeTestData.employeeWith(EmploymentStatus.INACTIVE,
                        BigDecimal.ZERO, weeklyTime));
    }

    @Test
    @DisplayName("Inaktiver Mitarbeiter darf Nullwerte haben")
    void inactiveEmployeeAllowsZeroValues() {
        Employee employee = EmployeeTestData.employeeWith(EmploymentStatus.INACTIVE,
                BigDecimal.ZERO, Duration.ZERO);
        assertEquals(EmploymentStatus.INACTIVE, employee.getStatus());
    }
}

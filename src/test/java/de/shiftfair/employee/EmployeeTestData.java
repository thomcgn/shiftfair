package de.shiftfair.employee;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/** Gemeinsame, gültige Ausgangswerte für die fachlichen Testklassen. */
final class EmployeeTestData {

    static final EmploymentModel MODEL = EmploymentModel.FULL_TIME;
    static final Set<Qualification> QUALIFICATIONS = EnumSet.of(Qualification.SERVICE);
    static final BigDecimal WAGE = new BigDecimal("15.00");
    static final Duration WEEKLY_TIME = Duration.ofHours(40);

    private EmployeeTestData() {
    }

    static Employee employee(String firstName, String lastName) {
        return Employee.builder()
                .firstName(firstName)
                .lastName(lastName)
                .employmentModel(MODEL)
                .qualifications(QUALIFICATIONS)
                .hourlyWage(WAGE)
                .weeklyContractTime(WEEKLY_TIME)
                .tipEntitled(true)
                .build();
    }

    static Employee employeeWith(EmploymentStatus status, BigDecimal wage, Duration weeklyTime) {
        return Employee.builder()
                .id(UUID.randomUUID())
                .firstName("Anna")
                .lastName("Müller")
                .employmentModel(EmploymentModel.PART_TIME)
                .qualifications(EnumSet.of(Qualification.SERVICE))
                .hourlyWage(wage)
                .weeklyContractTime(weeklyTime)
                .tipEntitled(true)
                .status(status)
                .build();
    }
}

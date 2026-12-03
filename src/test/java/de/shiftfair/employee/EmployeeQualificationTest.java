package de.shiftfair.employee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Regeln zu Qualifikationen: typsicher, eindeutig, nach außen geschützt. */
@DisplayName("Mitarbeiter – Qualifikationen")
class EmployeeQualificationTest {

    private static Employee.Builder validBuilderWith(Collection<Qualification> qualifications) {
        return Employee.builder()
                .firstName("Anna")
                .lastName("Müller")
                .employmentModel(EmployeeTestData.MODEL)
                .qualifications(qualifications)
                .hourlyWage(EmployeeTestData.WAGE)
                .weeklyContractTime(EmployeeTestData.WEEKLY_TIME)
                .tipEntitled(true);
    }

    @Test
    @DisplayName("Mindestens eine Qualifikation ist erforderlich")
    void employeeRequiresAtLeastOneQualification() {
        Employee.Builder builder = validBuilderWith(Set.of());
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    @DisplayName("Qualifikationen dürfen kein null enthalten")
    void employeeRejectsNullQualification() {
        List<Qualification> withNull = Arrays.asList(Qualification.SERVICE, null);
        Employee.Builder builder = validBuilderWith(withNull);
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    @DisplayName("Externe Collection verändert die internen Qualifikationen nicht")
    void employeeCopiesQualificationsDefensively() {
        EnumSet<Qualification> external = EnumSet.of(Qualification.SERVICE);
        Employee employee = validBuilderWith(external).build();
        external.add(Qualification.KITCHEN);

        assertEquals(EnumSet.of(Qualification.SERVICE), employee.getQualifications());
    }

    @Test
    @DisplayName("Zurückgegebene Qualifikationen sind unveränderbar")
    void employeeExposesUnmodifiableQualifications() {
        Set<Qualification> qualifications =
                EmployeeTestData.employee("Anna", "Müller").getQualifications();
        assertThrows(UnsupportedOperationException.class,
                () -> qualifications.add(Qualification.BAR));
    }
}

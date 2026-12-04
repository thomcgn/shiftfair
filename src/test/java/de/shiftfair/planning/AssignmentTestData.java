package de.shiftfair.planning;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.Employee;
import de.shiftfair.employee.EmploymentModel;
import de.shiftfair.employee.EmploymentStatus;
import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

final class AssignmentTestData {

    static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BERTI = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID UNKNOWN = UUID.fromString("00000000-0000-0000-0000-000000000009");
    static final UUID INACTIVE = UUID.fromString("00000000-0000-0000-0000-000000000008");

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");
    static final Instant T14 = Instant.parse("2026-12-07T14:00:00Z");

    static final TimeInterval AVAILABILITY = new TimeInterval(T10, T13);
    static final TimeInterval SHIFT = new TimeInterval(T10, T12);

    private AssignmentTestData() {
    }

    static Employee employee(UUID id, boolean active, Qualification... qualifications) {
        return Employee.builder()
                .id(id)
                .firstName("Anna")
                .lastName("Müller")
                .employmentModel(EmploymentModel.FULL_TIME)
                .qualifications(List.of(qualifications))
                .hourlyWage(new BigDecimal("15.00"))
                .weeklyContractTime(Duration.ofHours(40))
                .tipEntitled(true)
                .status(active ? EmploymentStatus.ACTIVE : EmploymentStatus.INACTIVE)
                .build();
    }

    static ShiftAssignment assignment(UUID employeeId, Qualification role, TimeInterval interval) {
        return new ShiftAssignment(employeeId, role, interval, AssignmentStatus.PLANNED);
    }
}

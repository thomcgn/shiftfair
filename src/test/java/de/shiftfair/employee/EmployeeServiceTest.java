package de.shiftfair.employee;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Mitarbeiter – Services")
public class EmployeeServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeRepository = new InMemoryEmployeeRepository();
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void shouldAddEmployeeSuccessfully() {
        // Arrange
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        // Act
        employeeService.addEmployee(employee);
        // Assert
        assertTrue(employeeService.getAllEmployees().contains(employee));
    }

    @Test
    void shouldRejectAddingEmployeeWithExistingId() {
        // Arrange
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        employeeService.addEmployee(employee);
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.addEmployee(employee));
        assertTrue(exception.getMessage().contains(employee.getId().toString()));
    }

    @Test
    @DisplayName("leerer Bestand liefert leere Ausgabe und Optional.empty")
    void shouldReturnEmptyForEmptyRepository() {
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000009");
        assertAll(
                () -> assertTrue(employeeService.getAllEmployees().isEmpty()),
                () -> assertEquals(Optional.empty(), employeeRepository.findById(unknown))
        );
    }

    @Test
    @DisplayName("unbekannte ID wird beim Suchen explizit abgelehnt")
    void shouldRejectUnknownIdOnLookup() {
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000009");
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> employeeService.getEmployeeById(unknown));
        assertTrue(exception.getMessage().contains(unknown.toString()));
    }

    @Test
    @DisplayName("unbekannte ID beim Deaktivieren liefert leer, null wird abgelehnt")
    void shouldHandleUnknownIdOnDeactivation() {
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000009");
        assertAll(
                () -> assertEquals(Optional.empty(), employeeService.deactivateEmployee(unknown)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> employeeService.deactivateEmployee(null))
        );
    }

    @Test
    @DisplayName("Deaktivierung lässt den Eintrag im Bestand")
    void shouldKeepDeactivatedEmployeeInRepository() {
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        UUID id = employee.getId();
        employeeService.addEmployee(employee);
        employeeService.deactivateEmployee(id);

        Employee stored = employeeRepository.findById(id).orElseThrow();
        assertAll(
                () -> assertEquals(id, stored.getId()),
                () -> assertEquals(EmploymentStatus.INACTIVE, stored.getStatus()),
                () -> assertEquals(1, employeeService.getAllEmployees().size())
        );
    }

    @Test
    @DisplayName("findById-Kopie kann den gespeicherten Mitarbeiter nicht verändern")
    void shouldNotChangeStoredEmployeeWhenFoundCopyIsMutated() {
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        UUID id = employee.getId();
        employeeService.addEmployee(employee);

        Employee copy = employeeRepository.findById(id).orElseThrow();
        copy.setHourlyWage(new BigDecimal("999.00"));

        assertEquals(EmployeeTestData.WAGE,
                employeeRepository.findById(id).orElseThrow().getHourlyWage());
    }

    @Test
    @DisplayName("Deaktivierungs-Kopie kann den gespeicherten Mitarbeiter nicht verändern")
    void shouldNotChangeStoredEmployeeWhenDeactivatedCopyIsMutated() {
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        UUID id = employee.getId();
        employeeService.addEmployee(employee);

        Employee copy = employeeService.deactivateEmployee(id).orElseThrow();
        copy.setHourlyWage(new BigDecimal("999.00"));

        assertAll(
                () -> assertEquals(EmployeeTestData.WAGE,
                        employeeRepository.findById(id).orElseThrow().getHourlyWage()),
                () -> assertEquals(EmploymentStatus.INACTIVE,
                        employeeRepository.findById(id).orElseThrow().getStatus())
        );
    }

    @Test
    @DisplayName("vorhandener Mitarbeiter kann aktualisiert werden")
    void shouldUpdateExistingEmployee() {
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        UUID id = employee.getId();
        employeeService.addEmployee(employee);

        Employee changed = employeeService.getEmployeeById(id);
        changed.setHourlyWage(new BigDecimal("99.00"));
        Employee updated = employeeService.updateEmployee(changed);

        assertAll(
                () -> assertEquals(new BigDecimal("99.00"),
                        employeeRepository.findById(id).orElseThrow().getHourlyWage()),
                () -> assertEquals(new BigDecimal("99.00"), updated.getHourlyWage()),
                () -> assertEquals(id, updated.getId())
        );
    }

    @Test
    @DisplayName("unbekannte ID und null werden beim Aktualisieren abgelehnt")
    void shouldRejectInvalidUpdateInput() {
        Employee unknown = employeeWithId(UUID.fromString("00000000-0000-0000-0000-000000000008"),
                "Tom", "Kramer");
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> employeeService.updateEmployee(unknown)),
                () -> assertEquals(Optional.empty(), employeeRepository.update(unknown)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> employeeService.updateEmployee(null))
        );
    }

    @Test
    @DisplayName("Eingabe- und Rückgabe-Kopie verändern den Bestand nicht")
    void shouldIsolateStoredEmployeeFromUpdateCopies() {
        Employee employee = EmployeeTestData.employee("Tom", "Kramer");
        UUID id = employee.getId();
        employeeService.addEmployee(employee);

        Employee input = employeeService.getEmployeeById(id);
        input.setHourlyWage(new BigDecimal("99.00"));
        Employee returned = employeeService.updateEmployee(input);

        input.setHourlyWage(new BigDecimal("111.00"));
        returned.setHourlyWage(new BigDecimal("222.00"));

        assertEquals(new BigDecimal("99.00"),
                employeeRepository.findById(id).orElseThrow().getHourlyWage());
    }

    private static Employee employeeWithId(UUID id, String firstName, String lastName) {
        return Employee.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .employmentModel(EmployeeTestData.MODEL)
                .qualifications(EmployeeTestData.QUALIFICATIONS)
                .hourlyWage(EmployeeTestData.WAGE)
                .weeklyContractTime(EmployeeTestData.WEEKLY_TIME)
                .tipEntitled(true)
                .build();
    }

    @Test
    @DisplayName("findAll liefert sortierte, unveränderliche Momentaufnahme")
    void shouldFindAllEmployees() {
        // Arrange — feste IDs, damit die erwartete Reihenfolge bekannt ist
        // Diese IDs sind bewusst gewählt: die HashMap-Iteration liefert [later,
        // earlier],
        // die UUID-Sortierung liefert [earlier, later]. Ohne .sorted() wird der Test
        // rot.
        Employee later = employeeWithId(UUID.fromString("76b20010-c318-5754-c86c-400eff88a1e3"),
                "Zoe", "Müller");
        Employee earlier = employeeWithId(UUID.fromString("eb5910f1-26e6-bc6f-6fbd-df557096b883"),
                "Anna", "Müller");
        employeeService.addEmployee(later);
        employeeService.addEmployee(earlier);

        // Act
        Collection<Employee> all = employeeService.getAllEmployees();
        Collection<Employee> directlyFromRepository = employeeRepository.findAll();

        // Assert
        assertAll(
                // Sortierung nach UUID, nicht nach Einfügereihenfolge
                () -> assertEquals(List.of(earlier, later), List.copyOf(all)),
                // Unveränderbarkeit über den Service und direkt am Repository
                () -> assertThrows(UnsupportedOperationException.class, all::clear),
                () -> assertThrows(UnsupportedOperationException.class, directlyFromRepository::clear));

        // Momentaufnahme: spätere Änderungen erscheinen nicht mehr in der alten Ausgabe
        employeeService.addEmployee(employeeWithId(
                UUID.fromString("00000000-0000-0000-0000-000000000003"), "Tom", "Kramer"));
        assertEquals(2, all.size());
    }
}

package de.shiftfair.employee;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * EmployeeRepository
 */
public interface EmployeeRepository {

    Collection<Employee> findAll();

    Optional<Employee> findById(UUID id);

    Optional<Employee> deactivateEmployee(UUID id);

    Employee save(Employee employee);

    /** Ersetzt einen vorhandenen Mitarbeiter; leer, wenn die ID unbekannt ist. */
    Optional<Employee> update(Employee employee);

}

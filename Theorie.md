# Theorie — Lehrbuch zu ShiftFair

Dieses Dokument ist die **Nachschlage- und Wiederholungsquelle** zum Projekt. Es erklärt
Konzepte, begründet Entwurfsentscheidungen und enthält vollständige Codebeispiele aus dem
Repository. Ziel: Du kannst anhand dieses Buches das gesamte Projekt nachvollziehen und
die Regeln auf neue Tickets übertragen.

## Wie dieses Buch entsteht

- **„erklär mir X"** → ein neues Lehrbuchkapitel zu X wird ergänzt.
- **„los"** → ich übernehme einen begrenzten Implementierungsteil und schreibe automatisch
  einen **Rückblick** ins Buch: was am alten Code schwach war, was jetzt gilt, welche Regel
  du künftig beachtest.
- **Review-Findings** werden auf Wunsch als `// REVIEW [...]` direkt an die betroffene
  Zeile geschrieben und nach der Korrektur wieder entfernt.
- **Nach jeder Abnahme** gilt verbindlich: Minor-Findings beheben → Commit und Push auf
  `origin/main` → GitHub-Issues aktualisieren (abgeschlossenes Ticket `status:DONE`,
  nächstes `status:IN_PROGRESS`).
- Neue Einträge ab dem 2026-12-04 erscheinen im selben Lehrbuchstil: Begriff, Warum,
  vollständiges Codebeispiel, Merksätze, Repetitionsfrage, Regeln.

Stand der Beispiele: 2026-12-04, nach SHF-004A inklusive Mehrfach-Events und Reservierungen.

## Inhaltsverzeichnis

1. [Projekt, Build und Testkette](#1-projekt-build-und-testkette)
2. [Domänenmodellierung: Entität, Wert, Enum](#2-domänenmodellierung-entität-wert-enum)
3. [Builder und Validierung](#3-builder-und-validierung)
4. [Personalbestand: Repository und Service](#4-personalbestand-repository-und-service)
5. [Zeit: Instant, Ortszeit und halboffene Intervalle](#5-zeit-instant-ortszeit-und-halboffene-intervalle)
6. [Verfügbarkeit und Schichtbedarf](#6-verfügbarkeit-und-schichtbedarf)
7. [Bedarfsermittlung, Events und Reservierungen](#7-bedarfsermittlung-events-und-reservierungen)
8. [Testmethodik als Spezifikation](#8-testmethodik-als-spezifikation)
9. [Review, Abnahme und Git-Flow](#9-review-abnahme-und-git-flow)
10. [Manuelle Schichtzuordnung](#10-manuelle-schichtzuordnung)
11. [Der Validator](#11-der-validator)
12. [Ist-Schichten und Pausen](#12-ist-schichten-und-pausen)
13. [Merksätze — vollständige Liste](#13-merksätze—vollständige-liste)
14. [Anhang A — Vollständige Testdateien](#anhang-a—vollständige-testdateien)


---

## 1. Projekt, Build und Testkette

### 1.1 Was ein Build leisten muss

Ein Build ist nicht „damit die IDE funktioniert". Er ist die **objektive Abnahmebedingung**: Wer
`./mvnw verify` ausführt, muss dasselbe Ergebnis sehen wie jeder andere. Deshalb sind
Java-Version, Maven-Version und Plugin-Versionen fest gebunden.

| Konzept | Bedeutung |
|---|---|
| Maven Lifecycle | feste Phasen: `validate → compile → test → package → verify` |
| Surefire | führt JUnit-Tests aus und schreibt `target/surefire-reports/` |
| Maven Wrapper | lädt genau die in `distributionUrl` festgelegte Maven-Version |
| `maven.compiler.release` | erzeugt Bytecode für 25 **und** beschränkt die nutzbare API auf 25 |

**Merksatz 1:** Ein grüner Build ohne Surefire-Report beweist nur, dass kompiliert wurde —
nicht, dass Tests liefen.

### 1.2 Vollständige `pom.xml`


```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>de.shiftfair</groupId>
  <artifactId>shiftfair</artifactId>
  <version>0.1.0-SNAPSHOT</version>
  <packaging>jar</packaging>

  <name>ShiftFair</name>
  <description>Build foundation for the ShiftFair learning project.</description>

  <properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <maven.compiler.release>25</maven.compiler.release>
    <junit.version>5.14.3</junit.version>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>${junit.version}</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>3.16.0</version>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.6.1</version>
      </plugin>
    </plugins>
  </build>
</project>
```


### 1.3 Wrapper und Ignore-Regeln

Der Wrapper macht Maven unabhängig von der lokalen Installation. `only-script` bedeutet:
Es wird keine `maven-wrapper.jar` benötigt, sondern ein Download-Skript.


```properties
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.16/apache-maven-3.9.16-bin.zip
distributionType=bin
wrapperVersion=3.3.4
```





```text
# Maven
target/
target_*/

# Maven Wrapper (only-script mode needs no JAR)
.mvn/wrapper/maven-wrapper.jar

# IDE
.idea/
*.iml
*.ipr
*.iws
.project
.classpath
.settings/
.vscode/

# OS
.DS_Store
Thumbs.db

# Local secrets and overrides
.env
*.local
```


### 1.4 Der Infrastruktur-Test

Dieser Test prüft ausschließlich, dass JUnit wirklich ausgeführt wird. Er enthält keine
Fachlogik — genau das ist sein Zweck.


```java
package de.shiftfair;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BuildSmokeTest {

    @Test
    void junitIsExecuted() {
        assertEquals(2, 1 + 1);
    }
}
```


**Merksatz 2:** `assertThrows` macht das Ausbleiben einer Exception zum Testfehler. Ein
`try/catch` mit Assertion im `catch`-Block ist dagegen still grün, wenn nichts passiert.


---

## 2. Domänenmodellierung: Entität, Wert, Enum

### 2.1 Die Entscheidungsregel

| Frage | Antwort | Java-Mittel |
|---|---|---|
| Hat das Ding eine stabile Identität, die Änderungen überlebt? | ja | **Klasse** (Entität) |
| Ist es nur ein Wert, dessen Gleichheit aus allen Feldern folgt? | ja | **Record** (Value Object) |
| Ist es eine geschlossene Menge benannter Konstanten? | ja | **Enum** |

`Employee` ist eine Entität: Die UUID bleibt, während Lohn, Status und Qualifikationen
wechseln. `TimeInterval`, `Availability` und `ShiftDemand` sind Werte ohne Identität.
`EmploymentModel`, `EmploymentStatus`, `Qualification` und `VenueType` sind Enums.

**Merksatz 3:** `equals` über alle Felder ist bei einer Entität falsch — eine
Namenskorrektur würde sonst die Identität verändern.

### 2.2 Die Enums


```java
package de.shiftfair.employee;

/**
* Geschlossene Wertemenge für das Vertragsmodell.
* Ein Enum ist hier richtig: es gibt keine neuen Modelle zur Laufzeit.
*/
public enum EmploymentModel {
    MINIJOB,
    PART_TIME,
    FULL_TIME
}
```





```java
package de.shiftfair.employee;

/**
* Beschäftigungsstatus. Deaktivierung ändert diesen Wert, nicht die Identität.
*/
public enum EmploymentStatus {
    ACTIVE,
    INACTIVE
}
```





```java
package de.shiftfair.employee;

/**
 * Fähigkeit, eine Schichtrolle zu besetzen.
 * Bewusst getrennt von Systemberechtigungen (SHF-020).
 */
public enum Qualification {
    SERVICE,
    BAR,
    KITCHEN,
    CASHIER
}
```





### 2.3 Die Entität `Employee`

Der vollständige Quelltext zeigt: finales `id`, veränderbare Fachfelder, zentrale
Validierung in privaten Helfern, `EnumSet` intern, unveränderliche Sicht nach außen,
`equals`/`hashCode` nur über die ID und ein `toString()` ohne Personaldaten.


```java
package de.shiftfair.employee;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Mitarbeiter einer Gastronomie-Betriebes.
 *
 * Entität, kein Record: die UUID ist stabil, alle übrigen Werte dürfen sich
 * ändern.
 * Eine Wertgleichheit über alle Felder wäre falsch, weil eine Namenskorrektur
 * sonst die Identität verändern würde. Deshalb: equals/hashCode nur über die
 * ID.
 */
public class Employee {

    private final UUID id;
    private String firstName;
    private String lastName;
    private EmploymentModel employmentModel;
    private final EnumSet<Qualification> qualifications;
    private BigDecimal hourlyWage;
    private Duration weeklyContractTime;
    private boolean tipEntitled;
    private EmploymentStatus status;

    private Employee(Builder builder) {
        EmploymentStatus initialStatus = requirePresent(builder.status, "status");
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.firstName = requireNonBlank(builder.firstName, "firstName");
        this.lastName = requireNonBlank(builder.lastName, "lastName");
        this.employmentModel = requirePresent(builder.employmentModel, "employmentModel");
        this.qualifications = copyOf(builder.qualifications);
        this.hourlyWage = requireWage(builder.hourlyWage, initialStatus);
        this.weeklyContractTime = requireContractTime(builder.weeklyContractTime, initialStatus);
        this.tipEntitled = requirePresent(builder.tipEntitled, "tipEntitled");
        this.status = initialStatus;
    }

    public Employee(Employee copy) {
        this.id = copy.id;
        this.firstName = copy.firstName;
        this.lastName = copy.lastName;
        this.employmentModel = copy.employmentModel;
        this.qualifications = EnumSet.copyOf(copy.qualifications);
        this.hourlyWage = copy.hourlyWage;
        this.weeklyContractTime = copy.weeklyContractTime;
        this.tipEntitled = copy.tipEntitled;
        this.status = copy.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public EmploymentModel getEmploymentModel() {
        return employmentModel;
    }

    /** Unveränderliche Sicht, damit außen keine Invariante umgangen wird. */
    public Set<Qualification> getQualifications() {
        return Collections.unmodifiableSet(qualifications);
    }

    public BigDecimal getHourlyWage() {
        return hourlyWage;
    }

    public Duration getWeeklyContractTime() {
        return weeklyContractTime;
    }

    public boolean isTipEntitled() {
        return tipEntitled;
    }

    public EmploymentStatus getStatus() {
        return status;
    }

    public void setFirstName(String firstName) {
        this.firstName = requireNonBlank(firstName, "firstName");
    }

    public void setLastName(String lastName) {
        this.lastName = requireNonBlank(lastName, "lastName");
    }

    public void setEmploymentModel(EmploymentModel employmentModel) {
        this.employmentModel = requirePresent(employmentModel, "employmentModel");
    }

    public void setQualifications(Collection<Qualification> qualifications) {
        EnumSet<Qualification> copy = copyOf(qualifications);
        this.qualifications.clear();
        this.qualifications.addAll(copy);
    }

    public void setHourlyWage(BigDecimal hourlyWage) {
        this.hourlyWage = requireWage(hourlyWage, status);
    }

    public void setWeeklyContractTime(Duration weeklyContractTime) {
        this.weeklyContractTime = requireContractTime(weeklyContractTime, status);
    }

    public void setTipEntitled(boolean tipEntitled) {
        this.tipEntitled = tipEntitled;
    }

    /** Deaktivierung ist idempotent und löscht nichts. */
    public void deactivate() {
        this.status = EmploymentStatus.INACTIVE;
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " darf nicht null oder blank sein");
        }
        // Bewusst kein trim(): wir korrigieren Eingaben nicht stillschweigend.
        return value;
    }

    private static <T> T requirePresent(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " darf nicht null sein");
        }
        return value;
    }

    private static EnumSet<Qualification> copyOf(Collection<Qualification> source) {
        requirePresent(source, "qualifications");
        if (source.isEmpty()) {
            throw new IllegalArgumentException("qualifications muss mindestens eine enthalten");
        }
        EnumSet<Qualification> copy = EnumSet.noneOf(Qualification.class);
        for (Qualification qualification : source) {
            if (qualification == null) {
                throw new IllegalArgumentException("qualifications darf kein null enthalten");
            }
            copy.add(qualification);
        }
        return copy;
    }

    private static BigDecimal requireWage(BigDecimal wage, EmploymentStatus status) {
        if (wage == null) {
            throw new IllegalArgumentException("hourlyWage darf nicht null sein");
        }
        if (wage.signum() < 0) {
            throw new IllegalArgumentException("hourlyWage darf nicht negativ sein");
        }
        if (status == EmploymentStatus.ACTIVE && wage.signum() == 0) {
            throw new IllegalArgumentException("aktive Mitarbeiter benötigen positiven hourlyWage");
        }
        return wage;
    }

    private static Duration requireContractTime(Duration time, EmploymentStatus status) {
        if (time == null) {
            throw new IllegalArgumentException("weeklyContractTime darf nicht null sein");
        }
        if (time.isNegative()) {
            throw new IllegalArgumentException("weeklyContractTime darf nicht negativ sein");
        }
        if (status == EmploymentStatus.ACTIVE && time.isZero()) {
            throw new IllegalArgumentException("aktive Mitarbeiter benötigen positive weeklyContractTime");
        }
        return time;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Employee employee)) {
            return false;
        }
        return id.equals(employee.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Keine personenbezogenen Daten im String, damit nichts versehentlich geloggt
     * wird.
     */
    @Override
    public String toString() {
        return "Employee[id=" + id + ", status=" + status + "]";
    }

    /**
     * Erzeugt den Mitarbeiter in einem Schritt statt mit neun
     * Konstruktorparametern.
     * Validierung bleibt vollständig im Konstruktor, also in build().
     */
    public static final class Builder {

        private UUID id = UUID.randomUUID();
        private String firstName;
        private String lastName;
        private EmploymentModel employmentModel;
        private Collection<Qualification> qualifications;
        private BigDecimal hourlyWage;
        private Duration weeklyContractTime;
        private Boolean tipEntitled;
        private EmploymentStatus status = EmploymentStatus.ACTIVE;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder employmentModel(EmploymentModel employmentModel) {
            this.employmentModel = employmentModel;
            return this;
        }

        public Builder qualifications(Collection<Qualification> qualifications) {
            this.qualifications = qualifications;
            return this;
        }

        public Builder hourlyWage(BigDecimal hourlyWage) {
            this.hourlyWage = hourlyWage;
            return this;
        }

        public Builder weeklyContractTime(Duration weeklyContractTime) {
            this.weeklyContractTime = weeklyContractTime;
            return this;
        }

        public Builder tipEntitled(boolean tipEntitled) {
            this.tipEntitled = tipEntitled;
            return this;
        }

        public Builder status(EmploymentStatus status) {
            this.status = status;
            return this;
        }

        public Employee build() {
            return new Employee(this);
        }

    }

}
```


Wichtige Details:

- `requireNonBlank` prüft `null` und `isBlank()`, **ohne** zu trimmen. Stillschweigende
  Korrektur wäre gegen den Vertrag.
- `copyOf(qualifications)` erzeugt eine eigene `EnumSet`; eine externe Mutation kann die
  Invariante nicht umgehen.
- Aktive Mitarbeiter brauchen positiven Lohn und positive Vertragszeit; inaktive dürfen
  Nullwerte haben. Das ist eine **Übungsregel**, keine Rechtsaussage.
- `deactivate()` ist idempotent und löscht nichts.


---

## 3. Builder und Validierung

### 3.1 Warum ein Builder

Neun Konstruktorparameter sind unübersichtlich und verletzen Sonar `java:S107` (maximal
sieben). Der Builder macht jede Angabe benannt. Die Validierung bleibt vollständig im
Konstruktor, also in `build()` — nicht in den Builder-Setzern.

**Merksatz 4:** Feste Daten sind notwendig, aber nicht hinreichend. Testdaten müssen die
falsche Implementierung sichtbar machen.

### 3.2 Builder im Code

Der Builder ist im vorstehenden `Employee.java` vollständig enthalten (ab
`public static final class Builder`). Insbesondere:

- `id` wird vorbesetzt mit `UUID.randomUUID()`, kann aber überschrieben werden.
- `status` defaultet auf `ACTIVE`.
- `tipEntitled` ist ein `Boolean` und **muss** gesetzt werden — vergessen würde sonst
  stillschweigend „nicht berechtigt" bedeuten.
- `build()` delegiert an den privaten Konstruktor; dort liegt die Validierung.

### 3.3 Kapselung und `final` bei Abhängigkeiten

`EmployeeService` hält sein Repository als `private final`.

|Modifier|Schutz|
|---|---|
|`private`|kein anderer Typ kann das Feld lesen oder überschreiben|
|`final`|die Referenz kann nach der Konstruktion nicht umgebunden werden|

**Merksatz 5:** `private` schützt vor fremdem Zugriff, `final` vor späterem Umbinden.
`final` sichert aber nur die Referenz, nicht den Zustand des Objekts dahinter.


---

## 4. Personalbestand: Repository und Service

### 4.1 Schnittstelle


```java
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
```


### 4.2 In-Memory-Implementierung

Jeder Ausgabepfad liefert eine Kopie. `findAll()` sortiert nach der stabilen UUID und
gibt eine unveränderliche Momentaufnahme zurück. `deactivateEmployee()` mutiert die
Entität im Bestand, gibt aber ebenfalls eine Kopie zurück.


```java
package de.shiftfair.employee;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryEmployeeRepository implements EmployeeRepository {

    private final Map<UUID, Employee> employees = new HashMap<>();

    @Override
    public Collection<Employee> findAll() {
        return employees.values().stream()
                .sorted(Comparator.comparing(Employee::getId))
                .map(Employee::new)
                .toList();
    }

    @Override
    public Optional<Employee> findById(UUID id) {
        return Optional.ofNullable(employees.get(id))
                .map(Employee::new);
    }

    @Override
    public Optional<Employee> deactivateEmployee(UUID id) {
        Employee employee = employees.get(id);
        if (employee != null) {
            employee.deactivate();
            return Optional.of(employee).map(Employee::new);
        }
        return Optional.empty();
    }

    @Override
    public Employee save(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("employee darf nicht null sein");
        }

        Employee copy = new Employee(employee);
        employees.put(copy.getId(), copy);
        return new Employee(copy);
    }

    @Override
    public Optional<Employee> update(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("employee darf nicht null sein");
        }
        if (!employees.containsKey(employee.getId())) {
            return Optional.empty();
        }
        employees.put(employee.getId(), new Employee(employee));
        return Optional.of(new Employee(employees.get(employee.getId())));
    }
}
```


### 4.3 Service: Insert, Update, Lookup

`add` und `update` sind zwei Befehle mit **entgegengesetzten Vorbedingungen**. `update`
kopiert die Eingabe in den Bestand und die Rückgabe wieder heraus.


```java
package de.shiftfair.employee;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Collection<Employee> getAllEmployees() {
        return Collections.unmodifiableCollection(employeeRepository.findAll());
    }

    public Employee getEmployeeById(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));
    }

    public Optional<Employee> deactivateEmployee(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee id cannot be null.");
        }
        return employeeRepository.deactivateEmployee(id);
    }

    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        if (employeeRepository.findById(employee.getId()).isPresent()) {
            throw new IllegalArgumentException("Employee with id " + employee.getId() + " already exists.");
        }
        employeeRepository.save(employee);
    }

    public Employee updateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null.");
        }
        return employeeRepository.update(employee)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found with id: " + employee.getId()));
    }
}
```


**Merksatz 6:** Insert und Update sind zwei Befehle. „bereits vorhanden" und
„nicht gefunden" sind verschiedene Fehler mit verschiedenen Ursachen.

### 4.4 Vollständiger Servicetest


```java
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
```


Der Test deckt: Erfolgsfall, Duplikat, leeren Bestand, unbekannte ID bei Suche und
Deaktivierung, Deaktivierung im Bestand, Sortierung, Unveränderbarkeit, Momentaufnahme,
Kopien in beide Richtungen und Update.

**Merksatz 7:** `unmodifiableList` schützt den Behälter, nicht den Inhalt. Wer
veränderbare Entitäten nach außen gibt, muss auch die Elemente kopieren.


---

## 5. Zeit: Instant, Ortszeit und halboffene Intervalle

### 5.1 Begriffsklärung

| Typ | Bedeutung |
|---|---|
| `Instant` | eindeutiger Zeitpunkt auf der Weltzeitlinie |
| `LocalDateTime` | Uhrzeit ohne Zone — für wiederkehrende Regeln wie Öffnungszeiten |
| `ZoneId` | regionale Zeitregeln inklusive Sommerzeit |
| `ZonedDateTime` | Kombination, aber mit gefährlichen Defaults bei DST |
| `Duration` | echte Dauer zwischen zwei Zeitpunkten |

**Merksatz 8:** `Instant` ist eindeutig, aber „dumm": Er weiß nicht, ob seine lokale
Quelle doppelt oder nicht-existent war. Validiere **vor** der Umrechnung.

### 5.2 Das Intervall — vollständiger Quelltext


```java
package de.shiftfair.time;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;
import java.util.List;

public record TimeInterval(Instant start, Instant end) {

    /** Wie eine doppelte Ortszeit aufgeloest wird. Lücken werden immer abgelehnt. */
    public enum AmbiguousResolution {
        REJECT,
        EARLIER,
        LATER
    }

    public static TimeInterval of(LocalDateTime start,
                                  LocalDateTime end,
                                  ZoneId zone,
                                  AmbiguousResolution resolution) {
        if (start == null || end == null || zone == null || resolution == null) {
            throw new IllegalArgumentException("start, end, zone and resolution must not be null");
        }
        Instant startInstant = resolve(start, zone, resolution, "start");
        Instant endInstant = resolve(end, zone, resolution, "end");
        return new TimeInterval(startInstant, endInstant);
    }

    private static Instant resolve(LocalDateTime local,
                                   ZoneId zone,
                                   AmbiguousResolution resolution,
                                   String label) {
        ZoneRules rules = zone.getRules();
        List<ZoneOffset> offsets = rules.getValidOffsets(local);
        if (offsets.isEmpty()) {
            throw new IllegalArgumentException(label + " liegt in einer Sommerzeitlücke: " + local);
        }
        if (offsets.size() == 1) {
            return local.toInstant(offsets.get(0));
        }
        if (resolution == AmbiguousResolution.REJECT) {
            throw new IllegalArgumentException(label + " ist eine doppelte Ortszeit: " + local);
        }
        int index = resolution == AmbiguousResolution.EARLIER ? 0 : offsets.size() - 1;
        return local.toInstant(offsets.get(index));
    }

    public TimeInterval {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end intervals cannot be null.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("End must be strictly after start.");
        }
    }

    public boolean overlaps(TimeInterval other) {
        if (other == null) {
            throw new IllegalArgumentException("Other TimeInterval cannot be null.");
        }

        return this.start.isBefore(other.end) && other.start.isBefore(this.end);
    }

    public Duration getDuration() {
        return Duration.between(start, end);
    }

    public boolean contains(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("Instant cannot be null.");
        }

        return !instant.isBefore(start) && instant.isBefore(end);
    }

    /** Ob ein anderes Intervall vollständig in diesem liegt — inklusive der Grenzen. */
    public boolean contains(TimeInterval other) {
        if (other == null) {
            throw new IllegalArgumentException("TimeInterval cannot be null.");
        }

        return !other.start.isBefore(start) && !other.end.isAfter(end);
    }

}
```


Die kritischen Regeln:

- `[start, end)` — unten inklusiv, oben exklusiv (`contains`).
- Überlappung nur bei **strengem** `<` auf beiden Seiten (`overlaps`).
- Lücken werden immer abgelehnt; doppelte Zeiten nur mit expliziter Auflösung.
- `getValidOffsets(...)` liefert 0, 1 oder 2 Offset — drei Fälle, die behandelt werden müssen.

**Merksatz 9:** `ZonedDateTime.of(...)` verschiebt Lücken stillschweigend und wählt bei
doppelten Zeiten den früheren Offset. Das verbietet der Vertrag.

### 5.3 DST-Tests als Nachweis


```java
package de.shiftfair.time;

import static de.shiftfair.time.TimeInterval.AmbiguousResolution.EARLIER;
import static de.shiftfair.time.TimeInterval.AmbiguousResolution.LATER;
import static de.shiftfair.time.TimeInterval.AmbiguousResolution.REJECT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Ortszeit + ZoneId → Instant, inklusive Sommerzeitlücke und doppelter Zeit. */
@DisplayName("Zeitintervall – Sommerzeit")
class TimeIntervalDstTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    @Test
    @DisplayName("Ortszeit in der Sommerzeitlücke wird abgelehnt")
    void localTimeInDstGapIsRejected() {
        LocalDateTime gap = LocalDateTime.of(2026, 3, 29, 2, 30);
        assertThrows(IllegalArgumentException.class,
                () -> TimeInterval.of(gap, gap.plusHours(1), BERLIN, REJECT));
    }

    @Test
    @DisplayName("doppelte Ortszeit wird ohne Auflösung abgelehnt")
    void ambiguousLocalTimeIsRejectedWithoutResolution() {
        LocalDateTime ambiguous = LocalDateTime.of(2026, 10, 25, 2, 30);
        assertThrows(IllegalArgumentException.class,
                () -> TimeInterval.of(ambiguous, ambiguous.plusMinutes(30), BERLIN, REJECT));
    }

    @Test
    @DisplayName("doppelte Ortszeit wird mit frühem oder spätem Offset aufgelöst")
    void ambiguousLocalTimeIsResolvedExplicitly() {
        LocalDateTime ambiguous = LocalDateTime.of(2026, 10, 25, 2, 30);
        LocalDateTime end = ambiguous.plusMinutes(30);

        TimeInterval earlier = TimeInterval.of(ambiguous, end, BERLIN, EARLIER);
        TimeInterval later = TimeInterval.of(ambiguous, end, BERLIN, LATER);

        assertNotEquals(earlier.start(), later.start());
        assertEquals(Instant.parse("2026-10-25T00:30:00Z"), earlier.start());
        assertEquals(Instant.parse("2026-10-25T01:30:00Z"), later.start());
    }

    @Test
    @DisplayName("normale Winterzeit wird korrekt nach UTC umgerechnet")
    void normalWinterTimeIsConverted() {
        TimeInterval interval = TimeInterval.of(
                LocalDateTime.of(2026, 12, 7, 10, 0),
                LocalDateTime.of(2026, 12, 7, 12, 0),
                BERLIN,
                REJECT);

        assertEquals(Instant.parse("2026-12-07T09:00:00Z"), interval.start());
        assertEquals(Duration.ofHours(2), interval.getDuration());
    }
}
```


**Merksatz 10:** In `[start, end)` ist die untere Grenze drin und die obere draußen. Jede
Formel mit `<= end` ist für halboffene Intervalle falsch.


---

## 6. Verfügbarkeit und Schichtbedarf

### 6.1 Gespeicherte Fakten vs. abgeleitete Sichten

| Ding | gespeichert? |
|---|---|
| Verfügbarkeit eines Mitarbeiters | ja |
| Bedarf für Rolle + Intervall | ja |
| „Mitarbeiter, die Service können" | nein — Abfrage |
| „Schichten, auf die jemand kann" | nein — Abfrage |

Eine gespeicherte abgeleitete Liste wäre ein zweiter Datenbestand, der veralten kann
(DRY).

### 6.2 Die Wertobjekte


```java
package de.shiftfair.planning;

import java.util.UUID;

import de.shiftfair.time.TimeInterval;

/** Zeitfenster, in dem eine bestimmte Person eingeplant werden kann. */
public record Availability(UUID employeeId, TimeInterval interval) {

    public Availability {
        if (employeeId == null || interval == null) {
            throw new IllegalArgumentException("employeeId and interval must not be null");
        }
    }
}
```





```java
package de.shiftfair.planning;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/** Bedarf: für eine Rolle werden im Zeitintervall n Personen benötigt. */
public record ShiftDemand(TimeInterval interval, Qualification role, int requiredCount) {

    public ShiftDemand {
        if (interval == null || role == null) {
            throw new IllegalArgumentException("interval and role must not be null");
        }
        if (requiredCount <= 0) {
            throw new IllegalArgumentException("requiredCount must be positive");
        }
    }
}
```


### 6.3 Register


```java
package de.shiftfair.planning;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** In-memory Bestand von Verfügbarkeiten, gruppiert nach Mitarbeiter. */
public class AvailabilityRegistry {

    private final Map<UUID, List<Availability>> byEmployee = new HashMap<>();

    public void add(Availability availability) {
        if (availability == null) {
            throw new IllegalArgumentException("availability must not be null");
        }
        List<Availability> existing = byEmployee.computeIfAbsent(
                availability.employeeId(), id -> new ArrayList<>());
        for (Availability candidate : existing) {
            if (candidate.interval().overlaps(availability.interval())) {
                throw new IllegalArgumentException(
                        "overlapping availability for employee " + availability.employeeId());
            }
        }
        existing.add(availability);
    }

    /** Unbekannte Mitarbeiter liefern eine leere, unveränderliche Liste. */
    public List<Availability> findByEmployee(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("employeeId must not be null");
        }
        return byEmployee.getOrDefault(employeeId, List.of()).stream()
                .sorted(Comparator.comparing(a -> a.interval().start()))
                .toList();
    }

    public List<Availability> findAll() {
        return byEmployee.values().stream()
                .flatMap(List::stream)
                .sorted(Comparator.comparing(Availability::employeeId)
                        .thenComparing(a -> a.interval().start()))
                .toList();
    }
}
```





```java
package de.shiftfair.planning;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/** In-memory Bestand von Schichtbedarf, abfragbar pro Zeitpunkt und Rolle. */
public class DemandRegistry {

    private final List<ShiftDemand> demands = new ArrayList<>();

    public void add(ShiftDemand demand) {
        if (demand == null) {
            throw new IllegalArgumentException("demand must not be null");
        }
        demands.add(demand);
    }

    /** Anzahl pro Rolle zu einem Zeitpunkt — Rolle ist der Schlüssel, kein Listenindex. */
    public Map<Qualification, Integer> countsAt(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("instant must not be null");
        }
        EnumMap<Qualification, Integer> counts = new EnumMap<>(Qualification.class);
        for (ShiftDemand demand : demands) {
            if (demand.interval().contains(instant)) {
                counts.merge(demand.role(), demand.requiredCount(), Integer::sum);
            }
        }
        return Collections.unmodifiableMap(counts);
    }

    public int requiredCount(Qualification role, Instant instant) {
        if (role == null) {
            throw new IllegalArgumentException("role must not be null");
        }
        return countsAt(instant).getOrDefault(role, 0);
    }

    public List<ShiftDemand> findAll() {
        return demands.stream()
                .sorted(Comparator.comparing((ShiftDemand d) -> d.interval().start())
                        .thenComparing(ShiftDemand::role))
                .toList();
    }
}
```


`EnumMap` ist die Antwort auf „Anzahl pro Rolle": Die Rolle ist der **Schlüssel**, nicht
die Position in einer Liste. Eine fehlende Rolle heißt „kein Bedarf", nicht „0".

**Merksatz 11:** Überlappung ist ein Werkzeug, kein Verbot. Sie gilt **pro Person**; über
Personen hinweg ist Überlappung die erwartete Abdeckung des Bedarfs.


---

## 7. Bedarfsermittlung, Events und Reservierungen

### 7.1 Vier Ebenen

| Ebene | Beispiel | Charakter |
|---|---|---|
| Fakt | Kapazität 120, Küche vorhanden | dauerhaft gegeben |
| Tages-Tatsache | Konzert am 7.12., 120 Tickets | an ein Datum gebunden |
| Prognose | 108 erwartete Gäste nach 10 % No-Show | Schätzung |
| Ableitung | SERVICE 4, KÜCHE 2 | Ergebnis einer Regel |

Kapazität kommt **nicht** aus dem Betriebstyp — der Typ bestimmt nur den Rollenmix.

### 7.2 Location, Öffnungszeiten, Event


```java
package de.shiftfair.operation;

/** Geschlossene Wertemenge für die Art der Location. */
public enum VenueType {
    RESTAURANT,
    BAR,
    PUB
}
```





```java
package de.shiftfair.operation;

import java.time.ZoneId;

/** Stammdaten einer Location. Kapazität ist gegeben, nicht aus dem Typ abgeleitet. */
public record Location(VenueType type,
                       int capacity,
                       boolean kitchenAvailable,
                       boolean liveMusicPossible,
                       ZoneId zone) {

    public Location {
        if (type == null || zone == null) {
            throw new IllegalArgumentException("type and zone must not be null");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
    }
}
```





```java
package de.shiftfair.operation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import de.shiftfair.time.TimeInterval;

/** Wiederkehrendes Zeitfenster pro Wochentag; Ende liegt immer am selben Tag. */
public record OpeningHours(DayOfWeek dayOfWeek, LocalTime start, LocalTime end) {

    public OpeningHours {
        if (dayOfWeek == null || start == null || end == null) {
            throw new IllegalArgumentException("dayOfWeek, start and end must not be null");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("end must be strictly after start");
        }
    }

    /** Explizites Datum + Zone erzeugen den eindeutigen Zeitpunkt (DST wird geprüft). */
    public TimeInterval intervalFor(LocalDate date, ZoneId zone) {
        if (date == null || zone == null) {
            throw new IllegalArgumentException("date and zone must not be null");
        }
        return TimeInterval.of(date.atTime(start), date.atTime(end), zone,
                TimeInterval.AmbiguousResolution.REJECT);
    }
}
```





```java
package de.shiftfair.operation;

import java.time.LocalDate;

import de.shiftfair.time.TimeInterval;

/**
* Tages-Tatsache mit eigenem Zeitfenster.
* Prognosequelle ist entweder eine Reservierung, ein Ticketverkauf oder freier Eintritt.
*/
public record Event(LocalDate date,
                    TimeInterval interval,
                    boolean liveMusic,
                    boolean freeEntry,
                    int ticketsSold,
                    int reservedGuests) {

    /** Kompakte Form für Events ohne Reservierung. */
    public Event(LocalDate date, TimeInterval interval, boolean liveMusic,
                 boolean freeEntry, int ticketsSold) {
        this(date, interval, liveMusic, freeEntry, ticketsSold, 0);
    }

    public Event {
        if (date == null || interval == null) {
            throw new IllegalArgumentException("date and interval must not be null");
        }
        if (ticketsSold < 0 || reservedGuests < 0) {
            throw new IllegalArgumentException("guest counts must not be negative");
        }
        if (freeEntry && ticketsSold > 0) {
            throw new IllegalArgumentException("free entry must not have sold tickets");
        }
        if (ticketsSold > 0 && reservedGuests > 0) {
            throw new IllegalArgumentException("tickets and reservations are ambiguous — choose one");
        }
    }
}
```





### 7.3 Austauschbare Regeln


```java
package de.shiftfair.operation;

/** Austauschbare Beispielregel: aus Tickets eine erwartete Gästezahl schätzen. */
public interface AttendanceForecast {

    int expectedGuests(Event event, int capacity);
}
```





```java
package de.shiftfair.operation;

/** Einfache Beispielregel: ein fester Prozentsatz der Tickets erscheint nicht. */
public record NoShowForecast(int noShowPercent) implements AttendanceForecast {

    public NoShowForecast {
        if (noShowPercent < 0 || noShowPercent > 100) {
            throw new IllegalArgumentException("noShowPercent must be between 0 and 100");
        }
    }

    @Override
    public int expectedGuests(Event event, int capacity) {
        if (event == null || event.freeEntry()) {
            return 0;
        }
        int kept = event.ticketsSold() * (100 - noShowPercent) / 100;
        return Math.min(capacity, kept);
    }
}
```





```java
package de.shiftfair.operation;

import java.util.Map;

import de.shiftfair.employee.Qualification;

/** Austauschbare Beispielregel: aus erwarteten Gästen Rollen und Anzahlen ableiten. */
public interface StaffingPolicy {

    Map<Qualification, Integer> requiredRoles(Location location, int expectedGuests);
}
```





```java
package de.shiftfair.operation;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import de.shiftfair.employee.Qualification;

/** Konfigurierbare Beispielwerte — keine Rechts- oder Tarifregel. */
public final class SimpleStaffingPolicy implements StaffingPolicy {

    private static final int GUESTS_PER_SERVICE = 25;
    private static final int GUESTS_PER_KITCHEN = 40;
    private static final int GUESTS_PER_BAR = 30;

    @Override
    public Map<Qualification, Integer> requiredRoles(Location location, int expectedGuests) {
        if (location == null) {
            throw new IllegalArgumentException("location must not be null");
        }
        if (expectedGuests < 0) {
            throw new IllegalArgumentException("expectedGuests must not be negative");
        }
        EnumMap<Qualification, Integer> roles = new EnumMap<>(Qualification.class);
        roles.put(Qualification.SERVICE, Math.max(1, expectedGuests / GUESTS_PER_SERVICE));
        if (location.kitchenAvailable()) {
            roles.put(Qualification.KITCHEN, Math.max(1, expectedGuests / GUESTS_PER_KITCHEN));
        }
        if (location.type() == VenueType.BAR || location.type() == VenueType.PUB) {
            roles.put(Qualification.BAR, Math.max(1, expectedGuests / GUESTS_PER_BAR));
        }
        return Collections.unmodifiableMap(roles);
    }
}
```





### 7.4 Ableitung und Segmentierung

Mehrere Events pro Tag sind erlaubt, wenn sie sich nicht überlappen. Das Öffnungsfenster
wird in Segmente zerlegt; jedes Segment bekommt eine eigene Prognose. Reservierung hat
Vorrang vor Ticketverkauf, Ticketverkauf vor freiem Eintritt.


```java
package de.shiftfair.operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import de.shiftfair.employee.Qualification;
import de.shiftfair.planning.ShiftDemand;
import de.shiftfair.time.TimeInterval;

/**
* Ableitungsregel: Location + Öffnungszeiten + Betriebstage + optionale Events
* ergeben Bedarf. Mehrere Events pro Tag werden in Segmente zerlegt; Reservierung,
* Ticketverkauf und freier Eintritt sind priorisierte Prognosequellen.
* Die Regeln sind austauschbar und bewusst Beispiele.
*/
public class DemandDerivation {

    private record Segment(TimeInterval interval, Event event) {
    }

    public List<ShiftDemand> derive(Location location,
                                    Collection<OpeningHours> openingHours,
                                    Collection<LocalDate> operatingDays,
                                    Collection<Event> events,
                                    AttendanceForecast forecast,
                                    StaffingPolicy staffing) {
        validateInputs(location, openingHours, operatingDays, events, forecast, staffing);

        List<ShiftDemand> result = new ArrayList<>();
        for (LocalDate day : operatingDays) {
            List<Event> dayEvents = events.stream()
                    .filter(e -> e.date().equals(day))
                    .sorted(Comparator.comparing(e -> e.interval().start()))
                    .toList();
            validateEvents(dayEvents, day, location);

            for (OpeningHours hours : openingHours) {
                if (hours.dayOfWeek() != day.getDayOfWeek()) {
                    continue;
                }
                TimeInterval window = hours.intervalFor(day, location.zone());
                for (Segment segment : segments(window, dayEvents)) {
                    int guests = expectedGuests(location, segment.event(), forecast);
                    Map<Qualification, Integer> roles = staffing.requiredRoles(location, guests);
                    for (Map.Entry<Qualification, Integer> entry : roles.entrySet()) {
                        result.add(new ShiftDemand(segment.interval(), entry.getKey(), entry.getValue()));
                    }
                }
            }
        }
        return List.copyOf(result);
    }

    private static void validateInputs(Location location,
                                       Collection<OpeningHours> openingHours,
                                       Collection<LocalDate> operatingDays,
                                       Collection<Event> events,
                                       AttendanceForecast forecast,
                                       StaffingPolicy staffing) {
        if (location == null || openingHours == null || operatingDays == null
                || events == null || forecast == null || staffing == null) {
            throw new IllegalArgumentException("all inputs must not be null");
        }
        for (OpeningHours hours : openingHours) {
            if (hours == null) {
                throw new IllegalArgumentException("openingHours must not contain null");
            }
        }
        for (LocalDate day : operatingDays) {
            if (day == null) {
                throw new IllegalArgumentException("operatingDays must not contain null");
            }
        }
        for (Event event : events) {
            if (event == null) {
                throw new IllegalArgumentException("events must not contain null");
            }
        }
    }

    private static void validateEvents(List<Event> dayEvents, LocalDate day, Location location) {
        for (Event event : dayEvents) {
            if (!event.freeEntry() && event.ticketsSold() > location.capacity()) {
                throw new IllegalArgumentException("ticketsSold exceeds capacity on " + day);
            }
            if (event.reservedGuests() > location.capacity()) {
                throw new IllegalArgumentException("reservedGuests exceeds capacity on " + day);
            }
        }
        for (int i = 0; i < dayEvents.size(); i++) {
            for (int j = i + 1; j < dayEvents.size(); j++) {
                if (dayEvents.get(i).interval().overlaps(dayEvents.get(j).interval())) {
                    throw new IllegalArgumentException("overlapping events on " + day);
                }
            }
        }
    }

    /** Zerlegt ein Öffnungsfenster in Segmente ohne Event und Segmente mit genau einem Event. */
    private static List<Segment> segments(TimeInterval window, List<Event> dayEvents) {
        List<Event> relevant = dayEvents.stream()
                .filter(e -> e.interval().overlaps(window))
                .toList();
        for (Event event : relevant) {
            if (event.interval().start().isBefore(window.start())
                    || event.interval().end().isAfter(window.end())) {
                throw new IllegalArgumentException("event outside opening hours: " + event.date());
            }
        }

        List<Segment> result = new ArrayList<>();
        Instant cursor = window.start();
        for (Event event : relevant) {
            if (event.interval().start().isAfter(cursor)) {
                result.add(new Segment(new TimeInterval(cursor, event.interval().start()), null));
            }
            result.add(new Segment(event.interval(), event));
            cursor = event.interval().end();
        }
        if (cursor.isBefore(window.end())) {
            result.add(new Segment(new TimeInterval(cursor, window.end()), null));
        }
        return result;
    }

    /** Reservierung > Ticketprognose > freier Eintritt/kein Event = Beispielannahme halbe Kapazität. */
    private static int expectedGuests(Location location, Event event, AttendanceForecast forecast) {
        if (event == null) {
            return defaultGuests(location);
        }
        if (event.reservedGuests() > 0) {
            return event.reservedGuests();
        }
        if (event.freeEntry()) {
            return defaultGuests(location);
        }
        return forecast.expectedGuests(event, location.capacity());
    }

    private static int defaultGuests(Location location) {
        return Math.min(location.capacity(), Math.max(1, location.capacity() / 2));
    }
}
```


**Merksatz 12:** Wenn ein Modell einen ganz normalen Fall ablehnen muss, ist meist das
Modell zu arm — nicht die Fachwelt falsch.

**Merksatz 13:** Reservierung, Ticketverkauf und freier Eintritt sind drei Wege, dieselbe
Frage zu beantworten: *Wie viele Gäste werden erwartet?* Alle drei sind Prognosen — keine
davon ist ein Abrechnungsfakt.

### 7.5 Ableitungstest vollständig


```java
package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.BAR;
import static de.shiftfair.operation.OperationTestData.CONCERT;
import static de.shiftfair.operation.OperationTestData.LONG_EVENT;
import static de.shiftfair.operation.OperationTestData.MONDAY;
import static de.shiftfair.operation.OperationTestData.MONDAY_EVENING;
import static de.shiftfair.operation.OperationTestData.OUTSIDE;
import static de.shiftfair.operation.OperationTestData.QUIZ;
import static de.shiftfair.operation.OperationTestData.RESTAURANT;
import static de.shiftfair.operation.OperationTestData.RESERVATION;
import static de.shiftfair.operation.OperationTestData.THURSDAY;
import static de.shiftfair.operation.OperationTestData.THURSDAY_EVENING;
import static de.shiftfair.operation.OperationTestData.TUESDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;
import de.shiftfair.planning.ShiftDemand;
import de.shiftfair.time.TimeInterval;

@DisplayName("Bedarfsableitung")
class DemandDerivationTest {

    private static List<ShiftDemand> derive(Location location,
                                            Collection<LocalDate> days,
                                            Collection<Event> events,
                                            AttendanceForecast forecast) {
        return deriveWithHours(List.of(MONDAY_EVENING), location, days, events, forecast);
    }

    private static List<ShiftDemand> deriveWithHours(Collection<OpeningHours> hours,
                                                     Location location,
                                                     Collection<LocalDate> days,
                                                     Collection<Event> events,
                                                     AttendanceForecast forecast) {
        return new DemandDerivation().derive(location, hours, days, events,
                forecast, new SimpleStaffingPolicy());
    }

    private static int serviceCountIn(List<ShiftDemand> demands, TimeInterval interval) {
        return countIn(demands, Qualification.SERVICE, interval);
    }

    private static int countIn(List<ShiftDemand> demands, Qualification role, TimeInterval interval) {
        return demands.stream()
                .filter(d -> d.role() == role && d.interval().equals(interval))
                .mapToInt(ShiftDemand::requiredCount)
                .sum();
    }

    private static int countFor(List<ShiftDemand> demands, Qualification role) {
        return demands.stream()
                .filter(d -> d.role() == role)
                .mapToInt(ShiftDemand::requiredCount)
                .sum();
    }

    @Test
    @DisplayName("geschlossener Tag erzeugt keinen Bedarf")
    void closedDayProducesNoDemand() {
        assertTrue(derive(RESTAURANT, List.of(TUESDAY), List.of(), new NoShowForecast(10)).isEmpty());
    }

    @Test
    @DisplayName("Restaurant mit Küche erzeugt SERVICE und KÜCHE")
    void restaurantDerivesServiceAndKitchen() {
        List<ShiftDemand> demands = derive(RESTAURANT, List.of(MONDAY), List.of(), new NoShowForecast(10));
        assertAll(
                () -> assertEquals(2, countFor(demands, Qualification.SERVICE)),
                () -> assertEquals(1, countFor(demands, Qualification.KITCHEN)),
                () -> assertEquals(0, countFor(demands, Qualification.BAR))
        );
    }

    @Test
    @DisplayName("Bar ohne Küche erzeugt keinen KÜCHE-Bedarf")
    void barWithoutKitchenHasNoKitchenDemand() {
        List<ShiftDemand> demands = derive(BAR, List.of(MONDAY), List.of(), new NoShowForecast(10));
        assertAll(
                () -> assertEquals(2, countFor(demands, Qualification.SERVICE)),
                () -> assertEquals(2, countFor(demands, Qualification.BAR)),
                () -> assertEquals(0, countFor(demands, Qualification.KITCHEN))
        );
    }

    @Test
    @DisplayName("No-Shows reduzieren den abgeleiteten Bedarf")
    void noShowsReduceDemand() {
        Event tickets = new Event(MONDAY, CONCERT, true, false, 120);
        List<ShiftDemand> withNoShows = derive(RESTAURANT, List.of(MONDAY),
                List.of(tickets), new NoShowForecast(10));
        List<ShiftDemand> withoutNoShows = derive(RESTAURANT, List.of(MONDAY),
                List.of(tickets), new NoShowForecast(0));
        assertAll(
                () -> assertEquals(4, countIn(withNoShows, Qualification.SERVICE, CONCERT)),
                () -> assertEquals(2, countIn(withNoShows, Qualification.KITCHEN, CONCERT)),
                () -> assertEquals(3, countIn(withoutNoShows, Qualification.KITCHEN, CONCERT))
        );
    }

    @Test
    @DisplayName("mehr Tickets als Plätze werden abgelehnt")
    void ticketsAboveCapacityAreRejected() {
        Event tooMany = new Event(MONDAY, CONCERT, true, false, 200);
        assertThrows(IllegalArgumentException.class,
                () -> derive(RESTAURANT, List.of(MONDAY), List.of(tooMany), new NoShowForecast(10)));
    }

    @Test
    @DisplayName("null-Eingaben und null-Elemente werden abgelehnt")
    void invalidInputsAreRejected() {
        DemandDerivation derivation = new DemandDerivation();
        AttendanceForecast forecast = new NoShowForecast(10);
        StaffingPolicy staffing = new SimpleStaffingPolicy();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(null, List.of(MONDAY_EVENING), List.of(MONDAY),
                                List.of(), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, Arrays.asList((OpeningHours) null),
                                List.of(MONDAY), List.of(), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING),
                                Arrays.asList((LocalDate) null), List.of(), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING), List.of(MONDAY),
                                Arrays.asList((Event) null), forecast, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING), List.of(MONDAY),
                                List.of(), null, staffing)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> derivation.derive(RESTAURANT, List.of(MONDAY_EVENING), List.of(MONDAY),
                                List.of(), forecast, null))
        );
    }

    @Test
    @DisplayName("gleiche Eingaben liefern gleichen Bedarf, die Ausgabe ist unveränderlich")
    void derivationIsDeterministicAndUnmodifiable() {
        List<ShiftDemand> first = derive(RESTAURANT, List.of(MONDAY), List.of(), new NoShowForecast(10));
        List<ShiftDemand> second = derive(RESTAURANT, List.of(MONDAY), List.of(), new NoShowForecast(10));
        assertAll(
                () -> assertEquals(first, second),
                () -> assertThrows(UnsupportedOperationException.class, first::clear)
        );
    }

    @Test
    @DisplayName("zwei nicht überlappende Events pro Tag erzeugen getrennte Segmente")
    void multipleEventsPerDayAreSegmented() {
        Event concert = new Event(MONDAY, CONCERT, true, false, 120);
        Event quiz = new Event(MONDAY, QUIZ, false, true, 0);

        List<ShiftDemand> demands = derive(RESTAURANT, List.of(MONDAY),
                List.of(concert, quiz), new NoShowForecast(10));

        assertAll(
                () -> assertEquals(4, serviceCountIn(demands, CONCERT)),
                () -> assertEquals(2, serviceCountIn(demands, QUIZ))
        );
    }

    @Test
    @DisplayName("überlappende Events werden abgelehnt")
    void overlappingEventsAreRejected() {
        Event concert = new Event(MONDAY, CONCERT, true, false, 120);
        Event longEvent = new Event(MONDAY, LONG_EVENT, true, true, 0);
        assertThrows(IllegalArgumentException.class,
                () -> derive(RESTAURANT, List.of(MONDAY), List.of(concert, longEvent),
                        new NoShowForecast(10)));
    }

    @Test
    @DisplayName("Event außerhalb der Öffnungszeiten wird abgelehnt")
    void eventOutsideOpeningHoursIsRejected() {
        Event early = new Event(MONDAY, OUTSIDE, true, true, 0);
        assertThrows(IllegalArgumentException.class,
                () -> derive(RESTAURANT, List.of(MONDAY), List.of(early), new NoShowForecast(10)));
    }

    @Test
    @DisplayName("Reservierung bestimmt den Bedarf ohne Ticketverkauf")
    void reservationDrivesDemand() {
        Event birthday = new Event(THURSDAY, RESERVATION, false, true, 0, 20);
        List<ShiftDemand> demands = deriveWithHours(List.of(THURSDAY_EVENING), RESTAURANT,
                List.of(THURSDAY), List.of(birthday), new NoShowForecast(10));

        assertAll(
                () -> assertEquals(1, serviceCountIn(demands, RESERVATION)),
                () -> assertEquals(1, demands.stream()
                        .filter(d -> d.role() == Qualification.KITCHEN).count())
        );
    }

    @Test
    @DisplayName("Reservierung über Kapazität und gemischte Prognosen werden abgelehnt")
    void invalidReservationsAreRejected() {
        Event tooMany = new Event(THURSDAY, RESERVATION, false, true, 0, 200);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> deriveWithHours(List.of(THURSDAY_EVENING), RESTAURANT,
                                List.of(THURSDAY), List.of(tooMany), new NoShowForecast(10))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Event(THURSDAY, RESERVATION, true, false, 100, 20)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Event(THURSDAY, RESERVATION, false, true, 0, -1))
        );
    }
}
```


Nach der Segmentierung muss eine Assertion das konkrete Segment benennen — nicht über
alle Segmente summieren. Genau diesen Fehler hatten wir in `noShowsReduceDemand`.


---

## 8. Testmethodik als Spezifikation

### 8.1 Die fünf Regeln

1. **Rot-Wenn-Test:** Wenn die gerade gemachte Änderung zurückgenommen wird, *muss* der
   Test rot werden.
2. **Ein Aufruf im Lambda:** In `assertThrows` steht genau der Aufruf, der die Exception
   werfen soll (`java:S5778`).
3. **Unterscheidbare Daten:** Feste Werte allein genügen nicht — die alte Implementierung
   muss ein anderes Ergebnis liefern.
4. **Ebene treffen:** Kapselung direkt an der geänderten Klasse testen, nicht nur über eine
   Hülle, die dieselbe Garantie schon liefert.
5. **Zwei Seiten der Unveränderlichkeit:** Struktur (`clear()` wirft) und Zeit (alte
   Ausgabe bleibt) getrennt prüfen.

### 8.2 Parametrisierte Namens Tests


```java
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
```


### 8.3 Wertgleichheit und Grenzfälle


```java
package de.shiftfair.time;

import static de.shiftfair.time.TimeInterval.AmbiguousResolution.REJECT;
import static de.shiftfair.time.TimeIntervalTestData.T10;
import static de.shiftfair.time.TimeIntervalTestData.T12;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Erzeugung und Grenzwerte des halboffenen Intervalls. */
@DisplayName("Zeitintervall – Erzeugung")
class TimeIntervalCreationTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    @Test
    @DisplayName("null-Parameter der Ortszeit-Erzeugung werden abgelehnt")
    void nullParametersOfFactoryAreRejected() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 7, 10, 0);
        LocalDateTime end = start.plusHours(2);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(null, end, BERLIN, REJECT)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(start, null, BERLIN, REJECT)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(start, end, null, REJECT)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> TimeInterval.of(start, end, BERLIN, null))
        );
    }

    @Test
    @DisplayName("null-Grenzen werden abgelehnt")
    void nullBoundariesAreRejected() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TimeInterval(null, T12)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new TimeInterval(T10, null))
        );
    }

    @Test
    @DisplayName("gleiche Grenzen werden abgelehnt")
    void equalBoundariesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TimeInterval(T10, T10));
    }

    @Test
    @DisplayName("Ende vor Beginn wird abgelehnt")
    void reversedBoundariesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TimeInterval(T12, T10));
    }

    @Test
    @DisplayName("gültiges Intervall liefert die echte Dauer")
    void validIntervalHasDuration() {
        assertEquals(Duration.ofHours(2), new TimeInterval(T10, T12).getDuration());
    }
}
```


**Merksatz 14:** Ein Test ohne eigenen Erwartungswert ist ein Kommentar mit `assertTrue`.
**Merksatz 15:** Auch Testdaten müssen die Invariante erfüllen, die der Test prüfen will.


---

## 9. Review, Abnahme und Git-Flow

### 9.1 Findings nach Schwere

| Schwere | Bedeutung |
|---|---|
| Blocker | verhindert Abnahme |
| Major | fachlich oder technisch falsch, muss behoben werden |
| Minor | nicht blockierend, aber vor dem Commit behebbar |
| Suggestion | bewusster Hinweis für später |

Jedes Finding nennt Datei/Zeile, Problem, Auswirkung und Reparaturrichtung — keine
Komplettlösung.

### 9.2 Ablauf nach Abnahme

1. Minor-Findings beheben.
2. `./mvnw verify` erneut ausführen.
3. Getrennte Commits je Ticket und Dokumentation.
4. Push auf `origin/main`.
5. GitHub-Issue des abgeschlossenen Tickets auf `status:DONE`, das nächste auf
   `status:IN_PROGRESS`.
6. Roadmap-Diagramm aktualisieren.

**Merksatz 16:** Kein Grün, kein Merge. Kein Push ohne ausdrückliche Freigabe.

### 9.3 Kanonische Quellen

- `AGENTS.md` §7/§8 — verbindliche Roadmap und Aufgaben
- `docs/domain.md` — fachliche Regeln und vertagte Entscheidungen
- `docs/fahrplan.md` — Mermaid-Übersicht
- dieses Buch — Konzepte, Begründungen, Code


---

## 10. Manuelle Schichtzuordnung

### 10.1 Was der Einsatz ist

Ein Einsatz ist **eine Person, eine Rolle, ein Intervall und ein Zustand** — kein Boolean-
Streifen. Der Zustand ist ein Enum (`PLANNED`, `CANCELLED`), damit abgesagte Zuordnungen
nicht mit geplanten verwechselt werden.

`ShiftAssignment` ist ein Record: Es gibt keine Identität, die eine Änderung überlebt; eine
andere Zuordnung ist ein anderer Wert.

### 10.2 Die vier harten Regeln

| Regel | Prüfung |
|---|---|
| Person existiert | `EmployeeRepository.findById(...)` → `Optional` |
| Person ist aktiv | `Employee.getStatus() == ACTIVE` |
| Person ist qualifiziert | `EnumSet.contains(role)` |
| Person ist verfügbar | vorhandenes Availability-Intervall enthält das Einsatzintervall |
| Keine Überschneidung pro Person | `TimeInterval.overlaps(...)` gegen bestehende `PLANNED`-Zuordnungen |

**Merksatz 17:** Zwei Qualifikationen machen nicht zwei Personen. Auch bei Rollenwechsel
darf eine Person nicht zwei überlappende Einsätze haben.

**Merksatz 18:** Abgesagte Zuordnungen zählen nicht als Belegung — sonst blockiert ein
CANCELLED-Eintrag eine neue Planung.

### 10.3 Warum `contains(TimeInterval)` in `TimeInterval` gehört

Die Verfügbarkeitsprüfung braucht „enthält das gesamte Intervall". Diese Regel ist eine
Intervall-Regel und darf nicht in der Zuordnung nachgebaut werden. Deshalb hat
`TimeInterval` jetzt eine zweite `contains`-Überladung (neben `contains(Instant)`).

**Merksatz 19:** Wenn eine Prüfung fachlich zu einem Typ gehört, implementiere sie am Typ —
nicht in jeder aufrufenden Klasse erneut.

### 10.4 Vollständige Produktionsdateien


```java
package de.shiftfair.planning;

/** Zustand einer geplanten Schichtzuordnung — kein Boolean-Streifen. */
public enum AssignmentStatus {
    PLANNED,
    CANCELLED
}
```





```java
package de.shiftfair.planning;

import java.util.UUID;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/** Geplante Zuordnung: eine Person, eine Rolle, ein Intervall, ein Zustand. */
public record ShiftAssignment(UUID employeeId,
                              Qualification role,
                              TimeInterval interval,
                              AssignmentStatus status) {

    public ShiftAssignment {
        if (employeeId == null || role == null || interval == null || status == null) {
            throw new IllegalArgumentException("all components must not be null");
        }
    }
}
```





```java
package de.shiftfair.planning;

import java.util.List;

import de.shiftfair.employee.Employee;
import de.shiftfair.employee.EmployeeRepository;
import de.shiftfair.employee.EmploymentStatus;

/** Prüft die harten Regeln einer manuellen Zuordnung. */
public class AssignmentValidator {

    public void validate(ShiftAssignment assignment,
                         EmployeeRepository employees,
                         AvailabilityRegistry availability,
                         List<ShiftAssignment> existing) {
        if (assignment == null || employees == null || availability == null || existing == null) {
            throw new IllegalArgumentException("all inputs must not be null");
        }

        Employee employee = employees.findById(assignment.employeeId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown employee: " + assignment.employeeId()));

        if (employee.getStatus() != EmploymentStatus.ACTIVE) {
            throw new IllegalArgumentException("employee is inactive: " + assignment.employeeId());
        }
        if (!employee.getQualifications().contains(assignment.role())) {
            throw new IllegalArgumentException(
                    "employee not qualified for " + assignment.role());
        }
        if (availability.findByEmployee(assignment.employeeId()).stream()
                .noneMatch(a -> a.interval().contains(assignment.interval()))) {
            throw new IllegalArgumentException("assignment outside availability");
        }
        for (ShiftAssignment current : existing) {
            if (current.status() == AssignmentStatus.PLANNED
                    && current.employeeId().equals(assignment.employeeId())
                    && current.interval().overlaps(assignment.interval())) {
                throw new IllegalArgumentException(
                        "overlapping assignment for employee " + assignment.employeeId());
            }
        }
    }
}
```





```java
package de.shiftfair.planning;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.EmployeeRepository;

/** In-memory Bestand manueller Schichtzuordnungen. */
public class AssignmentRegistry {

    private final EmployeeRepository employees;
    private final AvailabilityRegistry availability;
    private final AssignmentValidator validator;
    private final List<ShiftAssignment> assignments = new ArrayList<>();

    public AssignmentRegistry(EmployeeRepository employees, AvailabilityRegistry availability) {
        if (employees == null || availability == null) {
            throw new IllegalArgumentException("employees and availability must not be null");
        }
        this.employees = employees;
        this.availability = availability;
        this.validator = new AssignmentValidator();
    }

    public void add(ShiftAssignment assignment) {
        validator.validate(assignment, employees, availability, List.copyOf(assignments));
        assignments.add(assignment);
    }

    public List<ShiftAssignment> findByEmployee(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("employeeId must not be null");
        }
        return assignments.stream()
                .filter(a -> a.employeeId().equals(employeeId))
                .sorted(Comparator.comparing((ShiftAssignment a) -> a.interval().start()))
                .toList();
    }

    public List<ShiftAssignment> findAll() {
        return assignments.stream()
                .sorted(Comparator.comparing((ShiftAssignment a) -> a.employeeId())
                        .thenComparing(a -> a.interval().start()))
                .toList();
    }
}
```





### 10.5 Tests als Verhalten

Der vollständige Test `AssignmentRegistryTest` steht in Anhang A.3. Er deckt ab: gültige
Zuordnung, fehlende Qualifikation, inaktiver Mitarbeiter, unbekannte ID, außerhalb der
Verfügbarkeit, überlappende Einsätze derselben Person, angrenzende Einsätze, zwei Personen
zur gleichen Zeit, abgesagte Zuordnung, unveränderliche Ausgaben und null-Eingaben.


---

## 11. Der Validator

### 11.1 Was ein Validator ist

Ein Validator beantwortet genau eine Frage:

> Darf dieser Zustand in die Welt?

Er **prüft**, ändert aber nichts und entscheidet fachlich nichts. Er liefert entweder
stillschweigend durch oder bricht mit einer **expliziten, fachlichen Fehlermeldung** ab.

**Beispiel außerhalb der Gastronomie.** Die Zutatenkontrolle prüft, ob das Mehl noch gut
ist. Sie backt nichts, sie ändert nichts — sie sagt nur „weiter" oder wirft die Packung
mit einem Grund zurück. Genau das leistet `AssignmentValidator` für Schichtzuordnungen.

### 11.2 Warum eigene Klasse statt Logik im Registry

| ohne Validator | mit Validator |
|---|---|
| `AssignmentRegistry.add` kennt EmployeeRepository, AvailabilityRegistry, Regeln und Speicherung | Registry speichert, Validator prüft |
| Regeln sind schwer isoliert testbar | Regeln sind einzeln testbar |
| SHF-011 müsste die Regeln kopieren | SHF-011 kann denselben Validator komponieren |

Das ist das **Single Responsibility Principle** in Phase 1, ohne Framework.

### 11.3 Die Eingaben

`validate(assignment, employees, availability, existing)` hat vier Parameter:

- `assignment` — der Kandidat.
- `employees` — um die Person aufzulösen (`Optional<Employee>`).
- `availability` — um das Zeitfenster zu prüfen.
- `existing` — damit eine Person nicht zwei Einsätze gleichzeitig bekommt.

`existing` wird von `AssignmentRegistry.add` als `List.copyOf(assignments)` übergeben — eine
Momentaufnahme. Der Validator bleibt dadurch **rein**: Er liest, mutiert nichts.

### 11.4 Die Prüfreihenfolge

```
Person vorhanden → aktiv → qualifiziert → verfügbar → keine Überschneidung
```

Jede Prüfung setzt die vorherige voraus. Das ist kein Zufall:

- Ein unbekannter Mitarbeiter hat keinen Status und keine Qualifikationen — weitere
  Prüfungen wären sinnlos.
- Die Qualifikationsprüfung benutzt `EnumSet.contains(...)` — typsicher, keine Strings.
- Die Verfügbarkeitsprüfung benutzt `TimeInterval.contains(TimeInterval)` — die ganze
  Schicht muss im Fenster liegen, nicht nur ein Zeitpunkt.
- Die Überlappungsprüfung sieht nur `PLANNED`. `CANCELLED` belegt niemanden.

**Merksatz 20:** Ein Validator liefert einen **Grund**, kein `false`. Ein Boolean verwirft
die Information, *warum* etwas abgelehnt wurde.

**Merksatz 21:** Prüfreihenfolge ist fachliche Logik: Erst Identität klären, dann Zustand,
dann Fähigkeit, dann Zeit, dann Kollision.

### 11.5 Fail-fast versus Konfliktliste

Wir werfen beim **ersten** Fehler (`fail fast`). Das ist für SHF-005 richtig: Eine manuelle
Zuordnung wird entweder angenommen oder mit einem klaren Grund abgelehnt.

SHF-011 wird anders arbeiten: Ein Dienstplan-Validator soll **alle** Konflikte sammeln,
damit die Planerin sie in einem Rutsch korrigieren kann. Beides sind Validator-Formen —
der Unterschied ist die Rückgabe (Exception vs. `List<String>`), nicht das Prinzip.

**Merksatz 22:** `fail fast` und „alle Konflikte sammeln" sind keine Gegensätze, sondern
zwei Rückgabeformen desselben Prinzips — je nachdem, wer das Ergebnis braucht.

### 11.6 Vollständiger Quelltext


```java
package de.shiftfair.planning;

import java.util.List;

import de.shiftfair.employee.Employee;
import de.shiftfair.employee.EmployeeRepository;
import de.shiftfair.employee.EmploymentStatus;

/** Prüft die harten Regeln einer manuellen Zuordnung. */
public class AssignmentValidator {

    public void validate(ShiftAssignment assignment,
                         EmployeeRepository employees,
                         AvailabilityRegistry availability,
                         List<ShiftAssignment> existing) {
        if (assignment == null || employees == null || availability == null || existing == null) {
            throw new IllegalArgumentException("all inputs must not be null");
        }

        Employee employee = employees.findById(assignment.employeeId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown employee: " + assignment.employeeId()));

        if (employee.getStatus() != EmploymentStatus.ACTIVE) {
            throw new IllegalArgumentException("employee is inactive: " + assignment.employeeId());
        }
        if (!employee.getQualifications().contains(assignment.role())) {
            throw new IllegalArgumentException(
                    "employee not qualified for " + assignment.role());
        }
        if (availability.findByEmployee(assignment.employeeId()).stream()
                .noneMatch(a -> a.interval().contains(assignment.interval()))) {
            throw new IllegalArgumentException("assignment outside availability");
        }
        for (ShiftAssignment current : existing) {
            if (current.status() == AssignmentStatus.PLANNED
                    && current.employeeId().equals(assignment.employeeId())
                    && current.interval().overlaps(assignment.interval())) {
                throw new IllegalArgumentException(
                        "overlapping assignment for employee " + assignment.employeeId());
            }
        }
    }
}
```


### 11.7 Repetitionsfrage

**Frage:** Warum bekommt der Validator die bestehenden Zuordnungen als Parameter, statt
sie selbst aus dem Registry zu lesen?

**Antwort:** Weil er sonst an das Registry gekoppelt wäre und seinen Zustand nicht mehr
rein prüfen könnte. Die Momentaufnahme macht ihn unabhängig, testbar und später für
SHF-011 wiederverwendbar.


---

## 12. Ist-Schichten und Pausen

### 12.1 Plan ist nicht Ist

Der Dienstplan sagt, was **vorgesehen** war. Die Ist-Schicht sagt, was **tatsächlich**
geleistet wurde. Beides darf sich unterscheiden — und gerade die Differenz ist die Grundlage
für Lohn und Trinkgeld.

| Typ | Rolle |
|---|---|
| `TimeInterval` | eindeutiger Zeitraum der tatsächlichen Arbeit |
| `Break` | Pause als eigenes Wertobjekt, nie ein Boolean auf der Schicht |
| `ShiftCorrection` | Delta **mit Grund**, nie ein Überschreiben der Zeit |
| `ActualShift` | Brutto minus Pausen plus Korrektur = Netto |
| `TimeLedger` | Aggregation pro Person für die spätere Abrechnung |

### 12.2 Die Invarianten

- Pause liegt **vollständig** innerhalb der Schicht (`TimeInterval.contains(TimeInterval)`).
- Pausen überlappen nicht — sonst würde dieselbe Zeit zweimal abgezogen.
- Angrenzende Pausen sind erlaubt.
- Netto darf nicht negativ werden. Ein negativer Wert wird **abgelehnt**, nicht auf null
  gesetzt.
- Korrekturen sind eigene Werte mit Grund; eine Korrektur ohne Grund wird abgelehnt.

**Merksatz 23:** Nettozeit = Brutto − Pausen + Korrekturen. Negative Nettozeit ist ein
fachlicher Fehler, kein Zellenwert, den man aufrunden kann.

**Merksatz 24:** Eine Korrektur ist ein **eigener, begründeter Wert**. Das alte Ist wird
dadurch nicht überschrieben — sonst wäre die Abrechnung später nicht reproduzierbar.

### 12.3 Vollständige Produktionsdateien


```java
package de.shiftfair.tracking;

import de.shiftfair.time.TimeInterval;

/** Eine Pause als eigenes Wertobjekt — kein Boolean auf der Schicht. */
public record Break(TimeInterval interval) {

    public Break {
        if (interval == null) {
            throw new IllegalArgumentException("interval must not be null");
        }
    }
}
```





```java
package de.shiftfair.tracking;

import java.time.Duration;

/** Nachvollziehbare Korrektur: Delta plus Grund, nie ein Überschreiben der Ist-Zeit. */
public record ShiftCorrection(Duration delta, String reason) {

    public ShiftCorrection {
        if (delta == null) {
            throw new IllegalArgumentException("delta must not be null");
        }
        if (!delta.isZero() && (reason == null || reason.isBlank())) {
            throw new IllegalArgumentException("a non-zero correction needs a reason");
        }
    }
}
```





```java
package de.shiftfair.tracking;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

/**
* Tatsächlich geleistete Schicht mit Pausen und eigenen Korrekturen.
* Die Nettozeit wird nie stillschweigend nach unten korrigiert.
*/
public record ActualShift(UUID employeeId,
                          Qualification role,
                          TimeInterval interval,
                          List<Break> breaks,
                          List<ShiftCorrection> corrections) {

    public ActualShift {
        if (employeeId == null || role == null || interval == null
                || breaks == null || corrections == null) {
            throw new IllegalArgumentException("all components must not be null");
        }
        for (Break pause : breaks) {
            if (pause == null) {
                throw new IllegalArgumentException("breaks must not contain null");
            }
        }
        for (ShiftCorrection correction : corrections) {
            if (correction == null) {
                throw new IllegalArgumentException("corrections must not contain null");
            }
        }

        List<Break> breakCopy = List.copyOf(breaks);
        for (Break pause : breakCopy) {
            if (!interval.contains(pause.interval())) {
                throw new IllegalArgumentException("break must be fully inside the shift");
            }
        }
        for (int i = 0; i < breakCopy.size(); i++) {
            for (int j = i + 1; j < breakCopy.size(); j++) {
                if (breakCopy.get(i).interval().overlaps(breakCopy.get(j).interval())) {
                    throw new IllegalArgumentException("breaks must not overlap");
                }
            }
        }

        Duration net = interval.getDuration();
        for (Break pause : breakCopy) {
            net = net.minus(pause.interval().getDuration());
        }
        List<ShiftCorrection> correctionCopy = List.copyOf(corrections);
        for (ShiftCorrection correction : correctionCopy) {
            net = net.plus(correction.delta());
        }
        if (net.isNegative()) {
            throw new IllegalArgumentException("net duration must not be negative");
        }

        breaks = breakCopy;
        corrections = correctionCopy;
    }

    public Duration grossDuration() {
        return interval.getDuration();
    }

    public Duration breakDuration() {
        Duration total = Duration.ZERO;
        for (Break pause : breaks) {
            total = total.plus(pause.interval().getDuration());
        }
        return total;
    }

    public Duration correctionDuration() {
        Duration total = Duration.ZERO;
        for (ShiftCorrection correction : corrections) {
            total = total.plus(correction.delta());
        }
        return total;
    }

    public Duration netDuration() {
        return grossDuration().minus(breakDuration()).plus(correctionDuration());
    }

    public long netMinutes() {
        return netDuration().toMinutes();
    }
}
```





```java
package de.shiftfair.tracking;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Aggregiert Ist-Schichten pro Person — die Basis für die spätere Abrechnung. */
public class TimeLedger {

    private final List<ActualShift> shifts = new ArrayList<>();

    public void add(ActualShift shift) {
        if (shift == null) {
            throw new IllegalArgumentException("shift must not be null");
        }
        for (ActualShift existing : shifts) {
            if (existing.employeeId().equals(shift.employeeId())
                    && existing.interval().overlaps(shift.interval())) {
                throw new IllegalArgumentException(
                        "overlapping actual shift for " + shift.employeeId());
            }
        }
        shifts.add(shift);
    }

    public List<ActualShift> findByEmployee(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("employeeId must not be null");
        }
        return shifts.stream()
                .filter(s -> s.employeeId().equals(employeeId))
                .sorted(Comparator.comparing(s -> s.interval().start()))
                .toList();
    }

    public List<ActualShift> findAll() {
        return shifts.stream()
                .sorted(Comparator.comparing((ActualShift s) -> s.employeeId())
                        .thenComparing(s -> s.interval().start()))
                .toList();
    }

    public Duration netDurationFor(UUID employeeId) {
        Duration total = Duration.ZERO;
        for (ActualShift shift : findByEmployee(employeeId)) {
            total = total.plus(shift.netDuration());
        }
        return total;
    }

    public long netMinutesFor(UUID employeeId) {
        return netDurationFor(employeeId).toMinutes();
    }
}
```





### 12.4 Warum die Aggregation im Ledger liegt

`netDurationFor(...)` summiert die Nettozeiten mehrerer Ist-Schichten derselben Person.
Das gehört nicht in `Employee` (der Mitarbeiter kennt seine Einsätze nicht) und nicht in
die Abrechnung (die später nur freigegebene Zeiten sehen darf). Der Ledger ist die
Übergabestelle.

`toMinutes()` liefert ganze Minuten. Für Cent-genaue Verteilung später zählt die
Nettoarbeitszeit — nicht die geplante Zeit und nicht die Bruttozeit.

**Merksatz 25:** Plane und Ist getrennt zu halten ist keine Spielerei: Erst daraus entsteht
die Frage, die SHF-008 beantworten muss — wer wurde wofür bezahlt?

### 12.5 Tests als Verhalten

Die vollständigen Tests `ActualShiftTest` und `TimeLedgerTest` stehen in Anhang A.5. Sie
decken Pausen außerhalb, überlappende Pausen, angrenzende Pausen, Korrekturen, negative
Nettozeit, defensive Kopien, Aggregation mehrerer Schichten, getrennte Personen,
überlappende Ist-Schichten und null-Eingaben ab.


---

## 13. Merksätze — vollständige Liste

| Nr. | Merksatz |
|---|---|
| 1 | Ein grüner Build ohne Surefire-Report beweist nur, dass kompiliert wurde. |
| 2 | `assertThrows` macht das Ausbleiben einer Exception zum Testfehler. |
| 3 | `equals` über alle Felder ist bei einer Entität falsch. |
| 4 | Feste Daten sind notwendig, aber nicht hinreichend. |
| 5 | `private` schützt vor Zugriff, `final` vor Umbinden. |
| 6 | Insert und Update haben entgegengesetzte Vorbedingungen. |
| 7 | `unmodifiableList` schützt den Behälter, nicht den Inhalt. |
| 8 | `Instant` ist eindeutig, aber „dumm" — vor der Umrechnung validieren. |
| 9 | `ZonedDateTime.of` verschiebt Lücken stillschweigend. |
| 10 | In `[start, end)` ist unten drin, oben draußen. |
| 11 | Überlappung gilt pro Person, nicht über Personen hinweg. |
| 12 | Zu armes Modell statt falscher Fachwelt. |
| 13 | Drei Prognosequellen, keine Abrechnungsfakte. |
| 14 | Test ohne eigenen Erwartungswert = Kommentar mit `assertTrue`. |
| 15 | Auch Testdaten müssen die Invariante erfüllen. |
| 16 | Kein Grün, kein Merge; kein Push ohne Freigabe. |
| 17 | Zwei Qualifikationen machen nicht zwei Personen. |
| 18 | Abgesagte Zuordnungen zählen nicht als Belegung. |
| 19 | Intervall-Regeln gehören an den Typ, nicht in jede aufrufende Klasse. |
| 20 | Ein Validator liefert einen Grund, kein `false`. |
| 21 | Erst Identität, dann Zustand, dann Fähigkeit, dann Zeit, dann Kollision. |
| 22 | `fail fast` und Konfliktliste sind zwei Rückgabeformen desselben Prinzips. |
| 23 | Netto = Brutto − Pausen + Korrekturen; negativ ist ein Fehler. |
| 24 | Korrekturen sind eigene, begründete Werte — kein Überschreiben. |
| 25 | Plan und Ist getrennt zu halten ermöglicht erst die spätere Abrechnung. |


---

## Anhang A — Vollständige Testdateien

Die folgenden Testdateien vervollständigen den Quellcode des Projekts. Sie sind nach
Paketen geordnet. Wer das Buch von vorn liest, kann hier jede Behauptung im Original
nachprüfen.

### A.1 Mitarbeiter-Domain


```java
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
```





```java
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
```





```java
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
```





```java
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
```





### A.2 Zeitintervalle


```java
package de.shiftfair.time;

import static de.shiftfair.time.TimeIntervalTestData.T10;
import static de.shiftfair.time.TimeIntervalTestData.T11;
import static de.shiftfair.time.TimeIntervalTestData.T12;
import static de.shiftfair.time.TimeIntervalTestData.T13;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Halboffene Membership: unten inklusiv, oben exklusiv. */
@DisplayName("Zeitintervall – Contains")
class TimeIntervalContainsTest {

    @Test
    @DisplayName("Beginn ist enthalten")
    void startIsIncluded() {
        assertTrue(new TimeInterval(T10, T12).contains(T10));
    }

    @Test
    @DisplayName("Ende ist nicht enthalten")
    void endIsExcluded() {
        assertFalse(new TimeInterval(T10, T12).contains(T12));
    }

    @Test
    @DisplayName("ein Zeitpunkt dazwischen ist enthalten")
    void middleIsIncluded() {
        assertTrue(new TimeInterval(T10, T12).contains(T11));
    }

    @Test
    @DisplayName("null als Zeitpunkt wird abgelehnt")
    void nullInstantIsRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> interval.contains((Instant) null));
    }

    @Test
    @DisplayName("ein Intervall liegt vollständig im anderen")
    void containedIntervalIsDetected() {
        TimeInterval outer = new TimeInterval(T10, T12);
        assertAll(
                () -> assertTrue(outer.contains(new TimeInterval(T10, T12))),
                () -> assertTrue(outer.contains(new TimeInterval(T10, T11))),
                () -> assertFalse(outer.contains(new TimeInterval(T11, T13)))
        );
    }

    @Test
    @DisplayName("null als Intervall wird abgelehnt")
    void nullIntervalIsRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> interval.contains((TimeInterval) null));
    }
}
```





```java
package de.shiftfair.time;

import static de.shiftfair.time.TimeIntervalTestData.T10;
import static de.shiftfair.time.TimeIntervalTestData.T11;
import static de.shiftfair.time.TimeIntervalTestData.T12;
import static de.shiftfair.time.TimeIntervalTestData.T13;
import static de.shiftfair.time.TimeIntervalTestData.T14;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Überlappung bei halboffenen Intervallen: Angrenzen ist kein Überlappen. */
@DisplayName("Zeitintervall – Überlappung")
class TimeIntervalOverlapTest {

    @Test
    @DisplayName("angrenzende Intervalle überlappen nicht")
    void adjacentIntervalsDoNotOverlap() {
        TimeInterval first = new TimeInterval(T10, T12);
        TimeInterval second = new TimeInterval(T12, T13);
        assertFalse(first.overlaps(second));
    }

    @Test
    @DisplayName("echte Überschneidung wird erkannt")
    void realOverlapIsDetected() {
        TimeInterval first = new TimeInterval(T10, T12);
        TimeInterval second = new TimeInterval(T11, T13);
        assertTrue(first.overlaps(second));
    }

    @Test
    @DisplayName("identische Intervalle überlappen")
    void identicalIntervalsOverlap() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertTrue(interval.overlaps(interval));
    }

    @Test
    @DisplayName("getrennte Intervalle überlappen nicht")
    void disjointIntervalsDoNotOverlap() {
        TimeInterval first = new TimeInterval(T10, T12);
        TimeInterval second = new TimeInterval(T13, T14);
        assertFalse(first.overlaps(second));
    }

    @Test
    @DisplayName("null als anderes Intervall wird abgelehnt")
    void nullOtherIsRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> interval.overlaps(null));
    }
}
```





```java
package de.shiftfair.time;

import java.time.Instant;

/** Feste Zeitpunkte — keine now()-Abhängigkeit, damit Reihenfolge behauptbar bleibt. */
final class TimeIntervalTestData {

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");
    static final Instant T14 = Instant.parse("2026-12-07T14:00:00Z");

    private TimeIntervalTestData() {
    }
}
```





### A.3 Planung


```java
package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.ANNA;
import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T12;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.time.TimeInterval;

@DisplayName("Verfügbarkeit – Werte")
class AvailabilityTest {

    @Test
    @DisplayName("null-Werte werden abgelehnt")
    void nullValuesAreRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Availability(null, interval)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Availability(ANNA, null))
        );
    }

    @Test
    @DisplayName("Gleichheit hängt an Person und Intervall")
    void equalityUsesBothComponents() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertEquals(new Availability(ANNA, interval), new Availability(ANNA, interval));
    }
}
```





```java
package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.ANNA;
import static de.shiftfair.planning.PlanningTestData.BERTI;
import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T11;
import static de.shiftfair.planning.PlanningTestData.T12;
import static de.shiftfair.planning.PlanningTestData.T13;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.time.TimeInterval;

@DisplayName("Verfügbarkeit – Bestand")
class AvailabilityRegistryTest {

    @Test
    @DisplayName("unbekannter Mitarbeiter liefert eine leere unveränderliche Liste")
    void unknownEmployeeReturnsEmptyList() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        List<Availability> result = registry.findByEmployee(ANNA);
        assertAll(
                () -> assertTrue(result.isEmpty()),
                () -> assertThrows(UnsupportedOperationException.class, () -> result.add(null))
        );
    }

    @Test
    @DisplayName("mehrere Fenster werden nach Beginn sortiert ausgegeben")
    void multipleWindowsAreSorted() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        Availability later = new Availability(ANNA, new TimeInterval(T12, T13));
        Availability earlier = new Availability(ANNA, new TimeInterval(T10, T12));
        registry.add(later);
        registry.add(earlier);

        assertEquals(List.of(earlier, later), registry.findByEmployee(ANNA));
    }

    @Test
    @DisplayName("überlappende Fenster derselben Person werden abgelehnt")
    void overlappingWindowsAreRejected() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        registry.add(new Availability(ANNA, new TimeInterval(T10, T12)));
        Availability overlapping = new Availability(ANNA, new TimeInterval(T11, T13));
        assertThrows(IllegalArgumentException.class, () -> registry.add(overlapping));
    }

    @Test
    @DisplayName("gleiche Zeit bei anderer Person ist erlaubt")
    void sameTimeForDifferentEmployeeIsAllowed() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        registry.add(new Availability(ANNA, new TimeInterval(T10, T12)));
        registry.add(new Availability(BERTI, new TimeInterval(T10, T12)));

        assertEquals(2, registry.findAll().size());
    }

    @Test
    @DisplayName("findAll ist nach Mitarbeiter und Beginn sortiert")
    void findAllHasDeterministicOrder() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        Availability annaLate = new Availability(ANNA, new TimeInterval(T12, T13));
        Availability annaEarly = new Availability(ANNA, new TimeInterval(T10, T12));
        Availability berti = new Availability(BERTI, new TimeInterval(T10, T12));
        registry.add(annaLate);
        registry.add(berti);
        registry.add(annaEarly);

        assertEquals(List.of(annaEarly, annaLate, berti), registry.findAll());
    }

    @Test
    @DisplayName("null wird abgelehnt")
    void nullIsRejected() {
        AvailabilityRegistry registry = new AvailabilityRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.add(null));
        assertThrows(IllegalArgumentException.class, () -> registry.findByEmployee(null));
    }
}
```





```java
package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T12;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

@DisplayName("Schichtbedarf – Werte")
class ShiftDemandTest {

    @Test
    @DisplayName("Anzahl muss positiv sein")
    void countMustBePositive() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class,
                () -> new ShiftDemand(interval, Qualification.SERVICE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ShiftDemand(interval, Qualification.SERVICE, -1));
    }

    @Test
    @DisplayName("null-Werte werden abgelehnt")
    void nullValuesAreRejected() {
        TimeInterval interval = new TimeInterval(T10, T12);
        assertThrows(IllegalArgumentException.class, () -> new ShiftDemand(null, Qualification.SERVICE, 1));
        assertThrows(IllegalArgumentException.class, () -> new ShiftDemand(interval, null, 1));
    }

    @Test
    @DisplayName("gültiger Bedarf wird als Wert angenommen")
    void validDemandIsAccepted() {
        TimeInterval interval = new TimeInterval(T10, T12);
        ShiftDemand demand = new ShiftDemand(interval, Qualification.SERVICE, 3);
        assertAll(
                () -> assertEquals(new ShiftDemand(interval, Qualification.SERVICE, 3), demand),
                () -> assertEquals(3, demand.requiredCount())
        );
    }
}
```





```java
package de.shiftfair.planning;

import static de.shiftfair.planning.PlanningTestData.T10;
import static de.shiftfair.planning.PlanningTestData.T11;
import static de.shiftfair.planning.PlanningTestData.T12;
import static de.shiftfair.planning.PlanningTestData.T13;
import static de.shiftfair.planning.PlanningTestData.T14;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

@DisplayName("Schichtbedarf – Bestand")
class DemandRegistryTest {

    @Test
    @DisplayName("Anzahl pro Rolle wird zum Zeitpunkt aus dem Bedarf summiert")
    void countsPerRoleAreSummed() {
        DemandRegistry registry = new DemandRegistry();
        registry.add(new ShiftDemand(new TimeInterval(T10, T12), Qualification.SERVICE, 3));
        registry.add(new ShiftDemand(new TimeInterval(T11, T13), Qualification.SERVICE, 1));
        registry.add(new ShiftDemand(new TimeInterval(T10, T12), Qualification.BAR, 2));
        registry.add(new ShiftDemand(new TimeInterval(T13, T14), Qualification.KITCHEN, 1));

        Map<Qualification, Integer> counts = registry.countsAt(T11);
        assertAll(
                () -> assertEquals(4, counts.get(Qualification.SERVICE)),
                () -> assertEquals(2, counts.get(Qualification.BAR)),
                () -> assertFalse(counts.containsKey(Qualification.KITCHEN)),
                () -> assertEquals(4, registry.requiredCount(Qualification.SERVICE, T11)),
                () -> assertEquals(0, registry.requiredCount(Qualification.SERVICE, T14))
        );
    }

    @Test
    @DisplayName("zurückgegebene Mengen sind unveränderlich")
    void returnedViewsAreUnmodifiable() {
        DemandRegistry registry = new DemandRegistry();
        registry.add(new ShiftDemand(new TimeInterval(T10, T12), Qualification.SERVICE, 3));
        Map<Qualification, Integer> counts = registry.countsAt(T11);

        assertAll(
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> counts.put(Qualification.BAR, 9)),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> registry.findAll().clear())
        );
    }

    @Test
    @DisplayName("null wird abgelehnt")
    void nullIsRejected() {
        DemandRegistry registry = new DemandRegistry();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> registry.add(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> registry.countsAt(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> registry.requiredCount(null, T11))
        );
    }
}
```





```java
package de.shiftfair.planning;

import java.time.Instant;
import java.util.UUID;

/** Feste Zeitpunkte und IDs — keine Zufallswerte in fachlichen Behauptungen. */
final class PlanningTestData {

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");
    static final Instant T14 = Instant.parse("2026-12-07T14:00:00Z");

    static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BERTI = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private PlanningTestData() {
    }
}
```





```java
package de.shiftfair.planning;

import static de.shiftfair.planning.AssignmentTestData.ANNA;
import static de.shiftfair.planning.AssignmentTestData.SHIFT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;

@DisplayName("Schichtzuordnung – Wert")
class ShiftAssignmentTest {

    @Test
    @DisplayName("alle Komponenten müssen gesetzt sein")
    void allComponentsMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(null, Qualification.SERVICE, SHIFT,
                                AssignmentStatus.PLANNED)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(ANNA, null, SHIFT, AssignmentStatus.PLANNED)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(ANNA, Qualification.SERVICE, null,
                                AssignmentStatus.PLANNED)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT, null))
        );
    }

    @Test
    @DisplayName("Gleichheit hängt an allen vier Komponenten")
    void equalityUsesAllComponents() {
        ShiftAssignment a = new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT,
                AssignmentStatus.PLANNED);
        ShiftAssignment b = new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT,
                AssignmentStatus.PLANNED);
        assertEquals(a, b);
    }
}
```





```java
package de.shiftfair.planning;

import static de.shiftfair.planning.AssignmentTestData.ANNA;
import static de.shiftfair.planning.AssignmentTestData.AVAILABILITY;
import static de.shiftfair.planning.AssignmentTestData.BERTI;
import static de.shiftfair.planning.AssignmentTestData.INACTIVE;
import static de.shiftfair.planning.AssignmentTestData.SHIFT;
import static de.shiftfair.planning.AssignmentTestData.T11;
import static de.shiftfair.planning.AssignmentTestData.T12;
import static de.shiftfair.planning.AssignmentTestData.T13;
import static de.shiftfair.planning.AssignmentTestData.T14;
import static de.shiftfair.planning.AssignmentTestData.UNKNOWN;
import static de.shiftfair.planning.AssignmentTestData.assignment;
import static de.shiftfair.planning.AssignmentTestData.employee;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.EmployeeRepository;
import de.shiftfair.employee.InMemoryEmployeeRepository;
import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

@DisplayName("Manuelle Schichtzuordnung")
class AssignmentRegistryTest {

    private EmployeeRepository employees;
    private AvailabilityRegistry availability;
    private AssignmentRegistry registry;

    @BeforeEach
    void setUp() {
        employees = new InMemoryEmployeeRepository();
        availability = new AvailabilityRegistry();
        registry = new AssignmentRegistry(employees, availability);

        employees.save(employee(ANNA, true, Qualification.SERVICE, Qualification.BAR));
        employees.save(employee(BERTI, true, Qualification.SERVICE));
        availability.add(new Availability(ANNA, AVAILABILITY));
        availability.add(new Availability(BERTI, AVAILABILITY));
    }

    @Test
    @DisplayName("gültige Zuordnung wird angenommen")
    void validAssignmentIsAccepted() {
        ShiftAssignment assignment = assignment(ANNA, Qualification.SERVICE, SHIFT);
        registry.add(assignment);
        assertEquals(List.of(assignment), registry.findByEmployee(ANNA));
    }

    @Test
    @DisplayName("fehlende Qualifikation wird abgelehnt")
    void missingQualificationIsRejected() {
        ShiftAssignment assignment = assignment(ANNA, Qualification.KITCHEN, SHIFT);
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("inaktiver Mitarbeiter wird abgelehnt")
    void inactiveEmployeeIsRejected() {
        employees.save(employee(INACTIVE, false, Qualification.SERVICE));
        availability.add(new Availability(INACTIVE, AVAILABILITY));
        ShiftAssignment assignment = assignment(INACTIVE, Qualification.SERVICE, SHIFT);
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("unbekannter Mitarbeiter wird abgelehnt")
    void unknownEmployeeIsRejected() {
        ShiftAssignment assignment = assignment(UNKNOWN, Qualification.SERVICE, SHIFT);
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("Zuordnung außerhalb der Verfügbarkeit wird abgelehnt")
    void assignmentOutsideAvailabilityIsRejected() {
        ShiftAssignment assignment = assignment(ANNA, Qualification.SERVICE,
                new TimeInterval(T13, T14));
        assertThrows(IllegalArgumentException.class, () -> registry.add(assignment));
    }

    @Test
    @DisplayName("überlappende Einsätze derselben Person werden abgelehnt")
    void overlappingAssignmentsAreRejected() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        ShiftAssignment overlapping = assignment(ANNA, Qualification.BAR,
                new TimeInterval(T11, T13));
        assertThrows(IllegalArgumentException.class, () -> registry.add(overlapping));
    }

    @Test
    @DisplayName("angrenzende Einsätze sind erlaubt")
    void adjacentAssignmentsAreAllowed() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        registry.add(assignment(ANNA, Qualification.BAR, new TimeInterval(T12, T13)));
        assertEquals(2, registry.findByEmployee(ANNA).size());
    }

    @Test
    @DisplayName("zwei Personen zur gleichen Zeit sind erlaubt")
    void sameTimeForDifferentEmployeesIsAllowed() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        registry.add(assignment(BERTI, Qualification.SERVICE, SHIFT));
        assertEquals(2, registry.findAll().size());
    }

    @Test
    @DisplayName("abgesagte Zuordnung blockiert nicht")
    void cancelledAssignmentDoesNotBlock() {
        registry.add(new ShiftAssignment(ANNA, Qualification.SERVICE, SHIFT,
                AssignmentStatus.CANCELLED));
        registry.add(assignment(ANNA, Qualification.SERVICE, new TimeInterval(T11, T13)));
        assertEquals(2, registry.findByEmployee(ANNA).size());
    }

    @Test
    @DisplayName("Ausgaben sind unveränderlich und null wird abgelehnt")
    void outputsAreUnmodifiableAndNullIsRejected() {
        registry.add(assignment(ANNA, Qualification.SERVICE, SHIFT));
        assertAll(
                () -> assertTrue(registry.findByEmployee(BERTI).isEmpty()),
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> registry.findAll().clear()),
                () -> assertThrows(IllegalArgumentException.class, () -> registry.add(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> registry.findByEmployee(null))
        );
    }
}
```





```java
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
```





### A.4 Bedarfsermittlung


```java
package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.CONCERT;
import static de.shiftfair.operation.OperationTestData.MONDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Event – Validierung")
class EventTest {

    @Test
    @DisplayName("Ticketzahlen dürfen nicht negativ sein")
    void ticketsMustNotBeNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(MONDAY, CONCERT, true, false, -1));
    }

    @Test
    @DisplayName("freier Eintritt darf keine verkauften Tickets haben")
    void freeEntryMustNotHaveTickets() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(MONDAY, CONCERT, true, true, 5));
    }

    @Test
    @DisplayName("Datum und Intervall dürfen nicht null sein")
    void dateAndIntervalMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Event(null, CONCERT, true, false, 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Event(MONDAY, null, true, false, 0))
        );
    }
}
```





```java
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
```





```java
package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.CONCERT;
import static de.shiftfair.operation.OperationTestData.MONDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("No-Show-Prognose")
class NoShowForecastTest {

    @Test
    @DisplayName("verkaufte Tickets werden um die No-Show-Rate reduziert")
    void ticketsAreReducedByNoShowRate() {
        Event event = new Event(MONDAY, CONCERT, true, false, 120);
        assertAll(
                () -> assertEquals(108, new NoShowForecast(10).expectedGuests(event, 120)),
                () -> assertEquals(120, new NoShowForecast(0).expectedGuests(event, 120)),
                () -> assertEquals(0, new NoShowForecast(100).expectedGuests(event, 120))
        );
    }

    @Test
    @DisplayName("Prognose wird auf die Kapazität begrenzt")
    void forecastIsCappedByCapacity() {
        Event event = new Event(MONDAY, CONCERT, true, false, 120);
        assertEquals(80, new NoShowForecast(0).expectedGuests(event, 80));
    }

    @Test
    @DisplayName("freier Eintritt und null liefern keine Prognose")
    void freeEntryAndNullYieldNoForecast() {
        Event free = new Event(MONDAY, CONCERT, true, true, 0);
        assertAll(
                () -> assertEquals(0, new NoShowForecast(10).expectedGuests(free, 120)),
                () -> assertEquals(0, new NoShowForecast(10).expectedGuests(null, 120))
        );
    }

    @Test
    @DisplayName("No-Show-Rate muss zwischen 0 und 100 liegen")
    void rateMustBeInRange() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new NoShowForecast(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new NoShowForecast(101))
        );
    }
}
```





```java
package de.shiftfair.operation;

import static de.shiftfair.operation.OperationTestData.BERLIN;
import static de.shiftfair.operation.OperationTestData.GAP_SUNDAY;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Öffnungszeiten – Validierung")
class OpeningHoursTest {

    @Test
    @DisplayName("Ende muss nach Beginn liegen")
    void endMustBeAfterStart() {
        LocalTime ten = LocalTime.of(10, 0);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, ten, ten)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, ten, LocalTime.of(9, 0)))
        );
    }

    @Test
    @DisplayName("Wochentag und Zeiten dürfen nicht null sein")
    void componentsMustBePresent() {
        LocalTime ten = LocalTime.of(10, 0);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(null, ten, ten.plusHours(1))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, null, ten)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new OpeningHours(DayOfWeek.MONDAY, ten, null))
        );
    }

    @Test
    @DisplayName("Öffnungszeit in der Sommerzeitlücke wird abgelehnt")
    void dstGapIsRejected() {
        OpeningHours hours = new OpeningHours(DayOfWeek.SUNDAY,
                LocalTime.of(2, 30), LocalTime.of(3, 30));
        assertThrows(IllegalArgumentException.class, () -> hours.intervalFor(GAP_SUNDAY, BERLIN));
    }
}
```





```java
package de.shiftfair.operation;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import de.shiftfair.time.TimeInterval;

final class OperationTestData {

    static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    static final LocalDate TUESDAY = LocalDate.of(2026, 12, 8);
    static final LocalDate THURSDAY = LocalDate.of(2026, 12, 17);
    static final LocalDate GAP_SUNDAY = LocalDate.of(2026, 3, 29);

    static final Instant T18 = Instant.parse("2026-12-07T17:00:00Z");
    static final Instant T22 = Instant.parse("2026-12-07T21:00:00Z");
    static final Instant T23 = Instant.parse("2026-12-07T22:00:00Z");

    static final OpeningHours MONDAY_EVENING =
            new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(23, 0));
    static final OpeningHours THURSDAY_EVENING =
            new OpeningHours(DayOfWeek.THURSDAY, LocalTime.of(18, 0), LocalTime.of(23, 0));

    static final TimeInterval CONCERT = new TimeInterval(T18, T22);
    static final TimeInterval QUIZ = new TimeInterval(T22, T23);
    static final TimeInterval LONG_EVENT = new TimeInterval(T18, T23);
    static final TimeInterval OUTSIDE = new TimeInterval(
            Instant.parse("2026-12-07T16:00:00Z"), Instant.parse("2026-12-07T18:00:00Z"));
    static final TimeInterval RESERVATION = new TimeInterval(
            Instant.parse("2026-12-17T17:00:00Z"), Instant.parse("2026-12-17T22:00:00Z"));

    static final Location RESTAURANT =
            new Location(VenueType.RESTAURANT, 120, true, true, BERLIN);
    static final Location BAR =
            new Location(VenueType.BAR, 120, false, true, BERLIN);

    private OperationTestData() {
    }
}
```





### A.5 Ist-Zeiten und Pausen


```java
package de.shiftfair.tracking;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ist-Schicht – Pause")
class BreakTest {

    @Test
    @DisplayName("null als Intervall wird abgelehnt")
    void nullIntervalIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Break(null));
    }
}
```





```java
package de.shiftfair.tracking;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ist-Schicht – Korrektur")
class ShiftCorrectionTest {

    @Test
    @DisplayName("Delta und Grund werden validiert")
    void deltaAndReasonAreValidated() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftCorrection(null, "Grund")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftCorrection(Duration.ofMinutes(15), "  ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ShiftCorrection(Duration.ofMinutes(15), null))
        );
    }

    @Test
    @DisplayName("eine Null-Korrektur benötigt keinen Grund")
    void zeroCorrectionNeedsNoReason() {
        assertDoesNotThrow(() -> new ShiftCorrection(Duration.ZERO, null));
    }
}
```





```java
package de.shiftfair.tracking;

import static de.shiftfair.tracking.TrackingTestData.ADJACENT_BREAK;
import static de.shiftfair.tracking.TrackingTestData.ANNA;
import static de.shiftfair.tracking.TrackingTestData.BREAK;
import static de.shiftfair.tracking.TrackingTestData.OVERLAPPING_BREAK;
import static de.shiftfair.tracking.TrackingTestData.OUTSIDE_BREAK;
import static de.shiftfair.tracking.TrackingTestData.SHIFT;
import static de.shiftfair.tracking.TrackingTestData.correction;
import static de.shiftfair.tracking.TrackingTestData.shift;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import de.shiftfair.employee.Qualification;

@DisplayName("Ist-Schicht – Nettozeit")
class ActualShiftTest {

    @Test
    @DisplayName("alle Komponenten müssen gesetzt sein")
    void allComponentsMustBePresent() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(null, Qualification.SERVICE,
                                SHIFT, List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, null, SHIFT, List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, Qualification.SERVICE,
                                null, List.of(), List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, Qualification.SERVICE,
                                SHIFT, null, List.of())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ActualShift(ANNA, Qualification.SERVICE,
                                SHIFT, List.of(), null))
        );
    }

    @Test
    @DisplayName("Pause außerhalb der Schicht wird abgelehnt")
    void breakOutsideShiftIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> shift(ANNA, SHIFT, List.of(new Break(OUTSIDE_BREAK)), List.of()));
    }

    @Test
    @DisplayName("überlappende Pausen werden abgelehnt")
    void overlappingBreaksAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> shift(ANNA, SHIFT,
                        List.of(new Break(BREAK), new Break(OVERLAPPING_BREAK)), List.of()));
    }

    @Test
    @DisplayName("angrenzende Pausen werden nur einmal abgezogen")
    void adjacentBreaksAreCountedOnce() {
        ActualShift shift = shift(ANNA, SHIFT,
                List.of(new Break(BREAK), new Break(ADJACENT_BREAK)), List.of());
        assertAll(
                () -> assertEquals(Duration.ofHours(2), shift.grossDuration()),
                () -> assertEquals(Duration.ofHours(1), shift.breakDuration()),
                () -> assertEquals(Duration.ofHours(1), shift.netDuration()),
                () -> assertEquals(60, shift.netMinutes())
        );
    }

    @Test
    @DisplayName("Korrektur verändert die Nettozeit nachvollziehbar")
    void correctionChangesNetDuration() {
        ActualShift shift = shift(ANNA, SHIFT, List.of(new Break(BREAK)),
                List.of(correction(Duration.ofMinutes(15))));
        assertEquals(105, shift.netMinutes());
    }

    @Test
    @DisplayName("negative Nettozeit wird abgelehnt")
    void negativeNetDurationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> shift(ANNA, SHIFT, List.of(new Break(BREAK)),
                        List.of(correction(Duration.ofHours(-3)))));
    }

    @Test
    @DisplayName("externe Listenänderung verändert die Ist-Schicht nicht")
    void externalListMutationDoesNotChangeShift() {
        List<Break> breaks = new ArrayList<>();
        breaks.add(new Break(BREAK));
        ActualShift shift = shift(ANNA, SHIFT, breaks, List.of());
        breaks.clear();

        assertEquals(90, shift.netMinutes());
    }
}
```





```java
package de.shiftfair.tracking;

import static de.shiftfair.tracking.TrackingTestData.ANNA;
import static de.shiftfair.tracking.TrackingTestData.BERTI;
import static de.shiftfair.tracking.TrackingTestData.BREAK;
import static de.shiftfair.tracking.TrackingTestData.OVERLAPPING_SHIFT;
import static de.shiftfair.tracking.TrackingTestData.SECOND_SHIFT;
import static de.shiftfair.tracking.TrackingTestData.SHIFT;
import static de.shiftfair.tracking.TrackingTestData.shift;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ist-Zeiten – Aggregation")
class TimeLedgerTest {

    @Test
    @DisplayName("mehrere Ist-Schichten derselben Person aggregieren korrekt")
    void multipleShiftsAreAggregated() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(new Break(BREAK)), List.of()));
        ledger.add(shift(ANNA, SECOND_SHIFT, List.of(), List.of()));

        assertAll(
                () -> assertEquals(Duration.ofMinutes(150), ledger.netDurationFor(ANNA)),
                () -> assertEquals(150, ledger.netMinutesFor(ANNA)),
                () -> assertEquals(2, ledger.findByEmployee(ANNA).size())
        );
    }

    @Test
    @DisplayName("andere Personen werden getrennt aggregiert")
    void differentEmployeesAreSeparate() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(new Break(BREAK)), List.of()));
        ledger.add(shift(BERTI, SHIFT, List.of(), List.of()));

        assertAll(
                () -> assertEquals(90, ledger.netMinutesFor(ANNA)),
                () -> assertEquals(120, ledger.netMinutesFor(BERTI))
        );
    }

    @Test
    @DisplayName("überlappende Ist-Schichten derselben Person werden abgelehnt")
    void overlappingActualShiftsAreRejected() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> ledger.add(shift(ANNA, OVERLAPPING_SHIFT, List.of(), List.of())));
    }

    @Test
    @DisplayName("unbekannte Person liefert null, Ausgaben sind unveränderlich")
    void unknownEmployeeAndUnmodifiableOutputs() {
        TimeLedger ledger = new TimeLedger();
        ledger.add(shift(ANNA, SHIFT, List.of(), List.of()));
        assertAll(
                () -> assertTrue(ledger.findByEmployee(BERTI).isEmpty()),
                () -> assertEquals(Duration.ZERO, ledger.netDurationFor(BERTI)),
                () -> assertThrows(UnsupportedOperationException.class, () -> ledger.findAll().clear())
        );
    }

    @Test
    @DisplayName("null wird abgelehnt")
    void nullIsRejected() {
        TimeLedger ledger = new TimeLedger();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.add(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.findByEmployee(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.netDurationFor(null))
        );
    }
}
```





```java
package de.shiftfair.tracking;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import de.shiftfair.employee.Qualification;
import de.shiftfair.time.TimeInterval;

final class TrackingTestData {

    static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BERTI = UUID.fromString("00000000-0000-0000-0000-000000000002");

    static final Instant T10 = Instant.parse("2026-12-07T10:00:00Z");
    static final Instant T1030 = Instant.parse("2026-12-07T10:30:00Z");
    static final Instant T1045 = Instant.parse("2026-12-07T10:45:00Z");
    static final Instant T11 = Instant.parse("2026-12-07T11:00:00Z");
    static final Instant T1130 = Instant.parse("2026-12-07T11:30:00Z");
    static final Instant T12 = Instant.parse("2026-12-07T12:00:00Z");
    static final Instant T13 = Instant.parse("2026-12-07T13:00:00Z");

    static final TimeInterval SHIFT = new TimeInterval(T10, T12);
    static final TimeInterval SECOND_SHIFT = new TimeInterval(T12, T13);
    static final TimeInterval OVERLAPPING_SHIFT = new TimeInterval(T11, T13);
    static final TimeInterval BREAK = new TimeInterval(T1030, T11);
    static final TimeInterval OVERLAPPING_BREAK = new TimeInterval(T1045, T1130);
    static final TimeInterval ADJACENT_BREAK = new TimeInterval(T11, T1130);
    static final TimeInterval OUTSIDE_BREAK = new TimeInterval(T12, T13);

    private TrackingTestData() {
    }

    static ActualShift shift(UUID employeeId,
                             TimeInterval interval,
                             List<Break> breaks,
                             List<ShiftCorrection> corrections) {
        return new ActualShift(employeeId, Qualification.SERVICE, interval, breaks, corrections);
    }

    static ShiftCorrection correction(Duration delta) {
        return new ShiftCorrection(delta, delta.isZero() ? "" : "Korrektur");
    }
}
```

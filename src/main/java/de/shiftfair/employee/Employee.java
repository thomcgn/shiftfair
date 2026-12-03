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

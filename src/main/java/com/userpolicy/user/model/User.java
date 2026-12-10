package com.userpolicy.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;

@Entity
@Table(name = "USER")
public class User implements Serializable {

    private static final long serialVersionUID = -7562667050734201052L;

    @Id
    @NotBlank(message = "Missing user name")
    private String name;
    @Column(nullable = false)
    @NotBlank(message = "Missing user firstName")
    private String firstName;
    @Column(nullable = false)
    @NotBlank(message = "Missing user lastName")
    private String lastName;
    @Column(nullable = false)
    @Email(message = "Incorrect email format")
    @NotBlank(message = "Missing user emailAddress")
    private String emailAddress;
    @Column(nullable = false)
    @NotNull(message = "Missing user birthDate")
    private LocalDate birthDate;
    @Column(nullable = false)
    @NotNull(message = "Missing user registeredOn")
    private LocalDate registeredOn;
    @Column(nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    @Size(min = 1, message = "At least one organization unit is required")
    private SortedSet<String> organizationUnit = new TreeSet<>();
    @Column(nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private SortedSet<String> policy = new TreeSet<>();

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(final String emailAddress) {
        this.emailAddress = emailAddress.toLowerCase();
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(final LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public LocalDate getRegisteredOn() {
        return registeredOn;
    }

    public void setRegisteredOn(final LocalDate registeredOn) {
        this.registeredOn = registeredOn;
    }

    public SortedSet<String> getOrganizationUnit() {
        return organizationUnit;
    }

    public void setOrganizationUnit(final SortedSet<String> organizationUnit) {
        this.organizationUnit = organizationUnit;
    }

    public SortedSet<String> getPolicy() {
        return policy;
    }

    public void setPolicy(final SortedSet<String> policy) {
        this.policy = policy;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(name, user.name) && Objects.equals(firstName, user.firstName)
                && Objects.equals(lastName, user.lastName) && Objects.equals(emailAddress, user.emailAddress)
                && Objects.equals(birthDate, user.birthDate) && Objects.equals(registeredOn, user.registeredOn)
                && Objects.equals(organizationUnit, user.organizationUnit) && Objects.equals(policy, user.policy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, firstName, lastName, emailAddress, birthDate, registeredOn, organizationUnit, policy);
    }

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", emailAddress='" + emailAddress + '\'' +
                ", birthDate=" + birthDate +
                ", registeredOn=" + registeredOn +
                ", organizationUnit=" + organizationUnit +
                ", policy=" + policy +
                '}';
    }
}

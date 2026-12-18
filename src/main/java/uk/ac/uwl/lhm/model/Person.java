package uk.ac.uwl.lhm.model;

import java.time.LocalDate;
import java.util.Objects;

import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * Abstract base class for every person the system knows about
 * (A1 class diagram: Person is abstract, Patient and Practitioner inherit from it).
 *
 * <p>Abstraction: Person is never created on its own.<br>
 * Encapsulation: all fields are private and only reachable through methods.
 */
public abstract class Person {

    private final String personId;
    private final String name;
    private final LocalDate dateOfBirth;
    private String contactInfo;
    private Channel preferredChannel;

    protected Person(String personId, String name, LocalDate dateOfBirth,
                     String contactInfo, Channel preferredChannel) {
        // BR02  context Person inv: self.name.size() > 0 and self.dateOfBirth <= today
        Ocl.inv("BR02", name != null && !name.isBlank(), "self.name.size() > 0");
        Ocl.inv("BR02", dateOfBirth != null && !dateOfBirth.isAfter(LocalDate.now()),
                "self.dateOfBirth <= today");
        this.personId = Objects.requireNonNull(personId, "personId");
        this.name = name.trim();
        this.dateOfBirth = dateOfBirth;
        this.contactInfo = Objects.requireNonNull(contactInfo, "contactInfo");
        this.preferredChannel = Objects.requireNonNull(preferredChannel, "preferredChannel");
    }

    /** Polymorphic description - each subclass says what role it plays. */
    public abstract String getRole();

    public String getPersonId() {
        return personId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public Channel getPreferredChannel() {
        return preferredChannel;
    }

    public void updateContactInfo(String newContactInfo, Channel newChannel) {
        if (newContactInfo == null || newContactInfo.isBlank()) {
            throw new IllegalArgumentException("Contact info cannot be empty");
        }
        this.contactInfo = newContactInfo;
        this.preferredChannel = Objects.requireNonNull(newChannel, "newChannel");
    }

    @Override
    public String toString() {
        return getRole() + " " + personId + " (" + name + ")";
    }
}

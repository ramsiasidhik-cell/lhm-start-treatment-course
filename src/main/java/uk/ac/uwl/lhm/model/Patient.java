package uk.ac.uwl.lhm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * The client who requests treatment. Inherits common details from Person.
 *
 * <p>Multiplicities from the A1 class diagram:
 * <ul>
 *   <li>Patient owns MedicalRecord - 1 to 1 (composition: created here, never shared)</li>
 *   <li>Patient holds InsurancePolicy - 1 to 0..*</li>
 *   <li>Patient receives TreatmentCourse - 1 to 0..*</li>
 * </ul>
 */
public class Patient extends Person {

    private final LocalDate clientSince;
    private final MedicalRecord medicalRecord;          // 1
    private final List<InsurancePolicy> policies = new ArrayList<>();   // 0..*
    private final List<TreatmentCourse> courses = new ArrayList<>();    // 0..*

    public Patient(String personId, String name, LocalDate dateOfBirth,
                   String contactInfo, Channel preferredChannel, LocalDate clientSince) {
        super(personId, name, dateOfBirth, contactInfo, preferredChannel);
        this.clientSince = clientSince;
        // Composition: the record is created with the patient and lives and dies with it.
        this.medicalRecord = new MedicalRecord("MR-" + personId);
        checkInvariants();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public LocalDate getClientSince() {
        return clientSince;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void addPolicy(InsurancePolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }
        policies.add(policy);
    }

    public List<InsurancePolicy> getPolicies() {
        return Collections.unmodifiableList(policies);
    }

    public boolean isInsured() {
        return !policies.isEmpty();
    }

    /** Returns the first policy that is valid on the given date, if any. */
    public Optional<InsurancePolicy> findValidPolicy(LocalDate on) {
        return policies.stream().filter(p -> p.isValid(on)).findFirst();
    }

    /** Package-private: only TreatmentCourse links itself to its patient. */
    void addCourse(TreatmentCourse course) {
        courses.add(course);
    }

    public List<TreatmentCourse> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    /** BR03  context Patient inv: self.medicalRecord->size() = 1 */
    public final void checkInvariants() {
        Ocl.inv("BR03", medicalRecord != null, "self.medicalRecord->size() = 1");
    }
}

package uk.ac.uwl.lhm.component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.ocl.Ocl;

/** Registers and finds patients (A1 component PatientManager, provides IPatientService). */
public class PatientManager implements IPatientService {

    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Clock clock;
    private int nextId = 1;

    public PatientManager(Clock clock) {
        this.clock = clock;
    }

    /**
     * context PatientManager::registerPatient(d : PatientDetails) : Patient
     * pre  BR01: not self.patients->exists(p | p.name = d.name and p.dateOfBirth = d.dateOfBirth)
     * post BR01: self.patients->size() = self.patients@pre->size() + 1
     *            and self.patients->includes(result)
     *            and self.patients->isUnique(p | p.personId)
     */
    @Override
    public Patient registerPatient(PatientDetails d) {
        Ocl.pre("BR01", findPatient(d.name(), d.dateOfBirth()).isEmpty(),
                "not self.patients->exists(p | p.name = d.name and p.dateOfBirth = d.dateOfBirth)");
        int sizeAtPre = patients.size();

        String id = String.format("P%03d", nextId++);
        Patient patient = new Patient(id, d.name(), d.dateOfBirth(), d.contactInfo(),
                d.preferredChannel(), LocalDate.now(clock));
        patients.put(id, patient);

        Ocl.post("BR01", patients.size() == sizeAtPre + 1 && patients.containsValue(patient),
                "self.patients->size() = self.patients@pre->size() + 1 and self.patients->includes(result)");
        Ocl.inv("BR01", patients.values().stream().map(Patient::getPersonId).distinct().count() == patients.size(),
                "self.patients->isUnique(p | p.personId)");
        return patient;
    }

    @Override
    public Optional<Patient> findPatient(String patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    /** A1 assumption 1: a returning patient can be found by name and date of birth. */
    @Override
    public Optional<Patient> findPatient(String name, LocalDate dateOfBirth) {
        return patients.values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name.trim()) && p.getDateOfBirth().equals(dateOfBirth))
                .findFirst();
    }

    @Override
    public List<Patient> allPatients() {
        return new ArrayList<>(patients.values());
    }
}

package uk.ac.uwl.lhm.component;

import java.util.List;
import java.util.Optional;

import uk.ac.uwl.lhm.model.Patient;

/** Provided interface of PatientManager (A1 Task 5). */
public interface IPatientService {

    Patient registerPatient(PatientDetails details);

    Optional<Patient> findPatient(String patientId);

    Optional<Patient> findPatient(String name, java.time.LocalDate dateOfBirth);

    List<Patient> allPatients();
}

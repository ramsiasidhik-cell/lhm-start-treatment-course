package uk.ac.uwl.lhm.component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import uk.ac.uwl.lhm.model.Allergy;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.TreatmentCourse;

/** Creates treatment courses and checks allergies (A1 component TreatmentManager). */
public class TreatmentManager implements ITreatmentService {

    private final Map<String, TreatmentCourse> courses = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public TreatmentCourse startTreatment(Patient patient, Practitioner practitioner) {
        String id = String.format("C%03d", nextId++);
        TreatmentCourse course = new TreatmentCourse(id, patient, practitioner);  // BR04/BR05 checked inside
        courses.put(id, course);
        return course;
    }

    /** Extend use case Check Allergies & History: only meaningful when history exists. */
    @Override
    public List<Allergy> checkAllergies(Patient patient) {
        if (!patient.getMedicalRecord().hasHistory()) {
            return List.of();
        }
        return patient.getMedicalRecord().getAllergies();
    }

    @Override
    public Optional<TreatmentCourse> findCourse(String courseId) {
        return Optional.ofNullable(courses.get(courseId));
    }

    @Override
    public List<TreatmentCourse> listCourses() {
        return new ArrayList<>(courses.values());
    }
}

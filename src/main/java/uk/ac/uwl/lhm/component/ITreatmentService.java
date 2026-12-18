package uk.ac.uwl.lhm.component;

import java.util.List;
import java.util.Optional;

import uk.ac.uwl.lhm.model.Allergy;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.TreatmentCourse;

/** Provided interface of TreatmentManager (A1 Task 5). */
public interface ITreatmentService {

    TreatmentCourse startTreatment(Patient patient, Practitioner practitioner);

    List<Allergy> checkAllergies(Patient patient);

    Optional<TreatmentCourse> findCourse(String courseId);

    /** Case study: the site manager may request a full list of courses at any time. */
    List<TreatmentCourse> listCourses();
}

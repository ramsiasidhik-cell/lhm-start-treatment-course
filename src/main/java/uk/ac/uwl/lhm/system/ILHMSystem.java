package uk.ac.uwl.lhm.system;

import java.math.BigDecimal;
import java.util.List;

import uk.ac.uwl.lhm.component.IInsuranceService.ClaimResult;
import uk.ac.uwl.lhm.component.PatientDetails;
import uk.ac.uwl.lhm.model.Allergy;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.Service;
import uk.ac.uwl.lhm.model.TreatmentCourse;
import uk.ac.uwl.lhm.notification.Notification;

/**
 * The interface the LHMSystem component provides (A1 Task 5, Figure 5a).
 * The operations are the public methods of the A1 system class.
 * A client (web or surgery front end) only ever depends on this interface.
 */
public interface ILHMSystem {

    Patient registerPatient(PatientDetails details);

    Patient findPatient(String patientId);

    List<Allergy> checkAllergies(String patientId);

    Practitioner allocatePractitioner(String patientId);

    TreatmentCourse startTreatment(String patientId, String practitionerId);

    BigDecimal estimateCost(String courseId, List<Service> services, int durationWeeks);

    TreatmentCourse agreeEstimate(String courseId);

    void cancelCourse(String courseId);

    ClaimResult processInsuranceClaim(String courseId);

    Notification sendNotification(String recipientId, String message);

    List<TreatmentCourse> listCourses();
}

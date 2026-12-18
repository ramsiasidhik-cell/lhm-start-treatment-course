package uk.ac.uwl.lhm.system;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import uk.ac.uwl.lhm.component.IInsuranceService;
import uk.ac.uwl.lhm.component.IInsuranceService.ClaimResult;
import uk.ac.uwl.lhm.component.INotificationService;
import uk.ac.uwl.lhm.component.IPatientService;
import uk.ac.uwl.lhm.component.IPractitionerService;
import uk.ac.uwl.lhm.component.ITreatmentService;
import uk.ac.uwl.lhm.component.NotFoundException;
import uk.ac.uwl.lhm.component.PatientDetails;
import uk.ac.uwl.lhm.model.Allergy;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.Person;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.Service;
import uk.ac.uwl.lhm.model.TreatmentCourse;
import uk.ac.uwl.lhm.notification.Notification;
import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * The system class from A1 Task 2 and the principal component from A1 Task 5.
 *
 * <p>It stores no data of its own. Every call is forwarded to the inner component
 * that handles it (additive composition), and all inner components are reached
 * only through their interfaces (hierarchical composition), so any of them can be
 * swapped for another implementation - e.g. a test double - without changing this class.
 */
public class LHMSystem implements ILHMSystem {

    private final IPatientService patients;
    private final IPractitionerService practitioners;
    private final ITreatmentService treatments;
    private final IInsuranceService insurance;
    private final INotificationService notifications;
    private final Clock clock;

    /** Constructor injection: the components are plugged in from outside. */
    public LHMSystem(IPatientService patients, IPractitionerService practitioners,
                     ITreatmentService treatments, IInsuranceService insurance,
                     INotificationService notifications, Clock clock) {
        this.patients = patients;
        this.practitioners = practitioners;
        this.treatments = treatments;
        this.insurance = insurance;
        this.notifications = notifications;
        this.clock = clock;
    }

    // ---- Step 2: Register / Find Patient (include) -------------------------------

    @Override
    public Patient registerPatient(PatientDetails details) {
        return patients.registerPatient(details);
    }

    @Override
    public Patient findPatient(String patientId) {
        return patients.findPatient(patientId)
                .orElseThrow(() -> new NotFoundException("No patient with id " + patientId));
    }

    // ---- A1: Check Allergies & History (extend) ---------------------------------

    @Override
    public List<Allergy> checkAllergies(String patientId) {
        return treatments.checkAllergies(findPatient(patientId));
    }

    // ---- Step 3: Allocate Practitioner (include) --------------------------------

    @Override
    public Practitioner allocatePractitioner(String patientId) {
        findPatient(patientId);                     // patient must exist first
        return practitioners.allocatePractitioner();
    }

    // ---- Step 6 (part): create the course in PENDING state ---------------------

    @Override
    public TreatmentCourse startTreatment(String patientId, String practitionerId) {
        Patient patient = findPatient(patientId);
        Practitioner practitioner = practitioners.findPractitioner(practitionerId)
                .orElseThrow(() -> new NotFoundException("No practitioner with id " + practitionerId));
        return treatments.startTreatment(patient, practitioner);
    }

    // ---- Step 4: Estimate Treatment Cost (include) ------------------------------

    /**
     * loop [for each service in the treatment plan] addService(service), then the
     * contact practitioner records the estimate.
     */
    @Override
    public BigDecimal estimateCost(String courseId, List<Service> services, int durationWeeks) {
        TreatmentCourse course = findCourse(courseId);
        for (Service s : services) {
            course.addService(s);
        }
        course.recordEstimate(durationWeeks);
        return course.getEstimatedCost();
    }

    // ---- Steps 5-7: agree, insurance (A4/A5), start, notify ---------------------

    /**
     * context LHMSystem::agreeEstimate(courseId : String) : TreatmentCourse
     * post BR14: result.status = CourseStatus::ACTIVE and
     *            result.notifications->size() = result.notifications@pre->size() + 2
     */
    @Override
    public TreatmentCourse agreeEstimate(String courseId) {
        TreatmentCourse course = findCourse(courseId);
        int notificationsAtPre = course.getNotifications().size();

        course.agreeCost();                                   // step 5
        if (course.getPatient().isInsured()) {                // opt [patient is insured]
            processInsuranceClaim(courseId);                  // A4 / A5
        }
        course.start(today());                                // step 6
        notifications.sendCourseStarted(course);              // step 7

        Ocl.post("BR14", course.getNotifications().size() == notificationsAtPre + 2,
                "result.notifications->size() = result.notifications@pre->size() + 2");
        return course;
    }

    /** A3: the patient still declines the revised estimate. */
    @Override
    public void cancelCourse(String courseId) {
        findCourse(courseId).cancel();
    }

    @Override
    public ClaimResult processInsuranceClaim(String courseId) {
        return insurance.processInsuranceClaim(findCourse(courseId), today());
    }

    @Override
    public Notification sendNotification(String recipientId, String message) {
        Person recipient = patients.findPatient(recipientId).map(p -> (Person) p)
                .or(() -> practitioners.findPractitioner(recipientId).map(p -> (Person) p))
                .orElseThrow(() -> new NotFoundException("No person with id " + recipientId));
        return notifications.sendNotification(recipient, message);
    }

    @Override
    public List<TreatmentCourse> listCourses() {
        return treatments.listCourses();
    }

    // ---- helpers -----------------------------------------------------------------

    private TreatmentCourse findCourse(String courseId) {
        return treatments.findCourse(courseId)
                .orElseThrow(() -> new NotFoundException("No course with id " + courseId));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}

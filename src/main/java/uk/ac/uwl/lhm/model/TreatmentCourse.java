package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import uk.ac.uwl.lhm.notification.Notification;
import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * The treatment course that the Start Treatment Course use case creates.
 *
 * <p>Multiplicities (A1 class diagram):
 * <ul>
 *   <li>Patient receives TreatmentCourse   1 to 0..*  -> {@code patient}</li>
 *   <li>has a contact Practitioner         0..* to 1  -> {@code contactPractitioner}</li>
 *   <li>TreatmentCourse owns Service       1 to 1..*  -> {@code services} (composition)</li>
 *   <li>covered by InsurancePolicy         0..* to 0..1 -> {@code policy} (may be null)</li>
 *   <li>TreatmentCourse sends Notification 1 to 0..*  -> {@code notifications}</li>
 * </ul>
 * Every public operation is guarded by the OCL constraints listed in the report.
 */
public final class TreatmentCourse {

    private final String courseId;
    private final Patient patient;                                   // 1
    private final Practitioner contactPractitioner;                  // 1
    private final List<Service> services = new ArrayList<>();        // 1..* (once agreed)
    private final List<Notification> notifications = new ArrayList<>(); // 0..*
    private InsurancePolicy policy;                                  // 0..1

    private CourseStatus status = CourseStatus.PENDING;
    private BigDecimal estimatedCost;
    private int estimatedDurationWeeks;
    private boolean costAgreed;
    private BigDecimal surcharge = BigDecimal.ZERO.setScale(2);
    private LocalDate startDate;

    public TreatmentCourse(String courseId, Patient patient, Practitioner contactPractitioner) {
        // BR04  context TreatmentCourse inv: self.contactPractitioner->size() = 1
        Ocl.inv("BR04", contactPractitioner != null, "self.contactPractitioner->size() = 1");
        // BR05  context TreatmentCourse::new pre: contactPractitioner.isAvailable()
        Ocl.pre("BR05", contactPractitioner.isAvailable(), "contactPractitioner.isAvailable()");
        this.courseId = Objects.requireNonNull(courseId, "courseId");
        this.patient = Objects.requireNonNull(patient, "patient");
        this.contactPractitioner = contactPractitioner;
        // keep both ends of the bidirectional associations consistent
        patient.addCourse(this);
        contactPractitioner.addCourse(this);
        checkInvariants();
    }

    /**
     * context TreatmentCourse::addService(s : Service)
     * pre BR10a: self.status = CourseStatus::PENDING
     * pre BR08 : s.oclIsTypeOf(Vaccination) implies
     *            not self.patient.medicalRecord.allergies
     *                ->exists(a | a.substance = s.oclAsType(Vaccination).vaccineType)
     * post     : self.services->includes(s) and
     *            self.services->size() = self.services@pre->size() + 1
     */
    public void addService(Service s) {
        Objects.requireNonNull(s, "service");
        Ocl.pre("BR10", status == CourseStatus.PENDING, "self.status = CourseStatus::PENDING");
        if (s instanceof Vaccination) {
            Vaccination v = (Vaccination) s;
            boolean allergic = patient.getMedicalRecord().findAllergyTo(v.getVaccineType()).isPresent();
            Ocl.pre("BR08", !allergic,
                    "not self.patient.medicalRecord.allergies->exists(a | a.substance = s.vaccineType)");
        }
        int sizeAtPre = services.size();                 // services@pre->size()

        services.add(s);

        Ocl.post("BR08", services.contains(s) && services.size() == sizeAtPre + 1,
                "self.services->includes(s) and self.services->size() = self.services@pre->size() + 1");
    }

    /** A3: practitioner revises the plan before the estimate is agreed. */
    public void removeService(String serviceId) {
        Ocl.pre("BR10", status == CourseStatus.PENDING, "self.status = CourseStatus::PENDING");
        services.removeIf(s -> s.getServiceId().equals(serviceId));
    }

    /**
     * context TreatmentCourse::calculateTotal() : Real
     * post BR09: result = self.services->collect(s | s.calculateFee())->sum()
     */
    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Service s : services) {
            total = total.add(s.calculateFee());   // polymorphic call
        }
        BigDecimal expected = services.stream().map(Service::calculateFee)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        Ocl.post("BR09", total.compareTo(expected) == 0,
                "result = self.services->collect(s | s.calculateFee())->sum()");
        return total;
    }

    /**
     * The contact practitioner records the estimate.
     * context TreatmentCourse::recordEstimate(weeks : Integer)
     * pre  BR10: self.status = CourseStatus::PENDING and self.services->notEmpty()
     * pre  BR15: weeks > 0
     * post BR07: self.estimatedCost = self.contactPractitioner.estimateCost(self.services)
     *            and self.costAgreed = false
     */
    public void recordEstimate(int weeks) {
        Ocl.pre("BR10", status == CourseStatus.PENDING && !services.isEmpty(),
                "self.status = CourseStatus::PENDING and self.services->notEmpty()");
        Ocl.pre("BR15", weeks > 0, "weeks > 0");

        this.estimatedCost = contactPractitioner.estimateCost(services);
        this.estimatedDurationWeeks = weeks;
        this.costAgreed = false;    // any new estimate must be agreed again (A3)

        Ocl.post("BR07", estimatedCost.compareTo(calculateTotal()) == 0 && !costAgreed,
                "self.estimatedCost = self.contactPractitioner.estimateCost(self.services)");
        checkInvariants();
    }

    /**
     * Client agrees the estimate at the start of treatment.
     * context TreatmentCourse::agreeCost()
     * pre  BR10: self.status = CourseStatus::PENDING and self.services->notEmpty()
     *            and self.estimatedCost->notEmpty()
     * post     : self.costAgreed = true
     */
    public void agreeCost() {
        Ocl.pre("BR10", status == CourseStatus.PENDING && !services.isEmpty() && estimatedCost != null,
                "self.status = PENDING and self.services->notEmpty() and self.estimatedCost->notEmpty()");
        this.costAgreed = true;
        Ocl.post("BR10", costAgreed, "self.costAgreed = true");
    }

    /**
     * context TreatmentCourse::applyInsurance(p : InsurancePolicy, today : Date)
     * pre  BR13: self.patient.policies->includes(p) and p.isValid(today)
     * post BR13: self.policy = p and self.surcharge = p.calculateSurcharge(self.estimatedCost)
     */
    public void applyInsurance(InsurancePolicy p, LocalDate today) {
        Ocl.pre("BR13", p != null && patient.getPolicies().contains(p) && p.isValid(today),
                "self.patient.policies->includes(p) and p.isValid(today)");
        Ocl.pre("BR10", estimatedCost != null, "self.estimatedCost->notEmpty()");

        this.policy = p;
        this.surcharge = p.calculateSurcharge(estimatedCost);

        Ocl.post("BR13", policy == p && surcharge.compareTo(p.calculateSurcharge(estimatedCost)) == 0,
                "self.policy = p and self.surcharge = p.calculateSurcharge(self.estimatedCost)");
    }

    /**
     * context TreatmentCourse::start(today : Date)
     * pre  BR11: self.costAgreed = true and self.status = CourseStatus::PENDING
     * post BR11: self.status = CourseStatus::ACTIVE and self.startDate = today
     */
    public void start(LocalDate today) {
        Ocl.pre("BR11", costAgreed && status == CourseStatus.PENDING,
                "self.costAgreed = true and self.status = CourseStatus::PENDING");

        this.status = CourseStatus.ACTIVE;
        this.startDate = today;

        Ocl.post("BR11", status == CourseStatus.ACTIVE && today.equals(startDate),
                "self.status = CourseStatus::ACTIVE and self.startDate = today");
        checkInvariants();
    }

    /** A3: patient still declines - the use case ends with no active course. */
    public void cancel() {
        Ocl.pre("BR11", status == CourseStatus.PENDING, "self.status = CourseStatus::PENDING");
        this.status = CourseStatus.CANCELLED;
    }

    public void recordNotification(Notification n) {
        notifications.add(Objects.requireNonNull(n));
    }

    /**
     * Invariants that must hold whenever the course is observed.
     * BR04 inv: self.contactPractitioner->size() = 1
     * BR07 inv: self.estimatedCost->notEmpty() implies self.estimatedCost >= 0
     * BR11 inv: self.status = CourseStatus::ACTIVE implies (self.costAgreed and self.services->notEmpty())
     * BR15 inv: self.estimatedCost->notEmpty() implies self.estimatedDurationWeeks > 0
     */
    public final void checkInvariants() {
        Ocl.inv("BR04", contactPractitioner != null, "self.contactPractitioner->size() = 1");
        Ocl.inv("BR07", estimatedCost == null || estimatedCost.signum() >= 0,
                "self.estimatedCost >= 0");
        Ocl.inv("BR11", status != CourseStatus.ACTIVE || (costAgreed && !services.isEmpty()),
                "self.status = ACTIVE implies (self.costAgreed and self.services->notEmpty())");
        Ocl.inv("BR15", estimatedCost == null || estimatedDurationWeeks > 0,
                "self.estimatedDurationWeeks > 0");
    }

    /** What the client pays: estimate plus any insurer surcharge. */
    public BigDecimal getTotalPayable() {
        return estimatedCost == null ? BigDecimal.ZERO.setScale(2) : estimatedCost.add(surcharge);
    }

    public String getCourseId() { return courseId; }
    public Patient getPatient() { return patient; }
    public Practitioner getContactPractitioner() { return contactPractitioner; }
    public List<Service> getServices() { return Collections.unmodifiableList(services); }
    public List<Notification> getNotifications() { return Collections.unmodifiableList(notifications); }
    public InsurancePolicy getPolicy() { return policy; }
    public CourseStatus getStatus() { return status; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public int getEstimatedDurationWeeks() { return estimatedDurationWeeks; }
    public boolean isCostAgreed() { return costAgreed; }
    public BigDecimal getSurcharge() { return surcharge; }
    public LocalDate getStartDate() { return startDate; }
}

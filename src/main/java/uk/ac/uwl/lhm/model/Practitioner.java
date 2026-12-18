package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * The contact practitioner who estimates cost and leads treatment courses.
 *
 * <p>Multiplicity: TreatmentCourse has a contact Practitioner - 0..* to 1,
 * so one practitioner can lead many courses, up to {@code maxCaseload}.
 */
public class Practitioner extends Person {

    private final String staffId;
    private final String specialism;
    private boolean available;
    private final int maxCaseload;
    private final List<TreatmentCourse> courses = new ArrayList<>();   // 0..*

    public Practitioner(String personId, String name, LocalDate dateOfBirth,
                        String contactInfo, Channel preferredChannel,
                        String staffId, String specialism, boolean available, int maxCaseload) {
        super(personId, name, dateOfBirth, contactInfo, preferredChannel);
        if (maxCaseload < 1) {
            throw new IllegalArgumentException("maxCaseload must be at least 1");
        }
        this.staffId = staffId;
        this.specialism = specialism;
        this.available = available;
        this.maxCaseload = maxCaseload;
    }

    @Override
    public String getRole() {
        return "Practitioner";
    }

    /** Available = on duty AND has room for another course. */
    public boolean isAvailable() {
        return available && activeCaseload() < maxCaseload;
    }

    /** Courses still on this practitioner's books (cancelled ones are not counted). */
    public long activeCaseload() {
        return courses.stream().filter(c -> c.getStatus() != CourseStatus.CANCELLED).count();
    }

    public void setOnDuty(boolean onDuty) {
        this.available = onDuty;
    }

    /**
     * The contact practitioner estimates the cost of a set of services.
     * Polymorphism: each Service subclass works out its own fee.
     */
    public BigDecimal estimateCost(List<Service> services) {
        return services.stream()
                .map(Service::calculateFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Package-private: called only by TreatmentCourse to keep both ends of the link in step. */
    void addCourse(TreatmentCourse course) {
        courses.add(course);
        checkInvariants();
    }

    public List<TreatmentCourse> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public String getStaffId() {
        return staffId;
    }

    public String getSpecialism() {
        return specialism;
    }

    public int getMaxCaseload() {
        return maxCaseload;
    }

    /**
     * BR06  context Practitioner inv:
     *   self.courses->select(c | c.status <> CourseStatus::CANCELLED)->size() <= self.maxCaseload
     */
    public final void checkInvariants() {
        Ocl.inv("BR06", activeCaseload() <= maxCaseload,
                "self.courses->select(c | c.status <> CourseStatus::CANCELLED)->size() <= self.maxCaseload");
    }
}

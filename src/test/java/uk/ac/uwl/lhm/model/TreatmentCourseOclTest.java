package uk.ac.uwl.lhm.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.ac.uwl.lhm.TestFixtures.TODAY;
import static uk.ac.uwl.lhm.TestFixtures.gbp;
import static uk.ac.uwl.lhm.TestFixtures.patient;
import static uk.ac.uwl.lhm.TestFixtures.practitioner;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import uk.ac.uwl.lhm.ocl.Ocl;
import uk.ac.uwl.lhm.ocl.OclViolationException;

/**
 * One or more tests per OCL constraint on TreatmentCourse and its associations.
 * Each failing case asserts the rule id, so the test proves the right rule fired.
 */
class TreatmentCourseOclTest {

    private Patient patient;
    private Practitioner practitioner;
    private TreatmentCourse course;

    @BeforeEach
    void setUp() {
        patient = patient("P900");
        practitioner = practitioner("S900", true, 3);
        course = new TreatmentCourse("C900", patient, practitioner);
    }

    private Consultation consult() {
        return new Consultation("SV-A", "Consult", gbp("120.00"), 30);
    }

    private static void assertRule(String ruleId, Ocl.Kind kind, OclViolationException e) {
        assertEquals(ruleId, e.getRuleId());
        assertEquals(kind, e.getKind());
    }

    // ---- multiplicities & associations ------------------------------------------

    @Test
    @DisplayName("BR03: every patient is created with exactly one medical record")
    void patientHasOneMedicalRecord() {
        assertNotNull(patient.getMedicalRecord());
        assertEquals("MR-P900", patient.getMedicalRecord().getRecordId());
    }

    @Test
    @DisplayName("BR04: a course must have exactly one contact practitioner")
    void courseNeedsContactPractitioner() {
        OclViolationException e = assertThrows(OclViolationException.class,
                () -> new TreatmentCourse("C1", patient, null));
        assertRule("BR04", Ocl.Kind.INV, e);
    }

    @Test
    @DisplayName("Both ends of the Patient/Practitioner associations are linked")
    void bidirectionalLinks() {
        assertTrue(patient.getCourses().contains(course));
        assertTrue(practitioner.getCourses().contains(course));
        assertSame(practitioner, course.getContactPractitioner());
    }

    @Test
    @DisplayName("BR05: an unavailable practitioner cannot be the contact practitioner")
    void offDutyPractitionerRejected() {
        Practitioner offDuty = practitioner("S901", false, 3);
        OclViolationException e = assertThrows(OclViolationException.class,
                () -> new TreatmentCourse("C2", patient, offDuty));
        assertRule("BR05", Ocl.Kind.PRE, e);
    }

    @Test
    @DisplayName("BR06: a practitioner never exceeds their caseload")
    void caseloadLimit() {
        Practitioner small = practitioner("S902", true, 1);
        new TreatmentCourse("C3", patient, small);
        assertFalse(small.isAvailable());
        assertThrows(OclViolationException.class, () -> new TreatmentCourse("C4", patient, small));
        assertEquals(1, small.activeCaseload());
    }

    // ---- addService --------------------------------------------------------------

    @Test
    @DisplayName("BR08 post: addService adds exactly one service")
    void addServicePostcondition() {
        course.addService(consult());
        assertEquals(1, course.getServices().size());
    }

    @Test
    @DisplayName("BR08 pre: a vaccine the patient is allergic to cannot be added (navigation)")
    void allergicVaccineBlocked() {
        patient.getMedicalRecord().addAllergy(new Allergy("Influenza", Allergy.Severity.MODERATE));
        Vaccination flu = new Vaccination("SV-F", "Flu", gbp("25.00"), "influenza", gbp("15.00"));
        OclViolationException e = assertThrows(OclViolationException.class, () -> course.addService(flu));
        assertRule("BR08", Ocl.Kind.PRE, e);
        assertTrue(course.getServices().isEmpty());
    }

    @Test
    @DisplayName("BR08: a vaccine for a different substance is still allowed")
    void nonAllergicVaccineAllowed() {
        patient.getMedicalRecord().addAllergy(new Allergy("Penicillin", Allergy.Severity.SEVERE));
        course.addService(new Vaccination("SV-H", "Hep B", gbp("40.00"), "Hepatitis B", gbp("20.00")));
        assertEquals(1, course.getServices().size());
    }

    // ---- calculateTotal / estimate ------------------------------------------------

    @Test
    @DisplayName("BR09: calculateTotal = sum of each service's calculateFee()")
    void totalIsSumOfFees() {
        course.addService(consult());
        course.addService(new Operation("SV-O", "Op", gbp("1000.00"), 2));
        assertEquals(gbp("1620.00"), course.calculateTotal());
    }

    @Test
    @DisplayName("BR10: an estimate needs at least one service (multiplicity 1..*)")
    void estimateNeedsServices() {
        OclViolationException e = assertThrows(OclViolationException.class, () -> course.recordEstimate(4));
        assertRule("BR10", Ocl.Kind.PRE, e);
    }

    @Test
    @DisplayName("BR15: estimated duration must be greater than zero")
    void durationMustBePositive() {
        course.addService(consult());
        OclViolationException e = assertThrows(OclViolationException.class, () -> course.recordEstimate(0));
        assertRule("BR15", Ocl.Kind.PRE, e);
    }

    @Test
    @DisplayName("A3: a new estimate resets the agreement")
    void reEstimateResetsAgreement() {
        course.addService(consult());
        course.recordEstimate(2);
        course.agreeCost();
        course.recordEstimate(3);
        assertFalse(course.isCostAgreed());
    }

    // ---- start ---------------------------------------------------------------------

    @Test
    @DisplayName("BR11 pre: a course cannot start before the cost is agreed")
    void cannotStartWithoutAgreement() {
        course.addService(consult());
        course.recordEstimate(2);
        OclViolationException e = assertThrows(OclViolationException.class, () -> course.start(TODAY));
        assertRule("BR11", Ocl.Kind.PRE, e);
        assertEquals(CourseStatus.PENDING, course.getStatus());
    }

    @Test
    @DisplayName("BR11 post: after start the course is ACTIVE with today's start date")
    void startSetsActiveAndDate() {
        course.addService(consult());
        course.recordEstimate(2);
        course.agreeCost();
        course.start(TODAY);
        assertEquals(CourseStatus.ACTIVE, course.getStatus());
        assertEquals(TODAY, course.getStartDate());
    }

    @Test
    @DisplayName("BR10: services cannot be added once the course is ACTIVE")
    void noServicesAfterStart() {
        course.addService(consult());
        course.recordEstimate(2);
        course.agreeCost();
        course.start(TODAY);
        OclViolationException e = assertThrows(OclViolationException.class, () -> course.addService(consult()));
        assertRule("BR10", Ocl.Kind.PRE, e);
    }

    // ---- insurance -------------------------------------------------------------------

    @Test
    @DisplayName("BR12: an insurer surcharge above 50% is rejected")
    void surchargeRateLimit() {
        OclViolationException e = assertThrows(OclViolationException.class,
                () -> new InsurancePolicy("X", "Ins", gbp("0.60"), TODAY.plusYears(1)));
        assertRule("BR12", Ocl.Kind.INV, e);
    }

    @Test
    @DisplayName("BR13 pre: the policy must belong to this course's patient")
    void policyMustBelongToPatient() {
        course.addService(consult());
        course.recordEstimate(2);
        InsurancePolicy someoneElses = new InsurancePolicy("X1", "Ins", gbp("0.10"), TODAY.plusYears(1));
        OclViolationException e = assertThrows(OclViolationException.class,
                () -> course.applyInsurance(someoneElses, TODAY));
        assertRule("BR13", Ocl.Kind.PRE, e);
    }

    @Test
    @DisplayName("BR13 pre: an expired policy cannot be applied")
    void expiredPolicyRejected() {
        course.addService(consult());
        course.recordEstimate(2);
        InsurancePolicy expired = new InsurancePolicy("X2", "Ins", gbp("0.10"), LocalDate.of(2025, 1, 1));
        patient.addPolicy(expired);
        assertThrows(OclViolationException.class, () -> course.applyInsurance(expired, TODAY));
    }

    @Test
    @DisplayName("BR13 post: surcharge = policy rate x estimate")
    void surchargeApplied() {
        course.addService(consult());           // 120.00
        course.recordEstimate(2);
        InsurancePolicy p = new InsurancePolicy("X3", "Ins", gbp("0.10"), TODAY.plusYears(1));
        patient.addPolicy(p);
        course.applyInsurance(p, TODAY);
        assertEquals(gbp("12.00"), course.getSurcharge());
        assertEquals(gbp("132.00"), course.getTotalPayable());
    }

    // ---- person ------------------------------------------------------------------------

    @Test
    @DisplayName("BR02: a person cannot have a blank name or a future date of birth")
    void personInvariants() {
        assertThrows(OclViolationException.class, () -> new Patient("P1", " ", LocalDate.of(1990, 1, 1),
                "a@b.c", Channel.EMAIL, TODAY));
        assertThrows(OclViolationException.class, () -> new Patient("P1", "Name", LocalDate.now().plusDays(1),
                "a@b.c", Channel.EMAIL, TODAY));
    }
}

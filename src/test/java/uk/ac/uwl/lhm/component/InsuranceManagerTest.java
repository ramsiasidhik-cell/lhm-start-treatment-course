package uk.ac.uwl.lhm.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static uk.ac.uwl.lhm.TestFixtures.TODAY;
import static uk.ac.uwl.lhm.TestFixtures.gbp;
import static uk.ac.uwl.lhm.TestFixtures.patient;
import static uk.ac.uwl.lhm.TestFixtures.practitioner;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import uk.ac.uwl.lhm.component.IInsuranceService.ClaimResult;
import uk.ac.uwl.lhm.model.Consultation;
import uk.ac.uwl.lhm.model.InsurancePolicy;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.TreatmentCourse;

/** Unit tests for Process Insurance Claim (A1 extend use case, flows A4 and A5). */
class InsuranceManagerTest {

    private final InsuranceManager insurance = new InsuranceManager();
    private Patient patient;
    private TreatmentCourse course;

    @BeforeEach
    void setUp() {
        patient = patient("P1");
        course = new TreatmentCourse("C1", patient, practitioner("S1", true, 3));
        course.addService(new Consultation("SV", "Consult", gbp("200.00"), 30));
        course.recordEstimate(1);
    }

    @Test
    @DisplayName("Uninsured patient -> NOT_INSURED, no surcharge")
    void notInsured() {
        assertEquals(ClaimResult.NOT_INSURED, insurance.processInsuranceClaim(course, TODAY));
        assertEquals(gbp("0.00"), course.getSurcharge());
    }

    @Test
    @DisplayName("A4: valid policy -> APPROVED and surcharge applied")
    void approved() {
        patient.addPolicy(new InsurancePolicy("POL1", "Ins", gbp("0.15"), TODAY.plusMonths(6)));
        assertEquals(ClaimResult.APPROVED, insurance.processInsuranceClaim(course, TODAY));
        assertEquals(gbp("30.00"), course.getSurcharge());
        assertEquals(gbp("230.00"), course.getTotalPayable());
    }

    @Test
    @DisplayName("A5: only an expired policy -> REJECTED, patient self-pays")
    void rejected() {
        patient.addPolicy(new InsurancePolicy("POL2", "Ins", gbp("0.15"), LocalDate.of(2025, 6, 30)));
        assertEquals(ClaimResult.REJECTED, insurance.processInsuranceClaim(course, TODAY));
        assertNull(course.getPolicy());
        assertEquals(gbp("200.00"), course.getTotalPayable());
    }

    @Test
    @DisplayName("Boundary: a policy is still valid on its last day")
    void validOnLastDay() {
        patient.addPolicy(new InsurancePolicy("POL3", "Ins", gbp("0.10"), TODAY));
        assertEquals(ClaimResult.APPROVED, insurance.processInsuranceClaim(course, TODAY));
    }
}

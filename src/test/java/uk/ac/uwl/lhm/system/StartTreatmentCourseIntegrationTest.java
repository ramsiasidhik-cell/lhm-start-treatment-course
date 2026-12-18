package uk.ac.uwl.lhm.system;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.ac.uwl.lhm.TestFixtures.TODAY;
import static uk.ac.uwl.lhm.TestFixtures.gbp;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import uk.ac.uwl.lhm.TestFixtures;
import uk.ac.uwl.lhm.app.SeedData;
import uk.ac.uwl.lhm.component.IInsuranceService.ClaimResult;
import uk.ac.uwl.lhm.component.NoPractitionerAvailableException;
import uk.ac.uwl.lhm.component.NotFoundException;
import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.model.CourseStatus;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.TreatmentCourse;
import uk.ac.uwl.lhm.notification.FakeMessageSender;
import uk.ac.uwl.lhm.ocl.OclViolationException;

/**
 * Integration tests: the whole Start Treatment Course use case through the
 * ILHMSystem interface, with all real components wired together and seed data loaded.
 * Only the message senders are fakes, so no real email/SMS is sent.
 */
class StartTreatmentCourseIntegrationTest {

    private ILHMSystem lhm;
    private FakeMessageSender email;
    private FakeMessageSender sms;

    @BeforeEach
    void setUp() {
        email = new FakeMessageSender("EMAIL");
        sms = new FakeMessageSender("SMS");
        LHMSystemFactory.Assembly a = LHMSystemFactory.create(TestFixtures.FIXED_CLOCK,
                Map.of(Channel.EMAIL, email, Channel.SMS, sms));
        SeedData.load(a);
        lhm = a.system();
    }

    @Test
    @DisplayName("Main success scenario (+A1, +A4): insured patient with history starts a course")
    void mainSuccessScenario() {
        assertEquals(2, lhm.checkAllergies(SeedData.SARA_ID).size());                // A1
        Practitioner p = lhm.allocatePractitioner(SeedData.SARA_ID);                  // step 3
        assertEquals("S002", p.getPersonId());                                        // S001 is off duty
        TreatmentCourse c = lhm.startTreatment(SeedData.SARA_ID, p.getPersonId());
        assertEquals(gbp("4980.00"), lhm.estimateCost(c.getCourseId(), SeedData.standardPlan(), 6)); // step 4
        lhm.agreeEstimate(c.getCourseId());                                           // steps 5-7

        assertAll(
                () -> assertEquals(CourseStatus.ACTIVE, c.getStatus()),
                () -> assertEquals(TODAY, c.getStartDate()),
                () -> assertEquals(gbp("498.00"), c.getSurcharge()),                  // 10% surcharge
                () -> assertEquals(gbp("5478.00"), c.getTotalPayable()),
                () -> assertEquals(2, c.getNotifications().size()),                   // BR14
                () -> assertEquals(2, email.messages.size()));
    }

    @Test
    @DisplayName("New walk-in patient with no history: allergy check returns nothing")
    void newPatientNoHistory() {
        assertTrue(lhm.checkAllergies(SeedData.LUCY_ID).isEmpty());
    }

    @Test
    @DisplayName("A2: when every practitioner is busy, allocation fails")
    void noPractitionerAvailable() {
        // S002 has room for 3 courses, S003 for 2 -> 5 courses fill every caseload
        for (int i = 0; i < 5; i++) {
            Practitioner p = lhm.allocatePractitioner(SeedData.LUCY_ID);
            lhm.startTreatment(SeedData.LUCY_ID, p.getPersonId());
        }
        assertThrows(NoPractitionerAvailableException.class, () -> lhm.allocatePractitioner(SeedData.LUCY_ID));
    }

    @Test
    @DisplayName("A3: patient rejects, practitioner revises, patient agrees the lower estimate")
    void reviseEstimate() {
        Practitioner p = lhm.allocatePractitioner(SeedData.LUCY_ID);
        TreatmentCourse c = lhm.startTreatment(SeedData.LUCY_ID, p.getPersonId());
        lhm.estimateCost(c.getCourseId(), SeedData.standardPlan(), 6);
        c.removeService("SV-2");
        assertEquals(gbp("180.00"), lhm.estimateCost(c.getCourseId(), List.of(), 2));
        lhm.agreeEstimate(c.getCourseId());
        assertEquals(gbp("180.00"), c.getTotalPayable());
    }

    @Test
    @DisplayName("A3: patient still declines -> course cancelled, nothing sent")
    void patientDeclines() {
        Practitioner p = lhm.allocatePractitioner(SeedData.LUCY_ID);
        TreatmentCourse c = lhm.startTreatment(SeedData.LUCY_ID, p.getPersonId());
        lhm.estimateCost(c.getCourseId(), SeedData.standardPlan(), 6);
        lhm.cancelCourse(c.getCourseId());
        assertEquals(CourseStatus.CANCELLED, c.getStatus());
        assertTrue(email.messages.isEmpty());
    }

    @Test
    @DisplayName("A5: expired policy -> claim rejected, course starts as self-pay, SMS to patient")
    void insurerRejects() {
        Practitioner p = lhm.allocatePractitioner(SeedData.OMAR_ID);
        TreatmentCourse c = lhm.startTreatment(SeedData.OMAR_ID, p.getPersonId());
        lhm.estimateCost(c.getCourseId(), List.of(SeedData.consultation("SV-1")), 1);
        assertEquals(ClaimResult.REJECTED, lhm.processInsuranceClaim(c.getCourseId()));
        lhm.agreeEstimate(c.getCourseId());
        assertEquals(gbp("0.00"), c.getSurcharge());
        assertEquals(1, sms.messages.size());          // Omar prefers SMS
        assertEquals(1, email.messages.size());        // practitioner prefers email
    }

    @Test
    @DisplayName("BR08 end-to-end: flu vaccine refused for a patient allergic to Influenza")
    void allergyBlocksVaccine() {
        Practitioner p = lhm.allocatePractitioner(SeedData.SARA_ID);
        TreatmentCourse c = lhm.startTreatment(SeedData.SARA_ID, p.getPersonId());
        assertThrows(OclViolationException.class,
                () -> lhm.estimateCost(c.getCourseId(), List.of(SeedData.fluVaccine("SV-3")), 1));
    }

    @Test
    @DisplayName("BR11 end-to-end: agreeing before an estimate exists is refused")
    void agreeWithoutEstimate() {
        Practitioner p = lhm.allocatePractitioner(SeedData.LUCY_ID);
        TreatmentCourse c = lhm.startTreatment(SeedData.LUCY_ID, p.getPersonId());
        assertThrows(OclViolationException.class, () -> lhm.agreeEstimate(c.getCourseId()));
        assertEquals(CourseStatus.PENDING, c.getStatus());
    }

    @Test
    @DisplayName("Unknown ids give a clear NotFoundException")
    void unknownIds() {
        assertThrows(NotFoundException.class, () -> lhm.findPatient("P999"));
        assertThrows(NotFoundException.class, () -> lhm.startTreatment(SeedData.SARA_ID, "S999"));
        assertThrows(NotFoundException.class, () -> lhm.agreeEstimate("C999"));
    }

    @Test
    @DisplayName("Site manager can list every treatment course")
    void siteManagerList() {
        Practitioner p = lhm.allocatePractitioner(SeedData.LUCY_ID);
        lhm.startTreatment(SeedData.LUCY_ID, p.getPersonId());
        lhm.startTreatment(SeedData.SARA_ID, p.getPersonId());
        assertEquals(2, lhm.listCourses().size());
    }
}

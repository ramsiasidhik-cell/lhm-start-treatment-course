package uk.ac.uwl.lhm.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uk.ac.uwl.lhm.TestFixtures.patient;
import static uk.ac.uwl.lhm.TestFixtures.practitioner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.TreatmentCourse;

/** Unit tests for the allocation loop (A1 sequence diagram) and alternative flow A2. */
class PractitionerManagerTest {

    private PractitionerManager manager;

    @BeforeEach
    void setUp() {
        manager = new PractitionerManager();
    }

    @Test
    @DisplayName("Loop skips off-duty practitioners and stops at the first available one")
    void skipsOffDuty() {
        manager.addPractitioner(practitioner("S1", false, 3));
        Practitioner available = practitioner("S2", true, 3);
        manager.addPractitioner(available);
        manager.addPractitioner(practitioner("S3", true, 3));
        assertEquals(available, manager.allocatePractitioner());
    }

    @Test
    @DisplayName("A practitioner with a full caseload is skipped")
    void skipsFullCaseload() {
        Practitioner full = practitioner("S1", true, 1);
        Practitioner next = practitioner("S2", true, 1);
        manager.addPractitioner(full);
        manager.addPractitioner(next);
        new TreatmentCourse("C1", patient("P1"), full);
        assertEquals(next, manager.allocatePractitioner());
    }

    @Test
    @DisplayName("A cancelled course frees a slot in the caseload")
    void cancelledCourseFreesSlot() {
        Practitioner p = practitioner("S1", true, 1);
        manager.addPractitioner(p);
        TreatmentCourse c = new TreatmentCourse("C1", patient("P1"), p);
        c.cancel();
        assertEquals(p, manager.allocatePractitioner());
    }

    @Test
    @DisplayName("A2: no available practitioner -> NoPractitionerAvailableException")
    void noneAvailable() {
        manager.addPractitioner(practitioner("S1", false, 3));
        assertThrows(NoPractitionerAvailableException.class, () -> manager.allocatePractitioner());
    }
}

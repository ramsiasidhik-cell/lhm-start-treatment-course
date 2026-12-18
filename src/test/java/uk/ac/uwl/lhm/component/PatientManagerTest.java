package uk.ac.uwl.lhm.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import uk.ac.uwl.lhm.TestFixtures;
import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.ocl.OclViolationException;

/** Unit tests for the PatientManager component (Register / Find Patient). */
class PatientManagerTest {

    private PatientManager manager;
    private final PatientDetails sara =
            new PatientDetails("Sara Ahmed", LocalDate.of(1995, 5, 10), "sara@mail.example", Channel.EMAIL);

    @BeforeEach
    void setUp() {
        manager = new PatientManager(TestFixtures.FIXED_CLOCK);
    }

    @Test
    @DisplayName("Registering a patient assigns a unique id and the clientSince date")
    void registerAssignsIdAndDate() {
        Patient p = manager.registerPatient(sara);
        assertEquals("P001", p.getPersonId());
        assertEquals(TestFixtures.TODAY, p.getClientSince());
        assertEquals(1, manager.allPatients().size());
    }

    @Test
    @DisplayName("BR01: ids are unique across registrations")
    void idsAreUnique() {
        Patient a = manager.registerPatient(sara);
        Patient b = manager.registerPatient(
                new PatientDetails("Omar Haddad", LocalDate.of(1971, 9, 30), "+447700900456", Channel.SMS));
        assertNotEquals(a.getPersonId(), b.getPersonId());
    }

    @Test
    @DisplayName("BR01 pre: the same person (name + date of birth) cannot be registered twice")
    void duplicateRegistrationRejected() {
        manager.registerPatient(sara);
        OclViolationException e = assertThrows(OclViolationException.class, () -> manager.registerPatient(sara));
        assertEquals("BR01", e.getRuleId());
        assertEquals(1, manager.allPatients().size());
    }

    @Test
    @DisplayName("Existing patient can be found by id or by name and date of birth")
    void findExistingPatient() {
        Patient p = manager.registerPatient(sara);
        assertEquals(p, manager.findPatient("P001").orElseThrow());
        assertEquals(p, manager.findPatient("sara ahmed", LocalDate.of(1995, 5, 10)).orElseThrow());
        assertTrue(manager.findPatient("P999").isEmpty());
    }
}

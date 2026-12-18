package uk.ac.uwl.lhm.system;

import java.time.Clock;
import java.util.Map;

import uk.ac.uwl.lhm.component.InsuranceManager;
import uk.ac.uwl.lhm.component.NotificationService;
import uk.ac.uwl.lhm.component.PatientManager;
import uk.ac.uwl.lhm.component.PractitionerManager;
import uk.ac.uwl.lhm.component.TreatmentManager;
import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.notification.EmailSender;
import uk.ac.uwl.lhm.notification.MessageSender;
import uk.ac.uwl.lhm.notification.SMSSender;

/**
 * Wires the components together (the composition shown in A1 Figure 5b).
 * This is the only place that knows the concrete classes.
 */
public final class LHMSystemFactory {

    private LHMSystemFactory() {
    }

    /** Holder so callers (Main, tests, seed data) can reach the practitioner manager. */
    public record Assembly(LHMSystem system, PractitionerManager practitioners, PatientManager patients) {
    }

    public static Assembly create(Clock clock) {
        return create(clock, Map.of(Channel.EMAIL, new EmailSender(), Channel.SMS, new SMSSender()));
    }

    public static Assembly create(Clock clock, Map<Channel, MessageSender> senders) {
        PatientManager patients = new PatientManager(clock);
        PractitionerManager practitioners = new PractitionerManager();
        LHMSystem system = new LHMSystem(patients, practitioners, new TreatmentManager(),
                new InsuranceManager(), new NotificationService(senders), clock);
        return new Assembly(system, practitioners, patients);
    }
}

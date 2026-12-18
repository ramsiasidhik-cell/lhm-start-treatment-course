package uk.ac.uwl.lhm.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import uk.ac.uwl.lhm.TestFixtures;
import uk.ac.uwl.lhm.component.NotificationService;
import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.model.Patient;

/** Tests the Bridge pattern: abstraction and implementor vary independently. */
class NotificationBridgeTest {

    private final Patient patient = TestFixtures.patient("P1");

    @Test
    @DisplayName("send() delegates delivery across the bridge to the MessageSender")
    void sendDelegatesToSender() {
        FakeMessageSender fake = new FakeMessageSender("EMAIL");
        Notification n = new CourseStartedNotification("N1", patient, fake, "C001",
                LocalDate.of(2026, 12, 1), new BigDecimal("180.00"));
        assertTrue(n.send());
        assertEquals(1, fake.messages.size());
        assertEquals(patient.getContactInfo(), fake.recipients.get(0));
        assertTrue(fake.messages.get(0).contains("C001"));
    }

    @Test
    @DisplayName("Same notification type, different implementor -> only the channel changes")
    void swapImplementor() {
        FakeMessageSender email = new FakeMessageSender("EMAIL");
        FakeMessageSender sms = new FakeMessageSender("SMS");
        Notification viaEmail = new ReminderNotification("N1", patient, email, "Bring your test results");
        Notification viaSms = new ReminderNotification("N2", patient, sms, "Bring your test results");
        viaEmail.send();
        viaSms.send();
        assertEquals(email.messages, sms.messages);
        assertEquals("EMAIL", viaEmail.getChannel());
        assertEquals("SMS", viaSms.getChannel());
    }

    @Test
    @DisplayName("NotificationService picks the sender from the recipient's preferred channel")
    void runtimeChannelChoice() {
        FakeMessageSender email = new FakeMessageSender("EMAIL");
        FakeMessageSender sms = new FakeMessageSender("SMS");
        NotificationService service = new NotificationService(Map.of(Channel.EMAIL, email, Channel.SMS, sms));
        patient.updateContactInfo("+447700900111", Channel.SMS);
        Notification n = service.sendNotification(patient, "Appointment tomorrow");
        assertEquals("SMS", n.getChannel());
        assertEquals(1, sms.messages.size());
        assertTrue(email.messages.isEmpty());
    }

    @Test
    @DisplayName("SMSSender truncates long messages to 160 characters")
    void smsTruncation() {
        SMSSender sms = new SMSSender();
        assertTrue(sms.sendMessage("+447700900111", "x".repeat(200)));
        String body = sms.getOutbox().get(0).substring("SMS to +447700900111: ".length());
        assertEquals(SMSSender.MAX_LENGTH, body.length());
    }

    @Test
    @DisplayName("Senders refuse addresses that do not match their channel")
    void invalidAddressesRefused() {
        assertFalse(new EmailSender().sendMessage("+447700900111", "hi"));
        assertFalse(new SMSSender().sendMessage("someone@mail.example", "hi"));
    }
}

package uk.ac.uwl.lhm.component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.model.Person;
import uk.ac.uwl.lhm.model.TreatmentCourse;
import uk.ac.uwl.lhm.notification.CourseStartedNotification;
import uk.ac.uwl.lhm.notification.MessageSender;
import uk.ac.uwl.lhm.notification.Notification;
import uk.ac.uwl.lhm.notification.ReminderNotification;

/**
 * Creates and sends notifications (A1 component NotificationService).
 * Requires IMessageSender: the concrete senders are injected, so the channel is
 * chosen at run time from each person's preferred channel (Bridge pattern).
 */
public class NotificationService implements INotificationService {

    private final Map<Channel, MessageSender> senders;
    private int nextId = 1;

    public NotificationService(Map<Channel, MessageSender> senders) {
        if (senders == null || senders.isEmpty()) {
            throw new IllegalArgumentException("At least one MessageSender is required");
        }
        this.senders = new EnumMap<>(senders);
    }

    @Override
    public List<Notification> sendCourseStarted(TreatmentCourse course) {
        Notification toPatient = courseStarted(course, course.getPatient());
        Notification toPractitioner = courseStarted(course, course.getContactPractitioner());
        return List.of(toPatient, toPractitioner);
    }

    private Notification courseStarted(TreatmentCourse course, Person recipient) {
        Notification n = new CourseStartedNotification(newId(), recipient, senderFor(recipient),
                course.getCourseId(), course.getStartDate(), course.getTotalPayable());
        n.send();
        course.recordNotification(n);
        return n;
    }

    @Override
    public Notification sendNotification(Person recipient, String message) {
        Notification n = new ReminderNotification(newId(), recipient, senderFor(recipient), message);
        n.send();
        return n;
    }

    /** Run-time choice of Concrete Implementor; falls back to any available channel. */
    private MessageSender senderFor(Person p) {
        MessageSender s = senders.get(p.getPreferredChannel());
        return s != null ? s : senders.values().iterator().next();
    }

    private String newId() {
        return String.format("N%03d", nextId++);
    }
}

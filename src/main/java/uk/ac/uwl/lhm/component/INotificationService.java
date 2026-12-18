package uk.ac.uwl.lhm.component;

import java.util.List;

import uk.ac.uwl.lhm.model.Person;
import uk.ac.uwl.lhm.model.TreatmentCourse;
import uk.ac.uwl.lhm.notification.Notification;

/** Provided interface of NotificationService (A1 Task 5). Requires IMessageSender. */
public interface INotificationService {

    /** Notifies the patient and the contact practitioner that the course has started. */
    List<Notification> sendCourseStarted(TreatmentCourse course);

    /** Sends a free-text reminder to one person. */
    Notification sendNotification(Person recipient, String message);
}

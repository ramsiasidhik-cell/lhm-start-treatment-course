package uk.ac.uwl.lhm.notification;

import java.math.BigDecimal;
import java.time.LocalDate;

import uk.ac.uwl.lhm.model.Person;

/** Bridge pattern - Refined Abstraction: tells someone a treatment course has started. */
public class CourseStartedNotification extends Notification {

    private final String courseId;
    private final LocalDate startDate;
    private final BigDecimal totalPayable;

    public CourseStartedNotification(String notificationId, Person recipient, MessageSender sender,
                                     String courseId, LocalDate startDate, BigDecimal totalPayable) {
        super(notificationId, recipient, sender);
        this.courseId = courseId;
        this.startDate = startDate;
        this.totalPayable = totalPayable;
    }

    @Override
    protected String buildMessage() {
        return "Dear " + getRecipient().getName() + ", treatment course " + courseId
                + " started on " + startDate + ". Agreed cost: GBP " + totalPayable + ".";
    }
}

package uk.ac.uwl.lhm.notification;

import uk.ac.uwl.lhm.model.Person;

/** Bridge pattern - Refined Abstraction: a general reminder with free text. */
public class ReminderNotification extends Notification {

    private final String text;

    public ReminderNotification(String notificationId, Person recipient, MessageSender sender, String text) {
        super(notificationId, recipient, sender);
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Reminder text cannot be empty");
        }
        this.text = text;
    }

    @Override
    protected String buildMessage() {
        return "Reminder for " + getRecipient().getName() + ": " + text;
    }
}

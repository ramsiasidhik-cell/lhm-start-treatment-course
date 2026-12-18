package uk.ac.uwl.lhm.notification;

import java.time.LocalDateTime;
import java.util.Objects;

import uk.ac.uwl.lhm.model.Person;

/**
 * Bridge pattern - Abstraction (A1 Task 4).
 *
 * <p>Holds the notification data and the {@code send()} operation, but hands the
 * actual delivery to its {@link MessageSender}. The {@code sender} field is the
 * bridge between the two hierarchies.
 */
public abstract class Notification {

    private final String notificationId;
    private final Person recipient;
    private final MessageSender sender;     // <-- the bridge
    private LocalDateTime sentAt;
    private boolean delivered;

    protected Notification(String notificationId, Person recipient, MessageSender sender) {
        this.notificationId = Objects.requireNonNull(notificationId);
        this.recipient = Objects.requireNonNull(recipient);
        this.sender = Objects.requireNonNull(sender);
    }

    /** Each refined abstraction builds its own message text. */
    protected abstract String buildMessage();

    /** Template method: build the text, then delegate delivery across the bridge. */
    public final boolean send() {
        delivered = sender.sendMessage(recipient.getContactInfo(), buildMessage());
        sentAt = LocalDateTime.now();
        return delivered;
    }

    public String getMessage() {
        return buildMessage();
    }

    public String getNotificationId() {
        return notificationId;
    }

    public Person getRecipient() {
        return recipient;
    }

    public String getChannel() {
        return sender.channelName();
    }

    public boolean isDelivered() {
        return delivered;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}

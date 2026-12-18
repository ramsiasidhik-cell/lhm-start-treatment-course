package uk.ac.uwl.lhm.notification;

/**
 * Bridge pattern - Implementor (A1 Task 4).
 * Defines how a message is delivered without saying which channel is used.
 */
public interface MessageSender {

    /**
     * Delivers the text to the recipient's address.
     * @return true if the message was accepted for delivery
     */
    boolean sendMessage(String recipientAddress, String text);

    /** Short channel name, e.g. "EMAIL" or "SMS". */
    String channelName();
}

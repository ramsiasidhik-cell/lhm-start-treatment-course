package uk.ac.uwl.lhm.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bridge pattern - Concrete Implementor: delivers by email.
 * Delivery is simulated (written to the console and kept in an outbox)
 * because a real mail server is outside the scope of the assignment.
 */
public class EmailSender implements MessageSender {

    private final List<String> outbox = new ArrayList<>();

    @Override
    public boolean sendMessage(String recipientAddress, String text) {
        if (recipientAddress == null || !recipientAddress.contains("@")) {
            return false;   // not a valid email address
        }
        String line = "EMAIL to " + recipientAddress + ": " + text;
        outbox.add(line);
        System.out.println("  [email] " + line);
        return true;
    }

    @Override
    public String channelName() {
        return "EMAIL";
    }

    public List<String> getOutbox() {
        return Collections.unmodifiableList(outbox);
    }
}

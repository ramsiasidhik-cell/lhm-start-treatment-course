package uk.ac.uwl.lhm.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bridge pattern - Concrete Implementor: delivers by SMS (simulated).
 * SMS messages are limited to 160 characters, so longer text is truncated.
 */
public class SMSSender implements MessageSender {

    public static final int MAX_LENGTH = 160;

    private final List<String> outbox = new ArrayList<>();

    @Override
    public boolean sendMessage(String recipientAddress, String text) {
        if (recipientAddress == null || !recipientAddress.matches("\\+?[0-9 ]{7,15}")) {
            return false;   // not a valid phone number
        }
        String body = text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH - 3) + "..." : text;
        String line = "SMS to " + recipientAddress + ": " + body;
        outbox.add(line);
        System.out.println("  [sms]   " + line);
        return true;
    }

    @Override
    public String channelName() {
        return "SMS";
    }

    public List<String> getOutbox() {
        return Collections.unmodifiableList(outbox);
    }
}

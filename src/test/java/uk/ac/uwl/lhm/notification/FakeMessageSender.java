package uk.ac.uwl.lhm.notification;

import java.util.ArrayList;
import java.util.List;

/**
 * Test double for the Bridge implementor. Records messages instead of sending them,
 * which is exactly the testability benefit described for the Bridge in A1 Task 4.
 */
public class FakeMessageSender implements MessageSender {

    public final List<String> recipients = new ArrayList<>();
    public final List<String> messages = new ArrayList<>();
    private final String channel;

    public FakeMessageSender(String channel) {
        this.channel = channel;
    }

    @Override
    public boolean sendMessage(String recipientAddress, String text) {
        recipients.add(recipientAddress);
        messages.add(text);
        return true;
    }

    @Override
    public String channelName() {
        return channel;
    }
}

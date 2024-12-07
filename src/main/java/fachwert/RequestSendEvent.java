package fachwert;

import java.net.InetAddress;

public record RequestSendEvent(InetAddress address, String message) implements IEvent {
    @Override
    public String getPayload() {
        return message;
    }
}

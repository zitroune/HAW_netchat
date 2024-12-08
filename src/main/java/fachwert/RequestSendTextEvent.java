package fachwert;

import java.net.InetAddress;

public record RequestSendTextEvent(InetAddress address, String message) implements IEvent {
}

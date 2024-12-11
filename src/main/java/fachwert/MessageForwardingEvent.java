package fachwert;

import java.net.InetAddress;

public record MessageForwardingEvent(InetAddress destination, Message forwardMessage) implements IEvent {
}

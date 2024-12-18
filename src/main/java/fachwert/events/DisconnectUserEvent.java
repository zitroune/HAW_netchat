package fachwert.events;

import java.net.InetAddress;

public record DisconnectUserEvent(InetAddress disconnectUser) implements IEvent {
}

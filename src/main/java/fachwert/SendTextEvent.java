package fachwert;

import java.net.InetAddress;

public record SendTextEvent(InetAddress address, String message) implements IEvent {
}

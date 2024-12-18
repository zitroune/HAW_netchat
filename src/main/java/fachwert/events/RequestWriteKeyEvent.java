package fachwert.events;

import java.net.InetAddress;

public record RequestWriteKeyEvent(InetAddress gateway) implements IEvent {
}

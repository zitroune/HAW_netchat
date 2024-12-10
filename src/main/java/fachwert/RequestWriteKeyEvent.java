package fachwert;

import java.net.InetAddress;

public record RequestWriteKeyEvent(InetAddress gateway) implements IEvent {
}

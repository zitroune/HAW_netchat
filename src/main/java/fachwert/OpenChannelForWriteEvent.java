package fachwert;

import java.net.InetAddress;

public record OpenChannelForWriteEvent(InetAddress userAddress) implements IEvent {
}

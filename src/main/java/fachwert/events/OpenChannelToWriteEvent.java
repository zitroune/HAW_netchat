package fachwert.events;

import java.net.InetAddress;

public record OpenChannelToWriteEvent(InetAddress userAddress) implements IEvent {
}

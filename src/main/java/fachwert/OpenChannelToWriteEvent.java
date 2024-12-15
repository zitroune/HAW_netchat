package fachwert;

import java.net.InetAddress;

public record OpenChannelToWriteEvent(InetAddress userAddress) implements IEvent {
}

package fachwert;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.channels.Selector;

public record ConnectToNewUserEvent(InetAddress userAddress) implements IEvent {
}

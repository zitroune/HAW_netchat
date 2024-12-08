package fachwert;

import java.net.InetSocketAddress;
import java.nio.channels.Selector;

public record ConnectToNewUserEvent(InetSocketAddress userAddress) implements IEvent {
}

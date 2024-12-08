package fachwert;

import java.net.InetSocketAddress;
import java.nio.channels.Selector;

public record ConnectToNewUserEvent(Selector selector, InetSocketAddress address) implements IEvent {
}

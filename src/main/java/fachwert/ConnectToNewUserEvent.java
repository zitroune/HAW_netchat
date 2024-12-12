package fachwert;

import java.net.InetAddress;

public record ConnectToNewUserEvent(InetAddress userAddress) implements IEvent {
}

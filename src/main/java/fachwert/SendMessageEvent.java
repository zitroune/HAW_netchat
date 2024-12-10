package fachwert;

import java.net.InetAddress;

public record SendMessageEvent(InetAddress gatewayAddress, Message message) implements IEvent {
}

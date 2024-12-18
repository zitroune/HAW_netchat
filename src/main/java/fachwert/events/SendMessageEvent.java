package fachwert.events;

import fachwert.message.Message;

import java.net.InetAddress;

public record SendMessageEvent(InetAddress gatewayAddress, Message message) implements IEvent {
}

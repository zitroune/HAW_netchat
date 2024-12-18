package fachwert.events;

import fachwert.message.Message;

import java.net.InetAddress;

public record MessageForwardingEvent(InetAddress destination, Message forwardMessage) implements IEvent {
}

package fachwert.events;

import fachwert.message.Message;

import java.net.InetAddress;

public record RequestSendeTextMessageEvent(Message msg, InetAddress destination) implements IEvent {
}

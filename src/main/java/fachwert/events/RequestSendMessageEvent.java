package fachwert.events;

import fachwert.message.Message;

import java.net.InetAddress;

public record RequestSendMessageEvent(Message msg, long destination) implements IEvent {

}

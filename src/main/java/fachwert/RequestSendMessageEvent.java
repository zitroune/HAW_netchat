package fachwert;

import java.net.InetAddress;

public record RequestSendMessageEvent(Message msg, InetAddress destination) implements IEvent {

}

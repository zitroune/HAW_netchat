package fachwert;

import java.net.InetAddress;

public record RequestSendeTextMessageEvent(Message msg, InetAddress destination) implements IEvent {
}

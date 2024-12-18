package fachwert.events;

import java.net.InetAddress;
import java.util.List;

public record ResponseUserListEvent(List<InetAddress> users) implements IEvent {
}

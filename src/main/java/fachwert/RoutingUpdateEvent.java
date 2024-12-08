package fachwert;

import java.net.InetAddress;
import java.util.Set;

public record RoutingUpdateEvent(Set<InetAddress> gateways) implements IEvent {
}

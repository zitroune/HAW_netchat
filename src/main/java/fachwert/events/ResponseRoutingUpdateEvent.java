package fachwert.events;

import fachwert.entity.Route;

import java.net.InetAddress;
import java.util.List;

public record ResponseRoutingUpdateEvent(List<InetAddress> neighbours, List<Route> routingTable) implements IEvent {
}

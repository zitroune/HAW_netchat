package fachwert;

import entity.Route;

import java.net.InetAddress;
import java.util.List;
import java.util.Map;

public record RoutingUpdateEvent(Map<InetAddress, List<Route>> routingTable) implements IEvent {
    @Override
    public String getPayload() {
        return this.routingTable().toString();
    }
}

package fachwert;

import entity.Route;

import java.net.InetAddress;
import java.util.List;
import java.util.Map;

public record UserListUpdateEvent(Map<InetAddress, List<Route>> routingTable) implements IEvent {

}

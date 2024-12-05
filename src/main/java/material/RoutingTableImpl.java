package material;

import fachwert.Route;
import lombok.NonNull;

import java.net.InetAddress;
import java.util.*;

public class RoutingTableImpl implements RoutingTable {
    Map<InetAddress, List<Route>> routes;
    private final int MAX_HOP_COUNT = 16;

    public RoutingTableImpl() {
        routes = new HashMap<>();
    }

    @Override
    public void update(@NonNull RoutingTable other, InetAddress srcClient) {
        Map<InetAddress, List<Route>> otherRoutes = other.getTableData();

        for (Map.Entry<InetAddress, List<Route>> entry : otherRoutes.entrySet()) {
            InetAddress destinationAddress = entry.getKey();
            List<Route> routesOther = entry.getValue();

            if (!routes.containsKey(destinationAddress)) {
                routesOther.removeIf(route -> route.getHopCount() > MAX_HOP_COUNT);
                routes.put(destinationAddress, routesOther);
            }
            else {
                mergeRoutesForAddress(srcClient, destinationAddress, routesOther);
            }
        }
    }

    private void mergeRoutesForAddress(InetAddress srcClient, InetAddress destinationAddress, List<Route> routesOther) {
        List<Route> routeList = routes.get(destinationAddress);
        int hopCount = routeList.getFirst().getHopCount();
        for (int i = 0; i < routesOther.size(); i++) {
            int hopCountOther = routesOther.get(i).getHopCount();
            if(hopCountOther > MAX_HOP_COUNT) {
                routeList.removeIf(route -> Arrays.equals(route.getGateway(), srcClient.getAddress()));
                routes.put(destinationAddress, routeList);
            }
            else if(hopCount > hopCountOther) {
                routes.put(destinationAddress, routesOther);
            }
            else if (hopCount == hopCountOther) {
                routeList.addAll(routesOther);
                routes.put(destinationAddress, routeList);
            }
        }

    }
}

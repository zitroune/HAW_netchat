package material;

import fachwert.Route;
import lombok.Data;
import lombok.NonNull;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoutingTableImpl implements RoutingTable {
    Map<InetAddress, List<Route>> routes;
    private final int HOP_COUNT_UNREACHABLE = 17;

    public RoutingTableImpl() {
        routes = new HashMap<>();
    }

    @Override
    public void update(@NonNull RoutingTable other) {
        Map<InetAddress, List<Route>> otherRoutes = other.getTableData();

        for (Map.Entry<InetAddress, List<Route>> entry : otherRoutes.entrySet()) {
            InetAddress address = entry.getKey();
            List<Route> routesOther = entry.getValue();

            if (!routes.containsKey(address)) {
                routes.put(address, routesOther);
            }
            else {
                int hopCount = routes.get(address).getFirst().hopCount();
                int hopCountOther = entry.getValue().getFirst().hopCount();

                if(hopCountOther == HOP_COUNT_UNREACHABLE) {
                    routes.remove(address);
                }

                if(hopCount < hopCountOther) {
                    routes.put(address, routesOther);
                }
                else if (hopCount == hopCountOther) {
                    List<Route> routeList = routes.get(address);
                    routeList.addAll(routesOther);
                    routes.put(address, routeList);
                }

            }
        }
    }
}

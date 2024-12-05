package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Route;
import lombok.NonNull;
import repository.RoutingTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.util.*;

@Service
public class RoutingService implements IRoutingService {
    private final int MAX_HOP_COUNT = 16;
    private final RoutingTableRepository routingTableRepository;

    @Autowired
    public RoutingService(RoutingTableRepository routingTableRepository) {
        this.routingTableRepository = routingTableRepository;
    }


    @Override
    public Map<InetAddress, List<Route>> getTableData() {
        return Map.of();
    }

    @Override
    public Route getFastestRouteToClient(InetAddress clientAddress) {
        return null;
    }

    @Override
    public String toJSONString() throws JsonProcessingException {
        List<Route> routes = routingTableRepository.findAll();
        // JSON-Serialisierung (z. B. mit Jackson)
        return new ObjectMapper().writeValueAsString(routes);
    }

    @Override
    public void update(@NonNull IRoutingService other, InetAddress srcGateway) {
        Map<InetAddress, List<Route>> otherRoutes = other.getTableData();

        for (Map.Entry<InetAddress, List<Route>> entry : otherRoutes.entrySet()) {
            InetAddress destination = entry.getKey();
            List<Route> routesFromOther = entry.getValue();

            // Filter Routen mit zu vielen Hops
            routesFromOther.removeIf(route -> route.getHopCount() > MAX_HOP_COUNT);

            // Prüfe, ob bereits Routen für die Zieladresse existieren
            List<Route> existingRoutes = routingTableRepository.findByDestination(destination);

            if (existingRoutes.isEmpty()) {
                // Neue Routen speichern
                for (Route route : routesFromOther) {
                    route.setGateway(srcGateway); // Setze die Gateway-Adresse
                    routingTableRepository.save(route);
                }
            } else {
                // Bestehende Routen aktualisieren oder zusammenführen
                mergeRoutesForDestination(destination, routesFromOther, srcGateway);
            }
        }
    }

    private void mergeRoutesForDestination(InetAddress destination, List<Route> newRoutes, InetAddress srcGateway) {
        List<Route> existingRoutes = routingTableRepository.findByDestination(destination);

        for (Route newRoute : newRoutes) {
            boolean routeExists = existingRoutes.stream()
                    .anyMatch(existingRoute -> existingRoute.getGateway().equals(newRoute.getGateway()));

            if (!routeExists) {
                // Neue Route hinzufügen
                newRoute.setGateway(srcGateway);
                routingTableRepository.save(newRoute);
            } else {
                // Aktualisiere die bestehende Route, falls die Hop-Anzahl niedriger ist
                existingRoutes.stream()
                        .filter(existingRoute -> existingRoute.getGateway().equals(newRoute.getGateway()))
                        .findFirst()
                        .ifPresent(existingRoute -> {
                            if (newRoute.getHopCount() < existingRoute.getHopCount()) {
                                existingRoute.setHopCount(newRoute.getHopCount());
                                routingTableRepository.save(existingRoute);
                            }
                        });
            }
        }
    }

    public List<Route> getAllRoutes() {
        return routingTableRepository.findAll();
    }
}

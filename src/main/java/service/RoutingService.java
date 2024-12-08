package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Route;
import fachwert.RequestRoutingUpdateEvent;
import fachwert.RoutingInformationPayload;
import fachwert.RoutingUpdateEvent;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import repository.RoutingTableRepository;
import werkzeug.Dispatcher;

import java.net.InetAddress;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RoutingService implements IRoutingService  {
    private final Dispatcher dispatcher;
    private final int MAX_HOP_COUNT = 16;
    private final RoutingTableRepository routingTableRepository;

    @Autowired
    public RoutingService(Dispatcher dispatcher, RoutingTableRepository routingTableRepository) {
        this.dispatcher = dispatcher;
        this.routingTableRepository = routingTableRepository;

        // Der RoutingService interessiert sich für RoutingInformationPayload
        dispatcher.getEvents()
                .ofType(RoutingInformationPayload.class)
                .subscribe(this::handleRoutingInformationPayload);

        dispatcher.getEvents()
                .ofType(RequestRoutingUpdateEvent.class)
                .subscribe(this::handleRequestRoutingUpdateEvent);
    }

    @Transactional
    protected void handleRequestRoutingUpdateEvent(RequestRoutingUpdateEvent requestRoutingUpdateEvent) {
        Set<InetAddress> gateways = new HashSet<>(routingTableRepository.findDistinctGateways());

        if (gateways.isEmpty()) {
            throw new IllegalArgumentException("Gateways in RoutingTable cannot be empty");
        }
        dispatcher.publish(new RoutingUpdateEvent(gateways)); // Send back Set of direct Neighbours
    }

    // Das Payload des ROUTING_INFORMATION eines DIREKTEN Nachbarn (Gateways)
    @Transactional
    protected void handleRoutingInformationPayload(RoutingInformationPayload routingInformation) {
        List<Route> newRoutes = routingInformation.getRoutingTable();

        if (newRoutes.isEmpty()) {
            throw new IllegalArgumentException("Routing information payload cannot be empty");
        }

        InetAddress gateway = newRoutes.getFirst().getGateway();
        boolean allMatchGateway = newRoutes.stream().allMatch(route -> route.getGateway().equals(gateway));
        if (!allMatchGateway) {
            throw new IllegalArgumentException("All routes must have the same gateway");
        }

        //List<Route> oldRoutes = routingTableRepository.findByGateway(gateway);
        //routingTableRepository.deleteAll(oldRoutes); // alle alten Routen des Gateways löschen
        routingTableRepository.deleteByGateway(gateway); // TODO muss getestet werden

        routingTableRepository.saveAll(newRoutes);   // die neuen Routen des Gateways hinzufügen

        // TODO Optimiere nach schnellster Route
    }

    @Override
    public Map<InetAddress, List<Route>> getTableData() {
        return Map.of();
    }

    // TODO implement
    @Override
    public Route getFastestRouteToClient(InetAddress clientAddress) {
        return null;
    }

    // TODO implement
    @Override
    public String toJSONString() throws JsonProcessingException {
        List<Route> routes = routingTableRepository.findAll();
        // JSON-Serialisierung (z. B. mit Jackson)
        return new ObjectMapper().writeValueAsString(routes);
    }

    // change IRoutingService to real routing information input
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

package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ser.std.InetAddressSerializer;
import entity.Route;
import fachwert.ROUTING_INFORMATION;
import fachwert.RoutingUpdateEvent;
import fachwert.UserOutputEvent;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import repository.RoutingTableRepository;
import werkzeug.Dispatcher;

import java.net.InetAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class RoutingService implements IRoutingService  {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final Dispatcher dispatcher;
    private final int MAX_HOP_COUNT = 16;
    private final RoutingTableRepository routingTableRepository;

    @Autowired
    public RoutingService(Dispatcher dispatcher, RoutingTableRepository routingTableRepository) {
        this.dispatcher = dispatcher;
        this.routingTableRepository = routingTableRepository;
        scheduler.scheduleAtFixedRate(this::publishEvent, 0, 1, TimeUnit.SECONDS);

        // Der RoutingService interessiert sich für ROUTING_INFORMATION
        dispatcher.getEvents()
                .ofType(ROUTING_INFORMATION.class)
                .subscribe(this::handleROUTING_INFORMATION);
    }

    // TODO impementiere auslesen aus header und payload
    private void handleROUTING_INFORMATION(ROUTING_INFORMATION routingInformation) {
    }


    // Publishe jede Sekunde die aktuelle Routing Table
    private void publishEvent() {
        try {
            // Verschicke ein Event
            //System.out.println("RoutingUpdateEvent published");
            dispatcher.publish(new RoutingUpdateEvent(getTableData()));
        } catch (Exception ex) {
            ex.printStackTrace(); // Fehlerprotokollierung
        }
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

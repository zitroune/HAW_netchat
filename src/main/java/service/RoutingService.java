package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Route;
import fachwert.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import reactor.core.scheduler.Schedulers;
import repository.RoutingTableRepository;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class RoutingService implements IRoutingService  {
    private final Dispatcher dispatcher;
    private final int MAX_HOP_COUNT = 16;
    private final RoutingTableRepository routingTableRepository;

    @Autowired
    public RoutingService(Dispatcher dispatcher, RoutingTableRepository routingTableRepository) {
        this.dispatcher = dispatcher;
        this.routingTableRepository = routingTableRepository;

        try {
            // TODO own netMask?
            InetAddress address = InetAddressHelper.longToInetAddress(IpProvider.getIpAddress());
            Route ownRoute = new Route(address, 24, address, 0);
            routingTableRepository.save(ownRoute);
        } catch (UnknownHostException e) {
            System.out.println("RoutingService: InetAddress konnte nicht generiert werden");
            throw new RuntimeException(e);
        }

        // Der RoutingService interessiert sich für RoutingInformationPayload
        dispatcher.getEvents()
                .ofType(RoutingInformationEvent.class)
                .subscribe(this::handleRoutingInformationEvent);

        dispatcher.getEvents()
                .ofType(RequestRoutingUpdateEvent.class)
                .subscribe(this::handleRequestRoutingUpdateEvent);

        dispatcher.getEvents()
                .ofType(RequestUserListEvent.class)
                .subscribe(this::handleRequestUserListEvent);

        dispatcher.getEvents()
                .ofType(RequestSendMessageEvent.class)
                .subscribe(this::handleRequestSendMessageEvent);

        dispatcher.getEvents()
                .ofType(DisconnectUserEvent.class)
                .subscribe(this::handleDisconnectUserEvent);
    }

    private void handleDisconnectUserEvent(DisconnectUserEvent disconnectUserEvent) {
    }

    private void handleRequestSendMessageEvent(RequestSendMessageEvent requestSendMessageEvent) {
        Message sendMessage = requestSendMessageEvent.msg();
        InetAddress destination = requestSendMessageEvent.destination();

        InetAddress gateway = routingTableRepository.findGatewayByDestination(destination).getGateway();
        dispatcher.publish(new SendMessageEvent(gateway, sendMessage)); // Send to WriteService
    }

    protected void handleRequestUserListEvent(RequestUserListEvent requestUserListEvent) {
        List<InetAddress> users = routingTableRepository.findDistinctDestinations();
        //System.out.println("UserListConversion: " + users.toString());
        dispatcher.publish(new ResponseUserListEvent(users)); // Send back Set of direct Neighbours
    }

    protected void handleRequestRoutingUpdateEvent(RequestRoutingUpdateEvent requestRoutingUpdateEvent) {
        List<InetAddress> neighbours = routingTableRepository.findDistinctGateways();
        List<Route> routingTable = getAllRoutes();

        dispatcher.publish(new ResponseRoutingUpdateEvent(neighbours, routingTable)); // Send back list of neighbours and routing table
    }

    // Das Payload des ROUTING_INFORMATION eines DIREKTEN Nachbarn (Gateways)
    protected void handleRoutingInformationEvent(RoutingInformationEvent routingInformation) {
        //System.out.println("received RoutingInformationPayload");
        List<Route> newRoutes = routingInformation.routePayload().getRoutingTable();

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

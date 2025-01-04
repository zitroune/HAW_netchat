package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.entity.Route;
import fachwert.events.*;
import fachwert.message.*;
import material.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import repository.RoutingTableRepository;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static werkzeug.DebugPrinter.DebugCategory.ERROR;
import static werkzeug.DebugPrinter.DebugCategory.ROUTING;

@Service
public class RoutingService extends AService {
    private final Dispatcher dispatcher;
    private final int MAX_HOP_COUNT = 16;
    private final RoutingTableRepository routingTableRepository;

    @Autowired
    public RoutingService(Dispatcher dispatcher, RoutingTableRepository routingTableRepository) {
        this.dispatcher = dispatcher;
        this.routingTableRepository = routingTableRepository;

        registerOwnRoute();

        // Der RoutingService interessiert sich für RoutingInformationPayload
        dispatcher.getEvents()
                .ofType(ReceiveRoutingInformationEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(RequestRoutingUpdateEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(RequestUserListEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(RequestSendMessageEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(DisconnectUserEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(DisconnectFromNetworkEvent.class)
                .subscribe(eventQueue::offer);
    }

    @Override
    void handleEvent(IEvent event) {
        try {
            switch (event) {
                case ReceiveRoutingInformationEvent receiveRoutingEvent -> handleRoutingInformationEvent(receiveRoutingEvent);
                case RequestRoutingUpdateEvent requestRoutingEvent -> handleRequestRoutingUpdateEvent(requestRoutingEvent);
                case RequestUserListEvent userListEvent -> handleRequestUserListEvent(userListEvent);
                case RequestSendMessageEvent sendMessageEvent -> handleRequestSendMessageEvent(sendMessageEvent);
                case DisconnectUserEvent disconnectUserEvent -> handleDisconnectUserEvent(disconnectUserEvent);
                case DisconnectFromNetworkEvent disconnectFromNetworkEvent -> handleDisconnectFromNetworkEvent(disconnectFromNetworkEvent);
                default -> DebugPrinter.debug(ERROR, "Unhandled event type: " + event.getClass().getSimpleName());
            }
        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Error processing event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void registerOwnRoute() {
        InetAddress address = InetAddressHelper.longToInetAddress(IpProvider.getIpAddress());
        Route ownRoute = new Route(address, address, 0);
        routingTableRepository.save(ownRoute);
    }

    private void handleDisconnectFromNetworkEvent(DisconnectFromNetworkEvent disconnectFromNetworkEvent) {
        routingTableRepository.deleteAll();
        registerOwnRoute();
    }

    private void handleDisconnectUserEvent(DisconnectUserEvent disconnectUserEvent) {
        routingTableRepository.deleteByGateway(disconnectUserEvent.disconnectUser());
    }

    private void handleRequestSendMessageEvent(RequestSendMessageEvent requestSendMessageEvent) {
        Message sendMessage = requestSendMessageEvent.msg();
        InetAddress destination = requestSendMessageEvent.destination();
        //DebugPrinter.debug("RequestSendMessage: " + sendMessage.getHeader().getMsgType().name());

       switch (requestSendMessageEvent.msg().getHeader().getMsgType()) {
           case TEXT, ACKNOWLEDGE, NOT_ACKNOWLEDGE -> {
               List<Route> listRoute = routingTableRepository.findGatewayByDestination(destination);
               Route tryRoute = null;
               if (!listRoute.isEmpty()) {
                   tryRoute = listRoute.getFirst();
               }
               if (tryRoute == null) {
                   long senderIP = sendMessage.getHeader().getSenderIP();
                   InetAddress senderAddress = InetAddressHelper.longToInetAddress(senderIP);
                   NotAcknowledgePayload payload = new NotAcknowledgePayload();
                   payload.setErrorCode(NotAcknowledgeErrorCodes.DESTINATION_IP_NOT_FOUND_ERROR.ordinal());
                   sendMessage = Message.build(senderAddress, MessageType.NOT_ACKNOWLEDGE, payload);
                   listRoute = routingTableRepository.findGatewayByDestination(destination);
                   if (!listRoute.isEmpty()) {
                       tryRoute = listRoute.getFirst();
                   }
                   if (tryRoute == null) {
                       DebugPrinter.debug(ERROR, "Error: Gateway could not be found in database");
                       return;
                   }
               }

               InetAddress gateway = tryRoute.getGateway();
               if (gateway == null) {
                   List<Route> newListRoute = routingTableRepository.findGatewayByDestination(destination);

                   long senderIP = sendMessage.getHeader().getSenderIP();
                   InetAddress senderAddress = InetAddressHelper.longToInetAddress(senderIP);
                   NotAcknowledgePayload payload = new NotAcknowledgePayload();
                   payload.setErrorCode(NotAcknowledgeErrorCodes.DESTINATION_IP_NOT_FOUND_ERROR.ordinal());
                   sendMessage = Message.build(senderAddress, MessageType.NOT_ACKNOWLEDGE, payload);

                   if (!newListRoute.isEmpty()) {
                       gateway = newListRoute.getFirst().getGateway();
                   }
                   if (gateway == null) {
                       DebugPrinter.debug(ERROR, "Error: Gateway could not be found in database");
                       return;
                   }
               }
               dispatcher.publish(new SendMessageEvent(gateway, sendMessage)); // Send to WriteService
           }
           case ROUTING_INFORMATION -> {
               RoutingInformationPayload routingPayload = new RoutingInformationPayload();
               routingPayload.setRoutingTable(getAllRoutes());
               requestSendMessageEvent.msg().setPayload(routingPayload);
               requestSendMessageEvent.msg().calculateChecksum();
               dispatcher.publish(new SendMessageEvent(requestSendMessageEvent.destination(), requestSendMessageEvent.msg())); // Send to WriteService
           }
       }
    }

    protected void handleRequestUserListEvent(RequestUserListEvent requestUserListEvent) {
        List<User> users = getUserList();
        dispatcher.publish(new ResponseUserListEvent(users)); // Send back Set of direct Neighbours
    }

    private List<User> getUserList() {
        List<Route> routes = new ArrayList<>(routingTableRepository.findAll());
        routes = getDistinctRoutes(routes); // Filter

        List<User> users = new ArrayList<>();
        int index = 0;
        for (Route route : routes) {
            InetAddress address = route.getDestination();
            InetAddress gateway = route.getGateway();
            int hops = route.getHopCount();
            String name = "user" + index;
            User user = new User(name, address, gateway, hops, index);
            users.add(user);
            index++;
        }

        //DebugPrinter.debug(ROUTING, "User List from Repository: " + users.toString());
        return users;
    }

    public List<Route> getDistinctRoutes(List<Route> routes) {
        // Eine Map verwenden, um Routen nach Destination zu gruppieren
        return routes.stream()
                .collect(Collectors.toMap(
                        Route::getDestinationAsInt, // Key: Destination
                        Function.identity(),        // Value: Route
                        (existing, replacement) -> existing // Behalte die erste Route
                ))
                .values()
                .stream()
                .sorted(Comparator.comparingInt(Route::getHopCount)) // Sortierung nach Hop Count
                .toList(); // Rückgabe als Liste
    }

    protected void handleRequestRoutingUpdateEvent(RequestRoutingUpdateEvent requestRoutingUpdateEvent) {
        List<InetAddress> neighbours = routingTableRepository.findNeighbours();
        List<Route> routingTable = getAllRoutes();

        dispatcher.publish(new ResponseRoutingUpdateEvent(neighbours, routingTable)); // Send back list of neighbours and routing table
    }

    public List<InetAddress> getNeighbours() {
        return routingTableRepository.findNeighbours();
    }

    // Das Payload des ROUTING_INFORMATION eines DIREKTEN Nachbarn (Gateways)
    protected void handleRoutingInformationEvent(ReceiveRoutingInformationEvent routingInformation) {
        long oldSize = routingTableRepository.count();

        List<Route> newRoutes = routingInformation.routePayload().getRoutingTable();
        newRoutes.forEach(route -> {
            route.setHopCount(route.getHopCount() + 1);
            route.setGateway(routingInformation.neighborAddress());
        });

        newRoutes.removeIf(route -> route.getHopCount() < 0 || route.getHopCount() > MAX_HOP_COUNT);

        if (newRoutes.isEmpty()) {
            DebugPrinter.debug(ERROR,"Error: Received routing information payload is empty");
            return;
        }

        InetAddress gateway = routingInformation.neighborAddress();
        routingTableRepository.deleteByGateway(gateway);
        safeRoutes(newRoutes);
        DebugPrinter.debug(ROUTING,"updated RoutingTable: " + routingTableRepository.findAll().toString());

        long newSize = routingTableRepository.count();
        if (newSize != oldSize) {
            //List<InetAddress> users = routingTableRepository.findDistinctDestinations();
            List<User> users = getUserList();
            dispatcher.publish(new ResponseUserListEvent(users));
        }
    }

    private void safeRoutes(List<Route> newRoutes) {
        for (Route newRoute : newRoutes) {
            boolean hasFasterRoute = routingTableRepository.existsByDestinationAndHopCountLessThan(
                    newRoute.getDestination(), newRoute.getHopCount());

            if (!hasFasterRoute) {
                routingTableRepository.deleteByDestinationAndHopCountGreaterThan(
                        newRoute.getDestination(), newRoute.getHopCount());
                routingTableRepository.save(newRoute);
            }
        }
    }

    public List<Route> getAllRoutes() {
        return routingTableRepository.findAll();
    }


}

package werkzeug;

import fachwert.entity.Route;
import fachwert.events.RequestRoutingUpdateEvent;
import fachwert.events.ResponseRoutingUpdateEvent;
import fachwert.events.SendMessageEvent;
import fachwert.message.Message;
import fachwert.message.MessageType;
import fachwert.message.RoutingInformationPayload;
import service.RoutingService;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RoutingInformationFeeder {

    private final Dispatcher dispatcher;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private final RoutingService routingService;




    public RoutingInformationFeeder(RoutingService routingService, Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.routingService = routingService;
        scheduler.scheduleAtFixedRate(this::scheduleRequestRoutingUpdateEvent, 1, 1, TimeUnit.SECONDS);

        dispatcher.getEvents()
                .ofType(ResponseRoutingUpdateEvent.class)
                .subscribe(this::handleRoutingUpdateEventEvent);
    }

    private void handleRoutingUpdateEventEvent(ResponseRoutingUpdateEvent responseRoutingUpdateEvent) {
        List<InetAddress> neighbours = responseRoutingUpdateEvent.neighbours();
        List<Route> routingTable = responseRoutingUpdateEvent.routingTable();
        RoutingInformationPayload payload;

        for (InetAddress neighbour : neighbours) {
            List<Route> routesWithOutNeighbour = new ArrayList<>(routingTable);
            // SplitHorizon
            routesWithOutNeighbour.removeIf(route -> route.getGateway().equals(neighbour));

            if (neighbour.equals(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress()))) {
                continue;
            }

            payload = new RoutingInformationPayload();
            payload.setRoutingTable(routesWithOutNeighbour);
            Message message = Message.build(neighbour, MessageType.ROUTING_INFORMATION, payload);
            DebugPrinter.debug("Send RT to neighbour " + neighbour.getHostAddress());
            dispatcher.publish(new SendMessageEvent(neighbour, message)); // Send back Set of direct Neighbours
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void handleRoutingUpdate() {
        List<Route> routingTable = routingService.getAllRoutes();
        List<InetAddress> neighbours = routingService.getNeighbours();
        RoutingInformationPayload payload;

        for (InetAddress neighbour : neighbours) {
            List<Route> routesWithOutNeighbour = new ArrayList<>(routingTable);
            // SplitHorizon
            routesWithOutNeighbour.removeIf(route -> route.getGateway().equals(neighbour));

            if (neighbour.equals(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress()))) {
                continue;
            }

            payload = new RoutingInformationPayload();
            payload.setRoutingTable(routesWithOutNeighbour);
            Message message = Message.build(neighbour, MessageType.ROUTING_INFORMATION, payload);
            DebugPrinter.debug("Send RT to neighbour " + neighbour.getHostAddress());
            dispatcher.publish(new SendMessageEvent(neighbour, message)); // Send back Set of direct Neighbours
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void scheduleRequestRoutingUpdateEvent() {
        handleRoutingUpdate();
        //dispatcher.publish(new RequestRoutingUpdateEvent());
    }
}

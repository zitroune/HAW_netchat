package werkzeug;

import entity.Route;
import fachwert.*;
import werkzeug.*;

import java.net.InetAddress;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RoutingInformationFeeder {

    private final Dispatcher dispatcher;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);



    public RoutingInformationFeeder(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        scheduler.scheduleAtFixedRate(this::scheduleRequestRoutingUpdateEvent, 1, 1, TimeUnit.SECONDS);

        dispatcher.getEvents()
                .ofType(ResponseRoutingUpdateEvent.class)
                .subscribe(this::handleRoutingUpdateEventEvent);

    }

    private void handleRoutingUpdateEventEvent(ResponseRoutingUpdateEvent responseRoutingUpdateEvent) {

        // TODO USe Messag build
        List<InetAddress> neighbours = responseRoutingUpdateEvent.neighbours();
        List<Route> routingTable = responseRoutingUpdateEvent.routingTable();
        long destinationIP;
        long ownIP = IpProvider.getIpAddress();
        Header header;
        RoutingInformationPayload payload;
        Message message;
        String messageJson;

        for (InetAddress neighbour : neighbours) {
            destinationIP = InetAddressHelper.InetAddressToLong(neighbour);
            header = new Header(MessageType.ROUTING_INFORMATION, (short) 16, 16, ownIP, destinationIP, ChecksumHelper.computeChecksum("ROUTING_INFORMATION"));
            payload = new RoutingInformationPayload();
            payload.setRoutingTable(routingTable);
            message = new Message(header, payload);
            messageJson = message.toJSONString();

            dispatcher.publish(new SendRoutingInformationEvent(messageJson)); // Send back Set of direct Neighbours
        }
    }

    private void scheduleRequestRoutingUpdateEvent() {
        dispatcher.publish(new RequestRoutingUpdateEvent());
    }
}
